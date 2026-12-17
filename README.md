# KillFX (Fabric, Minecraft 1.21.11)

Clientseitige Mod. Einstellungen im Spiel mit **K** (Taste änderbar unter Steuerung → KillFX).

## Was sie kann
- **Effekte** für Kill, Mace-Treffer und Totem-Pop: Schockwelle (lila), Blitz, Feuerwerk, Seelenflammen, Explosion, oder aus. Effekt-Größe einstellbar.
- **Totem-Pop**: Größe auf dem Bildschirm einstellbar (10–300 %), dazu Button „Totem-Pop testen".
- **Items in der Hand**: Größe sowie links/rechts, hoch/runter, vor/zurück.
- **Items auf dem Boden**: Größe (10–400 %).

Alle Werte stehen in `config/killfx.json`.

## Jar bauen
**Variante A, ohne Installation (GitHub):**
1. Neues Repository auf github.com anlegen und den kompletten Inhalt dieses Ordners hochladen (inkl. `.github`).
2. Oben auf **Actions** → Lauf „build" abwarten → unten **killfx-jar** herunterladen.
3. Die `.jar` in `.minecraft/mods` legen, zusammen mit Fabric Loader und Fabric API für 1.21.11.

**Variante B, lokal:** JDK 21 und Gradle 9.2+ installieren, im Ordner `gradle build` ausführen. Die Jar liegt dann in `build/libs/`.

## Wenn etwas nicht geht
Unten im Menü steht „Hooks aktiv: Totem / Hand / Boden". Ein Haken erscheint erst, wenn der Hook im Spiel einmal gelaufen ist (Totem poppen lassen, Item in die Hand nehmen, Item droppen). Fehlt ein Haken trotz Test, hat sich in 1.21.11 ein Methodenname anders als erwartet gezeigt: dann `logs/latest.log` schicken.
