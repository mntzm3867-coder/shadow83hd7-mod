# ملك ظل

مود ماين كرافت (Fabric) لنسخة 1.21.1 — بُني عبر ModForge v9.

## الميزات (23)

- **my_block** — بلوك
- **my_item** — عنصر
- **jjj** — أداة (سيف، درجة ماسي)
- **my_food** — طعام
- **feature** — armor
- **tweak_ender_eye** — تعديل عنصر موجود
- **dream_realm** — world
- **dream_biome** — biome
- **castle** — structure
- **title** — title
- **hud** — hud
- **machine** — machine
- **config** — config
- **my_car** — vehicle
- **my_pet** — pet
- **alloy** — tiers
- **hanging_lamp** — decor
- **boss_sigil** — summon
- **storm_spear** — weapon
- **cooking_pot** — cookpot
- **brew_barrel** — ferment
- **cutting_board** — cutboard
- **commands** — essentials

## معلومات تقنية

- **Mod ID**: `shadow`
- **Package**: `com.example.shadow`
- **Minecraft**: `1.21.1`
- **Fabric Loader**: `>= 0.20.1`
- **Fabric API**: `0.116.19+1.21.1`
- **Java**: 21 (لتشغيل اللعبة) — أدوات البناء تستخدم JDK 25

## البناء يدوياً

```bash
./gradlew build
```
الملف الجاهز للتوزيع يكون في `build/libs/shadow-1.0.0.jar` (تجاهل ملفات `-sources` و `-dev`).

## التثبيت

1. ثبّت [Fabric Loader](https://fabricmc.net/use/).
2. ضع Fabric API وملف هذا المود داخل مجلد `mods`.
