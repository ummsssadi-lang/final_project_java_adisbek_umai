# FunnyAlbum: Общага и Лицей, воспоминания Уми и Дони

A desktop pixel-art game about me (Umi) and my best friend (Donya): an album of
the funny moments we went through in the lyceum dorm and in Asia Mall. Six real
stories are turned into playable scenes with mini games. The app has a login
screen, keeps the data in an encrypted SQLite database, can back up and restore
it, and installs on Windows with a normal `.exe` installer.

Capstone project, Java Programming Language, E|C LA, Fall 2026.
Java 25 · JavaFX 25 (FXML) · SQLite (sqlite-jdbc 3.51.2.0) · Maven Wrapper.

![Main menu](docs/screenshots/menu.png)

## Download

Windows installer: **[Release v1.0.0](https://github.com/ummsssadi-lang/final_project_java_adisbek_umai/releases/tag/v1.0.0)**
→ `FunnyAlbum-1.0.0.exe`. Java does not need to be installed.
User guide: [docs/FunnyAlbum-User-Guide.pdf](docs/FunnyAlbum-User-Guide.pdf).

No install wanted? Download `FunnyAlbum-1.0.0-portable.zip` from the same release, extract it
(do not run it from inside the zip) and start `FunnyAlbum\FunnyAlbum.exe`.

**If Windows blocks it.** The app is not signed with a paid code-signing certificate.
- SmartScreen ("Windows protected your PC"): click *More info* → *Run anyway*.
- Smart App Control (Windows 11) blocks unsigned programs and DLLs and has no per-app exception.
  Besides `FunnyAlbum.exe`, the JavaFX DLLs (`glass.dll`, `prism_d3d.dll`, `javafx_font.dll`) and the
  SQLite driver DLL are unsigned (checked with `Get-AuthenticodeSignature` in the Windows build), so even
  starting the jars with a signed `java.exe` would be blocked. To run the game, turn it off in
  *Windows Security → App & browser control → Smart App Control settings → Off*; on Windows 11 with
  updates from late October 2026 it can be turned on again there afterwards.

## Features

**Account and security**
- First run: create an account (name 3–20 letters/digits, password 8+ characters, repeat).
- Login is required for every screen. A wrong name or password always shows the same
  message: «Неверное имя пользователя или пароль».
- Passwords are stored only as PBKDF2-HMAC-SHA256 hashes (600 000 rounds, 16-byte salt).
  The check runs in a background task, so the window does not freeze.
- After 5 wrong passwords in a row the login is blocked for 30 seconds with a countdown.
- `story` and `secret_note` are encrypted with AES-256-GCM (random 12-byte IV per value).
  The key is made from the password at login and lives only in memory; «Выйти» forgets it.
- All SQL uses `PreparedStatement` with `?`.

**Album (CRUD, search, report)**
- Every memory is a card with its own pixel location; a click opens it
  (story page by page, «Показать секрет», «Играть сцену»).
- Table view of the same data: add, edit (double click), delete with confirmation
  (the scores of the memory are deleted too, `ON DELETE CASCADE`).
- Live search by title or category (ignores case, also for Russian letters), filter by building (Лицей / Общага / Азия Молл).
- Every form field is validated; errors are shown as text, never as a crash.
- Report: top 5 funniest memories, mini game records (JOIN of `memory` and
  `game_score`), memories per place, and the «friendship level».

**Game**
- «Начать историю» plays the six scenes in order; «Все сцены» opens any scene.
- Before every scene a «Правила» window shows the goal, the controls and how points are counted;
  the scene starts only after «ОК, играть!». The «Правила» button reopens it (the game pauses).
- Night walk: two streets (lyceum + dorm, Asia Mall); arrows/A-D to walk,
  E at a door lists the memories of that building; «⋮ → Воспоминания» jumps to a place.
- Typed dialogs, sound on/off, Esc pauses, score in the header; every finished
  mini game saves a row in `game_score`.

| # | Scene | Mini game |
|---|---|---|
| 1 | Девочки, есть сметана? | Pick the phrase for Abla; the room explodes with laughter |
| 2 | Спрячь Доню | Radar reaction game: hide Donya under the blanket when Abla comes (5 rounds) |
| 3 | Экзамен БЧТ | The girls sit at desks; write the question number on Umi's back with the mouse or a finger (free-hand digit recognition), answer А–Г |
| 4 | Накрась Доню | Kids' makeup game: tool tray, palette box, stickers, sponge; Donya ends up pink; save as PNG |
| 5 | Тайный телефон Аблы | 7-question quiz about Umi filmed in the dorm corridor; the director catches them, then the classroom; Umi is happy, angry or sad |
| 6 | Брови-брёвна и 0 ресниц | 60 s in Asia Mall: hold Shift to hide the brows, press E to scratch the eyes |

**Backup and restore**
- «Бэкап» saves the whole database to a `.db` file (FileChooser); data stays encrypted.
- «Восстановить» checks that the file is a real album database, asks for confirmation,
  replaces the data and returns to the login screen.

## Screenshots

| | |
|---|---|
| ![Album cards](docs/screenshots/album-cards.png) | ![Table](docs/screenshots/album-table.png) |
| ![Walk](docs/screenshots/walk.png) | ![Report](docs/screenshots/report.png) |
| ![Scene 2](docs/screenshots/scene2-hide.png) | ![Scene 3](docs/screenshots/scene3-exam.png) |
| ![Scene 4](docs/screenshots/scene4-makeup.png) | ![Scene 6](docs/screenshots/scene6-brows.png) |

## Database design

The database file is created on first run at `C:\Users\<name>\.funnyalbum\album.db`
(the program folder is read-only, so data lives in the home folder and survives reinstalling).

| Table | Columns | Notes |
|---|---|---|
| `user` | `id`, `username` (unique), `password_hash`, `key_salt` | PBKDF2 `salt:hash`; `key_salt` is for the AES key |
| `memory` | `id`, `user_id` → user, `title`, `category`, `place`, `happened_on` (YYYY-MM-DD), `funny_level` (1–10), **`story`**, **`secret_note`**, `scene_code` | **bold** = AES-GCM, Base64 |
| `game_score` | `id`, `memory_id` → memory, `game_name`, `score` (0–100), `played_on` | one row per finished mini game |

Relations: `user 1 — * memory 1 — * game_score` (foreign keys with `ON DELETE CASCADE`,
`PRAGMA foreign_keys = ON` on every connection).

The JOIN used by the report (`ReportDao.findRecords`):

```sql
SELECT g.game_name, m.title, MAX(g.score) AS best, COUNT(*) AS attempts,
       MAX(g.played_on) AS last_played
FROM game_score g
JOIN memory m ON m.id = g.memory_id
WHERE m.user_id = ?
GROUP BY g.game_name, m.id, m.title
ORDER BY best DESC, g.game_name
```

## Project structure

```
src/main/java/kg/ecla/album/
├── App.java, Launcher.java   start-up (Launcher is the main class of the installer)
├── controller/   screens: Setup, Login, Menu, Album, MemoryForm, MemoryScene,
│                 World (walk), Scenes, Scene, Summary, Report, Dialogs
├── model/        User, Memory, GameScore, Location, SceneCode, MemoryRules, report rows
├── db/           Database, UserDao, MemoryDao, GameScoreDao, ReportDao,
│                 BackupService, StarterMemories        (all SQL lives here)
├── security/     PasswordUtil (PBKDF2), Crypto (AES-GCM), LoginGuard, Session
├── game/         rules of the mini games without JavaFX or SQL (tested with JUnit)
└── scene/        the six scenes: drawing on a Canvas, keys and mouse
src/main/resources/kg/ecla/album/   FXML screens, pixel.css, sprites, sounds, font
tools/            Python scripts that draw all pixel art and make the sounds
```

Encryption happens only in `MemoryDao`; controllers work with plain text.
All pictures and sounds are original and generated by the scripts in `tools/`;
the font Press Start 2P is under the SIL Open Font License (file next to the font).

## Build and run from source

Requirements: JDK 25. Maven is not needed, the wrapper downloads it.

```
mvnw.cmd clean javafx:run      (Windows)
./mvnw clean javafx:run        (macOS / Linux)
mvnw.cmd test                  (41 JUnit tests)
```

## Build the Windows installer

The installer is made with `jpackage` and WiX Toolset 3.14 (brief §4.4). Two ways:

1. **On GitHub (automatic):** the workflow
   [.github/workflows/windows-installer.yml](.github/workflows/windows-installer.yml)
   runs on a Windows machine. Publishing the GitHub Release `v1.0.0`
   (Releases → Draft a new release → tag `v1.0.0` → Publish) builds `FunnyAlbum-1.0.0.exe`
   and attaches it to that release. It can also be started by hand (Actions → Run workflow);
   then the `.exe` is in the run's artifacts.
2. **On your own Windows PC:** install JDK 25 and WiX 3.14 (bin folder in PATH), then run
   `build-installer.cmd`. The result is `dist\FunnyAlbum-1.0.0.exe`.

The command it runs:

```
mvnw.cmd clean package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target\libs
copy target\album-1.0.jar target\libs\
jpackage --type exe --name FunnyAlbum --app-version 1.0.0 --input target\libs ^
  --main-jar album-1.0.jar --main-class kg.ecla.album.Launcher ^
  --icon src\main\resources\app.ico --dest dist --win-shortcut --win-menu --win-dir-chooser
```

The installer adds a desktop shortcut and a Start-menu entry and bundles its own Java runtime.

## Documents

- AI Use Log: [AI_LOG.md](AI_LOG.md)
- User guide (PDF): [docs/FunnyAlbum-User-Guide.pdf](docs/FunnyAlbum-User-Guide.pdf)
- Presentation slides (PDF): [docs/FunnyAlbum-Slides.pdf](docs/FunnyAlbum-Slides.pdf)
- Screencast plan: [docs/screencast-plan.md](docs/screencast-plan.md)
- Screencast video (6:54, Google Drive): [FunnyAlbum screencast](https://drive.google.com/file/d/175Mf4BjSU0O4WBLCav7Wy9LWN1a7HmWL/view?usp=sharing)
