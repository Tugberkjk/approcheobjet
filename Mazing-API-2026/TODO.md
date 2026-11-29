# Kalan işler (bizim için — teslim edilmeyecek)

Kod bitti: bütün TODO'lar yazıldı, oyun baştan sona oynanabiliyor.
Kodun dosya dosya açıklaması: [ACIKLAMA.md](ACIKLAMA.md).

## Çalıştırma

- **VSCode:** `src/fr/ubordeaux/ao/dungeon/Main.java` aç → ▶ Run
- **Terminal (macOS/Linux):** `./run.sh` — **Windows:** `run.bat`
- Tuşlar: oklar = yürü (↑ sağ-üst, → sağ-alt, ↓ sol-alt, ← sol-üst), **sol tık** (veya Espace) = vur, **B basılı** = kalkan (önden gelen ısırıkları engeller; kalkan kalkıkken oklar sadece döndürür), E = sandık aç, R = yeniden başla

## Yapılacaklar

- [ ] Oyunu kendin oyna (en az bir kez kazan, bir kez kaybet)
- [ ] [ACIKLAMA.md](ACIKLAMA.md)'yi kodla yan yana oku; anlamadığın her yeri sor
- [ ] Sözlü provası (ben hoca gibi Fransızca soru sorarım)
- [ ] PDF rapor:
  - kapak: isimler + herkesin katkısı (yalnız yaptıkları / birlikte yaptıkları)
  - kod yapısı: paketler, sınıflar, ilişkiler (sınıf diyagramı)
  - pattern'ler ve çözdükleri problemler (ACIKLAMA.md bölüm 6)
  - **Yapay zekâ beyanı:** kod Claude (https://claude.ai) yardımıyla yazıldı — konu metnine göre belirtilmezse kopya sayılıyor
- [ ] Zip: `src/` + `run.sh` + `run.bat` (`out/`, `lib/` **olmadan**) → Moodle, **Salı 1 Aralık 12:00'den önce**

## İsteğe bağlı (vakit kalırsa)

- Yeni bir güçlendirme (ör. `MaxHealthBoost`): `PowerUp`'ı uygulayan bir sınıf + `LevelFactory.createPowerUp`'ta bir satır — sözlüde "genişletilebilirlik" örneği olarak gösterilebilir
- Prenses: Mazing'de sprite yok; lisansı uygun bir görsel bulunursa `TextureAtlas` ile eklenebilir
- Labirente birkaç döngü eklemek (örümceklerden kaçmak kolaylaşır)
