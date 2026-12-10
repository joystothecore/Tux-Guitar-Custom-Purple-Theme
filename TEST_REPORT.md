# TuxGuitar Purple Edition — 테스트 및 검증 기록

## v1.2.1 Guitar Pro 읽기 회귀 검증

기존 조합에서 시간 정보가 있는 시험용 GP7 컨테이너를 읽을 때 FileTimes 메서드 연결 오류를 재현했다. 수정 조합에서 오류 화면의 isUnixTime 호출과 GP7 리더의 VERSION 엔트리 판독이 통과했다. 사용자 원본 악보 열기와 전체 편집·재생 회귀 시험은 이번 패치에서 미검증이다. ZIP 전 항목의 CRC와 내장 JAR의 SHA-256을 검증했다. ZIP SHA-256은 `f7cf3c5b06a987d0c7bd3aafba9c19dd7b297cf8bbc291e4ac08bb0d2a1f4d1b`이다. 아래의 이전 버전 결과는 해당 버전의 기록이다.

2026-12-09 · Windows 11 x64 · SWT `3.135.0.v20260819-1952`

확인되지 않은 항목은 완료로 표시하지 않으며, 실제 빌드 로그·실행 결과·해시 대조를 근거로 기록합니다.

---

## 1. Phase 0 — 기준 빌드(Baseline) 및 격리 실행 검증

- **대상 소스**: `2026-11-29-tuxguitar-next` (`85e9d4da5`) 스테이징 트리 (`.work\src-85e9d4da`, 심볼릭 링크 49개 실체화)
- **검증 일시**: 2026-12-09 23:28~23:31 (KST)
- **빌드 로그**: `.work\logs\baseline-staged-build.log`

### 1-1. Maven 전체 빌드 및 단위 테스트

| 항목 | 결과 | 근거 |
|---|---|---|
| 전체 43개 모듈 빌드 (`clean verify -Pnative-modules,!platform-linux,platform-windows`) | **PASS** | `BUILD SUCCESS` (소요 시간 `01:23 min`, 종료 코드 `0`) |
| `tuxguitar-lib` 단위 테스트 (`TestTuningManager` 포함) | **PASS** | `Tests run: 62, Failures: 0, Errors: 0, Skipped: 0` |
| `tuxguitar-editor-utils` 단위 테스트 | **PASS** | `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` |
| `tuxguitar-compat` 단위 테스트 | **PASS** | `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` |
| `tuxguitar-midi` 단위 테스트 | **PASS** | `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` |
| 네이티브 JNI DLL 빌드 (`winmm`, `fluidsynth`, `jack`) | **PASS** | `tuxguitar-winmm-jni.dll` (51,384 B), `tuxguitar-fluidsynth-jni.dll` (62,699 B), `tuxguitar-jack-jni.dll` (63,464 B) 생성 확인 |
| 플러그인 패키징 | **PASS** | `share/plugins/` 내 31개 JAR 패키징 확인 |
| `Symbolic-dark` 음자리표 PNG 실체화 검증 | **PASS** | `clef*.png` 9개 전부 PNG 시그니처(`89 50 4E 47`) 유효 확인 |

### 1-2. 격리 프로필 실행 및 원본 보호 무결성

| 항목 | 결과 | 근거 |
|---|---|---|
| 격리 프로필 GUI 기동 (`app.tuxguitar.app.TGMainSingleton`) | **PASS** | 메인 윈도우 제목 `TuxGuitar` 표시 확인, 예외/크래시 없음 (Java 25 JNI 안내 경고만 출력) |
| 설정·캐시·잠금·SWT DLL 경로 격리 | **PASS** | `.work\test-profile\config\tuxguitar.cfg`, 플러그인 CFG 5종, `home\.swt\lib\win32\x86_64\swt-*.dll`, `tmp\tuxguitar-ASUS\tuxguitar.lock` 격리 생성 확인 |
| 기존 설치본 및 실사용 포터블 무결성 (8개 파일) | **PASS** | `.work\before-install.json` SHA-256 8/8 일치 |
| 기존 `%APPDATA%\tuxguitar` 설정 무결성 (9개 파일) | **PASS** | `.work\before-profile.json` 8/8 SHA-256 일치 + `history.properties`는 `.work\before-history-metadata.json`의 길이(1,610 B)·타임스탬프(`2026-12-09 23:15:06`)와 완전 일치 |

