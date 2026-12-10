# TuxGuitar Purple Edition — Windows x64 SWT 빌드 가이드

## v1.2.1 Windows x64 패키징

Commons Compress 1.28.0과 Commons IO 2.20.0을 함께 배포한다. 버전은 `desktop/pom.xml`과 `common/TuxGuitar-lib/pom.xml`에서 관리한다. 이번 ZIP은 v1.2.0 배포 스테이징에 수정 JAR와 배포 안내를 반영해 생성했다. 기존 전체 빌드 절차는 아래에 있다.

패키지의 `lib/commons-io.jar` SHA-256은 `df90bba0fe3cb586b7f164e78fe8f8f4da3f2dd5c27fa645f888100ccc25dd72`이다. 압축 전 개인 profile을 제외하고, 압축 후 ZIP 무결성과 내부 JAR를 확인한다.

2026-12-09 · 기준 커밋 `85e9d4da5` (`2026-11-29-tuxguitar-next`) · 브랜치 `feat/purple-edition`

이 문서는 기존 TuxGuitar 설치본과 `%APPDATA%\tuxguitar` 설정을 건드리지 않고, Windows 11 x64 환경에서 TuxGuitar SWT 포터블 빌드를 재현하고 격리 실행하는 절차를 정리합니다.

---

## 1. 확인된 로컬 빌드 환경

전역 `PATH`에 `java`/`mvn`이 없어도 아래 로컬 도구를 환경 변수로 지정해 빌드할 수 있습니다(WSL 불필요).

| 도구 | 경로 | 확인된 버전 |
|---|---|---|
| JDK (`JAVA_HOME`) | `C:\Program Files\Android\Android Studio\jbr` | OpenJDK 25.0.4 (JetBrains Runtime) |
| Apache Maven | `C:\Users\ASUS\.vscode\extensions\oracle.oracle-java-27.0.1\nbcode\java\maven\bin\mvn.cmd` | Apache Maven 3.9.16 |
| MinGW-w64 (GCC) | `C:\Users\ASUS\tuxguitar-purple\.work\tools\mingw64\bin` | GCC 16.2.0 (x86_64-ucrt-posix-seh) |
| GNU Make / POSIX 도구 | `C:\Program Files (x86)\Android\AndroidNDK\android-ndk-r23c\prebuilt\windows-x86_64\bin`, `C:\Program Files\Git\usr\bin` | Windows 네이티브 모듈 빌드용 |
| SWT (win32 x86_64) | `.work\tools\swt.jar` → `.work\m2\org\eclipse\swt\org.eclipse.swt.win32.win32\4.41\` | `3.135.0.v20260819-1952` (POM 아티팩트 버전 `4.41`) |
| Python 3 | `python` (`C:\Program Files\Python312\`) | 심볼릭 링크 스테이징용 |

> `.work/` 디렉터리는 `.git/info/exclude`에 등록되어 Git 추적에서 제외됩니다.

---

## 2. 사전 준비 (최초 1회)

### 2-1. SWT JAR 로컬 Maven 저장소 설치
TuxGuitar Windows SWT POM은 `org.eclipse.swt:org.eclipse.swt.win32.win32:4.41`을 참조합니다. 실사용 포터블에서 복사한 `.work\tools\swt.jar`를 프로젝트 전용 Maven 저장소(`.work\m2`)에 설치합니다. (이미 설치되어 있으면 생략 가능)

```powershell
$base = 'C:\Users\ASUS\tuxguitar-purple'
$mvn  = 'C:\Users\ASUS\.vscode\extensions\oracle.oracle-java-27.0.1\nbcode\java\maven\bin\mvn.cmd'
$env:JAVA_HOME  = 'C:\Program Files\Android\Android Studio\jbr'
$env:MAVEN_OPTS = "-Duser.home=$base\.work\home -Djava.io.tmpdir=$base\.work\tmp"

