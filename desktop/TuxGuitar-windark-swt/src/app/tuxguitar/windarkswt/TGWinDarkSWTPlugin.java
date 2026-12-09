package app.tuxguitar.windarkswt;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CCombo;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabFolderRenderer;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.DateTime;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.Tree;

import app.tuxguitar.app.ui.TGApplication;
import app.tuxguitar.ui.appearance.UIColorAppearance;
import app.tuxguitar.ui.resource.UIColorModel;
import app.tuxguitar.ui.swt.SWTApplication;
import app.tuxguitar.ui.swt.appearance.SWTAppearance;
import app.tuxguitar.ui.swt.widget.SWTControl;
import app.tuxguitar.ui.swt.widget.SWTControlCustomizer;
import app.tuxguitar.ui.swt.widget.SWTLegendPanel;
import app.tuxguitar.ui.swt.widget.SWTScrollBarPanel;

import app.tuxguitar.util.configuration.TGConfigManager;

import app.tuxguitar.util.TGContext;
import app.tuxguitar.util.TGExpressionResolver;
import app.tuxguitar.util.plugin.TGEarlyInitPlugin;
import app.tuxguitar.util.plugin.TGPluginException;

public class TGWinDarkSWTPlugin implements TGEarlyInitPlugin {

	public static final String MODULE_ID = "tuxguitar-windark-swt";
	// specific configuration parameters for Windows dark mode in SWT
	// As of SWT 4.41, description of the configuration keys used in this class is described here:
	// https://github.com/eclipse-platform/eclipse.platform.swt/blob/3e3b24b4691c4f18a7d5e22653fe28d4c47385d7/bundles/org.eclipse.swt/Eclipse%20SWT/win32/org/eclipse/swt/widgets/Display.java#L164	
	private static final String KEY_USE_DARKMODE_EXPLORER_THEME = "org.eclipse.swt.internal.win32.useDarkModeExplorerTheme";
	private static final String KEY_USE_SHELL_TITLE_COLORING = "org.eclipse.swt.internal.win32.useShellTitleColoring";
	private static final String KEY_MENUBAR_FOREGROUND_COLOR = "org.eclipse.swt.internal.win32.menuBarForegroundColor";
	private static final String KEY_MENUBAR_BACKGROUND_COLOR = "org.eclipse.swt.internal.win32.menuBarBackgroundColor";
	private static final String KEY_MENUBAR_BORDER_COLOR = "org.eclipse.swt.internal.win32.menuBarBorderColor";
	private static final String KEY_ALL_USE_WS_BORDER = "org.eclipse.swt.internal.win32.all.use_WS_BORDER";
	private static final String KEY_LABEL_DISABLED_FOREGROUND_COLOR = "org.eclipse.swt.internal.win32.Label.disabledForegroundColor";
	private static final String KEY_COMBO_USE_DARK_THEME = "org.eclipse.swt.internal.win32.Combo.useDarkTheme";
	private static final String KEY_PROGRESSBAR_USE_COLORS = "org.eclipse.swt.internal.win32.ProgressBar.useColors";
	// colors for Windows dark mode
	private Map<String, UIColorModel> colorMap;

