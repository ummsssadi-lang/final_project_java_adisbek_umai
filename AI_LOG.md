# AI Use Log

Every working session with an AI tool gets one entry: date, tool and model,
purpose, the prompt (or a summary), what I kept, what I changed, and how I
checked it.

Citation (APA): Anthropic. (2026). *Claude* (Opus 5.5) [Large language model]. https://claude.ai

---

## 2026-12-21 · Claude Code (Claude Opus 5.5) · Project setup

**Purpose:** plan the project and create the starting Maven project.

**Prompt (summary):** "Here is the capstone brief. I want a game for my friend
about our funny moments, with mini games. Plan what to do every day until
December 25 and set up the project: Maven, JavaFX, SQLite, README, AI log."

**What the AI did:**
- Suggested the topic "Funny Album": tables `user`, `memory`, `game_score`,
  encrypting `story` and `secret_note`, and three mini games.
- Created `pom.xml` (groupId `kg.ecla`, JavaFX 25, sqlite-jdbc 3.51.2.0), the
  Maven wrapper, `.gitignore`, `module-info.java`, `App`, `Launcher`, the model
  classes and the `Database` class that creates the tables.

**What I kept / changed:**
- Kept the three tables and the encrypted columns.
- Changed the topic from a plain album to a game about our six real stories
  (I wrote the stories and the mini game ideas myself).
- Chose the app name FunnyAlbum for the installer.

**How I checked it:**
- Ran `mvnw javafx:run`: the window opens with the start screen.
- Opened `~/.funnyalbum/album.db` in DB Browser for SQLite: the tables `user`,
  `memory` and `game_score` exist.
- Checked that `.gitignore` keeps `target/` and `*.db` out of the repository.

**AI mistakes found:** none yet.

---

## 2026-12-21 · Claude Code (Claude Opus 5.5) · Pixel art, login and security

**Purpose:** make our characters and the night street, then build account
creation, login, lockout and logout.

**Prompt (summary):** "Make pixel versions of me and my friend from this photo,
in the style of a pixel city game. Then do the login part from the brief."

**What the AI did:**
- Wrote Python tools that draw our sprites and the street (`tools/`), and the
  `WorldController` walking screen.
- Wrote `PasswordUtil` (PBKDF2), `Crypto` (AES-GCM), `UserDao`, `Session`,
  `LoginGuard`, the setup, login and menu screens, and JUnit tests.

**What I kept / changed:**
- Rejected the first characters: I gave a mirror photo of us as the final look
  (Umi taller, long hair, white shirt, dark jeans; Donya with round glasses,
  shoulder-length hair, cream top, necklace). The sprites were redrawn several times.
- Said the lyceum (with the dorm) and Asia Mall are two different places, so the
  walk got two streets.
- Rejected the bus stop for switching streets; asked for a "⋮" button with a
  "Воспоминания" panel instead.
- Gave photos of our dorm room, classroom, Asia Mall and the food court; the
  pixel locations were drawn after them. The photos are not in the repository.

**How I checked it:**
- `mvnw test`: 10 tests pass (hash, wrong password, salt, AES round trip,
  wrong key, lockout).
- Ran the app: short password and different passwords show a message; a wrong
  password shows "Неверное имя пользователя или пароль"; after 5 wrong tries the
  button is blocked for 30 s; the right password opens the menu; "Выйти" returns
  to login.
- Opened `album.db`: the `user` table has only `salt:hash` and `key_salt`, no password.

**AI mistakes found:**
1. The first sprite outline code used `np.roll`/`ImageChops.offset`, which wrap
   around the picture edges, so stray dark lines appeared at the top of the
   sprites. Fixed by shifting without wrapping and checked on a screenshot.

2. Asked to draw sprites from photos, the AI first produced "pixelized photo"
   portraits. They did not look like pixel art and photos of real people should not
   go into a public repository, so they were removed and replaced by hand-drawn
   (script-drawn) sprites.

---

## 2026-12-21 · Claude Code (Claude Opus 5.5) · Album, CRUD and validation

