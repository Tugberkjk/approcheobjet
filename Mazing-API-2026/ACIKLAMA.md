# Proje açıklaması — dosya dosya

Bu belge projeye **sonradan eklenen her şeyi** anlatır. Teslim edilmez; sözlüye hazırlanmak için.
Linklere tıklayınca VSCode ilgili dosyayı/satırı açar. En verimli okuma: bu belge solda, kod sağda.

---

## 0. Genel bakış

### Ne eklendi?

| Eklenen | Ne |
|---|---|
| `src/` | Oyunun bütün kodu: 43 Java dosyası (~2300 satır) |
| `.vscode/settings.json`, `.vscode/launch.json` | VSCode'un projeyi tanıması ve ▶ Run düğmesi |
| `run.sh`, `run.bat` | Terminalden derle + çalıştır (macOS/Linux, Windows) |
| `TODO.md` | Kalan işler listesi |
| `ACIKLAMA.md` | Bu belge |

`lib/`, `resources/`, `doc/`, `examples/` hocaların verdiği dosyalar — **hiçbirine dokunulmadı**.

### Paketler ve MVC kuralı

```
fr.ubordeaux.ao.dungeon
├── Main                     her şeyi birbirine bağlar ve oyunu başlatır
├── model/                   OYUNUN MANTIĞI — Mazing'i ve Swing'i HİÇ import etmez
│   ├── Game                 modelin giriş kapısı
│   ├── Direction, Position, GameStatus
│   ├── observer/            Subject, Observer                  ← Observer pattern
│   ├── maze/                Maze (graf), MazeGenerator (DFS), PathFinder (BFS)
│   ├── entity/              GameCharacter → Hero, Spider ; Team, CharacterState, CharacterType   ← Template Method
│   ├── ai/                  MovementStrategy → RandomMovement, ChaseHeroMovement  ← Strategy
│   ├── item/                Chest, PowerUp → HealthBoost, AttackBoost
│   └── level/               Level, Exit, LevelFactory (fabrique simple)
├── view/                    MAZING İLE ÇİZİM — modeli sadece okur ve gözlemler
│   ├── GameView             ana görünüm (sahne + alt bant)
│   ├── CharacterView, ChestView, ExitView, Hud   (her biri bir model nesnesini gözlemler)
│   └── CharacterLook, SceneElement, Orientations, SoundEffects   (yardımcılar)
└── controller/              KULLANICI → MODEL
    ├── KeyboardController   tuşlar → Game'in metotları
    ├── MouseController      sol tık → AttackCommand
    ├── command/             Command → Attack, Interact, Restart, Shield   ← Command
    └── loopAnimations/GameLoop   oyun döngüsü (konunun önerdiği paket adı)
```

**Bağımlılık yönü:** `controller → model ← view`. Model kimseyi tanımaz. Bunu kontrol etmek kolay: `model/` altındaki hiçbir dosyada `import fr.ubordeaux.ao.mazing` ya da `import javax.swing` yok.

### Bir karede (1/24 saniye) ne oluyor?

```
GameLoop.tick()
  1. game.update(dt)
       └─ level.update(dt)
            ├─ hero.update(dt)      → hareket / saldırı → hero.notifyObservers()    → CharacterView günceller
            ├─ spider.update(dt)    → hareket / ısırma  → spider.notifyObservers()  → CharacterView günceller
            ├─ seviye temizlendiyse exit.open()          → exit.notifyObservers()    → ExitView kapıyı açar
            └─ level.notifyObservers()                                              → Hud yazıları günceller
       └─ checkEndOfLevel()  (öldü mü? kapıya ulaştı mı?)
  2. view.nextFrame()   → Mazing animasyonları 1 kare ilerletir ve ekranı yeniden çizer
```

Tuşlar ve fare bu döngüden **bağımsız** gelir: `KeyboardController` / `MouseController` sadece "oyuncu ne istiyor"u modele yazar (`wantedDirection`, `attackWanted`, `blockWanted`); bir sonraki karede model bunu uygular.

### Bir oyunun akışı

1. `Main` → `game.start()` → `LevelFactory` 1. seviyeyi kurar → `Game` "değiştim" der → `GameView` sahneyi kurar.
2. Oyuncu örümcekleri öldürür, sandıkları açar (E) → `Level` bunu fark eder → kapı açılır.
3. Kahraman kapının önüne gelir → `Game` bir sonraki seviyeyi yükletir → `GameView` sahneyi baştan kurar.
4. 3. seviyenin kapısı → "Victoire !" ; can 0 → "Vous êtes mort" ; R → yeniden başla.

---

## 1. [Main.java](src/fr/ubordeaux/ao/dungeon/Main.java)

**Ne işe yarar:** Programın başladığı yer. MVC'nin üç parçasını yaratır ve birbirine bağlar.

