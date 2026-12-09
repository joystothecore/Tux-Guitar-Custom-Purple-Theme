package app.tuxguitar.app.view.component.table;

import java.util.ArrayList;
import java.util.List;

import app.tuxguitar.app.TuxGuitar;
import app.tuxguitar.app.system.icons.TGColorManager;
import app.tuxguitar.app.system.icons.TGColorManager.TGSkinnableColor;
import app.tuxguitar.app.util.TGContinousControlSelectionListener;
import app.tuxguitar.app.util.TGContinuousControl;
import app.tuxguitar.document.TGDocumentContextAttributes;
import app.tuxguitar.editor.action.TGActionProcessor;
import app.tuxguitar.editor.action.channel.TGUpdateChannelAction;
import app.tuxguitar.song.managers.TGSongManager;
import app.tuxguitar.song.models.TGChannel;
import app.tuxguitar.song.models.TGSong;
import app.tuxguitar.ui.UIFactory;
import app.tuxguitar.ui.event.UIMouseDownListener;
import app.tuxguitar.ui.event.UIMouseEnterListener;
import app.tuxguitar.ui.event.UIMouseEvent;
import app.tuxguitar.ui.event.UIMouseExitListener;
import app.tuxguitar.ui.event.UIMouseMoveListener;
import app.tuxguitar.ui.event.UIMouseUpListener;
import app.tuxguitar.ui.event.UIPaintEvent;
import app.tuxguitar.ui.event.UIPaintListener;
import app.tuxguitar.ui.event.UIZoomEvent;
import app.tuxguitar.ui.event.UIZoomListener;
import app.tuxguitar.ui.layout.UITableLayout;
import app.tuxguitar.ui.resource.UIColor;
import app.tuxguitar.ui.resource.UIColorModel;
import app.tuxguitar.ui.resource.UICursor;
import app.tuxguitar.ui.resource.UIPainter;
import app.tuxguitar.ui.resource.UISize;
import app.tuxguitar.ui.widget.UICanvas;
import app.tuxguitar.ui.widget.UIContainer;
import app.tuxguitar.ui.widget.UIControl;
import app.tuxguitar.ui.widget.UILabel;
import app.tuxguitar.ui.widget.UIPanel;
import app.tuxguitar.ui.widget.UIScrollBarPanel;
import app.tuxguitar.util.TGContext;

public class TGTableMixer {

	private static final String COLOR_BG = "widget.mixer.backgroundColor";
	private static final String COLOR_FG = "widget.mixer.foregroundColor";
	private static final String COLOR_VALUE_FG = "widget.mixer.valueForegroundColor";
	private static final String COLOR_TRACK_INACTIVE = "widget.mixer.trackInactiveColor";
	private static final String COLOR_TRACK_ACTIVE = "widget.mixer.trackActiveColor";
	private static final String COLOR_HANDLE = "widget.mixer.handleColor";

	private static final TGSkinnableColor[] SKINNABLE_COLORS = new TGSkinnableColor[] {
			new TGSkinnableColor(COLOR_BG, new UIColorModel(0x33, 0x28, 0x44)),
			new TGSkinnableColor(COLOR_FG, new UIColorModel(0xEA, 0xE2, 0xEE)),
			new TGSkinnableColor(COLOR_VALUE_FG, new UIColorModel(0xB9, 0xA7, 0xCC)),
			new TGSkinnableColor(COLOR_TRACK_INACTIVE, new UIColorModel(0x51, 0x42, 0x63)),
			new TGSkinnableColor(COLOR_TRACK_ACTIVE, new UIColorModel(0xA8, 0x79, 0xD3)),
			new TGSkinnableColor(COLOR_HANDLE, new UIColorModel(0xC5, 0x86, 0xFF)),
	};

	private static final float FADER_WIDTH = 92f;
	private static final float FADER_HEIGHT = 22f;
	private static final float FADER_PAD_X = 7f;
	private static final float TRACK_HEIGHT = 4f;
	private static final float HANDLE_RADIUS = 5.5f;

	private TGContext context;
	private UIScrollBarPanel parentScrollPanel;
	private UIPanel panel;
	private UITableLayout layout;
	private UIFactory uiFactory;
	private List<VolumeControl> volumeControls;