**Purpose:** the album screen: cards, table, search, add / edit / delete, form validation.

**Prompt (summary):** "One card is one memory, each with its own location;
clicking the card opens the memory. Keep a table for add, edit, delete and search."

**What the AI did:**
- `MemoryDao` (all SQL, encryption of `story` and `secret_note` inside the DAO),
  `AlbumController`, `MemoryFormController` with a `Dialog`, pixel location pictures.
- Six starter memories with our real stories are created with the account.

**What I kept / changed:**
- Kept the card + table layout.
- Corrected facts in the stories: БЧТ is a quarterly exam; the makeup happened
  in the dorm room; exact dates do not matter, only the order of the stories.

**How I checked it:**
- Added, edited and deleted a memory in the app; the table and cards refresh.
- Searched "xyz": nothing found; cleared: all memories back.
- Empty title, wrong date and a future date show messages, no crash.
- DB Browser: `story` and `secret_note` are Base64 ciphertext.

**AI mistakes found:**
3. The `DatePicker` used the default locale converter: a typed `05.09.2019` was
   silently cleared, and the default "smart" date parsing turned `31.02.2024`
   into `29.02.2024`. Fixed with an explicit `dd.MM.uuuu` converter and
   `ResolverStyle.STRICT`; tested by typing both dates.

---

## 2026-12-21 · Claude Code (Claude Opus 5.5) · Scenes and mini games

**Purpose:** split the SRS into phases and build all six scenes, the score table,
the report and backup / restore.

**Prompt (summary):** "Split the SRS into phases and do everything phase by phase:
all scenes with mini games, scores in the database, report, backup, installer, documents."

**What the AI did:**
- Added `scene_code` to `memory` (with a migration for old databases),
  `GameScoreDao`, `ReportDao` (JOIN of `memory` and `game_score`), `BackupService`.
- A common scene screen (`SceneController`) and six scenes in `scene/`; the rules of
  every mini game are in `game/` without JavaFX or SQL, so they have JUnit tests
  (digit recognition, reaction score, quiz moods, makeup score, brows busts).
- Report screen, final summary with the friendship level, sounds made by a script.

**What I kept / changed:**
- The exam uses grade 8 biology and math questions (my decision).
- The quiz answers are my real favourites; the wrong options suggested by the AI are fine.

**How I checked it:**
- `mvnw test`: 38 tests pass.
- Played every scene in the app; after each mini game a row appears in
  `game_score` and in the report ("Спрячь Доню" 57, "Накрась Доню" 44 ...).
- Backup → deleted a memory → restore: the memory and its score came back and
  the app returned to the login screen. A text file renamed to `.db` is refused.
- Saved the makeup picture: a 384 x 384 PNG opens in an image viewer.

**AI mistakes found:**
4. In the scene screen Space did nothing: the key filter was on the layout, but no
   node had keyboard focus, so key events never reached it. Fixed by giving the
   canvas the focus; checked by playing scene 1 with the keyboard.
5. Animations stopped while a dialog line was shown (the "REC" timer of the quiz
   stayed at 00:01), because the game loop skipped `update()` during dialogs.
   Fixed so scenes always animate; checked on screenshots.
6. Donya's giant brows were drawn in black on top of her black bangs, so they were
   invisible. Redrawn in brown and bigger; checked on a screenshot.

---

## 2026-12-21 · Claude Code (Claude Opus 5.5) · Windows installer

**Purpose:** build `FunnyAlbum-1.0.0.exe` with jpackage and WiX 3.14 (brief §4.4).

**Prompt (summary):** "Make the installer and the GitHub Release v1.0.0."

**What the AI did:**
- A pixel app icon (`tools/draw_icon.py` → `app.ico`), `build-installer.cmd` for my PC,
  and a GitHub Actions workflow that runs the same steps on a Windows machine
  and attaches the `.exe` to the release.

**How I checked it:**
- The workflow log shows the tests (38 passed on Windows), the jar and jpackage finishing;
  the `.exe` is in the run's artifacts and is attached to the release when it is published.