& $mvn -B -ntp "-Dmaven.repo.local=$base\.work\m2" install:install-file `
  "-Dfile=$base\.work\tools\swt.jar" `
  -DgroupId=org.eclipse.swt `
  -DartifactId=org.eclipse.swt.win32.win32 `
  -Dversion=4.41 `
  -Dpackaging=jar
```

### 2-2. Windows Git 심볼릭 링크 해소 (`stage-windows-baseline.py`)
Windows 기본 체크아웃(`core.symlinks=false`)에서는 Git 모드 `120000` 심볼릭 링크(저장소 전체 732개, `tunings.xml` 및 `Symbolic-dark` 음자리표 PNG 8개 포함)가 경로 문자열 텍스트 파일로 체크아웃되어 단위 테스트(`TestTuningManager`)와 스킨 자산이 깨집니다.

기준 커밋을 실체 파일로 풀어 스테이징 트리를 생성합니다:

```powershell
Set-Location 'C:\Users\ASUS\tuxguitar-purple'
python tools/stage-windows-baseline.py 2026-11-29-tuxguitar-next
```

생성 경로: `C:\Users\ASUS\tuxguitar-purple\.work\src-85e9d4da` (49개 파일 링크 실체화).

---

## 3. Windows x64 SWT 전체 빌드 실행

```powershell
$base  = 'C:\Users\ASUS\tuxguitar-purple'
$stage = Join-Path $base '.work\src-85e9d4da'
$mvn   = 'C:\Users\ASUS\.vscode\extensions\oracle.oracle-java-27.0.1\nbcode\java\maven\bin\mvn.cmd'
$log   = Join-Path $base '.work\logs\baseline-staged-build.log'

$env:JAVA_HOME  = 'C:\Program Files\Android\Android Studio\jbr'
$env:MAVEN_OPTS = "-Duser.home=$base\.work\home -Djava.io.tmpdir=$base\.work\tmp"
$env:PATH       = "$base\.work\tools\mingw64\bin;C:\Program Files (x86)\Android\AndroidNDK\android-ndk-r23c\prebuilt\windows-x86_64\bin;C:\Program Files\Git\usr\bin;" + $env:PATH

Set-Location $stage
& $mvn -B -ntp "-Dmaven.repo.local=$base\.work\m2" -e `
  -f desktop/build-scripts/tuxguitar-windows-swt-x86_64/pom.xml `
  clean verify '-Pnative-modules,!platform-linux,platform-windows' *> $log
```

- **성공 시 산출물 경로**:
  `C:\Users\ASUS\tuxguitar-purple\.work\src-85e9d4da\desktop\build-scripts\tuxguitar-windows-swt-x86_64\target\tuxguitar-9.99-SNAPSHOT-windows-swt-x86_64`
- **포함 구성**: `tuxguitar.exe`, `tuxguitar.bat`, `lib/`(코어 JAR + `swt.jar` + 네이티브 JNI DLL 3종: `tuxguitar-winmm-jni.dll`, `tuxguitar-fluidsynth-jni.dll`, `tuxguitar-jack-jni.dll`), `share/plugins/`(31개 플러그인 JAR), `share/skins/`(6개 기본 스킨), `dist/tuxguitar.cfg`.

---

## 4. 격리 프로필로 안전하게 실행하기

기존 `%APPDATA%\tuxguitar` 설정과 실행 중인 TuxGuitar 인스턴스 잠금 파일에 영향을 주지 않도록 반드시 아래 4개 JVM 속성을 별도 폴더로 지정합니다.

