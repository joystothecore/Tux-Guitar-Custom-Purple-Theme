# TuxGuitar Purple Edition 진행 기록

## v1.2.1 · 2026-12-10

Guitar Pro 읽기 오류 수정 커밋은 `a1b7099cc`다. Windows x64 포터블에 Commons IO 2.20.0을 포함하고 ZIP과 SHA-256을 배포한다. 한국어·영어 안내와 빌드·검증 기록을 함께 갱신했다.

> 이 문서는 `README.md`에서 링크된 진행 기록 문서(`PROGRESS.md`)입니다. 기존 Codex 세션이 `README.md`와 `THEME_DESIGN.md`를 작성한 직후 사용량 한도 소진으로 중단되어 `PROGRESS.md`가 생성되지 않은 상태였으며, 인수인계 검수 시점(2026-12-09)에 최초 생성 및 인수인계 섹션을 기록했습니다.

---

## v1.2.0 최종 릴리스 및 프로젝트 마무리 완료 기록 (2026-12-10 01:44 KST)

- **상태**: **v1.2.0 최종 릴리스 완료** (독립 포터블 패키지 + 전용 `TuxGuitar-Purple.exe` + 바탕화면/시작 메뉴 바로가기 + 전 항목 자동 검증 + Git 커밋 및 `v1.2.0` 태그 생성)
- **최종 배포 산출물**:
  - 독립 포터블 패키지: `C:\Users\ASUS\TuxGuitar-Purple-v1.2.0` (내장 Java 21 `jre/`, `.work` 및 소스·외부 JDK 의존성 완전 제거, 상대 경로 기반 독립 `profile/`)
  - 전용 GUI 런처: `C:\Users\ASUS\TuxGuitar-Purple-v1.2.0\TuxGuitar-Purple.exe` (MinGW-w64 Win32 Unicode `-mwindows`, CMD 창 없음, 아이콘 내장, UTF-16 인자 전달)
  - 바로가기: `%USERPROFILE%\Desktop\TuxGuitar Purple.lnk`, `%APPDATA%\Microsoft\Windows\Start Menu\Programs\TuxGuitar Purple.lnk`
- **최종 검증 통과**:
  - `TuxGuitar-Purple.exe` 직접 실행, 한글·공백·특수문자 경로(`테스트 악보 (v1.2) [최종]&1.tg`) 인자 실행, 2차 호출 다중 탭(`두번째 곡 #2.tg`), 독립 `profile\config\tuxguitar.cfg` 생성, 한글+공백 폴더로 이동 후 재실행, 기존 설치본 SHA-256 8/8 무결성 전부 **PASS**.

---

## v1.2 트랙 매트릭스 최종 수정 완료 기록 (2026-12-10 01:36 KST)

- **상태**: **DAW 시퀀서 타임라인 매트릭스 최종 적용 · 250마디 좌표 정렬 검증 · 전체 빌드 및 Before/After 비교 완료** (기존 v1.2 실행본 `.work\releases\v1.2-pre-matrix-fix-windows-swt-x86_64` 보존)
- **수정 파일**:
  - `desktop/TuxGuitar/src/app/tuxguitar/app/view/component/table/TGTableMeasureLayout.java` — 4마디 절대 그룹 기준 공통 좌표 계산기 신규 추가(`CELL_RADIUS=2px`, `NORMAL_GAP=1.2px`, `GROUP_GAP=6.0px`, 누적 오차 없는 닫힌 형태 공식 및 O(1) 역방향 히트 테스트).
  - `TGTableCanvasPainter.java`, `TGTableHeaderMeasures.java`, `TGTableViewer.java`, `TGTableColorModel.java` — 마디 헤더, 매트릭스 셀, 마우스 클릭 히트 테스트, 드래그 선택, 재생/편집 위치, 가로 스크롤(`updateHScroll`/`followHorizontalScroll`)이 모두 `TGTableMeasureLayout`을 공유하도록 통일. 4·8·12·16마디 경계 중앙에만 `1px` `#9A88AF` 구분선 배치, 빈 마디 `#4B3C60` 채움(테두리 없음).
  - `design/tokens.json`, `tools/generate-purple-skin.py`, `Purple/skin.prop` — 최종 매트릭스 토큰 동기화.
  - `tools/launch-purple-v1.2.bat`, `tools/launch-purple-isolated.bat` — 최종 v1.2 독립 실행본(`.work\releases\v1.2-final-windows-swt-x86_64`) 연결.