- _(to do on my Windows PC: install, create an account, close, reopen, uninstall)_

**AI mistakes found:**
7. The first workflow tried to install WiX although the Windows machine already had
   it, and `choco` stopped with an error. Fixed: install only if it is missing.
8. A backup test created a `Path` with a `"` in it. That works on Linux, where the AI
   ran the tests, but Windows does not allow `"` in paths, so the test crashed in the
   Windows build. Fixed: the path check takes text; all 38 tests pass on Windows.

---

## 2026-12-22 · Claude Code (Claude Opus 5.5) · Changes after my own play test

**Purpose:** I played the game myself and asked for changes in scenes 3, 4 and 5.

**Prompt (summary):** "Exam: we must sit at desks, remove the stripe on my back, write neatly with the
mouse or a finger. Makeup: like kids' makeup games, the result pink, any liner, lipstick outside the
lines. Quiz: it starts in the corridor, the dorm director catches us, then we film in a classroom, not
in school uniform."

**What the AI did:**
- Exam: the girls sit at desks; a close-up of Umi's back without the grid; the digit is written free-hand
  and then laid on the 5 x 7 grid, so it is recognized at any size.
- Makeup: a tool tray (shadows, blush, lipstick, liner, glitter, stickers, sponge), a palette box,
  smooth lines; at the end Donya turns pink.
- Quiz: a dorm corridor, the director scene after question 3, the rest in a classroom, everyday clothes.
- A portable Windows build (zip) so I can play without installing.

**How I checked it:** new tests for free-hand digits and the makeup tools (40 tests pass); I played
the three scenes again.

**AI mistakes found:**
9. The first version of the free-hand digit check put a thin "1" on the wrong column of the grid and
   compared shapes cell by cell, so a normal hand-written "3" was read as "1". The new test with
   hand-drawn digits showed it. Fixed: the drawing is centred on the grid and compared by distance,
   with printed and hand-written shapes of each digit.

## 2026-12-23 · Claude Code (Claude Opus 5.5) · Rules window before every scene

**What I asked:** a short instruction before every mini game: the player opens a scene, reads the
rules, presses OK, and only then the game starts.

**What the AI did:** added a `Briefing` record (goal, steps, points) that every scene must return,
an overlay in `scene.fxml` with «ОК, играть!» (also Enter/Space), and a «Правила» button that
reopens the rules and pauses the game. Updated the user guide, README, screenshots and slides.

**How I checked:** read all six rules texts, opened the scenes and started the game only with OK,
reopened «Правила» in the middle of a dialog. 40 tests pass. No new AI mistakes this time.

## 2026-12-23 · Claude Code (Claude Opus 5.5) · Search ignores case

**Problem found while planning the video:** searching «красота» did not find «Красота», because
SQLite's `LIKE` ignores case only for Latin letters.

**Fix:** `Database` registers a SQL function `lower_text()` that lower-cases text in Java; the search
compares `lower_text(title) LIKE ?` with the lower-cased text. Still one `PreparedStatement`.

**How I checked:** new test `SearchCaseTest` («красота», «сметана», «EXAM»); 41 tests pass.

**AI mistakes found:**
10. The search was written with plain `LIKE` and the AI did not check Russian text, so the search
    was case-sensitive for Cyrillic. Found by the AI itself while writing the video script.

## 2026-12-23 · Claude Code (Claude Opus 5.5) · Silent demo video for the screencast

**What I asked:** a silent screen recording of the whole demo, following my video script, so that I
only record my voice over it.

**What the AI did:** ran the real app on its own Linux machine and recorded every part: first-run
account, wrong password and lockout, album CRUD and search, all six scenes with the rules windows,
walk, report, the encrypted columns in DB Browser for SQLite, backup and restore, the code in VS Code
and this log. Because of Linux, windows have no Windows frames and file dialogs look different.

**What I did myself:** recorded the installation from `FunnyAlbum-1.0.0.exe` on my Windows computer
(the AI can not run Windows), put it into the video and recorded the voice.
