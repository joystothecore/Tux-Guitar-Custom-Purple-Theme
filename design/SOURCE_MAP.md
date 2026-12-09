# Purple Edition UI 소스 조사

기준은 실제 포터블에 대응하는 `2026-11-29-tuxguitar-next` 태그와 커밋 `85e9d4da5d5ad4cc08e609a189607893d4e4c1e1`이다. 포터블의 SWT는 `3.135.0.v20260819-1952` win32 x86_64이다. 아래의 구현 경로는 이 커밋과 JAR에서 확인했다. 시안 색상을 적용한 실행 결과는 Phase 2 이후에 검증한다.

## 화면별 구현 경로

| 영역 | 소스에서 확인한 제어 지점 | 승인 후 구현 및 판정 |
| --- | --- | --- |
| 악보와 TAB | `TablatureStyles`가 CFG의 배경·전경·재생 배경·선·음표 등 RGB를 읽고, `TGControl`의 캔버스가 악보를 그린다. | Windows 배포판의 기본 CFG에 토큰에서 변환한 값을 제공한다. 일반·재생 중·범위 선택에서 음표와 프렛 번호의 식별을 확인한다. |
| 문서 탭 | `TGTabFolder`가 닫기 가능한 탭을 만들고 `SWTTabFolder`가 `CTabFolder(SWT.TOP)`와 `CTabItem`을 사용한다. `SWTTabItem.setBgColor()`는 본문 컨트롤에 전달된다. | 문서용 폴더의 일반 전경·배경과 `setSelectionBackground()`, `setSelectionForeground()`를 지정한다. 스킨 범위를 좁혀 다른 탭 창까지 일괄 변경되는 일을 피한다. 닫기 단추, 미저장 별표, 선택·키보드 포커스를 확인한다. |
| 탭 아래 흰 띠 | `TGControl.initialize()`에서 스크롤 본문과 악보 캔버스 모두 테두리를 끈다. 탭 헤더와 본문 접합부는 `CTabFolder` 렌더링을 거친다. | 먼저 폴더·본문 배경과 선택 배경을 적용한다. 동일 배율·크기로 캡처해 남는 픽셀의 위치를 확인한다. JAR에서 확인한 `setBorderVisible()`, `setSelectionBarThickness()`는 별도 비교 후보이다. 실제 발생 위치가 판명된 속성만 조정한다. |
| 메뉴·제목 표시줄 | `TGWinDarkSWTPlugin.configureDarkDisplay()`는 SWT 내부 메뉴바 전경·배경 키에 `widget.foreground`, `widget.background`를 전달한다. 제목 표시줄에는 `useShellTitleColoring=true`를 전달한다. | 앱 메뉴바는 팔레트 적용 후보이다. 펼친 메뉴, 비활성 창, 시스템 메뉴/창 단추의 외형은 Windows에서 확인한다. 제목의 정확한 `#30263F`를 이 플러그인에서 지정할 RGB 키는 없다. 시스템 다크 제목줄이 안전한 대안이다. |
| 상단 툴바·좌측 편집 패널 | `TGMainToolBar`가 패널과 섹션별 수평 툴바를, `TGEditToolBar`가 스크롤 패널을, `TGEditToolBarSection`이 제목 있는 그룹과 내부 툴바를 만든다. SWT 백엔드는 `ToolBar`와 `Group`을 사용한다. | 우선 플러그인 기본 팔레트로 맞춘 뒤 두 영역을 구분할 때는 해당 패널·섹션에만 역할별 배경을 준다. 그룹 선, hover, 체크 상태, 비활성 버튼의 OS 렌더링을 비교한다. |
| 재생 타이머 | `TGMainToolBarItemTimeCounter`가 캔버스 전체를 채우고 시간을 그린다. `TGTransportDialog`의 시간 레이블과 부모도 같은 스킨 키를 사용한다. | `skin.prop`의 `widget.transport.backgroundColor`와 `widget.transport.foregroundColor` 두 값으로 적용한다. 현재 명시값은 `240,240,240`과 `0,0,0`이다. 시간 표시 폭이 바뀔 때, 일시정지·재개 때도 잔여 배경을 확인한다. |
| 트랙 표 | `TGTableColorModel`, `TGTableViewer`, `TGTableHeaderMeasures`가 번갈아 표시되는 행·선택 행·마디 셀을 그린다. Mute/Solo는 `TGTableRowButtonsCell`이 보통·선택·hover·선택 후 hover 아이콘을 고른다. | 홀짝 행과 셀은 스킨 키 여섯 개를 사용한다. 선택 행은 WinDark의 `input.selected.background/foreground`, 마디 헤더는 `widget.background`를 따른다. 트랙 고유색·현재 위치·쉼마디 표시와 Mute/Solo 상태 구분을 확인한다. |
| 믹서 | `TGTableViewer`가 하단 왼쪽에 볼륨 영역, 오른쪽에 트랙 표를 배치한다. `TGTableMixer`가 곡에서 쓰는 채널마다 악기 레이블과 수평 `SWTScale`을 만든다. | 기존 패널과 레이블에 표면색·텍스트색을 적용한다. 볼륨 손잡이와 홈은 Windows 네이티브 `Scale`이 그리므로 실제 적용 범위를 시험한다. 채널 공유, 악기별 볼륨, 마우스·키보드 조작은 기존 컨트롤에서 검증한다. |

