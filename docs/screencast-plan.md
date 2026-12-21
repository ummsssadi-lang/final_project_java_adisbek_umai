# Screencast plan (5–8 minutes, 1080p, Uma's voice)

The brief (§5) asks the video to show: installing from the `.exe`, first-run account
creation, a wrong-password attempt, every feature, the encrypted columns in a database
viewer, backup and restore, and one short look at the code.
Record with OBS Studio or the Windows Game Bar (`Win + Alt + R`) at 1920×1080,
upload to YouTube as **Unlisted** (or Google Drive), put the link in README and Moodle.

Before recording: uninstall any old FunnyAlbum, delete `C:\Users\<name>\.funnyalbum`,
install [DB Browser for SQLite](https://sqlitebrowser.org/), have the installer
`FunnyAlbum-1.0.0.exe` in Downloads, close other windows.

| Time | What to show | What to say (Russian, in your own words) |
|---|---|---|
| 0:00–0:20 | Title: the main menu picture | «Привет! Это FunnyAlbum — игра-альбом про меня и мою подругу Доню. Java 25, JavaFX и SQLite.» |
| 0:20–1:00 | Run `FunnyAlbum-1.0.0.exe`, choose the folder, Install. Show the desktop shortcut and the Start menu entry | «Установщик сделан через jpackage и WiX. Java на компьютере не нужна — она внутри установщика.» |
| 1:00–1:40 | Start the app → «Создать аккаунт». Try a 5-letter password (error), then a correct one | «При первом запуске нужно создать аккаунт. Пароль минимум 8 символов. Пароль хранится только как хэш PBKDF2.» |
| 1:40–2:10 | Login with a wrong password (general message). Optionally 5 times → 30 s lock | «Сообщение одно и то же, не важно, ошиблась я в имени или пароле. После 5 ошибок вход блокируется на 30 секунд.» |
| 2:10–3:00 | Album: cards → open a memory → «Показать секрет». Table: search «сметана», filter «Азия Молл». Add a memory (show one validation error), edit it, delete with confirmation | «Это CRUD: добавить, изменить, удалить с подтверждением, поиск. Все формы проверяют ввод.» |
| 3:00–3:30 | Walk: go to the dorm door, press E, list of memories; «⋮ → Воспоминания → Азия Молл» | «Прогулка: у двери нажимаю E — открываются воспоминания этого места.» |
| 3:30–5:00 | «Все сцены»: play scene 1 (phrase), a bit of scene 2 (radar), scene 3 (draw a digit), scene 4 (paint, «Сохранить PNG»), scene 5 (two answers: happy/angry), scene 6 (hold Shift, E) → «Итоги» | «Каждая мини-игра сохраняет результат в таблицу game_score.» |
| 5:00–5:30 | «Отчёт и рекорды»: top 5, records (JOIN), friendship level | «Рекорды — это JOIN таблиц memory и game_score.» |
| 5:30–6:00 | Open `C:\Users\<name>\.funnyalbum\album.db` in DB Browser → table `memory`: `story` and `secret_note` are unreadable; `user`: only hash and salt | «Две колонки зашифрованы AES-GCM. Ключ делается из пароля при входе и хранится только в памяти.» |
| 6:00–6:50 | Backup → save to Desktop. Delete a memory in the table. Restore → confirmation → login screen → log in → the memory is back | «Бэкап и восстановление. После восстановления программа возвращает на экран входа.» |
| 6:50–7:30 | VS Code: `MemoryDao.fillCommon` (encrypt before INSERT), `ReportDao.findRecords` (the JOIN), `Crypto.encrypt` | «Шифрование происходит только в DAO, а весь SQL — через PreparedStatement с вопросиками.» |
| 7:30–7:45 | Main menu → «Выйти» | «Спасибо!» |
