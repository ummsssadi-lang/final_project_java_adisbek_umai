# Funny Album (Альбом наших приколов)

A desktop app for me and my friend: an album of the funny moments we went
through together, turned into a small pixel-art game. You walk your pixel
character around a city map; every building is a place where something funny
happened, and entering it opens that moment as a scene with dialogue and a
mini game. It opens with a
login screen, keeps everything in an encrypted SQLite database, can back up
and restore the data, and ships as a Windows installer.

Capstone project, Java Programming Language, E|C LA, Fall 2026.

> Status: work in progress (day 1: project skeleton and database tables).

## Features (planned)

- First-run account creation and login (PBKDF2 password hash, lockout after 5 wrong tries, logout)
- Funny moments: add, edit, delete (with confirmation), search by title or category
- Story and secret note of each moment encrypted with AES-GCM
- Pixel-art city map: walk with arrow keys / WASD, press E or Space at a building to open its scene
- Each scene shows the moment as a dialogue box with our pixel characters
- Mini games that use the moments, with scores saved to the database:
  - **Quiz** "Which moment is this?" (read a story, pick the title)
  - **Guess the date** (when did it happen?)
  - **Laugh clicker** (click as fast as you can)
- Reports: top 5 funniest moments, best scores per moment (JOIN)
- Backup to a file and restore from a file

## Screens

1. Create account (first run only)
2. Login
3. Main screen: table of moments, search, add / edit / delete
4. Moment form (add / edit)
5. Pixel city map with buildings (places of our moments)
6. Scene of a moment (dialogue) and the three mini games
7. Reports (top 5, best scores per moment)
8. Backup / restore (menu)

## Database design

The database file is created on first run at
`C:\Users\<name>\.funnyalbum\album.db` (Windows) or `~/.funnyalbum/album.db`.

| Table | Columns | Notes |
|---|---|---|
| `user` | `id`, `username` (unique), `password_hash`, `key_salt` | password stored only as PBKDF2 `salt:hash` |
| `memory` | `id`, `user_id` → user, `title`, `category`, `place`, `happened_on` (YYYY-MM-DD), `funny_level` (1–10), **`story`**, **`secret_note`** | **bold** = encrypted with AES-GCM |
| `game_score` | `id`, `memory_id` → memory, `game_name`, `score`, `played_on` | one row per game played |

Relations: `user 1 — * memory 1 — * game_score` (foreign keys, `ON DELETE CASCADE`).

## Project structure

```
src/main/java/kg/ecla/album/
├── App.java, Launcher.java   start-up (Launcher is used by the installer)
├── controller/               JavaFX screen controllers
├── model/                    User, Memory, GameScore (plain classes)
├── db/                       Database (connection, tables), DAO classes
└── security/                 PasswordUtil (PBKDF2), Crypto (AES-GCM)
src/main/resources/kg/ecla/album/   FXML screens
```

## Build and run from source

Requirements: JDK 25. Maven is not needed, the wrapper downloads it.

```
# Windows
mvnw.cmd clean javafx:run

# macOS / Linux
./mvnw clean javafx:run
```

## Build the Windows installer

Will be described when the installer is ready (jpackage + WiX 3.14).

## Documents

- AI Use Log: [AI_LOG.md](AI_LOG.md)
- User guide: (coming)
- Screencast: (coming)