## 설정과 자산

현재 개인 CFG에는 악보·지판·피아노·매트릭스 색상과 캐럿 알파를 합쳐 37개 항목이 있다. `skin=Symbolic-dark`, `skin.dark-mode.auto=false`를 확인했다. 예를 들어 현재 악보 배경 `#1C1926`, 재생 배경 `#403454`, 일반 글자 `#E1DCEC`, 오선 `#696176`이다.

| 설정 위치 | 사용할 항목 |
| --- | --- |
| Windows 배포 설정 `desktop/build-scripts/tuxguitar-windows-swt-x86_64/dist/tuxguitar.cfg` | `color.background`, `color.background.playing`, `color.foreground`, `color.line`, `color.score.note`, `color.tab.note`, `color.play.note`, `color.selection`, `color.measure.number`. `skin`은 Purple 스킨 디렉터리명에 맞춘다. |
| 의미가 다른 표시 | `color.caret.voice.current`, `color.caret.voice.other`, `color.caret.alpha`, `color.line.invalid`, `color.invalid.entry`, `color.loop.s.marker`, `color.loop.e.marker`. 기존 두 보이스·오류·루프 시작/끝은 각각 식별할 수 있게 보존한다. `fretboard.*`, `piano.color.*`, `matrix.color.*`의 사용자 색상도 선별해서 적용한다. |
| `share/skins/Purple/skin.prop` 제안 | `table.even-line.background`, `table.even-line.foreground`, `table.odd-line.background`, `table.odd-line.foreground`, `table.cell.background`, `table.cell.rest-measure`와 위 타이머 두 키. |
| WinDark 플러그인 CFG | `widget.background`, `widget.foreground`, `widget.light.background`, `widget.light.foreground`, `widget.highlight.background`, `widget.highlight.foreground`, `widget.selected.background`, `input.background`, `input.foreground`, `input.selected.background`, `input.selected.foreground`, `disabled.foreground`. |

`TGConfigPropertiesHandler`가 배포 기본값 다음에 사용자 CFG를 읽는다. 사용자 개별값이 유지되도록 첫 실행 기본값을 패키징하고, 개인 CFG는 색상 키만 참고한다. 중앙 토큰의 HEX는 빌드 시 CFG와 스킨이 받는 10진수 `R,G,B` 값으로 변환할 수 있다. WinDark 플러그인은 `earlyInit`에서 `Display.isSystemDarkTheme()`일 때만 팔레트를 적용한다. 조사 당시 Windows의 `AppsUseLightTheme` 값은 0이었다. 라이트 테마 PC, 고대비 모드와 네이티브 컨트롤 외형은 별도로 실행 확인할 항목이다.

Symbolic-dark 원본은 `desktop/TuxGuitar/share/skins/Symbolic-dark/`의 PNG 219개와 `skin.info`, `skin.prop`이다. Git 링크를 실제 대상으로 해석한 뒤 실사용 포터블과 219개 전부의 크기와 RGBA를 대조했다. 모두 같았고 두 텍스트 파일도 줄바꿈 정규화 후 일치했다. 이 Windows 체크아웃은 `core.symlinks=false`이므로 음자리표 8개가 링크 대상의 경로를 담은 짧은 텍스트 파일이다. 배포/복제 단계에서 Git 모드 `120000`을 확인하고 태그 내부 실제 PNG를 복사해야 한다. 전체 저장소에는 이 모드의 항목이 732개 있다.