- **검증 근거**:
  - `.work\logs\v12-matrix-build.log`: 43개 모듈 전원 `BUILD SUCCESS` (`56.9s`), 단위 테스트 **69/69 통과**.
  - `TGTableMeasureLayout` 250마디 정렬 검증 (`VerifyMatrixCoords`): 5종 rowHeight(`20~33px`) × 250마디에서 일반 간격 `1.2px`, 4마디 그룹 간격 `6.0px`, 구분선 중앙 정렬, O(1) 히트 테스트 100% 일치 확인.
  - `design/V1_2_MATRIX_BEFORE_AFTER.png`: 동일 4~14마디 선택 화면 기준 Before/After 확인, stderr 오류 0건.

---

## v1.2 디자인 2차 피드백 반영 완료 기록 (2026-12-10 01:14 KST)

- **상태**: **v1.2 구현·빌드·단위 테스트(69/69)·Before/After 비교 검증 및 독립 실행본 생성 완료** (v1.0/v1.1 빌드 무변경 보존)
- **반영 내용**:
  1. **악기 컬러 블록 (Muted Pastel 팔레트 + 5px 라운드 + `#9A88AF` 마디선)**: `TGTableCanvasPainter.java`에 원본 악보 트랙 색상을 변경하지 않는 렌더 단계 Muted Pastel 색상 보정(8개 악기 앵커 보간) 적용, `5px` 라운드·`3.5px` 간격, 쉼마디 `#3E3152`/`#5F4D75`, 마디 구분선 `#9A88AF`(4마디 단위 강조) 적용.
  2. **악보 드래그 선택 영역 8px 라운드 처리**: `TGMeasureImpl.java`에서 단일 마디(`addRoundedRectangle`) 및 다중 마디·행 넘김(`paintSelectionStart`/`paintSelectionEnd` 좌/우 8px 곡선) 모두 8px 라운드 + v1.1 색상(`#C586FF` 25% + `#B58CE5` 테두리) 적용.
  3. **반복 구간 그라데이션 띠**: `TGResources.java`(64단계 사전 캐싱 LUT) + `TGLayout.java`(`getLoopMeasureRange()`) + `TGMeasureImpl.java`(`paintLoopMarker`)에서 전체 반복 구간의 정규화 진행도(`0.0~1.0`) 기준 `#80CBB4`(0%) → `#B48BE0`(50%) → `#E49AB6`(100%), 높이 `6px`, 반경 `3px`, 불투명도 `100%`, 테두리/그림자 없음, 행 넘김 연속성 및 스크롤/줌 불변성 구현 (`TestLoopGradient` JUnit 검증 통과).
  4. **8px 사이드바 카드 · 6px 탭/타이머 · VS Code형 통합 상단 헤더**: `SWTLegendPanel.java` 8px 라운드 카드(`#392D4C`/`#56446A`), `TGWinDarkSWTPlugin.java` 상단 6px 라운드 문서 탭(4px 간격) + `#30263F` 통합 메뉴바(`menuBarBorderColor=#443558`), `TGMainToolBarItemTimeCounter.java` 6px 라운드 타이머 배지, `TGMainToolBar.java` 상하/좌우 여백 적용.
  5. **v1.2 독립 실행본 및 래퍼**: `.work\releases\v1.2-windows-swt-x86_64` 및 `tools/launch-purple-v1.2.bat`(독립 프로필 `.work\purple-profile-v1.2`) 생성.
- **검증 근거**:
  - `.work\logs\v12-build.log`: 43개 모듈 전원 `BUILD SUCCESS` (`49.4s`), 단위 테스트 **69/69 통과** (`TestLoopGradient` 포함).
  - `design/V1_2_BEFORE_AFTER.png` (`.work\logs\drag-v11-after.png` vs `.work\logs\v12-after.png`): 2개 탭·8px 라운드 다중 행 선택·Muted Pastel 라운드 매트릭스·8px 사이드바 카드·6px 타이머 배지·`#30263F` 통합 메뉴바 실화면 확인, stderr 오류 0건.