```powershell
$base = 'C:\Users\ASUS\tuxguitar-purple'
$pkg  = Join-Path $base '.work\src-85e9d4da\desktop\build-scripts\tuxguitar-windows-swt-x86_64\target\tuxguitar-9.99-SNAPSHOT-windows-swt-x86_64'
$prof = Join-Path $base '.work\test-profile'
foreach ($d in @('config','user-share','tmp','home')) {
    New-Item -ItemType Directory -Force -Path (Join-Path $prof $d) | Out-Null
}

$java = 'C:\Program Files\Android\Android Studio\jbr\bin\java.exe'
Set-Location $pkg
& $java `
  --enable-native-access=ALL-UNNAMED `
  -cp 'lib\*;share;dist' `
  -Dtuxguitar.home.path=. `
  -Dtuxguitar.share.path=share `
  "-Dtuxguitar.config.path=$prof\config" `
  "-Dtuxguitar.user-share.path=$prof\user-share" `
  "-Djava.io.tmpdir=$prof\tmp" `
  "-Duser.home=$prof\home" `
  -Djava.library.path=lib `
  app.tuxguitar.app.TGMainSingleton
```

- `tuxguitar.config.path`: `tuxguitar.cfg` 및 플러그인 설정 저장 경로 격리
- `tuxguitar.user-share.path`: 사용자 공유 리소스/캐시 경로 격리
- `java.io.tmpdir`: `TGMainSingleton` 인스턴스 잠금(`tuxguitar.lock`) 격리
- `user.home`: SWT 네이티브 DLL 압축 해제(`.swt/lib/...`) 격리
- `--enable-native-access=ALL-UNNAMED`: Java 25에서 SWT JNI 로드 시 출력되는 제한 메서드 경고 억제

---

## 5. 워킹 트리 빌드 · 독립 포터블 패키징 · 유지보수 가이드

- **워킹 트리(미커밋 수정 포함) 스테이징**: `python tools/stage-windows-working-tree.py src-v1.2`
- **중앙 토큰에서 Purple 스킨·CFG 재생성**: `python tools/generate-purple-skin.py`
- **독립 포터블 패키지 + `TuxGuitar-Purple.exe` 제작**: `python tools/build-portable-release.py` → `C:\Users\ASUS\TuxGuitar-Purple-v1.2.0\`에 내장 JRE 21 + 네이티브 GUI 런처 `TuxGuitar-Purple.exe` + 독립 `profile\` 생성.

### 향후 테마 색상 수정 방법
1. [design/tokens.json](design/tokens.json)에서 원하는 HEX 색상을 수정합니다.
2. `python tools/generate-purple-skin.py`를 실행해 `Purple` 스킨(219개 PNG, `skin.prop`)과 배포 기본 `tuxguitar.cfg`를 일괄 갱신합니다.
3. `TGWinDarkSWTPlugin.java` 기본 팔레트(필요 시)만 동기화한 뒤, `stage-windows-working-tree.py` → Maven 빌드 → `build-portable-release.py`를 순서대로 실행합니다.

### 향후 TuxGuitar 업스트림 업데이트 시 커스텀 테마 유지 방법
1. 공식 저장소를 `upstream`으로 유지하고 새 릴리스 태그를 가져옵니다(`git fetch upstream --tags`).
2. `feat/purple-edition` 브랜치를 새 태그 위로 리베이스(`git rebase <new-tag>`)하거나 Purple Edition 커밋을 `cherry-pick`합니다.
3. 충돌 가능성이 있는 핵심 수정 지점은 `TGWinDarkSWTPlugin.java`, `SWTScrollBarPanel.java`, `SWTLegendPanel.java`, `TGMeasureImpl.java`, `TGResources.java`, `TGLayout.java`, `TGTableCanvasPainter.java`/`TGTableViewer.java`, `TGTableMixer.java`로 국한되어 있습니다.
4. 병합 후 `python tools/generate-purple-skin.py` → `stage-windows-working-tree.py` → Maven `clean verify` → `build-portable-release.py`로 새 포터블을 생성합니다.

- 원본 설치본(`C:\Program Files\tuxguitar`), 실사용 포터블, `%APPDATA%\tuxguitar`, 기존 악보 파일은 수정하지 않습니다.