---

## 2. Phase 2 — 테마 구현 검증 체크리스트 (미실시)

### P0 (필수) — 2026-12-09 23:50 검증 완료
- [x] 문서 탭 흰색 배경 및 흰색 테두리/흰 띠 제거 (격리 실실행 캡처 `.work\logs\p0-verify-2.png` 확인; 125%/150% DPI 추가 확인은 P2에서 수행)
- [x] 재생 타이머 흰색 배경 제거 (`Symbolic-dark`/`Breeze-dark`/`Oxygen-dark`의 `widget.transport.backgroundColor=${uiWidgetBackground}` 적용, `.work\logs\p0-verify-2.png`에서 툴바 배경 `#3D3051` 완전 일치 확인)
- [x] 테마 적용 후 전체 빌드 통과 및 격리 실행 정상 (`.work\logs\p0-build.log` 43개 모듈 `BUILD SUCCESS`, 단위 테스트 67/67 통과, stderr 오류 0건)

### P1 (핵심) — 2026-12-09 23:55 검증 완료
- [x] `Symbolic-dark` 기반 `Purple` 아이콘 스킨 생성 (219개 PNG 크기·알파·휘도 보존, 음자리표 8개 실체화 `#EAE2EE`, 단색 아이콘 208개 `#CBBBDD`, 비단색 3개 원본 보존)
- [x] 사이드바(`#332844`), 툴바(`#3D3051`), 트랙 목록(`#3D3051`/`#3B2F4E`/`#58446D`, 마디 셀 `#332844`/`#47385E`), 믹서 색상 통일 (`.work\logs\p1-verify.png` 확인)
- [x] 활성/비활성 탭 디자인 통일 (`.work\logs\p1-verify.png` 확인; 다중 탭·미저장 `*`·포커스 추가 확인은 P2/Phase 3에서 수행)
- [x] 배포 기본 `tuxguitar.cfg` 및 `tuxguitar-windark-swt` 설정 통합 (빈 신규 프로필 실행 시 별도 설정 없이 `Purple` 테마 자동 적용 확인, `.work\logs\p1-build.log` `BUILD SUCCESS`)

### P2 (완성도) — 2026-12-09 23:59 검증 완료
- [x] Windows 11 네이티브 타이틀 바(`#30263F`), 제목 글자(`#EAE2EE`), 창 테두리(`#655277`) DWM 적용 확인 (`.work\logs\p2-verify.png`)
- [x] 다중 문서 탭 활성(`Song_B.tg ×`, `#58446D` + `#C586FF`) / 비활성(`Song_A.tg`, `#47385E` + `#B9A7CC`) 구분 및 흰 테두리/흰 띠 부재 확인 (`.work\logs\p2-verify.png`)
- [x] 최종 빌드 통과 (`.work\logs\p2-build.log`, 43개 모듈 `BUILD SUCCESS`, 단위 테스트 67/67 통과, stderr 오류 0건)
- [ ] 125% / 150% DPI 배율 수동 실사용 확인 (사용자 환경에서 직접 확인 권장)

---

## 7. v1.2.0 최종 독립 포터블 & 전용 EXE 릴리스 검증 (2026-12-10 01:44)

- **독립 포터블 경로**: `C:\Users\ASUS\TuxGuitar-Purple-v1.2.0`
- **전용 실행 파일**: `C:\Users\ASUS\TuxGuitar-Purple-v1.2.0\TuxGuitar-Purple.exe` (내장 Java 21 JRE, CMD 창 없음)

