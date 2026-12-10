<div align="center">

<img src="assets/purple-banner.svg" alt="TuxGuitar Purple — A refined tablature experience" width="100%">

[![Version](https://img.shields.io/badge/version-1.2.1-B48BE0?style=flat-square)](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases)
[![Platform](https://img.shields.io/badge/platform-Windows%20x64-77638E?style=flat-square)](#compatibility)
[![License](https://img.shields.io/badge/license-LGPL-80CBB4?style=flat-square)](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/docs/LICENSE)

**A modern, VS Code–inspired dark edition of TuxGuitar.**

> I just wanted to practice *Let Me Hear*. Somehow, I ended up redesigning TuxGuitar.
>
> 그냥 Let Me Hear를 연습하고 싶었는데, 어쩌다 보니 TuxGuitar를 리디자인하게 됐습니다.

[Releases](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases) · [Source code](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition) · [한국어 안내](#한국어-안내)

</div>

## 💜 한국어 다운로드 · 실행 안내

**Windows 11 64비트용 · 무료 · 별도 Java 설치 불필요**

[![다운로드 페이지](https://img.shields.io/badge/Download-Windows%20x64-7752A3?style=for-the-badge&logo=github&logoColor=white)](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases)

> v1.2.1은 일부 Guitar Pro 악보의 시간 정보 읽기 오류를 수정했습니다. [Windows x64 ZIP 다운로드](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases/download/v1.2.1/TuxGuitar-Purple-v1.2.1-Windows-x64.zip) · [SHA-256](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases/download/v1.2.1/TuxGuitar-Purple-v1.2.1-Windows-x64.zip.sha256)

1. **다운로드:** Releases의 Assets에서 `TuxGuitar-Purple-v1.2.1-Windows-x64.zip`을 받습니다. (Source code ZIP이 아닙니다.)
2. **압축 풀기:** 받은 ZIP 파일 전체를 원하는 폴더에 압축 해제합니다.
3. **실행:** 압축을 푼 폴더에서 `TuxGuitar-Purple.exe`를 더블클릭합니다.

기존 TuxGuitar를 설치할 필요가 없으며, 설정은 포터블 폴더에 별도로 저장됩니다.

## How it started · 제작 계기

What began as a search for a bass tab for *Let Me Hear* by Fear, and Loathing in Las Vegas turned into a redesign of my music practice environment. I wanted a darker, more cohesive interface, so I experimented with TuxGuitar's theme, then worked with AI coding tools to customize the UI itself.

This is an AI-assisted personal project: I directed the visual design, tested the application, and iterated on the details with coding agents.

베이스 연습을 하려고 Let Me Hear 악보를 찾다가 악보 프로그램의 화면 디자인이 마음에 들지 않아 시작한 프로젝트입니다. 처음에는 색상만 바꾸려 했지만, 결국 AI 코딩 도구를 활용해 스크롤바부터 믹서, 반복 구간 표시, 트랙 매트릭스까지 수정하게 되었습니다. 디자인 방향과 실제 사용 경험은 직접 검수하며 개선했습니다.

## Designed for focused practice

TuxGuitar Purple Edition is an independent, unofficial customization of the open-source [TuxGuitar](https://github.com/helge17/tuxguitar) Windows SWT application. It brings a cohesive purple interface and more readable practice controls to the familiar tablature editor. This is a custom application build, not a drop-in skin for the official application.

<img src="https://raw.githubusercontent.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/feat/purple-edition/design/SCREENSHOT_V1_2.png" alt="Actual Purple Edition v1.2 application screenshot" width="100%">

## Features

| | |
| :--- | :--- |
| **Purple dark interface** — A cohesive, layered palette with recolored icons, rounded panels and clean document tabs. | **Gradient loop ribbon** — A continuous mint–lavender–pink indicator above the selected repeat range. |
| **Modern volume mixer** — Minimal purple faders with live percentage readouts. | **DAW-style track matrix** — Muted pastel cells, compact spacing and four-measure grouping. |
| **Readable selection** — Rounded, translucent highlights distinguish selected notes from the score. | **Portable application** — A dedicated launcher, bundled Java 21 and an isolated configuration profile. |

<details>
<summary><b>Before &amp; after</b></summary>

<img src="https://raw.githubusercontent.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/feat/purple-edition/design/V1_1_BEFORE_AFTER.png" alt="Scrollbar, mixer and selection improvements" width="100%">

<img src="https://raw.githubusercontent.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/feat/purple-edition/design/V1_2_MATRIX_BEFORE_AFTER.png" alt="Track matrix refinements" width="100%">

</details>

## Download & run

Visit the [Releases page](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases) for published packages.

v1.2.1 fixes a dependency mismatch when reading Guitar Pro timestamps. [Download Windows x64 ZIP](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases/download/v1.2.1/TuxGuitar-Purple-v1.2.1-Windows-x64.zip) · [SHA-256](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases/download/v1.2.1/TuxGuitar-Purple-v1.2.1-Windows-x64.zip.sha256)

1. Download the Windows x64 portable ZIP from Releases.
2. Extract the entire archive into a writable folder.
3. Double-click `TuxGuitar-Purple.exe`.
4. Open your tablature and start practicing.

The portable build is designed to include Java 21; no separate Java installation is needed. Keep the application files together. Settings are stored in its own `profile/` directory, separate from the standard TuxGuitar installation.

Developers can find the modified source on [feat/purple-edition](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition) and consult the [build guide](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/BUILD_GUIDE.md). The guide documents the original Windows development environment and may require path and toolchain adjustments on another PC.

## Compatibility

| Platform | Status |
| :--- | :--- |
| Windows 11 x64 | Tested in the project development environment at 100% DPI |
| Windows 10 x64 | Not verified |
| macOS, Linux, ARM64, 32-bit Windows | No Purple Edition package verified |

The project test report records 43 successful build modules, 69 passing unit tests and track-matrix coordinate tests across 250 measures. This is not a guarantee of compatibility on every system. See the [test report](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/TEST_REPORT.md) for details.

## Documentation

[Build & maintenance](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/BUILD_GUIDE.md) · [Design specification](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/THEME_DESIGN.md) · [Progress log](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/PROGRESS.md) · [Test report](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/TEST_REPORT.md) · [Design tokens](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/design/tokens.json)

---

## 한국어 안내

TuxGuitar Purple Edition은 기존 오픈소스 TuxGuitar의 Windows x64 SWT 버전을 기반으로 만든 **비공식 커스텀 에디션**입니다. 단순 스킨 교체를 넘어 스크롤바, 볼륨 믹서, 트랙 매트릭스, 선택 영역과 반복 구간의 표시 방식까지 개선했습니다.

- VS Code 스타일의 보라색 다크 테마
- 민트–라벤더–핑크 반복 구간 그라데이션
- DAW 스타일의 믹서와 4마디 단위 트랙 매트릭스
- 독립 설정 프로필과 Java 런타임을 포함하는 포터블 실행 방식

**다운로드:** [Releases](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/releases)에서 Windows x64 ZIP이 공개되면 압축을 풀고 `TuxGuitar-Purple.exe`를 실행하면 됩니다. 현재 공개 ZIP은 확인되지 않았으며, [커스텀 소스 브랜치](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition)에서 소스코드와 기술 문서를 확인할 수 있습니다.

Windows 11 x64 개발 환경에서 검증했으며 다른 운영체제 및 환경의 호환성은 보장하지 않습니다.

## Credits & license

### Design inspiration · 디자인 레퍼런스

The purple color palette and visual direction were inspired by [Functional Purple](https://marketplace.visualstudio.com/items?itemName=JoshDavies.functional-programming), a VS Code theme by **Josh Davies**, and adapted for TuxGuitar. This is an independent customization, not an official port of that VS Code theme.

Josh Davies의 VS Code 테마인 [Functional Purple](https://marketplace.visualstudio.com/items?itemName=JoshDavies.functional-programming)에서 색상과 시각적 방향성에 영감을 받아 TuxGuitar의 사용 환경에 맞게 재해석했습니다. 해당 테마의 공식 이식판은 아닙니다.

### Upstream project · 원본 프로젝트

Built on [TuxGuitar](https://github.com/helge17/tuxguitar), upstream commit `85e9d4da5` (2026-11-29 development snapshot).

This independent customization is not affiliated with or endorsed by the official TuxGuitar maintainers. The original copyright and license notices remain in the source branch.

[Upstream license](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/docs/LICENSE) · [Authors](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/AUTHORS) · [Third-party notices](https://github.com/joystothecore/Tux-Guitar-Custom-Purple-Theme/tree/feat/purple-edition/THIRD_PARTY_LICENSES.txt)

<div align="center">

*Made for musicians who like their workspace a little darker.*

</div>