	private static final String WIN_DARK_INPUT_BACKGROUND = "input.background";
	private static final String WIN_DARK_INPUT_FOREGROUND = "input.foreground";
	private static final String WIN_DARK_DISABLED_FOREGROUND = "disabled.foreground";
	private static final String WIN_DARK_WIDGET_BACKGROUND = "widget.background";
	private static final String WIN_DARK_WIDGET_FOREGROUND = "widget.foreground";
	private static final String WIN_DARK_WIDGET_LIGHT_BACKGROUND = "widget.light.background";
	private static final String WIN_DARK_WIDGET_LIGHT_FOREGROUND = "widget.light.foreground";
	private static final String WIN_DARK_WIDGET_HIGHLIGHT_BACKGROUND = "widget.highlight.background";
	private static final String WIN_DARK_WIDGET_HIGHLIGHT_FOREGROUND = "widget.highlight.foreground";
	private static final String WIN_DARK_WIDGET_SELECTED_BACKGROUND = "widget.selected.background";
	private static final String WIN_DARK_INPUT_SELECTED_BACKGROUND = "input.selected.background";
	private static final String WIN_DARK_INPUT_SELECTED_FOREGROUND = "input.selected.foreground";
	private static final String WIN_DARK_TAB_BACKGROUND = "tab.background";
	private static final String WIN_DARK_TAB_FOREGROUND = "tab.foreground";
	private static final String WIN_DARK_TAB_SELECTED_BACKGROUND = "tab.selected.background";
	private static final String WIN_DARK_TAB_SELECTED_FOREGROUND = "tab.selected.foreground";
	private static final String WIN_DARK_TAB_BORDER = "tab.border";
	private static final String WIN_DARK_TAB_ACCENT = "tab.accent";
	private static final String WIN_DARK_TAB_BODY_BACKGROUND = "tab.body.background";
	private static final String WIN_DARK_TITLEBAR_BACKGROUND = "titlebar.background";
	private static final String WIN_DARK_TITLEBAR_FOREGROUND = "titlebar.foreground";
	private static final String WIN_DARK_TITLEBAR_BORDER = "titlebar.border";
	private static final String WIN_DARK_SCROLLBAR_TRACK = "scrollbar.track";
	private static final String WIN_DARK_SCROLLBAR_THUMB = "scrollbar.thumb";
	private static final String WIN_DARK_SCROLLBAR_HOVER = "scrollbar.hover";
	private static final String WIN_DARK_SCROLLBAR_DRAG = "scrollbar.drag";
	private static final String WIN_DARK_MENUBAR_BACKGROUND = "menubar.background";
	private static final String WIN_DARK_MENUBAR_FOREGROUND = "menubar.foreground";
	private static final String WIN_DARK_MENUBAR_BORDER = "menubar.border";
	private static final String WIN_DARK_SIDEBAR_CARD_BACKGROUND = "sidebar.card.background";
	private static final String WIN_DARK_SIDEBAR_CARD_BORDER = "sidebar.card.border";
	private static final String WIN_DARK_TAB_INACTIVE_BACKGROUND = "tab.inactive.background";

	// Windows 11 DWMWA_* attributes for native title bar coloring
	private static final int DWMWA_BORDER_COLOR = 34;
	private static final int DWMWA_CAPTION_COLOR = 35;
	private static final int DWMWA_TEXT_COLOR = 36;

	private TGConfigManager config;
	private TGContext context;

	@Override
	public String getModuleId() {
		return MODULE_ID;
	}

	@Override
	public void earlyInit(TGContext context) throws TGPluginException {

		this.context = context;
		this.colorMap = configureDarkColors();

		Display display = ((SWTApplication) TGApplication.getInstance(context).getApplication()).getDisplay();

		if (Display.isSystemDarkTheme()) {
			configureDarkDisplay(display);
			setColorPalette(context);
			configureControlsColors();
			SWTScrollBarPanel.configureCustomScrollBars(
					true,
					this.colorMap.get(WIN_DARK_SCROLLBAR_TRACK),
					this.colorMap.get(WIN_DARK_SCROLLBAR_THUMB),
					this.colorMap.get(WIN_DARK_SCROLLBAR_HOVER),
					this.colorMap.get(WIN_DARK_SCROLLBAR_DRAG));
			SWTLegendPanel.configureCustomCard(
					true,
					this.colorMap.get(WIN_DARK_INPUT_BACKGROUND),
					this.colorMap.get(WIN_DARK_SIDEBAR_CARD_BACKGROUND),
					this.colorMap.get(WIN_DARK_SIDEBAR_CARD_BORDER),
					this.colorMap.get(WIN_DARK_WIDGET_LIGHT_FOREGROUND));
		}
	}

