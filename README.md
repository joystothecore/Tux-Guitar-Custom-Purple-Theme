# TuxGuitar Purple Edition v1.2.0

Windows 11 x64 SWT용 VS Code 스타일 보라색 다크 테마 커스텀 에디션입니다. 기준 소스는 `2026-11-29-tuxguitar-next` (`85e9d4da5`)이며, 작업 브랜치는 `feat/purple-edition`, 릴리스 태그는 `v1.2.0`입니다.

![TuxGuitar Purple Edition v1.2.0 실실행 화면](design/SCREENSHOT_V1_2.png)

### 주요 변화 미리보기 (Before / After)

| v1.0 → v1.1 (스크롤바 · DAW 믹서 · 드래그 선택) | v1.2 (Muted Pastel DAW 트랙 매트릭스 · 8px/6px 라운드 · 통합 헤더) |
| :---: | :---: |
| ![v1.0 vs v1.1 비교](design/V1_1_BEFORE_AFTER.png) | ![v1.2 트랙 매트릭스 최종 비교](design/V1_2_MATRIX_BEFORE_AFTER.png) |

- **독립 포터블 실행**: `TuxGuitar-Purple.exe` (내장 Java 21 런타임, CMD 창 없음, 독립 `profile\` 폴더 사용, 폴더 이동 지원, 한글·공백·특수문자 악보 경로 지원)
- **주요 문서**: [빌드 및 유지보수 가이드](BUILD_GUIDE.md) · [디자인 사양](THEME_DESIGN.md) · [진행 기록](PROGRESS.md) · [테스트 결과](TEST_REPORT.md) · [소스 대응표](design/SOURCE_MAP.md)
- **시안 및 비교**: [v1.1 시안](design/PREVIEW.html) · [v1.2 시안](design/PREVIEW_V1_2.html) · [최종 Before/After](design/V1_2_MATRIX_BEFORE_AFTER.png)

> 기존 오픈소스 TuxGuitar(LGPL) 라이선스 및 원작자 저작권 고지(`docs/LICENSE`, `AUTHORS`, `Symbolic-dark/skin.info`)를 그대로 유지합니다.

---

# TuxGuitar

## Description

TuxGuitar is an open source multitrack tablature editor and player written in Java.

## Download and installation

The official website for TuxGuitar is https://www.tuxguitar.app/.

You can find ready to use installation packages for Linux, Windows, macOS, FreeBSD and Android here: [releases](https://github.com/helge17/tuxguitar/releases/).

Please download TuxGuitar only from the website or the GitHub link provided above.

To build TuxGuitar from source code, refer to the [INSTALL.md](INSTALL.md) file.

## Contribute

If you want to contribute to TuxGuitar, you will find a helpful description in the [CONTRIBUTING.md](docs/CONTRIBUTING.md) file.

## License

TuxGuitar is released under the GNU Lesser General Public License.

Copyright (C) 2005-2022 Julián Casadesús
              2023-2025 guiv42, helge17

## Third party products

TuxGuitar includes the following third party products:

* SWT version: SWT (Standard Widget Toolkit): https://www.eclipse.org/swt/
* JFX version: JavaFX (Java client application platform): https://openjfx.io/
* Gervill (Java Software Synthesizer)
* iText (Free Java-PDF library): https://itextpdf.com/
* Magic Sound Font v2.0 - Contributed by Dennis Deutschmann
