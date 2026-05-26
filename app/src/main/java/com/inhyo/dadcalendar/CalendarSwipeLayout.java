package com.inhyo.dadcalendar;

import android.content.Context;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class CalendarSwipeLayout extends FrameLayout {

    public interface Callback {
        void onSwipePreviousMonth();

        void onSwipeNextMonth();
    }

    private final GestureDetector gestureDetector;
    private final int touchSlop;
    private Callback callback;
    private float initialX;
    private float initialY;

    public CalendarSwipeLayout(@NonNull Context context) {
        super(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        gestureDetector = createDetector(context);
    }

    public CalendarSwipeLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        gestureDetector = createDetector(context);
    }

    public CalendarSwipeLayout(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        gestureDetector = createDetector(context);
    }

    public void setSwipeCallback(@Nullable Callback callback) {
        this.callback = callback;
    }

    private GestureDetector createDetector(Context context) {
        return new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            private static final int MIN_SWIPE_DISTANCE_PX = 48;
            private static final int MIN_SWIPE_VELOCITY = 200;

            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(
                    MotionEvent e1,
                    MotionEvent e2,
                    float velocityX,
                    float velocityY
            ) {
                if (callback == null || e1 == null || e2 == null) {
                    return false;
                }
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();
                if (Math.abs(diffX) < MIN_SWIPE_DISTANCE_PX
                        || Math.abs(diffX) <= Math.abs(diffY) * 1.2f
                        || Math.abs(velocityX) < MIN_SWIPE_VELOCITY) {
                    return false;
                }
                if (diffX > 0) {
                    callback.onSwipePreviousMonth();
                } else {
                    callback.onSwipeNextMonth();
                }
                return true;
            }
        });
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (callback == null) {
            return super.onInterceptTouchEvent(event);
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                initialX = event.getX();
                initialY = event.getY();
                gestureDetector.onTouchEvent(event);
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - initialX;
                float dy = event.getY() - initialY;
                if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.2f) {
                    return true;
                }
                break;
            default:
                break;
        }
        return super.onInterceptTouchEvent(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (callback != null && gestureDetector.onTouchEvent(event)) {
            return true;
        }
        return super.onTouchEvent(event);
    }
}
