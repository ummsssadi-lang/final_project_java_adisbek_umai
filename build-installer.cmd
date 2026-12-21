@echo off
rem Builds dist\FunnyAlbum-1.0.0.exe on Windows (brief section 4.4).
rem Needs: JDK 25 (JAVA_HOME set) and WiX Toolset 3.14 with its bin folder in PATH.
rem The same steps run automatically on GitHub: .github\workflows\windows-installer.yml

call mvnw.cmd clean package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target\libs || exit /b 1
copy /Y target\album-1.0.jar target\libs\ || exit /b 1

jpackage --type exe --name FunnyAlbum --app-version 1.0.0 ^
  --vendor "Umai Adisbek" --description "Funny Album: memories of Umi and Donya" ^
  --input target\libs --main-jar album-1.0.jar ^
  --main-class kg.ecla.album.Launcher ^
  --java-options "--enable-native-access=ALL-UNNAMED" ^
  --icon src\main\resources\app.ico --dest dist ^
  --win-shortcut --win-menu --win-menu-group FunnyAlbum --win-dir-chooser ^
  --win-upgrade-uuid b0dc05dd-0966-4726-b5de-8e28223ca5a5 || exit /b 1

echo Installer ready: dist\FunnyAlbum-1.0.0.exe
