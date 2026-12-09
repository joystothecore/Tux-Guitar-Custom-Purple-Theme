@ECHO OFF
SETLOCAL
SET "ROOT=%~dp0.."
SET "PKG=%ROOT%\.work\releases\v1.2-final-windows-swt-x86_64"
SET "PROF=%ROOT%\.work\purple-profile-v1.2"
SET "JAVA=C:\Program Files\Android\Android Studio\jbr\bin\javaw.exe"

IF NOT EXIST "%PKG%\lib\tuxguitar.jar" (
    ECHO Build artifact not found: "%PKG%"
    ECHO Please run the Windows x64 SWT build first - see BUILD_GUIDE.md.
    PAUSE
    EXIT /B 1
)

IF NOT EXIST "%PROF%\config" MKDIR "%PROF%\config"
IF NOT EXIST "%PROF%\user-share" MKDIR "%PROF%\user-share"
IF NOT EXIST "%PROF%\tmp" MKDIR "%PROF%\tmp"
IF NOT EXIST "%PROF%\home" MKDIR "%PROF%\home"

PUSHD "%PKG%"
START "" "%JAVA%" --enable-native-access=ALL-UNNAMED ^
    -cp "lib\*;share;dist" ^
    -Dtuxguitar.home.path=. ^
    -Dtuxguitar.share.path=share ^
    "-Dtuxguitar.config.path=%PROF%\config" ^
    "-Dtuxguitar.user-share.path=%PROF%\user-share" ^
    "-Djava.io.tmpdir=%PROF%\tmp" ^
    "-Duser.home=%PROF%\home" ^
    -Djava.library.path=lib ^
    app.tuxguitar.app.TGMainSingleton %*
POPD
ENDLOCAL