	// default values of configurable parameters
	private Map<String, UIColorModel> configureDarkColors() {
		TGConfigManager cfg = getConfig();
		HashMap<String, UIColorModel> map = new HashMap<String, UIColorModel>();
		addColor(cfg, map, WIN_DARK_INPUT_BACKGROUND, new UIColorModel(0x33, 0x28, 0x44));
		addColor(cfg, map, WIN_DARK_INPUT_FOREGROUND, new UIColorModel(0xEA, 0xE2, 0xEE));
		addColor(cfg, map, WIN_DARK_DISABLED_FOREGROUND, new UIColorModel(0x82, 0x71, 0x8F));
		addColor(cfg, map, WIN_DARK_WIDGET_BACKGROUND, new UIColorModel(0x35, 0x2A, 0x46));
		addColor(cfg, map, WIN_DARK_WIDGET_FOREGROUND, new UIColorModel(0xEA, 0xE2, 0xEE));
		addColor(cfg, map, WIN_DARK_WIDGET_LIGHT_BACKGROUND, new UIColorModel(0x35, 0x2A, 0x46));
		addColor(cfg, map, WIN_DARK_WIDGET_LIGHT_FOREGROUND, new UIColorModel(0xB9, 0xA7, 0xCC));
		addColor(cfg, map, WIN_DARK_WIDGET_HIGHLIGHT_BACKGROUND, new UIColorModel(0x51, 0x40, 0x64));
		addColor(cfg, map, WIN_DARK_WIDGET_HIGHLIGHT_FOREGROUND, new UIColorModel(0xEA, 0xE2, 0xEE));
		addColor(cfg, map, WIN_DARK_WIDGET_SELECTED_BACKGROUND, new UIColorModel(0x58, 0x44, 0x6D));
		addColor(cfg, map, WIN_DARK_INPUT_SELECTED_BACKGROUND, new UIColorModel(0x58, 0x44, 0x6D));
		addColor(cfg, map, WIN_DARK_INPUT_SELECTED_FOREGROUND, new UIColorModel(0xEA, 0xE2, 0xEE));
		addColor(cfg, map, WIN_DARK_TAB_BACKGROUND, new UIColorModel(0x33, 0x28, 0x44));
		addColor(cfg, map, WIN_DARK_TAB_FOREGROUND, new UIColorModel(0xB9, 0xA7, 0xCC));
		addColor(cfg, map, WIN_DARK_TAB_SELECTED_BACKGROUND, new UIColorModel(0x58, 0x44, 0x6D));
		addColor(cfg, map, WIN_DARK_TAB_SELECTED_FOREGROUND, new UIColorModel(0xEA, 0xE2, 0xEE));
		addColor(cfg, map, WIN_DARK_TAB_BORDER, new UIColorModel(0x65, 0x52, 0x77));
		addColor(cfg, map, WIN_DARK_TAB_ACCENT, new UIColorModel(0xC5, 0x86, 0xFF));
		addColor(cfg, map, WIN_DARK_TAB_BODY_BACKGROUND, new UIColorModel(0x3B, 0x2F, 0x4E));
		addColor(cfg, map, WIN_DARK_TITLEBAR_BACKGROUND, new UIColorModel(0x30, 0x26, 0x3F));
		addColor(cfg, map, WIN_DARK_TITLEBAR_FOREGROUND, new UIColorModel(0xEA, 0xE2, 0xEE));
		addColor(cfg, map, WIN_DARK_TITLEBAR_BORDER, new UIColorModel(0x65, 0x52, 0x77));
		addColor(cfg, map, WIN_DARK_SCROLLBAR_TRACK, new UIColorModel(0x35, 0x2A, 0x46));
		addColor(cfg, map, WIN_DARK_SCROLLBAR_THUMB, new UIColorModel(0x77, 0x63, 0x8E));
		addColor(cfg, map, WIN_DARK_SCROLLBAR_HOVER, new UIColorModel(0x9C, 0x83, 0xB6));
		addColor(cfg, map, WIN_DARK_SCROLLBAR_DRAG, new UIColorModel(0xB6, 0x9A, 0xD4));
		addColor(cfg, map, WIN_DARK_MENUBAR_BACKGROUND, new UIColorModel(0x30, 0x26, 0x3F));
		addColor(cfg, map, WIN_DARK_MENUBAR_FOREGROUND, new UIColorModel(0xCB, 0xBB, 0xDD));
		addColor(cfg, map, WIN_DARK_MENUBAR_BORDER, new UIColorModel(0x44, 0x35, 0x58));
		addColor(cfg, map, WIN_DARK_SIDEBAR_CARD_BACKGROUND, new UIColorModel(0x39, 0x2D, 0x4C));
		addColor(cfg, map, WIN_DARK_SIDEBAR_CARD_BORDER, new UIColorModel(0x56, 0x44, 0x6A));
		addColor(cfg, map, WIN_DARK_TAB_INACTIVE_BACKGROUND, new UIColorModel(0x3A, 0x2E, 0x4D));

		return map;
	}

	private void addColor(TGConfigManager cfg, Map<String, UIColorModel> map, String key, UIColorModel defaultValue) {
		map.put(key, getColorModelConfigValue(cfg, key, defaultValue));
	}

	@Override
	public void connect(TGContext context) throws TGPluginException {
		// do nothing, everything is set up at early init
	}

	@Override
	public void disconnect(TGContext context) throws TGPluginException {
		// nothing to do
	}