| 검증 항목 | 결과 | 근거 |
|---|---|---|
| 전용 EXE 직접 실행 & CMD 창 미표시 | **PASS** | Win32 GUI(`-mwindows`) 런처로 정상 기동, `profile\config\tuxguitar.cfg` 자동 생성 |
| 한글·공백·특수문자 경로 인자 실행 | **PASS** | `테스트 악보 (v1.2) [최종]&1.tg` 인자 전달 시 정상 열림 (`TuxGuitar - 테스트 악보 (v1.2) [최종]&1.tg`) |
| 다중 악보 탭 (2차 EXE 호출) | **PASS** | `두번째 곡 #2.tg` 추가 실행 시 싱글턴 큐로 2번째 탭 정상 열림 |
| 포터블 폴더 이동 후 실행 | **PASS** | 한글·공백 포함 임시 경로(`이동 테스트\TuxGuitar Purple 이동본`)로 복사 후 실행 및 독립 `profile\config\tuxguitar.cfg` 생성 확인 |
| 바탕화면·시작 메뉴 바로가기 생성 | **PASS** | `TuxGuitar Purple.lnk` 2곳 생성 (작업 표시줄/시작 메뉴 고정 가능, 기존 파일 연결 무변경) |
| 기존 설치본·포터블 무결성 (8개 파일) | **PASS** | `.work\before-install.json` SHA-256 8/8 일치 (`FAIL=0`) |
| 단위 테스트 (69/69) + 250마디 좌표 정렬 검증 | **PASS** | `v12-matrix-build.log` `BUILD SUCCESS` + `VERIFY_250_MEASURES_PASS` |

---

## 6. v1.2 트랙 매트릭스 최종 수정 검증 (2026-12-10 01:36)

- **빌드 로그**: `.work\logs\v12-matrix-build.log` — 43개 모듈 전원 `BUILD SUCCESS` (`56.9s`), 단위 테스트 **69/69 통과**.
- **Before / After 비교 캡처**: [design/V1_2_MATRIX_BEFORE_AFTER.png](design/V1_2_MATRIX_BEFORE_AFTER.png) (`.work\logs\v12-after.png` vs `.work\logs\v12-matrix-after.png`)
- **최종 실행본**: `.work\releases\v1.2-final-windows-swt-x86_64` (이전 v1.2 실행본 `.work\releases\v1.2-pre-matrix-fix-windows-swt-x86_64` 보존).

| 항목 | 결과 | 근거 |
|---|---|---|
| DAW 타임라인 셀 디자인 (`2px` 라운드, `1.2px` 일반 간격, `6px` 4마디 그룹 간격) | **PASS** | `V1_2_MATRIX_BEFORE_AFTER.png`에서 4마디 그룹 리듬과 정돈된 타임라인 확인 |
| 4·8·12·16마디 경계 중앙 `1px` `#9A88AF` 구분선 & 일반 구분선 제거 | **PASS** | 4마디 그룹 사이에만 1px 구분선 표시, 일반 마디 사이 구분선 없음 확인 |
| 빈 마디 `#4B3C60` 채움(테두리 없음) · 크기/정렬 일치 | **PASS** | 7·11마디 빈 셀이 연주 마디와 동일한 크기·2px 라운드·무테두리 채움으로 표시 확인 |
| 250마디 장문 악보 좌표 정렬 · 히트 테스트 · 스크롤 너비 무오차 검증 | **PASS** | `TGTableMeasureLayout` 5종 rowHeight(`20~33px`) × 250마디 전수 검증 통과 (`VERIFY_250_MEASURES_PASS`) |
| 기존 v1.2 UI 요소 보존 (반복 띠·8px 선택·믹서·스크롤바·메뉴/탭/사이드바) | **PASS** | `v12-matrix-after.png` 실화면 확인, stderr 오류 0건 |

---

## 5. v1.2 디자인 2차 피드백 반영 검증 (2026-12-10 01:14)

- **빌드 로그**: `.work\logs\v12-build.log` — 43개 모듈 전원 `BUILD SUCCESS` (`49.4s`), 단위 테스트 **69/69 통과** (`TestLoopGradient` 2건 포함).
- **Before / After 비교 캡처**: [design/V1_2_BEFORE_AFTER.png](design/V1_2_BEFORE_AFTER.png) (`.work\logs\drag-v11-after.png` vs `.work\logs\v12-after.png`)
- **독립 실행본**: `.work\releases\v1.2-windows-swt-x86_64` / 실행 래퍼: `tools/launch-purple-v1.2.bat` (v1.0, v1.1 빌드 무변경 보존).

