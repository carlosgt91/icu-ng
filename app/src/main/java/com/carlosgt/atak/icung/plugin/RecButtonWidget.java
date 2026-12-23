package com.carlosgt.atak.icung.plugin;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PointF;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import com.atakmap.android.maps.MapView;
import com.atakmap.android.widgets.LinearLayoutWidget;
import com.atakmap.android.widgets.MapWidget;
import com.atakmap.android.widgets.MarkerIconWidget;
import com.atakmap.android.widgets.RootLayoutWidget;
import com.atakmap.coremap.maps.assets.Icon;

/**
 * Red REC button floating on the map, so a stream can be started and
 * stopped without opening the pane. Tap toggles the stream with the
 * persisted settings; long press opens the pane, and long press then
 * drag moves the button anywhere on the map (remembered). Until moved it
 * sits in ATAK's right-edge column; once moved it floats on its own, so
 * it neither pushes nor is pushed by other plugins' buttons. While
 * live, the ring turns red and the dot blinks, like a camera's REC light.
 */
public class RecButtonWidget extends MarkerIconWidget implements
        MapWidget.OnClickListener, MapWidget.OnLongPressListener,
        MapWidget.OnPressListener, MapWidget.OnMoveListener,
        MapWidget.OnUnpressListener, StreamController.Listener {

    private static final float SIZE_DP = 72f;
    private static final long BLINK_MS = 500L;
    private static final float RIGHT_MARGIN_DP = 16f;
    // Finger travel after the long press that makes it a drag, not a tap.
    private static final float DRAG_SLOP_DP = 8f;
    // Centre of the button as a fraction of the map view; absent = docked.
    private static final String KEY_X = "icung.rec_x";
    private static final String KEY_Y = "icung.rec_y";

    private final MapView mapView;
    private final StreamController controller;
    private final Runnable openPane;
    private final LinearLayoutWidget layout;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final int sizePx;

    private final String iconIdle;
    private final String iconConnecting;
    private final String iconLiveOn;
    private final String iconLiveOff;

    private StreamController.State state = StreamController.State.IDLE;
    private boolean blinkOn;

    private final SharedPreferences prefs;
    private final float density;
    private final RootLayoutWidget root;
    /** centre as a fraction of the map view, -1 while docked */
    private float posX;
    private float posY;
    private boolean floating;
    private float pressRawX;
    private float pressRawY;
    private float pressCentreX;
    private float pressCentreY;
    private boolean longPressed;
    private boolean dragging;

    // Rotation and side panes resize the map view: keep the same fraction.
    private final View.OnLayoutChangeListener onMapResize =
            (v, l, t, r, b, ol, ot, or, ob) -> place();

    private final Runnable blinkTick = new Runnable() {
        @Override
        public void run() {
            if (state != StreamController.State.STREAMING) return;
            blinkOn = !blinkOn;
            setIconUri(blinkOn ? iconLiveOn : iconLiveOff);
            mainHandler.postDelayed(this, BLINK_MS);
        }
    };

    public RecButtonWidget(MapView mapView, StreamController controller, Runnable openPane) {
        this.mapView = mapView;
        this.controller = controller;
        this.openPane = openPane;
        setName("ICU NG REC");

        density = mapView.getContext().getResources().getDisplayMetrics().density;
        sizePx = (int) (SIZE_DP * density);
        prefs = PreferenceManager.getDefaultSharedPreferences(mapView.getContext());
        posX = prefs.getFloat(KEY_X, -1f);
        posY = prefs.getFloat(KEY_Y, -1f);
        iconIdle = RecIcons.button(sizePx, RecIcons.COLOR_IDLE, false, 255);
        iconConnecting = RecIcons.button(sizePx, RecIcons.COLOR_CONNECTING, false, 255);
        iconLiveOn = RecIcons.button(sizePx, RecIcons.COLOR_LIVE, RecIcons.COLOR_LIVE, false, 255);
        iconLiveOff = RecIcons.button(sizePx, RecIcons.COLOR_LIVE, RecIcons.COLOR_LIVE, false, 0);

        root = (RootLayoutWidget) mapView.getComponentExtra("rootLayoutWidget");
        layout = root.getLayout(RootLayoutWidget.RIGHT_EDGE)
                .getOrCreateLayout("RE_V/IcuNg_V/IcuNg_H");
        setMargins(0f, 0f, RIGHT_MARGIN_DP, 0f);
        setIconUri(iconIdle);

        addOnClickListener(this);
        addOnLongPressListener(this);
        addOnPressListener(this);
        addOnMoveListener(this);
        addOnUnpressListener(this);
    }

    // Moves the button to (posX, posY), leaving the column the first time.
    private void place() {
        if (posX < 0 || mapView.getWidth() == 0) return;
        float w = getWidth();
        float h = getHeight();
        if (!floating) {
            layout.removeWidget(this);
            setMargins(0f, 0f, 0f, 0f);
            root.addWidget(this);
            floating = true;
        }
        float x = Math.max(0f, Math.min(mapView.getWidth() - w, posX * mapView.getWidth() - w / 2f));
        float y = Math.max(0f, Math.min(mapView.getHeight() - h, posY * mapView.getHeight() - h / 2f));
        setPoint(x, y);
    }

    public void show() {
        layout.addWidget(this);
        mapView.addOnLayoutChangeListener(onMapResize);
        place();
        controller.addListener(this);
    }

    public void dispose() {
        controller.removeListener(this);
        mainHandler.removeCallbacksAndMessages(null);
        removeOnClickListener(this);
        removeOnLongPressListener(this);
        removeOnPressListener(this);
        removeOnMoveListener(this);
        removeOnUnpressListener(this);
        mapView.removeOnLayoutChangeListener(onMapResize);
        if (floating) root.removeWidget(this);
        else layout.removeWidget(this);
    }

    @Override
    public void onMapWidgetPress(MapWidget widget, MotionEvent event) {
        pressRawX = event.getRawX();
        pressRawY = event.getRawY();
        // Where it is now, in the root layout's own coordinates.
        PointF at = floating ? new PointF(getPointX(), getPointY()) : getAbsolutePosition();
        pressCentreX = at.x + getWidth() / 2f;
        pressCentreY = at.y + getHeight() / 2f;
        longPressed = false;
        dragging = false;
    }

    @Override
    public void onMapWidgetClick(MapWidget widget, MotionEvent event) {
        if (longPressed) return; // the release of a long press or a drag
        mainHandler.post(controller::toggle);
    }

    // Opening the pane waits for the release: if the finger moves first,
    // the long press was the start of a drag.
    @Override
    public void onMapWidgetLongPress(MapWidget widget) {
        longPressed = true;
        mapView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    @Override
    public boolean onMapWidgetMove(MapWidget widget, MotionEvent event) {
        if (!longPressed) return false;
        float dx = event.getRawX() - pressRawX;
        float dy = event.getRawY() - pressRawY;
        if (!dragging && Math.hypot(dx, dy) < DRAG_SLOP_DP * density) return true;
        dragging = true;
        posX = Math.max(0f, Math.min(1f, (pressCentreX + dx) / mapView.getWidth()));
        posY = Math.max(0f, Math.min(1f, (pressCentreY + dy) / mapView.getHeight()));
        place();
        return true;
    }

    @Override
    public void onMapWidgetUnpress(MapWidget widget, MotionEvent event) {
        if (!longPressed) return;
        if (dragging) {
            prefs.edit().putFloat(KEY_X, posX).putFloat(KEY_Y, posY).apply();
        } else {
            mainHandler.post(openPane);
        }
        dragging = false;
    }

    @Override
    public void onStreamStateChanged(StreamController.State newState, String message) {
        state = newState;
        mainHandler.removeCallbacks(blinkTick);
        switch (newState) {
            case CONNECTING:
                setIconUri(iconConnecting);
                break;
            case STREAMING:
                blinkOn = true;
                setIconUri(iconLiveOn);
                mainHandler.postDelayed(blinkTick, BLINK_MS);
                break;
            case ERROR:
                setIconUri(iconIdle);
                // The pane may well be closed when REC is tapped - without
                // this, a bad URL or a refused connection would look like
                // the button simply did nothing.
                if (message != null) {
                    Toast.makeText(mapView.getContext(), message, Toast.LENGTH_LONG).show();
                }
                break;
            default:
                setIconUri(iconIdle);
                break;
        }
    }

    private void setIconUri(String uri) {
        Icon.Builder builder = new Icon.Builder();
        builder.setAnchor(0, 0);
        builder.setColor(Icon.STATE_DEFAULT, Color.WHITE);
        // Icon sizes are in ATAK's density-independent units (it scales them
        // itself); the bitmap is rendered at sizePx so it stays sharp.
        builder.setSize((int) SIZE_DP, (int) SIZE_DP);
        builder.setImageUri(Icon.STATE_DEFAULT, uri);
        setIcon(builder.build());
    }
}