---

## v1.1 사용자 인수 테스트 피드백 반영 완료 기록 (2026-12-10 00:43 KST)

- **상태**: **v1.1 구현·빌드·Before/After 비교 검증 완료** (v1.0 빌드 `.work\releases\v1.0-windows-swt-x86_64` 및 `.work\src-working` 보존)
- **반영된 5개 항목**:
  1. **드래그 선택 범위 가시성 개선 (최우선)**: `TGMeasureImpl.java` `SELECTION_ALPHA` 18(7%) → 64(25.1%), `TGResources.java` 선택 테두리 `#B58CE5`(`1.5f * scale`) 분리, `color.selection=#C586FF` 적용. 다중 마디·행 넘김 선택에서 음표·타브 숫자 가독성 유지 확인.
  2. **10px 미니멀 커스텀 스크롤바**: `SWTCustomScrollBar.java` 신규 구현 및 `SWTScrollBarPanel.java` 통합 (`#352A46` 트랙, `#77638E` 기본 핸들, `#9C83B6` 호버, `#B69AD4` 드래그). 악보·좌측 편집 패널·믹서·트랙 목록 4곳 일괄 적용, 드래그·트랙 클릭·마우스 휠(`Shift+Wheel` 가로 스크롤 포함) 지원.
  3. **DAW 스타일 볼륨 믹서 리디자인**: `TGTableMixer.java`의 네이티브 `UIScale`(파란 핸들·눈금·외곽선)을 커스텀 `UICanvas` DAW 페이더(`#514263` 비활성 / `#A879D3` 활성 / `#C586FF` 핸들) + 실시간 볼륨 수치(`0%`~`100%`) 표시로 교체. 기존 MIDI 볼륨 범위 및 `TGUpdateChannelAction` 기능 100% 유지.
  4. **6단계 배경색 위계 개선**: `design/tokens.json` 중앙 토큰 갱신(`#30263F` → `#332844` → `#352A46` → `#3B2F4E` → `#58446D` / `#655277`) 및 `TGWinDarkSWTPlugin`, `generate-purple-skin.py`, `Purple/skin.prop`, `dist/tuxguitar.cfg` 일괄 동기화.
  5. **실행 스크립트 괄호 오류 수정**: `tools/launch-purple-isolated.bat`의 `IF (...)` 블록 내 `ECHO` 괄호 제거 반영 및 v1.1 빌드 경로(`.work\src-v1.1\...`) 연결.
- **검증 근거**:
  - `.work\logs\v11-build.log`: 43개 모듈 전원 `BUILD SUCCESS` (`43.6s`), 단위 테스트 67/67 통과.
  - `design/V1_1_BEFORE_AFTER.png` (원본 캡처 `.work\logs\drag-v10-before.png` vs `.work\logs\drag-v11-after.png`): 동일 악보(`sample.tg`) 및 동일 4~15마디(행 넘김 포함) 마우스 드래그 선택 기준 Before/After 확인, stderr 오류 0건.

---

## P2 구현 및 최종 검증 완료 기록 (2026-12-09 23:59 KST)