	public TGTableMixer(UIScrollBarPanel parent, UIFactory uiFactory, TGContext context) {
		this.parentScrollPanel = parent;
		this.uiFactory = uiFactory;
		this.context = context;
		this.registerColors();

		this.panel = this.uiFactory.createPanel(parent, false);
		this.layout = new UITableLayout();
		this.panel.setLayout(layout);
		this.applyPanelColors();
		this.volumeControls = new ArrayList<VolumeControl>();
	}

	private void registerColors() {
		TGColorManager.getInstance(this.context).appendSkinnableColors(SKINNABLE_COLORS);
	}

	private void applyPanelColors() {
		UIColor bg = TGColorManager.getInstance(this.context).getColor(COLOR_BG);
		if (bg != null && !bg.isDisposed()) {
			if (this.parentScrollPanel != null && !this.parentScrollPanel.isDisposed()) {
				this.parentScrollPanel.setBgColor(bg);
			}
			if (this.panel != null && !this.panel.isDisposed()) {
				this.panel.setBgColor(bg);
			}
		}
	}

	public void update(TGSong song) {
		this.applyPanelColors();
		TGSongManager songManager = TuxGuitar.getInstance().getSongManager();

		// list of channels present in song
		List<TGChannel> newChannels = new ArrayList<TGChannel>();
		for (int nTrack = 0; nTrack < song.countTracks(); nTrack++) {
			int channelId = song.getTrack(nTrack).getChannelId();
			TGChannel channel = songManager.getChannel(song, channelId);
			if (!newChannels.contains(channel) && channel != null) {
				newChannels.add(channel);
			}
		}

		// need to update list of volume controls?
		boolean listControlChanged = (newChannels.size() != this.volumeControls.size());
		if (!listControlChanged) {
			for (int i = 0; i < this.volumeControls.size(); i++) {
				if (!newChannels.get(i).equals(this.volumeControls.get(i).getChannel())) {
					listControlChanged = true;
				}
			}
		}

		if (listControlChanged) {
			// recreate everything
			for (UIControl control : this.panel.getChildren()) {
				control.dispose();
			}
			this.volumeControls.clear();
			int nRow = 1;
			for (TGChannel channel : newChannels) {
				VolumeControl volumeControl = new VolumeControl(channel, context, this.uiFactory, this.panel);
				this.layout.set(volumeControl.getLabel(), nRow, 1, UITableLayout.ALIGN_LEFT, UITableLayout.ALIGN_CENTER, true, false, 1, 1, null, null, 2f);
				this.layout.set(volumeControl.getScale(), UITableLayout.PACKED_WIDTH, FADER_WIDTH);
				this.layout.set(volumeControl.getScale(), UITableLayout.PACKED_HEIGHT, FADER_HEIGHT);
				this.layout.set(volumeControl.getScale(), nRow, 2, UITableLayout.ALIGN_RIGHT, UITableLayout.ALIGN_CENTER, false, false, 1, 1, null, null, 2f);
				this.layout.set(volumeControl.getValueLabel(), UITableLayout.MINIMUM_PACKED_WIDTH, 34f);
				this.layout.set(volumeControl.getValueLabel(), nRow, 3, UITableLayout.ALIGN_RIGHT, UITableLayout.ALIGN_CENTER, false, false, 1, 1, null, null, 2f);
				nRow++;
				this.volumeControls.add(volumeControl);
			}
			this.panel.layout();
		} else {
			// unchanged list of controls, just update volumes
			for (VolumeControl control : this.volumeControls) {
				control.updateVolume();
			}
		}
	}

	public void updateInstrumentsNames() {
		for (VolumeControl control : this.volumeControls) {
			control.instrumentLabel.setText(control.getChannel().getName());
		}
	}

	private class VolumeControl implements TGContinuousControl {
		private UICanvas faderCanvas;
		private UILabel instrumentLabel;
		private UILabel valueLabel;
		private TGChannel channel;
		private TGContext context;
		private TGContinousControlSelectionListener volumeListener;
		private int currentValue;
		private boolean dragging = false;
		private boolean hovered = false;