	// As of SWT 4.41, SWT documentation explicitly states that Color instances do not need to be disposed
	// so it's OK to just create a new instance when needed.
	// https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.isv/reference/api/org/eclipse/swt/graphics/Color.html
	private Color toColor(UIColorModel colorModel) {
		return new Color(colorModel.getRed(), colorModel.getGreen(), colorModel.getBlue());
	}

	private void configureDarkDisplay(Display display) {
		display.setData(KEY_USE_DARKMODE_EXPLORER_THEME, Boolean.TRUE);
		display.setData(KEY_USE_SHELL_TITLE_COLORING, Boolean.TRUE);
		display.setData(KEY_MENUBAR_FOREGROUND_COLOR, toColor(this.colorMap.get(WIN_DARK_MENUBAR_FOREGROUND)));
		display.setData(KEY_MENUBAR_BACKGROUND_COLOR, toColor(this.colorMap.get(WIN_DARK_MENUBAR_BACKGROUND)));
		display.setData(KEY_MENUBAR_BORDER_COLOR, toColor(this.colorMap.get(WIN_DARK_MENUBAR_BORDER)));
		display.setData(KEY_ALL_USE_WS_BORDER, Boolean.TRUE);
		display.setData(KEY_LABEL_DISABLED_FOREGROUND_COLOR, toColor(this.colorMap.get(WIN_DARK_DISABLED_FOREGROUND)));
		display.setData(KEY_COMBO_USE_DARK_THEME, Boolean.TRUE);
		display.setData(KEY_PROGRESSBAR_USE_COLORS, Boolean.TRUE);

		Listener shellTitleListener = new Listener() {
			@Override
			public void handleEvent(Event event) {
				if (event.widget instanceof Shell) {
					TGWinDarkSWTPlugin.this.applyShellTitleBarColors((Shell) event.widget);
				}
			}
		};
		display.addFilter(SWT.Show, shellTitleListener);
		display.addFilter(SWT.Activate, shellTitleListener);
	}

	private void applyShellTitleBarColors(Shell shell) {
		if (shell == null || shell.isDisposed()) {
			return;
		}
		try {
			Class<?> osClass = Class.forName("org.eclipse.swt.internal.win32.OS");
			Method dwmMethod = osClass.getMethod("DwmSetWindowAttribute", long.class, int.class, int[].class, int.class);
			long hwnd = shell.handle;
			dwmMethod.invoke(null, hwnd, DWMWA_CAPTION_COLOR,
					new int[] { toColorRef(this.colorMap.get(WIN_DARK_TITLEBAR_BACKGROUND)) }, 4);
			dwmMethod.invoke(null, hwnd, DWMWA_TEXT_COLOR,
					new int[] { toColorRef(this.colorMap.get(WIN_DARK_TITLEBAR_FOREGROUND)) }, 4);
			dwmMethod.invoke(null, hwnd, DWMWA_BORDER_COLOR,
					new int[] { toColorRef(this.colorMap.get(WIN_DARK_TITLEBAR_BORDER)) }, 4);
		} catch (Throwable ignored) {
			// Fallback gracefully to system dark title bar on older Windows versions
		}
	}

	private int toColorRef(UIColorModel c) {
		return ((c.getBlue() & 0xFF) << 16) | ((c.getGreen() & 0xFF) << 8) | (c.getRed() & 0xFF);
	}

	private void setColorPalette(TGContext context) {
		SWTAppearance appearance = (SWTAppearance) ((SWTApplication) TGApplication.getInstance(context)
				.getApplication()).getAppearance();
		HashMap<UIColorAppearance, UIColorModel> colorMap = new HashMap<UIColorAppearance, UIColorModel>();

		colorMap.put(UIColorAppearance.WidgetBackground, this.colorMap.get(WIN_DARK_WIDGET_BACKGROUND));
		colorMap.put(UIColorAppearance.WidgetForeground, this.colorMap.get(WIN_DARK_WIDGET_FOREGROUND));
		colorMap.put(UIColorAppearance.WidgetLightBackground, this.colorMap.get(WIN_DARK_WIDGET_LIGHT_BACKGROUND));
		colorMap.put(UIColorAppearance.WidgetLightForeground, this.colorMap.get(WIN_DARK_WIDGET_LIGHT_FOREGROUND));
		colorMap.put(UIColorAppearance.WidgetHighlightBackground, this.colorMap.get(WIN_DARK_WIDGET_HIGHLIGHT_BACKGROUND));
		colorMap.put(UIColorAppearance.WidgetHighlightForeground, this.colorMap.get(WIN_DARK_WIDGET_HIGHLIGHT_FOREGROUND));
		colorMap.put(UIColorAppearance.WidgetSelectedBackground, this.colorMap.get(WIN_DARK_WIDGET_SELECTED_BACKGROUND));
		colorMap.put(UIColorAppearance.InputBackground, this.colorMap.get(WIN_DARK_INPUT_BACKGROUND));
		colorMap.put(UIColorAppearance.InputForeground, this.colorMap.get(WIN_DARK_INPUT_FOREGROUND));
		colorMap.put(UIColorAppearance.InputSelectedBackground, this.colorMap.get(WIN_DARK_INPUT_SELECTED_BACKGROUND));
		colorMap.put(UIColorAppearance.InputSelectedForeground, this.colorMap.get(WIN_DARK_INPUT_SELECTED_FOREGROUND));

		appearance.setColorMap(colorMap);
	}