승인 후에는 원본의 파일명·캔버스 크기·픽셀별 알파를 유지하며 활성/비활성/hover용 전경색을 구분한다. 로고·스킨 미리보기 같은 비단색 이미지와 상태별 Mute/Solo 파일은 단색 일괄 변환에서 분리한다. 원작자 정보는 `skin.info`, 출처와 라이선스는 `desktop/TuxGuitar/src-skins/Symbolic/Gnome/COPYING*`에 있다. `build_skin.sh`는 원본 Symbolic과 Symbolic-dark 경로를 출력 대상으로 지정하므로 Purple 전용 경로에서만 생성한다. 비교 시 각 파일의 크기와 알파 채널, 아이콘 상태 4종을 검사한다.

## 포터블 격리와 기능 영향

- `TGUserFileUtils`가 읽는 JVM 속성 `tuxguitar.config.path`(CFG·템플릿·튜닝·툴바)와 `tuxguitar.user-share.path`(사용자 캐시)를 포터블 내부의 별도 폴더로 지정한다. `tuxguitar.home.path`와 `tuxguitar.share.path`는 프로그램 리소스 위치를 가리킨다.
- `TGMainSingleton.getTemporaryFolder()`의 잠금 파일과 다른 인스턴스로 보내는 URL 큐는 `java.io.tmpdir`에 의존한다. 실행 전에 전용 temp 폴더를 만들고 이 JVM 속성도 지정한다. `user.home`을 별도로 지정하면 기본 사용자 디렉터리를 참조하는 로그 등에도 격리가 적용된다.
- `PrintLayoutStyles`는 흰 종이색을 사용하면서 선·음표색 일부를 화면 CFG와 공유한다. 인쇄 대화상의 흑백 모드는 기본으로 선택되어 있다. Phase 3에서 흑백 인쇄 미리보기와 컬러 모드의 가독성을 비교한다. 후자에 영향이 나타나면 화면 테마 전용 색상 경로를 검토한다.
- 완료 판정에는 실제 다중 문서 열기·전환·닫기, 재생·정지, 음량·Mute·Solo, 종료 후 설정 복구가 필요하다. 원본 악보 접근 대신 검사용 복사본을 사용한다. 100%와 150% 배율에서 네이티브 영역과 앱 소유 흰색 잔여 영역을 구분해 기록한다.

## 소스 위치

- 악보, 문서 탭, 트랙 표와 믹서. [앱의 화면 컴포넌트](../desktop/TuxGuitar/src/app/tuxguitar/app/view/component)
- 메인 및 편집 툴바와 타이머. [툴바 소스](../desktop/TuxGuitar/src/app/tuxguitar/app/view/toolbar)
- SWT 위젯과 Windows 다크 모드. [SWTTabFolder](../desktop/TuxGuitar-ui-toolkit-swt/src/app/tuxguitar/ui/swt/widget/SWTTabFolder.java) · [TGWinDarkSWTPlugin](../desktop/TuxGuitar-windark-swt/src/app/tuxguitar/windarkswt/TGWinDarkSWTPlugin.java)
- 기존 설정 해석과 사용자 경로. [CFG 핸들러](../desktop/TuxGuitar/src/app/tuxguitar/app/system/config/TGConfigPropertiesHandler.java) · [TGUserFileUtils](../common/TuxGuitar-lib/src/main/java/app/tuxguitar/util/TGUserFileUtils.java) · [TGMainSingleton](../desktop/TuxGuitar/src/app/tuxguitar/app/TGMainSingleton.java)
- 스킨, 타이머 및 출력 스타일. [Symbolic-dark](../desktop/TuxGuitar/share/skins/Symbolic-dark) · [TGTransportDialog](../desktop/TuxGuitar/src/app/tuxguitar/app/view/dialog/transport/TGTransportDialog.java) · [PrintLayoutStyles](../desktop/TuxGuitar/src/app/tuxguitar/app/printer/PrintLayoutStyles.java)
