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
- _(fill in: what you changed yourself, e.g. names, texts on the screen)_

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
- _(fill in yourself)_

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