	private void configureControlsColors() {
		SWTControlCustomizer customizer = new SWTControlCustomizer() {
			@Override
			public void customize(SWTControl<?> swtControl) {
				Color defaultBgColor = TGWinDarkSWTPlugin.this
						.toColor(TGWinDarkSWTPlugin.this.isInputControl(swtControl.getControl())
								? TGWinDarkSWTPlugin.this.colorMap.get(WIN_DARK_INPUT_BACKGROUND)
								: TGWinDarkSWTPlugin.this.colorMap.get(WIN_DARK_WIDGET_BACKGROUND));
				swtControl.setDefaultBgColor(defaultBgColor);
				swtControl.getControl().setBackground(defaultBgColor);

				Color defaultFgColor = TGWinDarkSWTPlugin.this
						.toColor(TGWinDarkSWTPlugin.this.isInputControl(swtControl.getControl())
								? TGWinDarkSWTPlugin.this.colorMap.get(WIN_DARK_INPUT_FOREGROUND)
								: TGWinDarkSWTPlugin.this.colorMap.get(WIN_DARK_WIDGET_FOREGROUND));
				swtControl.setDefaultFgColor(defaultFgColor);
				swtControl.getControl().setForeground(defaultFgColor);

				if (swtControl.getControl() instanceof CTabFolder) {
					TGWinDarkSWTPlugin.this.customizeTabFolder((CTabFolder) swtControl.getControl());
				} else if (swtControl.getControl() instanceof Shell) {
					TGWinDarkSWTPlugin.this.applyShellTitleBarColors((Shell) swtControl.getControl());
				}
			}
		};
		SWTControl.setControlsCustomizer(customizer);
	}

	private void customizeTabFolder(CTabFolder tabFolder) {
		Color tabBg = toColor(this.colorMap.get(WIN_DARK_TAB_BACKGROUND));
		Color tabInactiveBg = toColor(this.colorMap.get(WIN_DARK_TAB_INACTIVE_BACKGROUND));
		Color tabFg = toColor(this.colorMap.get(WIN_DARK_TAB_FOREGROUND));
		Color tabSelectedBg = toColor(this.colorMap.get(WIN_DARK_TAB_SELECTED_BACKGROUND));
		Color tabSelectedFg = toColor(this.colorMap.get(WIN_DARK_TAB_SELECTED_FOREGROUND));
		Color tabBorder = toColor(this.colorMap.get(WIN_DARK_TAB_BORDER));
		Color tabAccent = toColor(this.colorMap.get(WIN_DARK_TAB_ACCENT));
		Color tabBodyBg = toColor(this.colorMap.get(WIN_DARK_TAB_BODY_BACKGROUND));

		tabFolder.setSimple(true);
		tabFolder.setBorderVisible(false);
		tabFolder.setHighlightEnabled(false);
		tabFolder.setTabHeight(32);
		tabFolder.setBackground(tabBg);
		tabFolder.setForeground(tabFg);
		tabFolder.setSelectionBackground(tabSelectedBg);
		tabFolder.setSelectionForeground(tabSelectedFg);
		tabFolder.setRenderer(new DarkTabFolderRenderer(tabFolder, tabBg, tabInactiveBg, tabSelectedBg, tabBorder, tabAccent, tabBodyBg));
	}

	private static class DarkTabFolderRenderer extends CTabFolderRenderer {
		private final Color tabBg;
		private final Color inactiveBg;
		private final Color selectedBg;
		private final Color borderColor;
		private final Color accentColor;
		private final Color bodyBg;

