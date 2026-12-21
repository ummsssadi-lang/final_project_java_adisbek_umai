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