| 항목 | 결과 | 근거 |
|---|---|---|
| Muted Pastel 5px 라운드 악기 블록 + `#9A88AF` 마디선 | **PASS** | `v12-after.png`에서 5px 라운드·3.5px 간격·`#CB8C91` 보정 색상·`#9A88AF` 마디 구분선 확인 (원본 곡 데이터 무변경) |
| 악보 드래그 선택 8px 라운드 (다중 마디·행 넘김) | **PASS** | `v12-after.png` 4~14마디 선택에서 좌측 8px(4마디)·우측 8px(14마디) 라운드 및 가독성 유지 확인 |
| 반복 구간 그라데이션 띠 (`#80CBB4`→`#B48BE0`→`#E49AB6`) | **PASS** | `TestLoopGradient` 단위 테스트 1/10/100마디 연속성·색상 정합성 통과, 64단계 사전 캐시 LUT 적용 |
| 8px 좌측 사이드바 카드 · 6px 탭(4px 간격) · 6px 타이머 배지 | **PASS** | `v12-after.png`에서 2개 탭·사이드바 카드·타이머 배지 실화면 확인, stderr 오류 0건 |
| 네이티브 메뉴바 `#30263F` 통합 + 경계선 정돈 + 툴바 여백 | **PASS** | `v12-after.png`에서 타이틀 바–메뉴바 통합 및 툴바 상하좌우 여백 확인 |
| 다중 DPI (125% / 150%) 및 반복 구간 실사용 UI 확인 | **사용자 확인 권장** | `scale` 비례 계산 적용 완료, 사용자 환경에서 `launch-purple-v1.2.bat`으로 최종 체험 권장 |

---

## 4. v1.1 사용자 인수 테스트 피드백 반영 검증 (2026-12-10 00:43)

- **빌드 로그**: `.work\logs\v11-build.log` — 43개 모듈 전원 `BUILD SUCCESS` (`43.6s`), 단위 테스트 67/67 통과.
- **Before / After 비교 캡처**: [design/V1_1_BEFORE_AFTER.png](design/V1_1_BEFORE_AFTER.png) (`.work\logs\drag-v10-before.png` vs `.work\logs\drag-v11-after.png`)
- **v1.0 보존 경로**: `.work\releases\v1.0-windows-swt-x86_64` 및 `.work\src-working` 무변경 보존.

| 항목 | 결과 | 근거 |
|---|---|---|
| 드래그 선택 범위 가시성 (`#C586FF` 25% + `#B58CE5` 테두리) | **PASS** | `sample.tg` 4~15마디(행 넘김 포함) 마우스 드래그 캡처에서 일반 배경·음표·타브 숫자와 명확히 구분 확인 |
| 10px 커스텀 스크롤바 (`#352A46`/`#77638E`/`#9C83B6`/`#B69AD4`) | **PASS** | 악보·좌측 편집 패널·트랙 목록에 10px 퍼플 캡슐형 스크롤바 적용 확인, stderr 오류 0건 |
| DAW 볼륨 믹서 리디자인 (`#514263`/`#A879D3`/`#C586FF` + 수치) | **PASS** | 파란색 네이티브 핸들·눈금·외곽선 제거, `Clean Electric Guitar 1` 정렬 및 `100%` 수치 표시 확인 |
| 6단계 배경색 위계 (`#30263F` → `#332844` → `#352A46` → `#3B2F4E`) | **PASS** | 중앙 토큰(`design/tokens.json`) 기준 타이틀 바·사이드바·믹서·탭 바·툴바·트랙 표·악보 위계 확인 |
| `launch-purple-isolated.bat` 괄호 문법 오류 수정 | **PASS** | `IF (...)` 블록 내 괄호 제거 반영 및 v1.1 패키지 경로 연결 |
| 기존 설치본·포터블 무결성 (8개 파일) | **PASS** | `.work\before-install.json` SHA-256 8/8 일치 |

---

## 3. Phase 3 — 기능 회귀 및 최종 무결성 검증

- [x] 다중 문서 탭 열기 및 싱글턴 인스턴스 큐 전환 (`Song_A.tg` → `Song_B.tg`, `.work\logs\p2-verify.png` 확인)
- [x] 최종 원본 보호 무결성(`.work/before-install.json`, `before-profile.json`, `before-history-metadata.json`) 재검증 — **17/17 PASS (`FAIL=0`)**
- [ ] 사용자 수동 회귀 확인: 악보 편집·저장, Guitar Pro(`.gp`/`.gpx`/`.gp5`) 열기, 재생·MIDI/Gervill/FluidSynth 오디오 출력, 믹서 볼륨·Mute/Solo, 인쇄 미리보기(흑백/컬러)
