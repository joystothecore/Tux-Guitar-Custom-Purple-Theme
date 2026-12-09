package app.tuxguitar.app.view.component.table;

import app.tuxguitar.app.TuxGuitar;
import app.tuxguitar.graphics.control.TGLayout;
import app.tuxguitar.graphics.control.TGMeasureImpl;
import app.tuxguitar.song.models.TGTrack;
import app.tuxguitar.ui.resource.UIColor;
import app.tuxguitar.ui.resource.UIColorModel;
import app.tuxguitar.ui.resource.UIPainter;
import app.tuxguitar.util.TGBeatRange;

public class TGTableCanvasPainter {

	private TGTableViewer viewer;
	private TGTrack track;
	private static final int SELECTION_ALPHA = 110;
	private static final float CELL_PAD_Y = 2f;

	// Approved Muted Pastel anchor palette ordered by hue angle (degrees 0..360)
	private static final double[] ANCHOR_HUES = { 18.0, 42.0, 97.0, 170.0, 204.0, 265.0, 332.0, 355.0 };
	private static final int[][] ANCHOR_RGB = {
		{ 0xD4, 0xA1, 0x8B }, // Rhythm Guitar (#D4A18B)
		{ 0xD8, 0xC1, 0x8A }, // Bass (#D8C18A)
		{ 0x9C, 0xB6, 0x8C }, // Strings (#9CB68C)
		{ 0x80, 0xB9, 0xAF }, // Piano (#80B9AF)
		{ 0x85, 0xAF, 0xCC }, // Drums (#85AFCC)
		{ 0xAB, 0x91, 0xCF }, // Synth (#AB91CF)
		{ 0xCB, 0x8A, 0xA8 }, // Vocal (#CB8AA8)
		{ 0xCB, 0x8C, 0x91 }, // Lead Guitar (#CB8C91)
	};

	public TGTableCanvasPainter(TGTableViewer viewer, TGTrack track) {
		this.viewer = viewer;
		this.track = track;
	}

	/**
	 * Render-time Muted Pastel harmonization. Preserves original song track color data untouched
	 * while mapping each track's hue into the approved Muted Pastel palette for visual cohesion.
	 */
	public static UIColorModel harmonizeToMutedPastel(int r, int g, int b) {
		float rf = r / 255f;
		float gf = g / 255f;
		float bf = b / 255f;
		float max = Math.max(rf, Math.max(gf, bf));
		float min = Math.min(rf, Math.min(gf, bf));
		float delta = max - min;

		// Low-saturation / grayscale track colors map to a calm muted lavender-gray
		if (delta < 0.08f) {
			return new UIColorModel(0xA7, 0x9B, 0xB8);
		}

		double hue;
		if (max == rf) {
			hue = 60.0 * (((gf - bf) / delta) % 6.0);
		} else if (max == gf) {
			hue = 60.0 * (((bf - rf) / delta) + 2.0);
		} else {
			hue = 60.0 * (((rf - gf) / delta) + 4.0);
		}
		if (hue < 0.0) {
			hue += 360.0;
		}

		int n = ANCHOR_HUES.length;
		int idx1 = n - 1;
		int idx2 = 0;
		double h1 = ANCHOR_HUES[n - 1];
		double h2 = ANCHOR_HUES[0] + 360.0;
		double hQuery = (hue < ANCHOR_HUES[0]) ? (hue + 360.0) : hue;

		for (int i = 0; i < n - 1; i++) {
			if (hue >= ANCHOR_HUES[i] && hue <= ANCHOR_HUES[i + 1]) {
				idx1 = i;
				idx2 = i + 1;
				h1 = ANCHOR_HUES[i];
				h2 = ANCHOR_HUES[i + 1];
				hQuery = hue;
				break;
			}
		}

		double f = (h2 > h1) ? Math.max(0.0, Math.min(1.0, (hQuery - h1) / (h2 - h1))) : 0.0;
		int hr = (int) Math.round(ANCHOR_RGB[idx1][0] + (ANCHOR_RGB[idx2][0] - ANCHOR_RGB[idx1][0]) * f);
		int hg = (int) Math.round(ANCHOR_RGB[idx1][1] + (ANCHOR_RGB[idx2][1] - ANCHOR_RGB[idx1][1]) * f);
		int hb = (int) Math.round(ANCHOR_RGB[idx1][2] + (ANCHOR_RGB[idx2][2] - ANCHOR_RGB[idx1][2]) * f);
		return new UIColorModel(hr, hg, hb);
	}