- **상태**: **P0 / P1 / P2 구현 및 빌드·격리 실행·무결성 검증 완료** (사용자 직접 기능 체험·커밋 대기)
- **추가 구현 파일**:
  - `desktop/TuxGuitar-windark-swt/src/app/tuxguitar/windarkswt/TGWinDarkSWTPlugin.java` — Windows 11 DWM API(`DwmSetWindowAttribute`: `DWMWA_CAPTION_COLOR=35`, `DWMWA_TEXT_COLOR=36`, `DWMWA_BORDER_COLOR=34`)로 모든 `Shell` 타이틀 바를 정확히 `#30263F` 배경, `#EAE2EE` 제목 글자, `#655277` 창 테두리로 통일 (구버전 Windows는 시스템 다크 타이틀 바로 안전 폴백).
  - `tools/launch-purple-isolated.bat` — 기존 설치본 및 `%APPDATA%\tuxguitar`와 완전히 분리된 `.work\purple-profile\`로 Purple Edition을 바로 실행하는 래퍼 배치 파일.
- **최종 검증 근거**:
  - `.work\logs\p2-build.log`: 43개 모듈 전원 `BUILD SUCCESS` (`01:03 min`), 단위 테스트 67/67 통과.
  - `.work\logs\p2-verify.png`: 빈 신규 격리 프로필에서 다중 문서(`Song_A.tg`, `Song_B.tg`) 실행 캡처 — `#30263F` Windows 11 네이티브 타이틀 바, 비활성 탭(`Song_A.tg`) vs 활성 탭(`Song_B.tg ×` + `#C586FF` 하단 액센트) 구분, 타이머·사이드바·툴바·악보·트랙 표·믹서 전부 정상 확인(stderr 오류 0건).
  - 원본 보호 무결성: 기존 설치본·실사용 포터블·`%APPDATA%\tuxguitar` 총 **17/17 파일 무변경 일치** (`FAIL=0`).

---

## P1 구현 및 검증 완료 기록 (2026-12-09 23:55 KST)

- **상태**: **P1 완료** (`Purple` 보라색 아이콘 스킨 생성 + 사이드바 `#332844`/툴바 `#3D3051`/트랙 표/믹서 통일 + 배포 기본 `tuxguitar.cfg` 통합 + 신규 격리 프로필 Out-of-the-box 검증 통과)
- **실제 추가·수정 파일**:
  - `design/tokens.json` — 14개 디자인 토큰 + 의미 색상 중앙 정의 파일.
  - `tools/generate-purple-skin.py` — `design/tokens.json` 기반으로 `Purple` 스킨 및 배포 기본 `tuxguitar.cfg` 자동 생성.
  - `desktop/TuxGuitar/share/skins/Purple/` — `Symbolic-dark` 기반 219개 PNG(단색 아이콘 208개 `#CBBBDD` 알파·휘도 보존 재색상, 심볼릭 링크 음자리표 8개 실체 PNG 해소 및 `#EAE2EE` 재색상, 비단색 3개 원본 보존), `skin.info`, `skin.prop`.
  - `desktop/TuxGuitar/src/app/tuxguitar/app/view/toolbar/edit/TGEditToolBar.java`, `TGEditToolBarSection.java` — 스킨 키 `widget.sidebar.backgroundColor`/`widget.sidebar.foregroundColor` 지원(사이드바 `#332844`, 그룹 제목 `#B9A7CC`).
  - `desktop/build-scripts/tuxguitar-windows-swt-x86_64/dist/tuxguitar.cfg` — `skin=Purple`, `skin.dark-mode.auto=false` 및 악보·지판·피아노·매트릭스 Purple 기본 테마 통합.
- **검증 근거**:
  - `.work\logs\p1-build.log`: 43개 모듈 전원 `BUILD SUCCESS` (`01:17 min`), 단위 테스트 67/67 통과.
  - `.work\logs\p1-verify.png`: 빈 격리 프로필(`.work\test-profile-p1`)에 `sample.tg` 복사본을 열어 실행한 결과, 별도 설정 없이 `Purple` 스킨·사이드바 `#332844`·툴바 `#3D3051`·타이머·문서 탭·악보·트랙 표·믹서 전부 정상 적용 확인(stderr 오류 0건).
- **다음 단계**: **5단계 — P2 완성도 개선 및 최종 회귀·무결성 검증** (Windows 타이틀 바 색상 적용 가능 여부 검증, 다중 탭·기능 회귀·DPI 확인, `TEST_REPORT.md` 마감 및 커밋 정리).

---

## P0 구현 및 검증 완료 기록 (2026-12-09 23:50 KST)

