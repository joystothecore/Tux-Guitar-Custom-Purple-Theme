package app.tuxguitar.ui.swt.widget;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.MouseMoveListener;
import org.eclipse.swt.events.MouseTrackAdapter;
import org.eclipse.swt.events.PaintEvent;
import org.eclipse.swt.events.PaintListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;

import app.tuxguitar.ui.event.UISelectionEvent;
import app.tuxguitar.ui.event.UISelectionListener;
import app.tuxguitar.ui.resource.UIColorModel;
import app.tuxguitar.ui.resource.UISize;
import app.tuxguitar.ui.widget.UIScrollBar;

public class SWTCustomScrollBar extends SWTEventReceiver<Canvas> implements UIScrollBar {

	public static final int THICKNESS = 10;
	private static final int MIN_THUMB_PX = 24;
	private static final int PADDING = 2;

	private final boolean vertical;
	private int minimum = 0;
	private int maximum = 0;
	private int thumb = 10;
	private int increment = 10;
	private int value = 0;

	private boolean hovered = false;
	private boolean dragging = false;
	private int dragOffset = 0;

	private Color trackColor;
	private Color thumbColor;
	private Color hoverColor;
	private Color dragColor;

	private final List<UISelectionListener> listeners = new ArrayList<UISelectionListener>();