- [`main`](src/fr/ubordeaux/ao/dungeon/Main.java#L24): `SwingUtilities.invokeLater(...)` — Swing kuralı: arayüz sadece Swing'in kendi thread'inde (EDT) değiştirilmeli. Mazing rehberi de bunu söylüyor.
- [`launch`](src/fr/ubordeaux/ao/dungeon/Main.java#L29) sırası önemli:
  1. `new Game(new LevelFactory(new Random()))` — model. Fabrika ve rastgele sayı üreteci **dışarıdan verilir** (testte sabit bir `Random(42)` verip hep aynı labirenti alabilirsin; bot testlerinde böyle yaptım).
  2. `new GameView(game)` — view, kendini `game`'e gözlemci olarak kaydeder.
  3. `new KeyboardController(game, ...)` ve `new MouseController(new AttackCommand(game), ...)` — controller'lar, tuşları ve tıklamaları bağlar.
  4. `new GameLoop(game, view)` — döngü.
  5. `game.start()` → model "değiştim" der → view 1. seviyeyi çizer. Sonra pencere açılır ve döngü başlar.

---

## 2. Model (`model/`)

### 2.1 [Direction.java](src/fr/ubordeaux/ao/dungeon/model/Direction.java) — 4 yön

`enum`: `NORTH(0, 1)`, `EAST(1, 0)`, `SOUTH(0, -1)`, `WEST(-1, 0)`. Her yön `dx`, `dy` taşır: "bu yöne bir adım atınca x ve y ne kadar değişir".
NORTH = y+1 seçildi çünkü **Mazing'de de öyle** (duvar testlerinde gördük: `NORTH` duvarı karenin +y kenarında).

### 2.2 [Position.java](src/fr/ubordeaux/ao/dungeon/model/Position.java) — bir kare

`record Position(int x, int y)`. Record olmasının önemi: Java `equals` ve `hashCode`'u otomatik yazar → `Position` bir `HashMap`/`HashSet` anahtarı olabilir. Labirent grafı ve BFS tamamen buna dayanıyor. Ayrıca değiştirilemez (immutable): bir kareyi "taşımak" yerine yeni `Position` yaratılır.

- [`next(direction)`](src/fr/ubordeaux/ao/dungeon/model/Position.java#L12): komşu kare.
- [`distanceTo`](src/fr/ubordeaux/ao/dungeon/model/Position.java#L17): Manhattan uzaklığı (çaprazsız adım sayısı) — fabrikada "başlangıca çok yakın olmasın" için.
- [`directionTo(neighbour)`](src/fr/ubordeaux/ao/dungeon/model/Position.java#L25): komşu kareye hangi yönden gidilir (komşu değilse `null`). Örümcek "kahraman yanımda mı, hangi tarafımda?" diye bunu kullanır; BFS yolunun ilk adımını yöne çevirmek için de.

### 2.3 [GameStatus.java](src/fr/ubordeaux/ao/dungeon/model/GameStatus.java)

`PLAYING`, `WON`, `LOST`. Oyun bitince komutlar (`setHeroDirection` vb.) bu duruma bakıp hiçbir şey yapmaz.

### 2.4 [observer/Subject.java](src/fr/ubordeaux/ao/dungeon/model/observer/Subject.java) ve [observer/Observer.java](src/fr/ubordeaux/ao/dungeon/model/observer/Observer.java) — **Observer pattern**

**Problem:** Model değişince ekran güncellenmeli. Ama model view'ı tanırsa MVC bozulur (model Mazing'e bağımlı olur).

**Çözüm:**
- `Observer` sadece tek metotlu bir arayüz: `update()`. **Model paketinde** tanımlı → model sadece bu arayüzü tanır, view'ı değil.
- `Subject` gözlemci listesini tutan soyut sınıf: `addObserver`, `removeObserver`, [`notifyObservers`](src/fr/ubordeaux/ao/dungeon/model/observer/Subject.java#L28). `notifyObservers` **protected**: sadece nesnenin kendisi "değiştim" diyebilir. Liste kopyalanarak dolaşılır, çünkü bir gözlemci bildirim sırasında kendini silebilir.
- "Pull" varyantı: gözlemciye *ne* değiştiği söylenmez, sadece "değiştim" denir; gözlemci yeni durumu kendisi okur. Basit ve yeterli.

**Kim kimi gözlemliyor:**

| Subject (model) | Observer (view) | Ne zaman haber verir |
|---|---|---|
| `Game` | `GameView` | seviye değişince, oyun bitince, mesaj değişince |
| `Level` | `Hud` | her karede (can, kalan örümcek, açık sandık sayısı) |
| `Hero`, `Spider` (`GameCharacter`) | `CharacterView` | her karede (konum, yön, durum) |
| `Chest` | `ChestView` | açılınca |
| `Exit` | `ExitView` | açılınca |

**Neden Java'nın `java.util.Observable`'ı değil?** Java 9'dan beri "deprecated" (kullanımı önerilmiyor). Kendimizinki 30 satır ve tam olarak ne yaptığını biliyoruz.

### 2.5 [Game.java](src/fr/ubordeaux/ao/dungeon/model/Game.java) — modelin giriş kapısı

**Ne işe yarar:** Bir oyunu temsil eder: kahraman, şu anki seviye, durum (PLAYING/WON/LOST) ve alt bantta görünen mesaj. Controller modele **sadece bu sınıf üzerinden** dokunur.

- [`start`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L29): yeni kahraman + 1. seviye. `restart` de bunu çağırır.
- [`update`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L39): seviyeyi günceller, sonra oyun sürüyorsa `checkEndOfLevel`. Oyun bittikten sonra da seviye güncellenmeye devam eder — yoksa kahramanın ölüm animasyonu hiç görünmezdi.
- [`checkEndOfLevel`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L47): öldüyse LOST; kapının önündeyse son seviye mi diye bakar → WON ya da sonraki seviye.
- Oyuncu komutları: [`setHeroDirection`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L64), [`heroAttack`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L71), [`setHeroBlocking`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L78) (kalkanı kaldır/indir), [`heroInteract`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L85) (önündeki sandığı açar ve mesaj gösterir), [`restart`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L96). Hepsi önce `status == PLAYING` mi diye bakar. Oyun bitince (`finish`) kahramanın yön ve kalkan istekleri sıfırlanır.
- [`loadLevel`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L126): önce kahramanın canını doldurur (`restoreFullHealth` — her seviye tam canla başlar), sonra seviyeyi **fabrikaya yaptırır** (Game, bir seviyenin nasıl kurulduğunu bilmez). Kahraman aynı nesne kalır → bonusları (artan maksimum can, artan saldırı) sonraki seviyelere taşınır.
- [`showMessage`](src/fr/ubordeaux/ao/dungeon/model/Game.java#L139): mesajı değiştirir ve `notifyObservers()` → `GameView` haberdar olur.

### 2.6 Labirent: `maze/`

#### [Maze.java](src/fr/ubordeaux/ao/dungeon/model/maze/Maze.java) — labirent = **graf**

Konunun istediği gibi: **her kare bir oda (düğüm)**, iki komşu oda arasında geçit varsa **kenar** var. Saklama şekli: komşuluk listesi `Map<Position, Set<Position>> passages` ("bu odadan hangi odalara doğrudan gidilir").
**Duvar diye bir şey saklanmaz:** duvar = kenarın olmaması. Başta hiç kenar yok (her yer duvar).

- [`openPassage(a, b)`](src/fr/ubordeaux/ao/dungeon/model/maze/Maze.java#L85): kenar ekler, iki yönlü (`a→b` ve `b→a`). Komşu olmayan karelere geçit açmaya çalışırsan hata fırlatır.
- [`hasPassage`](src/fr/ubordeaux/ao/dungeon/model/maze/Maze.java#L94), [`canMove(from, direction)`](src/fr/ubordeaux/ao/dungeon/model/maze/Maze.java#L99): "buradan o yöne geçebilir miyim?" — hareket, saldırı ve çizim hep bunu kullanır.
- [`accessibleNeighbours`](src/fr/ubordeaux/ao/dungeon/model/maze/Maze.java#L104): graftaki komşular (BFS için).
- [`adjacentCells`](src/fr/ubordeaux/ao/dungeon/model/maze/Maze.java#L73): ızgaradaki komşular, duvar olsun olmasın (DFS üretimi için: "henüz ziyaret edilmemiş komşular").

#### [MazeGenerator.java](src/fr/ubordeaux/ao/dungeon/model/maze/MazeGenerator.java) — **DFS** ile üretim

[`generate`](src/fr/ubordeaux/ao/dungeon/model/maze/MazeGenerator.java#L40) algoritması (konudaki "parcours utilisant une lifo"):
1. (0,0)'dan başla, **yığına** (stack, LIFO) koy, "ziyaret edildi" olarak işaretle.
2. Yığının tepesindeki odaya bak (`peek`). Ziyaret edilmemiş komşuları var mı ([`unvisitedNeighbours`](src/fr/ubordeaux/ao/dungeon/model/maze/MazeGenerator.java#L63))?
   - **Varsa:** rastgele birini seç, aralarındaki duvarı yık (`openPassage`), onu yığına koy → o yönde derinleşmeye devam.
   - **Yoksa:** çıkmaz sokak → yığından çıkar (`pop`) = bir adım geri dön.
3. Yığın boşalınca bütün odalar ziyaret edilmiştir.

**Sonuç:** "labyrinthe parfait" — her odaya ulaşılır ve iki oda arasında **tek** yol vardır (graf bir *ağaç*). 8×8 = 64 oda → tam **63** geçit. Testte 30 labirentin hepsinde böyle çıktı.

#### [PathFinder.java](src/fr/ubordeaux/ao/dungeon/model/maze/PathFinder.java) — **BFS** ile en kısa yol

Konudaki "plus court chemin entre deux entités du jeu" + "fifo".
- [`breadthFirstSearch`](src/fr/ubordeaux/ao/dungeon/model/maze/PathFinder.java#L51): başlangıçtan bir **kuyruk** (queue, FIFO) ile yayılır. `cameFrom` haritası iki iş görür: "bu odayı gördüm mü?" ve "bu odaya hangi odadan geldim?". Hedefe varınca durur.
- **Neden en kısa yol?** BFS odaları başlangıca uzaklık sırasıyla ziyaret eder (önce 1 adımdakiler, sonra 2 adımdakiler...). Bir odaya ilk ulaştığı an, en kısa yoldan ulaşmıştır.
- [`shortestPath`](src/fr/ubordeaux/ao/dungeon/model/maze/PathFinder.java#L31): hedeften başlayıp `cameFrom` ile geriye yürür, her kareyi listenin **başına** ekler → yol doğru sırada çıkar. Hedef ulaşılamazsa ya da başlangıçla aynıysa boş liste.
- `private` constructor: sadece `static` metotları olan bir yardımcı sınıf, nesnesi yaratılmaz.

### 2.7 Karakterler: `entity/`

#### [Team.java](src/fr/ubordeaux/ao/dungeon/model/entity/Team.java) ve [CharacterState.java](src/fr/ubordeaux/ao/dungeon/model/entity/CharacterState.java)

- `Team` (`HEROES`, `MONSTERS`): iki karakter farklı takımdaysa düşmandır → örümcekler birbirini ısırmaz. `instanceof Spider` yazmak yerine böyle: yeni bir canavar türü eklenince hiçbir şey değişmez.
- `CharacterState` (`IDLE`, `WALKING`, `ATTACKING`, `BLOCKING`, `HURT`, `DEAD`): karakterin o anda ne yaptığı. View her duruma bir animasyon eşler.

#### [GameCharacter.java](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java) — kahraman ve örümceğin ortak üst sınıfı

**Ne işe yarar:** Can, saldırı, hareket — iki karakterin ortak her şeyi **bir kez** burada yazılı. Alt sınıflar sadece *ne zaman ne yapacağına* karar verir.

Alanlar ([satır 26-46](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L26-L46)):
- Sabit özellikler (`final`): takım, hız, saldırı süresi, iki saldırı arası bekleme.
- Değişenler: maksimum can ve saldırı gücü (sandık bonuslarıyla artar), can, konum bilgisi, yön (`facing`), durum, iki zamanlayıcı.
- **İki zamanlayıcının farkı:** `stateTimer` = şu anki eylem (vuruş ya da sersemleme) ne kadar daha sürecek; `cooldownTimer` = bir sonraki vuruşa kadar en az ne kadar beklenmeli.
- `blockedHits`: kalkanın şimdiye kadar durdurduğu darbe sayısı. View bu sayı artınca kalkan sesini çalar (durum değişmediği için başka türlü fark edemezdi).

**[`update`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L83) — Template Method pattern.** Her karede sıra hep aynı:
1. `updateTimers` — süreler azalır; vuruş/sersemleme bittiyse IDLE'a (ya da yürüyordu ise WALKING'e) dön.
2. `updateMovement` — süren adımı ilerlet.
3. Hazırsa (`isReadyToAct`: yürümüyor, vurmuyor, sersem değil — kalkan kalkıkken de hazırdır, çünkü her karede "hâlâ kalkan istiyor mu?" diye bakması gerekir) → **`act(level)`** — soyut metot, alt sınıf yazar.
4. `notifyObservers()` — ekrana haber ver.

`update` **`final`**: alt sınıflar bu sırayı bozamaz; sadece `act`'i doldururlar. Sıranın önemli bir sonucu: kahraman bir kareye vardığı karede (IDLE) aynı karede yeni adıma başlarsa (WALKING), ekran IDLE'ı hiç görmez → yürüme animasyonu takılmadan devam eder.

**Hareket** (kareden kareye):
- [`tryMove`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L143): önce o yöne döner. `level.canEnter` hayır derse (duvar/sandık/karakter) durur. Evet derse: `previousPosition = position`, **`position` hemen hedef kareye geçer** (kare "rezerve" edilir, başkası giremez), `moveProgress = 0`, durum WALKING.
- [`updateMovement`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L122): `moveProgress += speed × dt` (en fazla 1). Kahraman: 3 kare/s × 1/24 s = her karede 0.125 → bir adım 8 karede. Varınca IDLE.
- [`getPreciseX/Y`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L14): `önceki + (hedef − önceki) × moveProgress` → iki kare arasındaki ara konum; view çizimde bunu kullanır, hareket kayarak görünür.

**Savaş:**
- [`attack`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L162): bekleme süresi dolmadıysa `false`. Dolduysa: durum ATTACKING, iki zamanlayıcı kurulur, **önündeki** karakter (`level.characterInFront` — arada duvar varsa kimse yok sayılır) düşmansa ona `receiveHit(this)`. Önünde kimse yoksa kılıç boşa sallanır.
- [`receiveHit(attacker)`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L203): darbeyi alan karakter karar verir. Kalkanı kalkıksa **ve** saldıran tam önündeyse ([`isShieldFacing`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L211): `position.next(facing)` = saldıranın karesi) darbe engellenir, `blockedHits++`. Değilse saldıranın gücü kadar `takeDamage`. Saldıran, kurbanın kalkanını bilmek zorunda değil — her nesne kendi kuralından sorumlu.
- [`takeDamage`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L220) (artık `private`, sadece `receiveHit` çağırır): can düşer (0'ın altına inmez). 0 ise DEAD — yürürken öldüyse varış karesine sabitlenir (yoksa iki kare arasında asılı kalırdı). Değilse HURT: 0.4 s hiçbir şey yapamaz (vurulan örümcek sersemler → oyuncu için bir taktik).
- [`raiseShield`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L182) / [`lowerShield`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L187): durumu BLOCKING yapar / BLOCKING ise IDLE'a döndürür.
- [`restoreFullHealth`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L237): canı maksimuma doldurur (her yeni seviyede `Game` çağırır).
- [`increaseMaxHealth`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L242) (maksimum can **ve** şu anki can aynı miktar artar), [`increaseAttackPower`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L248): sandık bonusları bunları çağırır.
- [`placeAt`](src/fr/ubordeaux/ao/dungeon/model/entity/GameCharacter.java#L256): yeni seviyede kahramanı animasyonsuz başlangıca koyar.

`protected` metotlar (`tryMove`, `attack`, `turnTo`, `raiseShield`, `lowerShield`): sadece alt sınıflar kullanabilir — dışarıdan biri örümceği zorla yürütemez.

#### [Hero.java](src/fr/ubordeaux/ao/dungeon/model/entity/Hero.java)

- Sabitler: 100 can, 20 saldırı, 3 kare/s. Saldırı süresi 0.75 s = Mazing'in vuruş animasyonunun uzunluğu (18 kare ÷ 24). Bekleme 0.9 s > 0.75 s: iki vuruş arasında kısa bir IDLE olur → view animasyonu ve sesi her vuruşta baştan çalar.
- [`setWantedDirection`](src/fr/ubordeaux/ao/dungeon/model/entity/Hero.java#L41), [`requestAttack`](src/fr/ubordeaux/ao/dungeon/model/entity/Hero.java#L46), [`setBlocking`](src/fr/ubordeaux/ao/dungeon/model/entity/Hero.java#L51): controller'ın yazdığı **istekler**. Kahraman bunları kendisi, hazır olduğunda uygular.
- [`act`](src/fr/ubordeaux/ao/dungeon/model/entity/Hero.java#L66) — öncelik sırası:
  1. **Kalkan** (B basılı): vuruş isteği silinir, ok tuşları sadece **döndürür** (yürütmez), `raiseShield()`. Böylece kalkan kalkıkken örümceğe dönülebilir.
  2. Kalkan istenmiyorsa `lowerShield()`, sonra **vuruş** isteği: bekleme süresi dolmadıysa yerinde bekler, istek kaybolmaz.
  3. Yoksa ok tuşu basılıysa o yöne `tryMove`.

#### [Spider.java](src/fr/ubordeaux/ao/dungeon/model/entity/Spider.java)

- Sabitler: hız 1.5 (kahramanın yarısı → kaçabilirsin), ısırma 0.35 s (animasyonu 8 kare), **iki ısırma arası 2.4 s**. Bu süre oyunun ritmini belirler: ısırıktan sonra oyuncu tepki verir (~0.5 s), bir kez vurur (0.75 s) ve kalkanı sonraki ısırıktan önce kaldırabilir. Testte 0.5 s tepki süresiyle kalkan ısırıktan ~0.55 s önce kalkıyor. Can ve saldırı gücü **dışarıdan** verilir (fabrika seviyeye göre seçer).
- `movement` alanı: bir `MovementStrategy` — örümcek nasıl gezeceğini **bilmez**, buna sorar.
- [`act`](src/fr/ubordeaux/ao/dungeon/model/entity/Spider.java#L44): kahraman hemen yanındaysa ve arada duvar yoksa ([`directionToAdjacentHero`](src/fr/ubordeaux/ao/dungeon/model/entity/Spider.java#L61)) → ona dön ve ısır. Değilse stratejisine sor → `tryMove`.

### 2.8 Hareket stratejileri: `ai/` — **Strategy pattern**

**Problem:** Örümcekler farklı şekillerde hareket etsin (rastgele, kovalama, ileride belki devriye...) ama `Spider` sınıfı her yeni davranışta değişmesin.

**Çözüm:**
- [MovementStrategy.java](src/fr/ubordeaux/ao/dungeon/model/ai/MovementStrategy.java): tek metotlu arayüz — `nextDirection(karakter, seviye)` → bir yön ya da `null` (yerinde kal).
- [RandomMovement.java](src/fr/ubordeaux/ao/dungeon/model/ai/RandomMovement.java): girilebilen yönleri (`level.canEnter`) listeler, rastgele birini seçer. Hiç yoksa `null`.
- [ChaseHeroMovement.java](src/fr/ubordeaux/ao/dungeon/model/ai/ChaseHeroMovement.java): BFS ile kahramana en kısa yolu hesaplar; yol `detectionRange` (6) adımdan kısaysa yolun ilk adımına gider. Uzaktaysa kararı **içinde tuttuğu başka bir stratejiye** bırakır (`whenHeroIsFar`, bizde `RandomMovement`). Stratejiler böylece birleştirilebiliyor.

Hangi örümceğin hangi stratejiyi alacağına **fabrika** karar verir (1. seviyede rastgele, sonra kovalama) → iki pattern birlikte çalışıyor.

### 2.9 Eşyalar: `item/`

- [PowerUp.java](src/fr/ubordeaux/ao/dungeon/model/item/PowerUp.java): bonus arayüzü — `applyTo(hero)` ve `description()` ("+30 PV max").
- [HealthBoost.java](src/fr/ubordeaux/ao/dungeon/model/item/HealthBoost.java): `hero.increaseMaxHealth(30)` — maksimum can kalıcı olarak 30 artar (100 → 130), şu anki can da 30 artar. [AttackBoost.java](src/fr/ubordeaux/ao/dungeon/model/item/AttackBoost.java): `hero.increaseAttackPower(10)` (kalıcı).
- [Chest.java](src/fr/ubordeaux/ao/dungeon/model/item/Chest.java) (Subject): konum, içindeki `PowerUp`, açık mı. [`open`](src/fr/ubordeaux/ao/dungeon/model/item/Chest.java#L28): zaten açıksa `false`; değilse açılır, bonusu uygular, **`notifyObservers()`** → `ChestView` resmi açık sandığa çevirir.
  Sandık içindeki bonusun **türünü bilmez**, sadece `content.applyTo(hero)` der (polimorfizm). Yeni bonus = `PowerUp`'ı uygulayan yeni sınıf; `Chest` değişmez.

### 2.10 Seviye: `level/`

#### [Exit.java](src/fr/ubordeaux/ao/dungeon/model/level/Exit.java) (Subject)

Çıkış kapısı: önündeki kare (`position`, hep sağ köşe (7,7)), kapının o karenin hangi kenarında olduğu (`side` = NORTH → arka-sağ duvar) ve açık mı. [`open`](src/fr/ubordeaux/ao/dungeon/model/level/Exit.java#L27) bir kez haber verir → `ExitView` kapıyı açık çizer.

#### [Level.java](src/fr/ubordeaux/ao/dungeon/model/level/Level.java) (Subject)

**Ne işe yarar:** Bir seviyenin bütün nesneleri (labirent, kahraman, örümcekler, sandıklar, kapı) + "bu kareye girilebilir mi, önümde kim var" gibi sorular.

- Constructor **paket-özel** (public değil): seviyeyi sadece aynı paketteki `LevelFactory` yaratabilir. Listeler `List.copyOf` ile değiştirilemez kopyalanır.
- [`update`](src/fr/ubordeaux/ao/dungeon/model/level/Level.java#L43): kahraman, sonra örümcekler; seviye temizlendiyse kapıyı açar; sonra `notifyObservers()` (Hud).
- [`isCleared`](src/fr/ubordeaux/ao/dungeon/model/level/Level.java#L55): yaşayan örümcek 0 **ve** açık sandık sayısı = sandık sayısı. (Senaryo kuralımız.)
- [`isHeroAtOpenExit`](src/fr/ubordeaux/ao/dungeon/model/level/Level.java#L60): kapı açık ve kahraman önünde mi.
- [`canEnter`](src/fr/ubordeaux/ao/dungeon/model/level/Level.java#L68): duvar yok **ve** yaşayan karakter yok **ve** sandık yok.
- [`characterAt`](src/fr/ubordeaux/ao/dungeon/model/level/Level.java#L74): sadece **yaşayan** karakterler → ölü örümceğin üstünden geçilebilir.
- [`characterInFront`](src/fr/ubordeaux/ao/dungeon/model/level/Level.java#L100) / [`chestInFront`](src/fr/ubordeaux/ao/dungeon/model/level/Level.java#L107): karakterin baktığı komşu kare, arada duvar yoksa. Saldırı ve sandık açma bunları kullanır → duvarın arkasındakine vuramazsın.
- `monsters` bir `List<GameCharacter>`: `Level` örümceği **tanımaz**, herhangi bir canavarla çalışır.
- `countAliveMonsters`, `countOpenedChests`: hem `isCleared` hem alt bant kullanır.

#### [LevelFactory.java](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java) — **fabrique simple** (GoF pattern'i olarak sayılmaz)

**Problem:** Bir seviye kurmak çok adım ister (labirent, örümcek sayısı/gücü/stratejisi, sandıklar/bonuslar, yerleşim) ve zorluk seviyeyle değişir. Bu bilgi oyunun her yerine dağılırsa zorluğu ayarlamak ya da yeni bir canavar eklemek her yere dokunmayı gerektirir.

**Çözüm:** Oyunda `new Spider(...)`, `new Chest(...)`, `new Level(...)` **sadece bu sınıfta** yazılı. `Game` sadece `createLevel(n, hero)` der.

- Sabitler (başta): 3 seviye, 8×8 labirent, başlangıç (0,0), örümcek can/saldırı tabanı ve seviye başına artışı, bonus miktarları. Zorluk ayarı = sadece bu sayılar.
- [`createLevel`](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java#L74): labirent üret → kahramanı (0,0)'a koy → kapı (7,7) → **önce sandıklar** (çıkmaz sokaklara) → sonra örümcekler (başlangıçtan en az 4 kare uzağa) → `new Level(...)`.
- Zorluk: [`monsterCount`](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java#L102) (2, 3, 4), [`chestCount`](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java#L107) (2, 2, son seviyede 1), [`createSpider`](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java#L117) (can 50/70/90, ısırma 15/24/33 — her seviyede can dolduğu için ısırıklar güçlü; kalkan kullanmayan test botu oyunların ~%60'ını kazanıyor, yani kalkan 3. seviyede gerçekten işe yarıyor), [`createPowerUp`](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java#L131) (yarı yarıya can ya da saldırı).
- [`createSpiderMovement`](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java#L125): 1. seviyede rastgele, sonra 6 kareden yakınsa kovalama.
- [`takeFreeCell`](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java#L155): uygun kareleri listeler, rastgele seçer, "dolu" işaretler. **Çıkmaz sokak** = graftaki komşu sayısı 1 olan oda (ağacın yaprağı).
- **Sandıklar neden çıkmaz sokakta?** Sandık geçişi kapatır. Mükemmel labirentte iki oda arasında tek yol var; sandık bir koridora konursa labirentin bir kısmı (belki kapı) erişilemez olurdu. Çıkmaz sokak hiçbir yolun *üzerinde* değil → güvenli. Çıkmaz sokak kalmazsa ([`takeChestCell`](src/fr/ubordeaux/ao/dungeon/model/level/LevelFactory.java#L140)) herhangi bir boş kareye konur.

---

## 3. View (`view/`)

Bu paket **Mazing'i kullanan tek yer**. Modeli okur, gözlemler; asla değiştirmez.

### 3.1 [GameView.java](src/fr/ubordeaux/ao/dungeon/view/GameView.java) — ana görünüm (Observer ← `Game`)

- [Constructor](src/fr/ubordeaux/ao/dungeon/view/GameView.java#L48): Mazing `Scene` (1100×680 piksel, 8×8 kare), `setDebug(false)` (kare koordinatlarını gizler), alt bant (`Hud`), ikisini alt alta koyan bir `JPanel`, ve `game.addObserver(this)`.
- `getComponent()` (bütün pencere içeriği, klavye için) ve `getSceneComponent()` (sadece sahne, fare tıklamaları için) controller'lara verilir. İkisi de sola hizalı — farklı hizalanınca `BoxLayout` pencereyi gereksiz genişletiyordu.
- [`show`](src/fr/ubordeaux/ao/dungeon/view/GameView.java#L74): `JFrame` açar. (`scene.show()` yerine kendi penceremiz, çünkü sahnenin altına bant ekliyoruz — Mazing rehberindeki "getPanel" yolu.)
- [`nextFrame`](src/fr/ubordeaux/ao/dungeon/view/GameView.java#L87): `scene.animationTick()` + `scene.repaint()` = Mazing'in **manuel** modu. Döngü bizde olduğu için `scene.startAnimation()` kullanılmıyor (rehber ikisini karıştırmamayı söylüyor).
- [`update`](src/fr/ubordeaux/ao/dungeon/view/GameView.java#L93): seviye değiştiyse sahneyi yeniden kur; bandı yenile.
- [`showLevel`](src/fr/ubordeaux/ao/dungeon/view/GameView.java#L100): eski görünümleri gözlemcilikten çıkar (`dispose`, yoksa eski seviyenin nesneleri hâlâ onları çağırırdı), sahneyi temizle, sonra: zemin → duvarlar → kapı → sandıklar → kahraman → örümcekler. Her model nesnesi kendi view nesnesini alır.
- [`addWalls`](src/fr/ubordeaux/ao/dungeon/view/GameView.java#L145): geçidi olmayan her kare kenarına Mazing duvarı (`OccludingEntity`). İki kare arasındaki duvar bir kez çizilsin diye sadece NORTH/EAST kenarlardan (ve dış kenarlardan) çizilir ([`hasWallToDraw`](src/fr/ubordeaux/ao/dungeon/view/GameView.java#L156)). Kapının olduğu kenara duvar konmaz.
- [`wallSprite`](src/fr/ubordeaux/ao/dungeon/view/GameView.java#L167): sadece arkadaki dış duvarlar yüksek, diğerleri **alçak** — yüksek duvarlar karakterleri saklıyordu (görsel testte gördük).

### 3.2 [CharacterView.java](src/fr/ubordeaux/ao/dungeon/view/CharacterView.java) (Observer ← bir `GameCharacter`)

Bir karakteri bir Mazing `AnimatedEntity` ile çizer.
- [`update`](src/fr/ubordeaux/ao/dungeon/view/CharacterView.java#L49): konum (`getPreciseX/Y` → kayarak hareket), yön, durum değiştiyse `showState`.
- [`showState`](src/fr/ubordeaux/ao/dungeon/view/CharacterView.java#L61): duruma uyan animasyonu seçer ve ses çalar. `setSprite` **sadece animasyon farklıysa** çağrılır — Mazing rehberi uyarıyor: `setSprite` animasyonu baştan başlatır.
- Kalkan sesi: `update` içinde modelin `blockedHits` sayısı arttıysa `sounds.shieldBlock()`.
- [`onNewFrame`](src/fr/ubordeaux/ao/dungeon/view/CharacterView.java#L75): Mazing her yeni animasyon karesinde çağırır. [`shouldFreezeOn`](src/fr/ubordeaux/ao/dungeon/view/CharacterView.java#L89) animasyonun nerede durdurulacağını söyler: ölümde son karede (ceset yerde kalır), kalkanda **7. karede** — Mazing'in kalkan animasyonu 16 kare "kaldır → tut → indir"; 7. karede kalkan tam önde, B bırakılana kadar orada kalır. Yürürken 0. ve 7. karelerde ayak sesi.
- Kalkan animasyonu **2 kat hızlı** oynar (`setAnimationSpeed(2.0)`): kalkan ~0.15 s'de kalkar, oyuncu tepkisini hemen görür. Mazing hızı animasyon değişince de koruduğu için `showState` her durum değişiminde hızı yeniden ayarlar (kalkan için 2, diğerleri için 1).

### 3.3 [CharacterLook.java](src/fr/ubordeaux/ao/dungeon/view/CharacterLook.java)

`record`: her durum için hangi Mazing animasyonu. İki sabit: `HERO` (Crusader animasyonları, kalkan için `CRUSADER_BLOCK`) ve `SPIDER`. Mazing'de örümceğin bekleme, kalkan ve "vurulma" animasyonu yok → yürüme animasyonu kullanılıyor. Yeni bir canavar = yeni bir `CharacterLook` sabiti.

### 3.4 [ChestView.java](src/fr/ubordeaux/ao/dungeon/view/ChestView.java) ve [ExitView.java](src/fr/ubordeaux/ao/dungeon/view/ExitView.java) (Observer)

En basit gözlemciler: `update()` çağrılınca resmi değiştirir — `CHEST_CLOSED`/`CHEST_OPEN`, `STONE_WALL_GATE_CLOSED`/`STONE_WALL_GATE_OPEN`. **Observer'ı anlatmak için en iyi örnek bunlar.**

### 3.5 [Hud.java](src/fr/ubordeaux/ao/dungeon/view/Hud.java) (Observer ← `Level`)

Alt bant: seviye, can, saldırı, kalan örümcek, açık sandık, son mesaj, tuşlar. `JPanel`'den **kalıtım almaz**, bir `JPanel` **içerir** (kompozisyon): derleyici `JPanel` kalıtımında serileştirme uyarısı veriyordu, ve "kalıtım yerine kompozisyon" iyi bir pratik.

### 3.6 Küçük yardımcılar

- [SceneElement.java](src/fr/ubordeaux/ao/dungeon/view/SceneElement.java): `CharacterView`, `ChestView`, `ExitView`'in ortak arayüzü (`renderable()`, `dispose()`) → `GameView` hepsini tek bir listede aynı şekilde yönetir.
- [Orientations.java](src/fr/ubordeaux/ao/dungeon/view/Orientations.java): modelin `Direction`'ını Mazing'in `Orientation`'ına çevirir. Bu çeviri view'da, çünkü model Mazing'i tanımamalı.
- [SoundEffects.java](src/fr/ubordeaux/ao/dungeon/view/SoundEffects.java): Mazing seslerini sarar (ayak sesi, savaş sesleri, kalkan sesi `playShieldBlock`). Bilgisayarda ses çıkışı yoksa Mazing hata fırlatır → `create()` bunu yakalar ve sessiz versiyona düşer (oyun çökmez). Örümcekler `silent()` alır (sesler kahramana özel).

---

## 4. Controller (`controller/`)

### 4.1 [KeyboardController.java](src/fr/ubordeaux/ao/dungeon/controller/KeyboardController.java)

- Swing'in `registerKeyboardAction` metodunu kullanır, `KeyListener` değil: `WHEN_IN_FOCUSED_WINDOW` sayesinde pencerenin hangi parçasına tıklanmış olursa olsun tuşlar çalışır.
- Ok tuşları için **basma ve bırakma** ayrı ayrı dinlenir ([`arrowPressed`](src/fr/ubordeaux/ao/dungeon/controller/KeyboardController.java#L70), [`arrowReleased`](src/fr/ubordeaux/ao/dungeon/controller/KeyboardController.java#L77)). `pressedArrows` basılı okları tutar, en son basılan geçerli: ↑ basılıyken → basıp bırakırsan yine ↑'ye devam eder.
- **Command:** her istek bir [Command](src/fr/ubordeaux/ao/dungeon/controller/command/Command.java) nesnesi. `AttackCommand`, `InteractCommand`, `RestartCommand` ve `ShieldCommand` (kalkan kalkık mı bilgisini taşır) `implements Command`; oklar lambda (`() -> arrowPressed(direction)`). `bind` komutu tuşa bağlar, basılınca `execute()` çağrılır.
- Space → `heroAttack`, E → `heroInteract`, R → `restart`.
- B **basılı tutulan** bir tuş ([`bindHeldKey`](src/fr/ubordeaux/ao/dungeon/controller/KeyboardController.java#L55)): basınca `new ShieldCommand(game, true)`, bırakınca `new ShieldCommand(game, false)` çalışır.
- Sadece `Game`'in metotlarını çağırır; kahramanı ya da seviyeyi doğrudan değiştirmez.
- `java.awt` import'u **yok**: `registerKeyboardAction` bir `ActionListener` ister, onun tek metodu olduğu için lambda yazılır (`event -> command.run()`).

### 4.2 [MouseController.java](src/fr/ubordeaux/ao/dungeon/controller/MouseController.java)

Sahneye bir `MouseAdapter` ekler: **sol tık** → dışarıdan verilen `Command` (bizde `AttackCommand`) (`SwingUtilities.isLeftMouseButton`). Kahraman baktığı yöne vurur; tıklanan yer önemli değil. Mazing'in sahne paneli fareyi kendisi dinlemiyor (kontrol ettim), yani tıklamalar doğrudan bize geliyor.
`java.awt.event` sadece burada import edilir: fare olayları Swing'de `MouseEvent` türünde gelir, lambda ile kaçınılamaz (`MouseListener`'ın 5 metodu var). Konu metni fare kullanımını, hocanın rehberi de `java.awt`'tan `BorderLayout`'u kendisi gösteriyor.
Klavyeden ayrı bir sınıf: her controller tek bir girdi kaynağından sorumlu. Yeni bir girdi (ör. oyun kolu) = yeni bir controller, modele dokunmadan.

### 4.3 [loopAnimations/GameLoop.java](src/fr/ubordeaux/ao/dungeon/controller/loopAnimations/GameLoop.java)

Konunun istediği "boucle d'animation" yönetimi, konunun önerdiği paket adıyla.
- `javax.swing.Timer`, 1000/24 ms'de bir → Swing thread'inde çalışır, thread sorunu yok.
- [`tick`](src/fr/ubordeaux/ao/dungeon/controller/loopAnimations/GameLoop.java#L41): gerçek geçen süreyi ölçer (`dt`, en fazla 0.1 s — bilgisayar takılırsa karakterler ışınlanmasın), `game.update(dt)`, sonra `view.nextFrame()`. Model ve animasyonlar **tek döngüde** ilerliyor → hep senkron.

---

## 5. Diğer dosyalar

- [.vscode/settings.json](.vscode/settings.json): VSCode'a "kaynaklar `src/`'de, kütüphane `lib/mazing.jar`" der → otomatik tamamlama, hata gösterimi.
- [.vscode/launch.json](.vscode/launch.json): ▶ Run düğmesi. `resources/` klasörünü classpath'e ekler — eklenmezse Mazing açılışta çöküyor ("Path is not a directory"; ilk testte bu hatayı aldım).
- [run.sh](run.sh) / [run.bat](run.bat): `out/`'a derler ve çalıştırır. Rapora "derleme: `./run.sh`" yazılabilir.
- [TODO.md](TODO.md): kalan işler (rapor, zip, sözlü provası...).

---

## 6. Pattern özeti (rapor için)

| Pattern | Tür | Nerede | Çözdüğü problem |
|---|---|---|---|
| **MVC** | mimari | `model/`, `view/`, `controller/` | Oyun mantığı görüntüden ve girdiden bağımsız; model Mazing'i tanımıyor |
| **Observer** | davranış | `Subject`/`Observer`; `Game`, `Level`, `GameCharacter`, `Chest`, `Exit` → `*View`, `Hud` | Model değişince view kendiliğinden güncellenir, model view'a bağımlı olmadan |
| **Strategy** | davranış | `MovementStrategy` → `RandomMovement`, `ChaseHeroMovement`; `Spider` kullanır | Hareket davranışı değiştirilebilir/eklenebilir, `Spider` değişmeden |
| **Template Method** | davranış | `GameCharacter.update` (final) → `act` (soyut) | Güncelleme sırası sabit, alt sınıflar sadece kararı yazar |
| **Command** | davranış | `controller/command/`: `Command` → `AttackCommand`, `InteractCommand`, `RestartCommand`, `ShieldCommand` | Girdi ile yapılacak iş birbirinden ayrı; Espace ve sol tık aynı `AttackCommand` türünü kullanır |

Konu "MVC dışında en az 3, Observer sayılmaz" diyor → Strategy + Template Method + Command = **3** (Command dersteki listede). `LevelFactory` ek olarak "fabrique simple" diye anlatılır, sayılmaz.

---

## 7. Sözlüde

**30 saniyelik anlatım:**
> « Notre projet suit l'architecture MVC. Le modèle contient toute la logique du jeu : le labyrinthe, les personnages et les combats. Il ne connaît pas du tout Mazing. La vue utilise Mazing pour afficher le modèle : chaque objet du modèle est observé par un objet de la vue, grâce au pattern Observer. Le contrôleur reçoit les touches du clavier et les transmet au modèle. Il contient aussi la boucle de jeu qui, 24 fois par seconde, met à jour le modèle puis fait avancer les animations. »

**Labirent:**
> « Chaque case est une salle, c'est-à-dire un sommet du graphe ; un passage entre deux salles est une arête. Le labyrinthe est généré par un parcours en profondeur (DFS) avec une pile, et les araignées trouvent le plus court chemin vers le héros par un parcours en largeur (BFS) avec une file. »

**Hareket:**
> « Un déplacement se fait de case en case : `tryMove` réserve tout de suite la case d'arrivée, puis `updateMovement` fait avancer `moveProgress` de 0 à 1 selon la vitesse et le temps écoulé, et la vue affiche la position intermédiaire. »

**Muhtemel sorular:**
- *Pourquoi le modèle ne dépend pas de Mazing ?* → « Pour pouvoir changer l'affichage sans toucher à la logique du jeu. »
- *Comment ajouter un nouveau bonus ?* → « Une classe qui implémente `PowerUp`, plus une ligne dans `LevelFactory`. Rien d'autre ne change. »
- *Comment ajouter un nouveau monstre ?* → « Une sous-classe de `GameCharacter` qui définit `act()` et `getType()`, une valeur dans `CharacterType`, une apparence dans `CharacterLook` et une ligne dans `LevelFactory.createMonster`. `Level`, `GameView`, `Game` et les contrôleurs ne changent pas, et le compilateur signale l'apparence oubliée. »
- *Pourquoi les coffres sont dans des culs-de-sac ?* → « Un coffre bloque sa case ; dans un labyrinthe parfait, un cul-de-sac n'est sur le chemin de personne. »
- *Pourquoi `update()` est `final` ?* → « C'est le patron (Template Method) : les sous-classes ne peuvent pas changer l'ordre des étapes, seulement `act()`. »
- *Comment avez-vous ajouté le bouclier ?* (genişletilebilirliği göstermek için en iyi örnek) → « Un nouvel état `BLOCKING` dans le modèle, la règle du blocage dans `receiveHit`, la décision dans `Hero.act()`, une touche dans le contrôleur et une animation dans `CharacterLook`. Chaque couche du MVC a reçu sa petite partie, sans rien casser du reste. »