		VolumeControl(TGChannel channel, TGContext context, UIFactory uiFactory, UIContainer parent) {
			this.channel = channel;
			this.context = context;
			this.currentValue = clampVolume(channel.getVolume());

			TGColorManager cm = TGColorManager.getInstance(context);
			UIColor bg = cm.getColor(COLOR_BG);
			UIColor fg = cm.getColor(COLOR_FG);
			UIColor valFg = cm.getColor(COLOR_VALUE_FG);

			this.instrumentLabel = uiFactory.createLabel(parent);
			this.instrumentLabel.setText(channel.getName());
			if (bg != null && !bg.isDisposed()) this.instrumentLabel.setBgColor(bg);
			if (fg != null && !fg.isDisposed()) this.instrumentLabel.setFgColor(fg);

			this.faderCanvas = uiFactory.createCanvas(parent, false);
			this.faderCanvas.setCursor(UICursor.HAND);
			if (bg != null && !bg.isDisposed()) this.faderCanvas.setBgColor(bg);

			this.valueLabel = uiFactory.createLabel(parent);
			if (bg != null && !bg.isDisposed()) this.valueLabel.setBgColor(bg);
			if (valFg != null && !valFg.isDisposed()) this.valueLabel.setFgColor(valFg);

			this.volumeListener = new TGContinousControlSelectionListener(this, 250);
			this.updateReadout();

			this.faderCanvas.addPaintListener(new UIPaintListener() {
				@Override
				public void onPaint(UIPaintEvent event) {
					paintFader(event.getPainter());
				}
			});

			this.faderCanvas.addMouseDownListener(new UIMouseDownListener() {
				@Override
				public void onMouseDown(UIMouseEvent event) {
					if (event.getButton() == 1) {
						dragging = true;
						setValueFromX(event.getPosition().getX());
					}
				}
			});

			this.faderCanvas.addMouseMoveListener(new UIMouseMoveListener() {
				@Override
				public void onMouseMove(UIMouseEvent event) {
					if (dragging) {
						setValueFromX(event.getPosition().getX());
					}
				}
			});

			this.faderCanvas.addMouseUpListener(new UIMouseUpListener() {
				@Override
				public void onMouseUp(UIMouseEvent event) {
					if (dragging) {
						dragging = false;
						faderCanvas.redraw();
					}
				}
			});

			this.faderCanvas.addMouseEnterListener(new UIMouseEnterListener() {
				@Override
				public void onMouseEnter(UIMouseEvent event) {
					hovered = true;
					faderCanvas.redraw();
				}
			});

			this.faderCanvas.addMouseExitListener(new UIMouseExitListener() {
				@Override
				public void onMouseExit(UIMouseEvent event) {
					hovered = false;
					faderCanvas.redraw();
				}
			});

			this.faderCanvas.addZoomListener(new UIZoomListener() {
				@Override
				public void onZoom(UIZoomEvent event) {
					int step = event.getValue() > 0 ? 4 : -4;
					applyNewValue(clampVolume(currentValue + step));
				}
			});
		}

		private int clampVolume(int val) {
			return Math.max(TGChannel.MIN_VOLUME, Math.min(TGChannel.MAX_VOLUME, val));
		}

		private void setValueFromX(float x) {
			UISize size = this.faderCanvas.getBounds().getSize();
			float trackStart = FADER_PAD_X;
			float trackLen = Math.max(1f, size.getWidth() - FADER_PAD_X * 2f);
			float ratio = Math.max(0f, Math.min(1f, (x - trackStart) / trackLen));
			int newVal = TGChannel.MIN_VOLUME + Math.round(ratio * (TGChannel.MAX_VOLUME - TGChannel.MIN_VOLUME));
			applyNewValue(clampVolume(newVal));
		}

		private void applyNewValue(int newVal) {
			if (newVal != this.currentValue) {
				this.currentValue = newVal;
				this.updateReadout();
				this.faderCanvas.redraw();
				this.volumeListener.onSelect(null);
			}
		}

		private void updateReadout() {
			int percent = Math.round(100f * (this.currentValue - TGChannel.MIN_VOLUME)
					/ (float) (TGChannel.MAX_VOLUME - TGChannel.MIN_VOLUME));
			String text = percent + "%";
			this.valueLabel.setText(text);
			this.faderCanvas.setToolTipText(this.channel.getName() + ": " + text + " (" + this.currentValue + ")");
		}