- **상태**: **P0 완료** (문서 탭 흰 배경·테두리 제거 + 재생 타이머 흰 배경 제거 + 전체 빌드 및 실실행 스크린샷 검증 통과)
- **실제 수정 파일**:
  - `desktop/TuxGuitar-windark-swt/src/app/tuxguitar/windarkswt/TGWinDarkSWTPlugin.java` — Purple 팔레트 기본값 적용, `CTabFolder` 전용 커스터마이저 및 `DarkTabFolderRenderer` 추가 (`setSimple(true)`, `setBorderVisible(false)`, `setHighlightEnabled(false)`, 활성 탭 `#58446D` + 하단 2px 보라색 액센트 `#C586FF`, 비활성 탭 바 `#47385E`, 테두리 `#655277`, 본문 `#3B2F4E`).
  - `desktop/TuxGuitar/share/skins/Symbolic-dark/skin.prop`, `Breeze-dark/skin.prop`, `Oxygen-dark/skin.prop` — `widget.transport.backgroundColor=${uiWidgetBackground}`, `widget.transport.foregroundColor=${uiWidgetForeground}` 적용으로 재생 타이머 흰색 배경(`240,240,240`) 제거.
  - `tools/stage-windows-working-tree.py` — 미커밋 워킹 트리 기준 심볼릭 링크 실체화 스테이징 스크립트 추가.
- **검증 근거**:
  - `.work\logs\p0-build.log`: 43개 모듈 전원 `BUILD SUCCESS` (`56.7s`), 단위 테스트 67/67 통과.
  - `.work\logs\p0-verify-2.png`: 격리 프로필(`.work\test-profile-p0`) 실실행 캡처에서 문서 탭 흰 배경/흰 띠 완전 제거, 재생 타이머(`-:--:--.-`) 툴바 배경(`#3D3051`) 완전 동화 확인, stderr 오류 0건.
- **다음 단계**: **4단계 — P1 구현** (`Symbolic-dark` 기반 보라색 아이콘 스킨 `Purple`, 사이드바 `#332844` 구분·트랙 표·믹서 세부 통일, 배포 기본 `tuxguitar.cfg` 통합).

---

## Phase 0 완료 기록 (2026-12-09 23:31 KST)

