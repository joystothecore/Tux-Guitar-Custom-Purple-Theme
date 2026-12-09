package app.tuxguitar.app.view.component.table;

/**
 * Shared coordinate system for the DAW-style track measure matrix.
 * Ensures headers, measure cells, hit-testing, selection, playhead, and horizontal scrolling
 * stay strictly aligned across short and long (200+ measure) scores with zero cumulative drift.
 */
public final class TGTableMeasureLayout {

	public static final int GROUP_SIZE = 4;
	public static final float CELL_RADIUS = 2f;
	public static final float NORMAL_GAP = 1.2f;
	public static final float GROUP_GAP = 6.0f;
	public static final float EXTRA_GROUP_GAP = GROUP_GAP - NORMAL_GAP; // 4.8f

	private TGTableMeasureLayout() {
	}

	public static float getCellWidth(float rowHeight) {
		return Math.max(8f, rowHeight - NORMAL_GAP);
	}

	public static double getMeasureStep(float rowHeight) {
		return getCellWidth(rowHeight) + NORMAL_GAP;
	}

	public static double getGroupPitch(float rowHeight) {
		return GROUP_SIZE * getMeasureStep(rowHeight) + EXTRA_GROUP_GAP;
	}

	/**
	 * Returns the exact content-space X coordinate of the left edge of the 0-based measure cell.
	 * Always anchored to absolute measure index (independent of scroll position).
	 */
	public static float getMeasureX(int measureIndex, float rowHeight) {
		if (measureIndex <= 0) {
			return 0f;
		}
		int groupsBefore = measureIndex / GROUP_SIZE;
		return (float) (measureIndex * getMeasureStep(rowHeight) + groupsBefore * EXTRA_GROUP_GAP);
	}

	/**
	 * Returns the exact content-space X coordinate of the 1px vertical separator centered
	 * inside the 6px gap immediately following a completed 4-measure group (measureIndex = 3, 7, 11, ...).
	 */
	public static float getGroupSeparatorX(int measureIndex, float rowHeight) {
		return getMeasureX(measureIndex, rowHeight) + getCellWidth(rowHeight) + (GROUP_GAP * 0.5f);
	}

	/**
	 * Returns the total content width for {@code measureCount} measures.
	 */
	public static float getTotalWidth(int measureCount, float rowHeight) {
		if (measureCount <= 0) {
			return 0f;
		}
		return getMeasureX(measureCount - 1, rowHeight) + getCellWidth(rowHeight) + NORMAL_GAP;
	}

	/**
	 * Inverse O(1) hit-test mapping content-space X (i.e. {@code screenX + scrollX})
	 * to a 0-based measure index, or -1 if outside {@code [0, measureCount)}.
	 */
	public static int getMeasureIndexAt(float contentX, int measureCount, float rowHeight) {
		if (measureCount <= 0 || contentX < 0f) {
			return -1;
		}
		double pitch = getGroupPitch(rowHeight);
		double step = getMeasureStep(rowHeight);
		int group = (int) Math.floor(contentX / pitch);
		double inGroupX = contentX - group * pitch;
		int inGroupIdx = (int) Math.floor(inGroupX / step);
		if (inGroupIdx >= GROUP_SIZE) {
			inGroupIdx = GROUP_SIZE - 1;
		}
		int index = group * GROUP_SIZE + inGroupIdx;
		if (index < 0 || index >= measureCount) {
			return -1;
		}
		return index;
	}
}