		private void paintFader(UIPainter painter) {
			UISize size = this.faderCanvas.getBounds().getSize();
			float w = size.getWidth();
			float h = size.getHeight();
			if (w <= 0f || h <= 0f) {
				return;
			}

			TGColorManager cm = TGColorManager.getInstance(this.context);
			UIColor bg = cm.getColor(COLOR_BG);
			UIColor inactive = cm.getColor(COLOR_TRACK_INACTIVE);
			UIColor active = cm.getColor(COLOR_TRACK_ACTIVE);
			UIColor handle = cm.getColor(COLOR_HANDLE);

			painter.setAntialias(true);
			// Clear background
			painter.setBackground(bg);
			painter.initPath(UIPainter.PATH_FILL);
			painter.addRectangle(0f, 0f, w, h);
			painter.closePath();

			float trackStart = FADER_PAD_X;
			float trackLen = Math.max(1f, w - FADER_PAD_X * 2f);
			float trackY = (h - TRACK_HEIGHT) / 2f;
			float ratio = (float) (this.currentValue - TGChannel.MIN_VOLUME)
					/ (float) (TGChannel.MAX_VOLUME - TGChannel.MIN_VOLUME);
			float knobX = trackStart + trackLen * Math.max(0f, Math.min(1f, ratio));

			// Inactive track
			painter.setBackground(inactive);
			painter.initPath(UIPainter.PATH_FILL);
			painter.addRectangle(trackStart, trackY, trackLen, TRACK_HEIGHT);
			painter.closePath();

			// Active track fill
			float activeWidth = Math.max(0f, knobX - trackStart);
			if (activeWidth > 0f) {
				painter.setBackground(active);
				painter.initPath(UIPainter.PATH_FILL);
				painter.addRectangle(trackStart, trackY, activeWidth, TRACK_HEIGHT);
				painter.closePath();
			}

			// Hover/drag subtle glow ring
			float r = (this.dragging ? HANDLE_RADIUS + 0.8f : (this.hovered ? HANDLE_RADIUS + 0.4f : HANDLE_RADIUS));
			if (this.hovered || this.dragging) {
				painter.setBackground(handle);
				painter.setAlpha(60);
				painter.initPath(UIPainter.PATH_FILL);
				painter.addCircle(knobX, h / 2f, (r + 2.5f) * 2f);
				painter.closePath();
				painter.setAlpha(255);
			}

			// Circular handle
			painter.setBackground(handle);
			painter.initPath(UIPainter.PATH_FILL);
			painter.addCircle(knobX, h / 2f, r * 2f);
			painter.closePath();
		}

		TGChannel getChannel() {
			return this.channel;
		}

		UIControl getScale() {
			return this.faderCanvas;
		}

		UIControl getLabel() {
			return this.instrumentLabel;
		}

		UIControl getValueLabel() {
			return this.valueLabel;
		}

		void updateVolume() {
			if (!this.dragging) {
				int vol = clampVolume(this.channel.getVolume());
				if (vol != this.currentValue) {
					this.currentValue = vol;
					this.updateReadout();
					this.faderCanvas.redraw();
				}
			}
		}

		@Override
		public void doActionWhenStable() {
			if (channel != null) {
				short newVolume = (short) (this.currentValue);
				TGActionProcessor tgActionProcessor = new TGActionProcessor(this.context, TGUpdateChannelAction.NAME);
				tgActionProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_SONG, TuxGuitar.getInstance().getDocumentManager().getSong());
				tgActionProcessor.setAttribute(TGDocumentContextAttributes.ATTRIBUTE_CHANNEL, channel);
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_BANK, channel.getBank());
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_PROGRAM, channel.getProgram());
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_VOLUME, newVolume);
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_BALANCE, channel.getBalance());
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_CHORUS, channel.getChorus());
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_REVERB, channel.getReverb());
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_PHASER, channel.getPhaser());
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_TREMOLO, channel.getTremolo());
				tgActionProcessor.setAttribute(TGUpdateChannelAction.ATTRIBUTE_NAME, channel.getName());
				tgActionProcessor.process();
			}
		}

		@Override
		public TGContext getContext() {
			return this.context;
		}
	}

}
