package app.tuxguitar.ui.swt.widget;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.PaintEvent;
import org.eclipse.swt.events.PaintListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;

import app.tuxguitar.ui.resource.UIColorModel;
import app.tuxguitar.ui.resource.UIRectangle;
import app.tuxguitar.ui.resource.UISize;
import app.tuxguitar.ui.widget.UILegendPanel;

public class SWTLegendPanel extends SWTLayoutContainer<Composite> implements UILegendPanel {

	private static boolean customCardEnabled = false;
	private static UIColorModel cardBgModel = new UIColorModel(0x39, 0x2D, 0x4C);
	private static UIColorModel cardBorderModel = new UIColorModel(0x56, 0x44, 0x6A);
	private static UIColorModel cardHeaderFgModel = new UIColorModel(0xB9, 0xA7, 0xCC);
	private static UIColorModel outerBgModel = new UIColorModel(0x33, 0x28, 0x44);

	private static final int CARD_RADIUS = 8;
	private static final int PAD_X = 7;
	private static final int PAD_BOTTOM = 6;
	private static final int HEADER_HEIGHT = 20;

	private final boolean useCustomCard;
	private String cardTitle = "";

	public static void configureCustomCard(boolean enabled,
			UIColorModel outerBg, UIColorModel cardBg, UIColorModel cardBorder, UIColorModel headerFg) {
		customCardEnabled = enabled;
		if (outerBg != null) outerBgModel = outerBg;
		if (cardBg != null) cardBgModel = cardBg;
		if (cardBorder != null) cardBorderModel = cardBorder;
		if (headerFg != null) cardHeaderFgModel = headerFg;
	}

	public static boolean isCustomCardEnabled() {
		return customCardEnabled;
	}

	public SWTLegendPanel(SWTContainer<? extends Composite> parent) {
		super(createNativeControl(parent), parent);
		this.useCustomCard = customCardEnabled;
		if (this.useCustomCard) {
			Composite c = this.getControl();
			c.setBackground(new Color(outerBgModel.getRed(), outerBgModel.getGreen(), outerBgModel.getBlue()));
			c.addPaintListener(new PaintListener() {
				@Override
				public void paintControl(PaintEvent e) {
					paintRoundedCard(e.gc);
				}
			});
		}
	}

	private static Composite createNativeControl(SWTContainer<? extends Composite> parent) {
		if (customCardEnabled) {
			return new Composite(parent.getControl(), SWT.DOUBLE_BUFFERED);
		}
		return new Group(parent.getControl(), SWT.SHADOW_ETCHED_IN);
	}

	private void paintRoundedCard(GC gc) {
		Point sz = this.getControl().getSize();
		if (sz.x <= 2 || sz.y <= 2) {
			return;
		}
		Color outerBg = new Color(outerBgModel.getRed(), outerBgModel.getGreen(), outerBgModel.getBlue());
		Color fill = new Color(cardBgModel.getRed(), cardBgModel.getGreen(), cardBgModel.getBlue());
		Color border = new Color(cardBorderModel.getRed(), cardBorderModel.getGreen(), cardBorderModel.getBlue());
		Color headerFg = new Color(cardHeaderFgModel.getRed(), cardHeaderFgModel.getGreen(), cardHeaderFgModel.getBlue());

		gc.setBackground(outerBg);
		gc.fillRectangle(0, 0, sz.x, sz.y);

		gc.setAntialias(SWT.ON);
		int arc = CARD_RADIUS * 2;
		gc.setBackground(fill);
		gc.fillRoundRectangle(1, 2, sz.x - 2, sz.y - 4, arc, arc);

		gc.setForeground(border);
		gc.setLineWidth(1);
		gc.drawRoundRectangle(1, 2, sz.x - 3, sz.y - 5, arc, arc);

		if (this.cardTitle != null && !this.cardTitle.isEmpty()) {
			gc.setForeground(headerFg);
			gc.drawText(this.cardTitle, PAD_X + 2, 5, true);
		}
	}

	@Override
	public UIRectangle getChildArea() {
		UIRectangle area = super.getChildArea();
		if (this.useCustomCard) {
			float x = area.getX() + PAD_X;
			float y = area.getY() + HEADER_HEIGHT;
			float w = Math.max(0f, area.getWidth() - PAD_X * 2f);
			float h = Math.max(0f, area.getHeight() - HEADER_HEIGHT - PAD_BOTTOM);
			return new UIRectangle(x, y, w, h);
		}
		return area;
	}

	@Override
	public void computePackedSize(Float fixedWidth, Float fixedHeight) {
		super.computePackedSize(fixedWidth, fixedHeight);
		if (this.useCustomCard) {
			UISize packed = this.getPackedSize();
			if (fixedWidth == null) {
				packed.setWidth(packed.getWidth() + PAD_X * 2f);
			}
			if (fixedHeight == null) {
				packed.setHeight(packed.getHeight() + HEADER_HEIGHT + PAD_BOTTOM + 2f);
			}
			this.setPackedSize(packed);
		}
	}

	public String getText() {
		if (this.useCustomCard) {
			return this.cardTitle;
		}
		return ((Group) this.getControl()).getText();
	}

	public void setText(String text) {
		if (this.useCustomCard) {
			this.cardTitle = (text != null ? text : "");
			if (!this.getControl().isDisposed()) {
				this.getControl().redraw();
			}
		} else {
			((Group) this.getControl()).setText(text);
		}
	}
}
