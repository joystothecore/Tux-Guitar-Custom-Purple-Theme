# TuxGuitar Purple Edition v1.2.1

> **Unofficial Custom Edition** — This is an independent, community/personal dark-theme customization of the open-source [TuxGuitar](https://github.com/helge17/tuxguitar) (Windows x64 SWT), built on commit `85e9d4da5` (`2026-11-29-tuxguitar-next`). It is not affiliated with or endorsed by the official TuxGuitar maintainers.

A VS Code–inspired purple dark theme for **TuxGuitar Windows x64 SWT**, packaged as a self-contained portable app with a bundled Java 21 runtime and a native GUI launcher (`TuxGuitar-Purple.exe`) — **no Java installation required**.

![TuxGuitar Purple Edition v1.2.0 Live Screenshot](design/SCREENSHOT_V1_2.png)

v1.2.1 fixes a library mismatch when opening Guitar Pro archives containing timestamp metadata.

## Download

- **GitHub Releases**: [v1.2.1 Release Page](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases/tag/v1.2.1)
- **Direct Download (Windows x64 Portable ZIP)**: [TuxGuitar-Purple-v1.2.1-Windows-x64.zip](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases/download/v1.2.1/TuxGuitar-Purple-v1.2.1-Windows-x64.zip)
- **Checksum**: [TuxGuitar-Purple-v1.2.1-Windows-x64.zip.sha256](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases/download/v1.2.1/TuxGuitar-Purple-v1.2.1-Windows-x64.zip.sha256)

## Installation & Usage

1. Download `TuxGuitar-Purple-v1.2.1-Windows-x64.zip` and extract it to any folder (e.g., `C:\Apps\TuxGuitar-Purple-v1.2.1`).
2. Double-click **`TuxGuitar-Purple.exe`** to launch (no CMD window, no external Java required).
3. You can move the folder anywhere — all paths are relative and settings are stored inside the portable `profile\` folder without touching your existing `%APPDATA%\tuxguitar` configuration.
4. Supports opening score files directly via command-line arguments or drag-and-drop (including Korean, spaces, and special characters in file paths).

## Key Features & Design Improvements

- **VS Code–Style 6-Tier Purple Hierarchy**: `#30263F` unified Windows 11 DWM title bar & menu bar → `#332844` sidebar, mixer & tab bar → `#352A46` toolbar & track list → `#3B2F4E` main score canvas → `#58446D` active surfaces → `#655277` subtle borders.
- **Custom `Purple` Icon Skin**: 219 PNG assets derived from `Symbolic-dark` (`#CBBBDD` monochrome icons with alpha/luminance preserved, resolved `#EAE2EE` clefs).
- **Clean Document Tabs & Playback Timer**: Eliminated bright white tab borders and white timer box; 6px top-rounded tabs with `#C586FF` bottom accent bar and 6px rounded timer badge.
- **10px Minimal Purple Scrollbars**: Custom-painted capsule scrollbars (`#352A46` track / `#77638E` thumb / `#9C83B6` hover / `#B69AD4` drag) across score, edit sidebar, mixer, and track list.
- **DAW-Style Volume Mixer**: Replaces native Windows blue sliders with custom purple faders (`#514263` / `#A879D3` / `#C586FF`) and live numeric percentage readouts while preserving full MIDI volume range.
- **Modern DAW Track Matrix**: 2px rounded Muted Pastel instrument cells (preserving original song track colors untouched), tight `1.2px` intra-group gaps, `6px` 4-measure group gaps with centered `1px` `#9A88AF` bar separators, and `#4B3C60` filled rest measures.
- **High-Visibility Drag Selection & Loop Gradient Ribbon**: 8px rounded translucent `#C586FF` (25%) + `#B58CE5` border selection across multi-measure/multi-row ranges, plus a continuous `#80CBB4` → `#B48BE0` → `#E49AB6` 6px loop ribbon above measure numbers.
- **8px Rounded Sidebar Cards**: Clean rounded edit tool cards replacing sharp Win32 group frames.

### Before / After Preview

| v1.0 → v1.1 (Scrollbars · DAW Mixer · Drag Selection) | v1.2 (DAW Track Matrix · 8px/6px Rounding · Unified Header) |
| :---: | :---: |
| ![v1.0 vs v1.1](design/V1_1_BEFORE_AFTER.png) | ![v1.2 Track Matrix](design/V1_2_MATRIX_BEFORE_AFTER.png) |

## Supported OS

- **Verified**: Windows 11 x64 (100% DPI; Windows 11 DWM title bar coloring `#30263F`).
- **Compatible (Unverified)**: Windows 10 x64 (gracefully falls back to system dark title bar via SWT `useShellTitleColoring`).
- **Not Supported / Untested**: Windows 32-bit, Windows ARM64, macOS, Linux (this build targets Windows x64 SWT only).

## Differences from Official TuxGuitar

- **UI/Theme Only**: All score editing, playback, Guitar Pro (`.gp`/`.gpx`/`.gp5`) compatibility, MIDI/Gervill/FluidSynth audio, and mixer logic remain unchanged from upstream TuxGuitar.
- **Standalone Portable Profile**: Uses `TuxGuitar-Purple.exe` with an isolated `profile\` directory inside the app folder rather than `%APPDATA%\tuxguitar`, and does not alter existing Windows file associations.

---

## 한국어 안내 (Korean Guide)

> **비공식 커스텀 에디션 안내** — 본 프로젝트는 오픈소스 [TuxGuitar](https://github.com/helge17/tuxguitar)의 Windows x64 SWT 버전을 기반으로 제작된 비공식 보라색 다크 테마 커스텀 빌드입니다. 기존 악보 편집·재생·Guitar Pro 호환·MIDI·믹서 기능은 그대로 유지됩니다.

v1.2.1에서는 일부 Guitar Pro 악보의 시간 정보를 읽을 때 발생하던 오류를 수정했습니다. 기존 포터블 사용자는 새 폴더에 압축을 풀어 실행하세요.

### 다운로드 및 실행 방법
1. [v1.2.1 릴리스 페이지](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases/tag/v1.2.1)에서 `TuxGuitar-Purple-v1.2.1-Windows-x64.zip`을 다운로드합니다.
2. 원하는 폴더에 압축을 푼 뒤 **`TuxGuitar-Purple.exe`**를 더블클릭해 실행합니다.
   - 별도의 Java 설치가 필요 없으며(Java 21 런타임 내장), 불필요한 CMD 창이 뜨지 않습니다.
   - 모든 설정은 포터블 폴더 내부 `profile\`에 독립 저장되므로 기존 TuxGuitar 설치본 및 `%APPDATA%\tuxguitar` 설정을 건드리지 않습니다.
   - 폴더를 다른 위치로 이동해도 정상 실행되며, 한글·공백·특수문자가 포함된 악보 파일 경로를 실행 인자로 열 수 있습니다.

### 주요 개선 사항
- **VS Code 스타일 6단계 보라색 다크 위계** (`#30263F` 통합 타이틀/메뉴바 → `#332844` 사이드바·믹서·탭바 → `#352A46` 툴바·트랙 표 → `#3B2F4E` 악보)
- **`Purple` 보라색 아이콘 스킨** (`Symbolic-dark` 기반 219개 PNG 재색상 및 음자리표 실체화)
- **문서 탭·재생 타이머 흰 배경/테두리 제거** (상단 6px 라운드 탭 + `#C586FF` 액센트, 6px 라운드 타이머 배지)
- **10px 커스텀 퍼플 스크롤바** · **DAW 스타일 볼륨 믹서(수치 표시)** · **8px 라운드 좌측 편집 카드**
- **8px 라운드 드래그 선택 영역** (`#C586FF` 25% + `#B58CE5` 테두리) · **전역 정규화 반복 구간 그라데이션 띠** (`#80CBB4` → `#B48BE0` → `#E49AB6`)
- **모던 DAW 트랙 매트릭스** (Muted Pastel 팔레트, 2px 라운드, 1.2px 일반 간격, 6px 4마디 그룹 간격 + `#9A88AF` 구분선, `#4B3C60` 빈 마디)

---

## Documentation & Source Links

- [Build & Maintenance Guide](BUILD_GUIDE.md) · [Theme Design Spec](THEME_DESIGN.md) · [Progress Log](PROGRESS.md) · [Test Report](TEST_REPORT.md) · [UI Source Map](design/SOURCE_MAP.md)
- [v1.1 Preview](design/PREVIEW.html) · [v1.2 Preview](design/PREVIEW_V1_2.html)

## Upstream Project & Licenses

- **Upstream Project**: https://github.com/helge17/tuxguitar
- **TuxGuitar License**: GNU Lesser General Public License v2.1 ([docs/LICENSE](docs/LICENSE), [AUTHORS](AUTHORS))
- **Third-Party Licenses & Notices**: [THIRD_PARTY_LICENSES.txt](THIRD_PARTY_LICENSES.txt) (covers bundled OpenJDK/JBR 21 under GPLv2+CPE, Eclipse SWT under EPL-2.0, GNOME Symbolic Icons under CC-BY-SA 3.0 / LGPL, and bundled native audio DLLs under LGPL-2.1).

---

# TuxGuitar

## Description

TuxGuitar is a multitrack guitar tablature editor and player written in Java, It can open GuitarPro, PowerTab and TablEdit files.

## Features

With TuxGuitar, you will be able to compose music using the following features:

- Tablature editor
- Score Viewer
- Multitrack display
- Autoscroll while playing
- Note duration management
- Various effects (bend, slide, vibrato, hammer-on/pull-off)
- Support for triplets (5,6,7,9,10,11,12)
- Repeat open and close
- Time signature management
- Tempo management
- Imports and exports gp3,gp4 and gp5 files

## Websites

- Website: <http://www.tuxguitar.app/>
- Git repository: <https://github.com/helge17/tuxguitar>

## Compilation

Please read the [INSTALL.md](INSTALL.md) file for compilation instructions.

## Contact

- Feel free to ask questions and report issues in the [GitHub Discussions](https://github.com/helge17/tuxguitar/discussions) or [Issues](https://github.com/helge17/tuxguitar/issues).
