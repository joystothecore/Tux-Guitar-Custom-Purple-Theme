package app.tuxguitar.ui.swt.widget;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;

import app.tuxguitar.ui.resource.UIColor;
import app.tuxguitar.ui.resource.UIColorModel;
import app.tuxguitar.ui.resource.UIRectangle;
import app.tuxguitar.ui.resource.UISize;
import app.tuxguitar.ui.swt.util.SWTBackgroundPainter;
import app.tuxguitar.ui.widget.UIScrollBar;
import app.tuxguitar.ui.widget.UIScrollBarPanel;

public class SWTScrollBarPanel extends SWTLayoutContainer<Composite> implements UIScrollBarPanel {

	private static boolean customScrollBarsEnabled = false;
	private static UIColorModel customTrackColor = new UIColorModel(0x35, 0x2A, 0x46);
	private static UIColorModel customThumbColor = new UIColorModel(0x77, 0x63, 0x8E);
	private static UIColorModel customHoverColor = new UIColorModel(0x9C, 0x83, 0xB6);
	private static UIColorModel customDragColor = new UIColorModel(0xB6, 0x9A, 0xD4);

	private final boolean useCustomScrollBars;
	private UIScrollBar vScrollBar;
	private UIScrollBar hScrollBar;
	private Composite cornerBox;
	private SWTBackgroundPainter backgroundPainter;

	public static void configureCustomScrollBars(boolean enabled,
			UIColorModel track, UIColorModel thumb, UIColorModel hover, UIColorModel drag) {
		customScrollBarsEnabled = enabled;
		if (track != null) customTrackColor = track;
		if (thumb != null) customThumbColor = thumb;
		if (hover != null) customHoverColor = hover;
		if (drag != null) customDragColor = drag;
	}

	public SWTScrollBarPanel(SWTContainer<? extends Composite> parent, boolean vScroll, boolean hScroll, boolean bordered) {
		super(new Composite(parent.getControl(), computeStyle(vScroll, hScroll, bordered)), parent);
		this.useCustomScrollBars = customScrollBarsEnabled;

		if (this.useCustomScrollBars) {
			if (vScroll) {
				this.vScrollBar = new SWTCustomScrollBar(this.getControl(), true,
						customTrackColor, customThumbColor, customHoverColor, customDragColor);
			}
			if (hScroll) {
				this.hScrollBar = new SWTCustomScrollBar(this.getControl(), false,
						customTrackColor, customThumbColor, customHoverColor, customDragColor);
			}
			if (vScroll && hScroll) {
				this.cornerBox = new Composite(this.getControl(), SWT.NONE);
				this.cornerBox.setBackground(new Color(customTrackColor.getRed(), customTrackColor.getGreen(), customTrackColor.getBlue()));
			}
			this.getControl().addListener(SWT.MouseWheel, new Listener() {
				@Override
				public void handleEvent(Event event) {
					if ((event.stateMask & SWT.SHIFT) != 0 && hScrollBar instanceof SWTCustomScrollBar) {
						((SWTCustomScrollBar) hScrollBar).scrollByWheel(event.count);
					} else if (vScrollBar instanceof SWTCustomScrollBar) {
						((SWTCustomScrollBar) vScrollBar).scrollByWheel(event.count);
					}
				}
			});
		} else {
			this.vScrollBar = (vScroll ? new SWTScrollBar(this.getControl().getVerticalBar()) : null);
			this.hScrollBar = (hScroll ? new SWTScrollBar(this.getControl().getHorizontalBar()) : null);
		}
		this.backgroundPainter = new SWTBackgroundPainter(this);
	}

	private static int computeStyle(boolean vScroll, boolean hScroll, boolean bordered) {
		if (customScrollBarsEnabled) {
			return (bordered ? SWT.BORDER : SWT.NONE);
		}
		return (vScroll ? SWT.V_SCROLL : 0) | (hScroll ? SWT.H_SCROLL : 0) | (bordered ? SWT.BORDER : 0);
	}

	public UIScrollBar getVScroll() {
		return this.vScrollBar;
	}

	public UIScrollBar getHScroll() {
		return this.hScrollBar;
	}

	@Override
	public UIRectangle getChildArea() {
		UIRectangle area = super.getChildArea();
		if (this.useCustomScrollBars) {
			float w = area.getWidth();
			float h = area.getHeight();
			if (this.vScrollBar != null && this.vScrollBar.isVisible()) {
				w = Math.max(0f, w - SWTCustomScrollBar.THICKNESS);
			}
			if (this.hScrollBar != null && this.hScrollBar.isVisible()) {
				h = Math.max(0f, h - SWTCustomScrollBar.THICKNESS);
			}
			area.getSize().setWidth(w);
			area.getSize().setHeight(h);
		}
		return area;
	}

	@Override
	public void computePackedSize(Float fixedWidth, Float fixedHeight) {
		super.computePackedSize(fixedWidth, fixedHeight);
		if (this.useCustomScrollBars) {
			UISize packed = this.getPackedSize();
			if (fixedWidth == null && this.vScrollBar != null && this.vScrollBar.isVisible()) {
				packed.setWidth(packed.getWidth() + SWTCustomScrollBar.THICKNESS);
			}
			if (fixedHeight == null && this.hScrollBar != null && this.hScrollBar.isVisible()) {
				packed.setHeight(packed.getHeight() + SWTCustomScrollBar.THICKNESS);
			}
			this.setPackedSize(packed);
		}
	}

	@Override
	public void setBounds(UIRectangle bounds) {
		super.setBounds(bounds);
		if (this.useCustomScrollBars) {
			this.layoutCustomScrollBars();
		}
	}

	private void layoutCustomScrollBars() {
		Rectangle client = this.getControl().getClientArea();
		boolean showV = (this.vScrollBar instanceof SWTCustomScrollBar && this.vScrollBar.isVisible());
		boolean showH = (this.hScrollBar instanceof SWTCustomScrollBar && this.hScrollBar.isVisible());
		int t = SWTCustomScrollBar.THICKNESS;
		int vW = showV ? t : 0;
		int hH = showH ? t : 0;

		if (showV) {
			((SWTCustomScrollBar) this.vScrollBar).getControl().setBounds(
					client.x + Math.max(0, client.width - t),
					client.y,
					t,
					Math.max(0, client.height - hH));
			((SWTCustomScrollBar) this.vScrollBar).getControl().moveAbove(null);
		}
		if (showH) {
			((SWTCustomScrollBar) this.hScrollBar).getControl().setBounds(
					client.x,
					client.y + Math.max(0, client.height - t),
					Math.max(0, client.width - vW),
					t);
			((SWTCustomScrollBar) this.hScrollBar).getControl().moveAbove(null);
		}
		if (this.cornerBox != null && !this.cornerBox.isDisposed()) {
			if (showV && showH) {
				this.cornerBox.setVisible(true);
				this.cornerBox.setBounds(
						client.x + Math.max(0, client.width - t),
						client.y + Math.max(0, client.height - t),
						t,
						t);
				this.cornerBox.moveAbove(null);
			} else {
				this.cornerBox.setVisible(false);
			}
		}
	}

	public void setBgColor(UIColor color) {
		super.setBgColor(color);

		this.backgroundPainter.update();
	}
}