	public SWTCustomScrollBar(Composite parent, boolean vertical,
			UIColorModel track, UIColorModel thumbCol, UIColorModel hover, UIColorModel drag) {
		super(new Canvas(parent, SWT.DOUBLE_BUFFERED));
		this.vertical = vertical;
		this.trackColor = new Color(track.getRed(), track.getGreen(), track.getBlue());
		this.thumbColor = new Color(thumbCol.getRed(), thumbCol.getGreen(), thumbCol.getBlue());
		this.hoverColor = new Color(hover.getRed(), hover.getGreen(), hover.getBlue());
		this.dragColor = new Color(drag.getRed(), drag.getGreen(), drag.getBlue());

		Canvas canvas = this.getControl();
		canvas.setBackground(this.trackColor);

		canvas.addPaintListener(new PaintListener() {
			@Override
			public void paintControl(PaintEvent e) {
				paintScrollBar(e.gc);
			}
		});

		canvas.addMouseTrackListener(new MouseTrackAdapter() {
			@Override
			public void mouseEnter(MouseEvent e) {
				hovered = true;
				redrawSafe();
			}

			@Override
			public void mouseExit(MouseEvent e) {
				hovered = false;
				redrawSafe();
			}
		});

		canvas.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseDown(MouseEvent e) {
				if (e.button != 1 || !isScrollable()) {
					return;
				}
				Rectangle thumbRect = computeThumbRect();
				int pos = vertical ? e.y : e.x;
				int thumbStart = vertical ? thumbRect.y : thumbRect.x;
				int thumbLen = vertical ? thumbRect.height : thumbRect.width;

				if (pos >= thumbStart && pos <= thumbStart + thumbLen) {
					dragging = true;
					dragOffset = pos - thumbStart;
				} else {
					dragging = true;
					dragOffset = thumbLen / 2;
					updateValueFromPointer(pos - dragOffset);
				}
				redrawSafe();
			}

			@Override
			public void mouseUp(MouseEvent e) {
				if (dragging) {
					dragging = false;
					redrawSafe();
				}
			}
		});

		canvas.addMouseMoveListener(new MouseMoveListener() {
			@Override
			public void mouseMove(MouseEvent e) {
				if (dragging && isScrollable()) {
					int pos = vertical ? e.y : e.x;
					updateValueFromPointer(pos - dragOffset);
				}
			}
		});
	}

	private boolean isScrollable() {
		return this.maximum > this.minimum && this.getControl().isEnabled();
	}

	private int getTrackLength() {
		Point size = this.getControl().getSize();
		return Math.max(0, (this.vertical ? size.y : size.x) - PADDING * 2);
	}

	private Rectangle computeThumbRect() {
		Point size = this.getControl().getSize();
		int trackLen = getTrackLength();
		if (trackLen <= 0 || this.maximum <= this.minimum) {
			return new Rectangle(0, 0, 0, 0);
		}
		int range = this.maximum - this.minimum;
		int total = range + Math.max(1, this.thumb);
		int thumbLen = Math.round((float) trackLen * Math.max(1, this.thumb) / (float) total);
		thumbLen = Math.max(MIN_THUMB_PX, Math.min(trackLen, thumbLen));

		int movable = Math.max(0, trackLen - thumbLen);
		float ratio = (float) (this.value - this.minimum) / (float) range;
		int start = PADDING + Math.round(movable * Math.max(0f, Math.min(1f, ratio)));

		if (this.vertical) {
			int w = Math.max(4, size.x - PADDING * 2);
			return new Rectangle(PADDING, start, w, thumbLen);
		} else {
			int h = Math.max(4, size.y - PADDING * 2);
			return new Rectangle(start, PADDING, thumbLen, h);
		}
	}

	private void updateValueFromPointer(int desiredStart) {
		int trackLen = getTrackLength();
		Rectangle thumbRect = computeThumbRect();
		int thumbLen = this.vertical ? thumbRect.height : thumbRect.width;
		int movable = Math.max(1, trackLen - thumbLen);
		float ratio = (float) (desiredStart - PADDING) / (float) movable;
		ratio = Math.max(0f, Math.min(1f, ratio));
		int newValue = this.minimum + Math.round(ratio * (this.maximum - this.minimum));
		if (newValue != this.value) {
			this.value = newValue;
			redrawSafe();
			fireSelection();
		}
	}

	public void scrollByWheel(int wheelCount) {
		if (!isScrollable() || !isVisible()) {
			return;
		}
		int step = Math.max(1, this.increment) * 3;
		int newValue = clamp(this.value - wheelCount * step);
		if (newValue != this.value) {
			this.value = newValue;
			redrawSafe();
			fireSelection();
		}
	}

	private void paintScrollBar(GC gc) {
		Point size = this.getControl().getSize();
		gc.setBackground(this.trackColor);
		gc.fillRectangle(0, 0, size.x, size.y);

		if (!isScrollable()) {
			return;
		}

		Rectangle r = computeThumbRect();
		if (r.width <= 0 || r.height <= 0) {
			return;
		}
		gc.setAntialias(SWT.ON);
		gc.setBackground(this.dragging ? this.dragColor : (this.hovered ? this.hoverColor : this.thumbColor));
		int arc = Math.min(r.width, r.height);
		gc.fillRoundRectangle(r.x, r.y, r.width, r.height, arc, arc);
	}

	private int clamp(int val) {
		if (this.maximum <= this.minimum) {
			return this.minimum;
		}
		return Math.max(this.minimum, Math.min(this.maximum, val));
	}

	private void redrawSafe() {
		if (!this.getControl().isDisposed()) {
			this.getControl().redraw();
		}
	}

	private void fireSelection() {
		UISelectionEvent event = new UISelectionEvent(this);
		for (UISelectionListener listener : new ArrayList<UISelectionListener>(this.listeners)) {
			listener.onSelect(event);
		}
	}

	@Override
	public void dispose() {
		if (!this.getControl().isDisposed()) {
			this.getControl().dispose();
		}
	}

	@Override
	public boolean isDisposed() {
		return this.getControl().isDisposed();
	}

	@Override
	public void setValue(int value) {
		int clamped = clamp(value);
		if (clamped != this.value) {
			this.value = clamped;
			redrawSafe();
		}
	}

	@Override
	public int getValue() {
		return this.value;
	}

	public boolean isEnabled() {
		return this.getControl().isEnabled();
	}

	public void setEnabled(boolean enabled) {
		this.getControl().setEnabled(enabled);
		redrawSafe();
	}

	@Override
	public boolean isVisible() {
		return this.getControl().getVisible();
	}

	@Override
	public void setVisible(boolean visible) {
		if (this.getControl().getVisible() != visible) {
			this.getControl().setVisible(visible);
		}
	}

	@Override
	public void setMaximum(int maximum) {
		this.maximum = Math.max(this.minimum, maximum);
		this.value = clamp(this.value);
		redrawSafe();
	}

	@Override
	public int getMaximum() {
		return this.maximum;
	}

	@Override
	public void setMinimum(int minimum) {
		this.minimum = minimum;
		if (this.maximum < this.minimum) {
			this.maximum = this.minimum;
		}
		this.value = clamp(this.value);
		redrawSafe();
	}

	@Override
	public int getMinimum() {
		return this.minimum;
	}

	@Override
	public void setIncrement(int increment) {
		this.increment = Math.max(1, increment);
	}

	@Override
	public int getIncrement() {
		return this.increment;
	}

	@Override
	public void setThumb(int thumb) {
		this.thumb = Math.max(1, thumb);
		redrawSafe();
	}

	@Override
	public int getThumb() {
		return this.thumb;
	}

	@Override
	public UISize getSize() {
		Point pt = this.getControl().getSize();
		return new UISize((float) pt.x, (float) pt.y);
	}

	@Override
	public void addSelectionListener(UISelectionListener listener) {
		if (!this.listeners.contains(listener)) {
			this.listeners.add(listener);
		}
	}

	@Override
	public void removeSelectionListener(UISelectionListener listener) {
		this.listeners.remove(listener);
	}
}