		DarkTabFolderRenderer(CTabFolder parent, Color tabBg, Color inactiveBg, Color selectedBg,
				Color borderColor, Color accentColor, Color bodyBg) {
			super(parent);
			this.tabBg = tabBg;
			this.inactiveBg = inactiveBg;
			this.selectedBg = selectedBg;
			this.borderColor = borderColor;
			this.accentColor = accentColor;
			this.bodyBg = bodyBg;
		}

		@Override
		protected void draw(int part, int state, Rectangle bounds, GC gc) {
			if (part == PART_BORDER) {
				return;
			}
			if (part == PART_BODY) {
				gc.setBackground(this.bodyBg);
				gc.fillRectangle(bounds);
				return;
			}
			if (part == PART_HEADER) {
				gc.setBackground(this.tabBg);
				gc.fillRectangle(bounds);
				gc.setForeground(this.borderColor);
				int bottomY = bounds.y + bounds.height - 1;
				gc.drawLine(bounds.x, bottomY, bounds.x + bounds.width - 1, bottomY);
				return;
			}
			if (part >= 0 && bounds.width > 6 && bounds.height > 6) {
				// Paint 4px gap + 6px top-rounded tab shape behind SWT text & close button
				int gapL = 2;
				int gapR = 2;
				int topPad = 3;
				int tx = bounds.x + gapL;
				int ty = bounds.y + topPad;
				int tw = Math.max(4, bounds.width - gapL - gapR);
				int th = Math.max(4, bounds.height - topPad);
				boolean selected = (state & SWT.SELECTED) != 0;

				gc.setBackground(this.tabBg);
				gc.fillRectangle(bounds);

				gc.setAntialias(SWT.ON);
				gc.setBackground(selected ? this.selectedBg : this.inactiveBg);
				gc.fillRoundRectangle(tx, ty, tw, th + 6, 12, 12);

				// Let SWT draw tab text and close button inside bounds
				Rectangle inner = new Rectangle(bounds.x, bounds.y + 1, bounds.width, bounds.height - 1);
				super.draw(part, state, inner, gc);

				// Cleanly mask any outer rectangular border lines left by SWT super.draw
				gc.setAntialias(SWT.OFF);
				gc.setBackground(this.tabBg);
				gc.fillRectangle(bounds.x, bounds.y, bounds.width, topPad);
				gc.fillRectangle(bounds.x, bounds.y, gapL, bounds.height);
				gc.fillRectangle(bounds.x + bounds.width - gapR, bounds.y, gapR, bounds.height);

				// Re-stroke top 6px rounded corners cleanly with tabBg outer mask + subtle border
				gc.setAntialias(SWT.ON);
				if (selected) {
					gc.setForeground(this.borderColor);
					gc.drawRoundRectangle(tx, ty, tw - 1, th + 6, 12, 12);
					// 2px purple bottom accent bar
					gc.setAntialias(SWT.OFF);
					gc.setBackground(this.accentColor);
					gc.fillRectangle(tx, bounds.y + bounds.height - 2, tw, 2);
				} else {
					gc.setAntialias(SWT.OFF);
					gc.setForeground(this.borderColor);
					gc.drawLine(bounds.x, bounds.y + bounds.height - 1, bounds.x + bounds.width - 1, bounds.y + bounds.height - 1);
				}
				return;
			}
			super.draw(part, state, bounds, gc);
		}
	}

	private boolean isInputControl(Control control) {
		return (control instanceof Text || control instanceof StyledText || control instanceof Combo
				|| control instanceof CCombo || control instanceof List || control instanceof Table
				|| control instanceof Tree || control instanceof Spinner || control instanceof DateTime);
	}

	private TGConfigManager getConfig() {
		if (this.config == null) {
			this.config = new TGConfigManager(this.context, MODULE_ID);
		}
		return this.config;
	}

	private UIColorModel getColorModelConfigValue(TGConfigManager cfg, String key, UIColorModel defaultValue) {
		String value = cfg.getStringValue(key);
		if (value == null) {
			return defaultValue;
		}
		value = TGExpressionResolver.getInstance(context).resolve(value);
		String[] values = value.trim().split(",");
		if (values != null && values.length == 3) {
			try {
				int red = Integer.parseInt(values[0].trim());
				int green = Integer.parseInt(values[1].trim());
				int blue = Integer.parseInt(values[2].trim());

				return new UIColorModel(red, green, blue);
			} catch (NumberFormatException e) {
				e.printStackTrace();
			}
		}
		return defaultValue;
	}
}