	protected void paintTrack(TGTableRow row, UIPainter painter) {
		int scrollX = this.viewer.getHScrollSelection();
		int y = 0;
		float rowHeight = this.viewer.getTable().getRowHeight();
		float width = row.getPainter().getBounds().getWidth();
		boolean playing = TuxGuitar.getInstance().getPlayer().isRunning();

		TGTableColorModel cm = this.viewer.getColorModel();
		UIColor colorBackground = cm.getColor(TGTableColorModel.CELL_BACKGROUND);
		UIColor colorRestFill = cm.getColor(TGTableColorModel.CELL_REST_MEASURE);
		UIColor colorSeparator = cm.getColor(TGTableColorModel.MEASURE_SEPARATOR);

		painter.setLineWidth(UIPainter.THINNEST_LINE_WIDTH);
		painter.setBackground(colorBackground);
		painter.initPath(UIPainter.PATH_FILL);
		painter.setAntialias(false);
		painter.addRectangle(0, y, width, rowHeight);
		painter.closePath();

		UIColorModel pastel = harmonizeToMutedPastel(
				this.track.getColor().getR(),
				this.track.getColor().getG(),
				this.track.getColor().getB());
		UIColor trackColor = this.viewer.getUIFactory().createColor(pastel);

		TGLayout layout = viewer.getEditor().getTablature().getViewLayout();
		TGBeatRange beatRange = viewer.getEditor().getTablature().getSelector().getBeatRange();

		float cellW = TGTableMeasureLayout.getCellWidth(rowHeight);
		float cellH = Math.max(4f, rowHeight - CELL_PAD_Y * 2f);
		float radius = Math.min(TGTableMeasureLayout.CELL_RADIUS, Math.min(cellW, cellH) / 2f);

		int count = this.track.countMeasures();
		int startIdx = Math.max(0, TGTableMeasureLayout.getMeasureIndexAt(scrollX, count, rowHeight) - 1);

		for (int j = startIdx; j < count; j++) {
			float cx = TGTableMeasureLayout.getMeasureX(j, rowHeight) - scrollX;
			if (cx > width) {
				break;
			}
			if (cx + cellW + TGTableMeasureLayout.GROUP_GAP < 0) {
				continue;
			}

			TGMeasureImpl measure = (TGMeasureImpl) this.track.getMeasure(j);
			boolean rest = isRestMeasure(measure);
			float cy = y + CELL_PAD_Y;

			// Played and rest measures share identical geometry, 2px radius, and no border
			UIColor cellFill = rest ? colorRestFill : trackColor;
			painter.setAntialias(true);
			painter.setBackground(cellFill);
			painter.initPath(UIPainter.PATH_FILL);
			painter.addRoundedRectangle(cx, cy, cellW, cellH, radius);
			painter.closePath();

			// Drag-selected measure highlight
			if (beatRange.containsMeasure(measure)) {
				painter.setBackground(layout.getResources().getSelectionColor());
				painter.setAlpha(SELECTION_ALPHA);
				painter.initPath(UIPainter.PATH_FILL);
				painter.addRoundedRectangle(cx, cy, cellW, cellH, radius);
				painter.closePath();
				painter.setAlpha(255);
				painter.setForeground(layout.getResources().getSelectionBorderColor());
				painter.setLineWidth(1.5f);
				painter.initPath(UIPainter.PATH_DRAW);
				painter.addRoundedRectangle(cx + 0.5f, cy + 0.5f, cellW - 1f, cellH - 1f, Math.max(1f, radius - 0.5f));
				painter.closePath();
			}

			// Caret / active playing measure indicator
			boolean hasCaret = TuxGuitar.getInstance().getTablatureEditor().getTablature().getCaret().getMeasure().equals(measure);
			if ((playing && measure.isPlaying(layout)) || (!playing && hasCaret)) {
				float dotSize = Math.max(5f, Math.min(8f, cellH - 8f));
				float dx = cx + (cellW - dotSize) / 2f;
				float dy = cy + (cellH - dotSize) / 2f;
				painter.setBackground(getCaretColor(cellFill));
				painter.initPath(UIPainter.PATH_FILL);
				painter.addRoundedRectangle(dx, dy, dotSize, dotSize, 2f);
				painter.closePath();
			}

			// 1px #9A88AF separator centered in the 6px gap ONLY after measures 4, 8, 12, 16...
			if (((j + 1) % TGTableMeasureLayout.GROUP_SIZE == 0) && (j + 1 < count)) {
				float sepX = Math.round(TGTableMeasureLayout.getGroupSeparatorX(j, rowHeight) - scrollX) + 0.5f;
				painter.setAntialias(false);
				painter.setForeground(colorSeparator);
				painter.setLineWidth(1f);
				painter.initPath(UIPainter.PATH_DRAW);
				painter.moveTo(sepX, y + 1f);
				painter.lineTo(sepX, y + rowHeight - 1f);
				painter.closePath();
			}
		}

		trackColor.dispose();
	}

	private UIColor getCaretColor(UIColor backgroundColor) {
		int brightness = backgroundColor.getRed() + backgroundColor.getGreen() + backgroundColor.getBlue();
		int index = (brightness > 3 * 0x70 ? TGTableColorModel.CARET_DARK : TGTableColorModel.CARET_LIGHT);
		return viewer.getColorModel().getColor(index);
	}

	private boolean isRestMeasure(TGMeasureImpl measure) {
		int beatCount = measure.countBeats();
		for (int i = 0; i < beatCount; i++) {
			if (!measure.getBeat(i).isRestBeat()) {
				return false;
			}
		}
		return true;
	}
}