- **상태**: **Phase 0 완료** (기준 빌드 통과 + 격리 실행 검증 + 원본 무결성 확인 + 문서화 완료)
- **수행 내용**:
  1. `.work\src-85e9d4da` 스테이징 트리에서 Windows x64 SWT 전체 빌드 실행 → **43개 모듈 전원 `BUILD SUCCESS` (`01:23 min`)**, 단위 테스트 **67/67 통과**(`TestTuningManager` 포함), 네이티브 JNI DLL 3종(`winmm`, `fluidsynth`, `jack`) 및 `Symbolic-dark` 음자리표 PNG 9개 정상 패키징 확인.
  2. 격리 프로필(`.work\test-profile\`)로 빌드 산출물 GUI 기동 검증 (`TuxGuitar` 창 정상 표시, 예외 없음, 설정/잠금/SWT DLL 완전 격리 확인).
  3. 원본 설치본·실사용 포터블·`%APPDATA%\tuxguitar` 총 17개 파일 무결성 100% 일치 확인.
  4. [BUILD_GUIDE.md](BUILD_GUIDE.md) 및 [TEST_REPORT.md](TEST_REPORT.md) 작성 완료 (`README.md` 깨진 링크 해소).
- **다음 단계**: **2단계 — 디자인 시안 승인 확인** ([design/PREVIEW.html](design/PREVIEW.html), [THEME_DESIGN.md](THEME_DESIGN.md)) 후 **3단계(P0 구현)** 착수.

---

## 인수인계 및 검수 기록 (Codex → Antigravity)

- **검수 일시**: 2026-12-09 23:24 (KST)
- **검수 원칙**: 소스 코드 무수정 상태 유지, 문서상 서술과 실제 코드/빌드 로그/세션 기록을 엄격히 구분, 미검증 항목은 미완료로 분류

### 1. 실제 프로젝트 경로 및 Git 상태

- **실제 프로젝트 경로**: `C:\Users\ASUS\tuxguitar-purple`
- **현재 브랜치**: `feat/purple-edition`
- **기준 커밋 (HEAD)**: `85e9d4da5` (`tag: 2026-11-29-tuxguitar-next`, 실사용 포터블 버전과 동일)
- **브랜치 내 신규 커밋 수**: **0건** (모든 Codex 작업물은 미커밋 상태로 워킹 트리에 존재)
- **원본 보호 확인**: 기존 설치본(`C:\Program Files\tuxguitar`), 포터블(`C:\Users\ASUS\OneDrive\음악\tuxguitar-2026-11-29-tuxguitar-next-windows-swt-x86_64`), AppData 설정(`C:\Users\ASUS\AppData\Roaming\tuxguitar`)은 `.work/before-*.json`으로 해시 스냅샷만 기록되었고 수정되지 않음.

### 2. 기존 Codex 작업 진행률 (실제 구현 기준)

- **전체 진행률**: **약 15~20%** (Phase 0 일부 + Phase 1 시안/설계 산출물 작성까지 진행, **테마/소스 구현 0%**, **기준 빌드 통과 미완료**)
  - **Phase 0 (환경 및 소스 검증)**: 약 75% — 저장소 클론, 툴체인 확보, SWT JAR 로컬 설치, UI 소스 조사 완료. 단, **기준 빌드 통과 및 기준 실행 검증은 미완료**.
  - **Phase 1 (디자인 시안 및 구현 계획)**: 약 80% — `THEME_DESIGN.md`, `design/PREVIEW.html`, `design/PREVIEW.png`, `design/CURRENT_UI.png`, `design/SOURCE_MAP.md` 작성 완료. 단, `BUILD_GUIDE.md`·`PROGRESS.md`·`TEST_REPORT.md` 미생성, 사용자 시안 승인 전 단계.
  - **Phase 2 (P0/P1/P2 실제 구현)**: **0%** — Java 소스, `skin.prop`, `Purple` 스킨, `tuxguitar.cfg`, `tuxguitar-windark-swt` 코드 변경 없음.
  - **Phase 3 (검증 및 패키징)**: **0%**.

### 3. 완료된 작업 vs 미완료 작업

#### 완료된 작업 (실제 파일·로그로 확인됨)
1. 공식 저장소 클론 및 `feat/purple-edition` 브랜치 생성 (`85e9d4da5` 기준).
2. 기존 설치본·포터블·AppData 설정 해시 스냅샷 저장 (`.work/before-install.json`, `.work/before-profile.json`, `.work/before-history-metadata.json`).
3. 로컬 빌드 도구 확보:
   - JDK: `C:\Program Files\Android\Android Studio\jbr` (OpenJDK 25.0.4, JetBrains Runtime; 보조로 `C:\Users\ASUS\.jdks\jbr-21.0.11` 존재)
   - Maven: `C:\Users\ASUS\.vscode\extensions\oracle.oracle-java-27.0.1\nbcode\java\maven\bin\mvn.cmd` (Apache Maven 3.9.16)
   - MinGW-w64: `.work\tools\mingw64` (WinLibs GCC 16.2.0 x86_64-ucrt-posix-seh)
   - SWT JAR 로컬 저장소 설치 성공: `.work\tools\swt.jar` → `.work\m2\org\eclipse\swt\org.eclipse.swt.win32.win32\4.41` (`.work\logs\install-swt.log`에서 `BUILD SUCCESS` 확인)
4. Windows Git 심볼릭 링크(`core.symlinks=false`) 우회용 스테이징 스크립트 작성 및 실행 완료: `tools/stage-windows-baseline.py` → `.work/src-85e9d4da` 생성 (49개 파일 링크 실제 파일로 해석 완료).
5. UI 소스 제어 지점 및 자산 조사 완료 (`design/SOURCE_MAP.md`).
6. 디자인 시안 및 비교 자료 작성 완료 (`THEME_DESIGN.md`, `design/CURRENT_UI.png`, `design/PREVIEW.html`, `design/PREVIEW.png`).
7. `README.md` 상단 프로젝트 소개 및 문서 링크 추가.

#### 미완료 작업 (실제 미구현 또는 미검증)
1. **기준 빌드(Baseline Build) 성공 검증 미완료**: 첫 시도는 `tuxguitar-lib` 테스트 단계에서 실패했으며, 심볼릭 링크를 해소한 `.work/src-85e9d4da`에서의 재빌드는 실행 직전에 중단됨.
2. **작업 문서 일부 미생성**: `README.md`에 링크된 `BUILD_GUIDE.md`, `TEST_REPORT.md` 미존재 (`PROGRESS.md`는 본 인수인계 시점에 신규 생성).
3. **디자인 시안 사용자 승인 미완료**.
4. **P0 구현 (0%)**: 문서 탭 흰 배경/흰 테두리 제거, 재생 타이머 흰 배경 제거, 정상 빌드 검증.
5. **P1 구현 (0%)**: Symbolic-dark 기반 보라색 아이콘 스킨(`Purple`), 사이드바·툴바·트랙 표·믹서 색상 통일, 활성/비활성 탭 디자인 통일, Purple CFG 테마 통합.
6. **P2 구현 (0%)**: Windows 타이틀 바·네이티브 UI 색상 통일 및 가독성/세부 완성도 개선.
7. **격리된 포터블 패키징 및 기능 회귀 테스트 (0%)**.

### 4. Codex 마지막 작업 및 정확한 중단 지점

Codex 세션 로그(`%USERPROFILE%\.codex\sessions\2026\12\09\rollout-2026-12-09T23-12-*.jsonl`, 루트 + 서브에이전트 3개) 확인 결과, **2026-12-09 23:19:46~23:20:01 (KST)** 사이에 `usage_limit_exceeded` 오류로 모든 에이전트가 동시 중단되었습니다.

- `/root/baseline` (23:19:46 중단): `tools/stage-windows-baseline.py` 실행이 방금 종료되어 `.work/src-85e9d4da` (49 resolved file links)가 생성된 직후, **스테이징 트리에서 Maven 기준 빌드를 실행하기 직전**에 중단.
- `/root/design` (23:19:55 중단): `design/PREVIEW.png` 캡처 및 확인 후 `TGTableRowButtonsCell.java`와 `Symbolic-dark` 아이콘 색상 분포를 조사하던 중 중단.
- `/root/source` (23:19:59 중단): `design/SOURCE_MAP.md` 작성을 마친 직후 중단.
- `/root` (23:20:01 중단): `THEME_DESIGN.md`와 `README.md`를 작성한 직후 중단 (`BUILD_GUIDE.md`, `PROGRESS.md`, `TEST_REPORT.md` 작성 및 커밋 전).

### 5. 현재 빌드 가능 여부 및 기술적 문제

- **빌드 가능 여부**: **조건부 가능 (미검증)**. 전역 `PATH`에는 `java`/`mvn`이 없고 WSL도 미설치 상태이나, Android Studio JBR(Java 25.0.4), VS Code Oracle Java 확장의 Maven 3.9.16, `.work/tools/mingw64`(GCC 16.2.0), 로컬 `.work/m2`의 SWT 4.41 JAR가 이미 준비되어 있음.
- **확인된 오류 및 기술적 문제**:
  1. **Windows Git 심볼릭 링크 문제 (`core.symlinks=false`)**: `baseline-build.log`에서 43개 모듈 중 2번째(`tuxguitar-lib`)의 `TestTuningManager.testInstrumentTunings`가 실패. `common/TuxGuitar-lib/src/test/resources/tunings.xml`이 실제 XML 대신 링크 경로 문자열로 체크아웃되어 SAX 파싱 오류 및 `NullPointerException` 발생. 저장소 전체에 `120000` 모드 심볼릭 링크가 732개(음자리표 PNG 8개 포함) 존재하므로, 빌드·패키징 시 반드시 심볼릭 링크를 실체 파일로 해석해야 함.
  2. **기준 빌드 미통과**: `.work/src-85e9d4da`에서 `mvn clean verify -Pnative-modules,!platform-linux,platform-windows`가 아직 실행되지 않아 네이티브 모듈(WinMM 등) 컴파일과 패키징 성공 여부는 미확인.
  3. **깨진 문서 링크**: `README.md`가 참조하는 `BUILD_GUIDE.md`, `TEST_REPORT.md`가 아직 없음.
  4. **임시 디렉터리 잔존**: `.git/purple-preview-chrome`(헤드리스 Chrome 프로필) 및 첫 실패 빌드 산출물(`desktop/gervill/target`, `common/TuxGuitar-lib/target`), `.work/first-incomplete-export` 존재.

### 6. 변경 파일 목록 (검수 시점 기준)

- **Git 추적 파일 수정 (1개)**: `README.md`
- **Git 미추적 신규 파일 (6개 + 본 문서)**:
  - `THEME_DESIGN.md`
  - `design/CURRENT_UI.png`
  - `design/PREVIEW.html`
  - `design/PREVIEW.png`
  - `design/SOURCE_MAP.md`
  - `tools/stage-windows-baseline.py`
  - `PROGRESS.md` (본 인수인계 기록 작성 시 생성)
- **Git 제외 작업 디렉터리 (`.git/info/exclude`에 `/.work/` 등록)**:
  - `.work/tools/` (`mingw64/`, `swt.jar`, WinLibs `.7z`)
  - `.work/m2/` (로컬 Maven 저장소, SWT 4.41 설치됨)
  - `.work/logs/` (`install-swt.log`, `baseline-build.log`)
  - `.work/src-85e9d4da/`, `.work/first-incomplete-export/`, `.work/source-85e9d4da.zip`
  - `.work/before-install.json`, `.work/before-profile.json`, `.work/before-history-metadata.json`, `.work/vscode-bundled-reference.png`
- **소스 코드 변경**: **없음 (0개)**.

### 7. 남은 작업의 최적 실행 순서

1. **기준 빌드 검증 완료 (Phase 0 마무리)**: `.work/src-85e9d4da`에서 Maven 기준 빌드(`clean verify -Pnative-modules,!platform-linux,platform-windows`)를 실행해 Windows x64 SWT 포터블 산출물 생성 및 격리 실행(`tuxguitar.config.path`, `tuxguitar.user-share.path`, `java.io.tmpdir` 분리) 검증. 결과를 `BUILD_GUIDE.md`와 `TEST_REPORT.md`에 기록.
2. **디자인 시안 승인 확인 (Phase 1 마무리)**: `design/PREVIEW.html` 및 `THEME_DESIGN.md` 기준으로 사용자 승인 확보 (디자인 수정 요청 시 시안 먼저 반영).
3. **P0 구현 및 빌드 검증**:
   - 재생 타이머 흰 배경 제거 (`skin.prop`의 `widget.transport.backgroundColor` / `widget.transport.foregroundColor` 및 관련 위젯 검증)
   - 문서 탭(`TGTabFolder` / `SWTTabFolder`) 흰 배경·흰 테두리/흰 띠 제거
   - 정상 빌드 및 격리 포터블 실행 확인
4. **P1 구현**:
   - 중앙 디자인 토큰 정의 및 생성 스크립트 구축 (CFG, `skin.prop`, WinDark 팔레트, 아이콘 색상 일괄 관리)
   - `Symbolic-dark` 기반 `Purple` 스킨 생성 (심볼릭 링크 음자리표 8개 실체 파일화, 단색 알파 보존 재색상, 로고/Mute·Solo 등 비단색 자산 개별 처리)
   - 사이드바·툴바·트랙 표·믹서 색상 통일 및 활성/비활성 탭 디자인 통일
   - 배포 기본 `tuxguitar.cfg` 및 `tuxguitar-windark-swt` 설정 통합
5. **P2 구현 및 최종 검증**:
   - Windows 타이틀 바·네이티브 UI 색상 조화 및 100%/125%/150% DPI 가독성·오선 대비 검증
   - 악보 편집, 재생, Guitar Pro 호환성, MIDI/믹서, 인쇄 미리보기(흑백/컬러) 회귀 테스트 및 `TEST_REPORT.md` 완료 기록
   - 원본 보호 무결성(`.work/before-*.json` 대조) 최종 확인 및 깔끔한 커밋 정리
