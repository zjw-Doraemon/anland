package com.anland.consumer;

/** Relative mouse motion with an inter-event fallback for absolute-only devices. */
final class MouseMotionTracker {
    static final class Delta {
        final float x;
        final float y;

        Delta(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    private boolean valid;
    private int deviceId;
    private float previousX;
    private float previousY;

    void reset() {
        valid = false;
    }

    void remember(int device, float x, float y) {
        valid = Float.isFinite(x) && Float.isFinite(y);
        deviceId = device;
        previousX = x;
        previousY = y;
    }

    Delta update(int device, float x, float y, float relativeX, float relativeY) {
        float dx = 0f;
        float dy = 0f;
        if (Float.isFinite(relativeX) && Float.isFinite(relativeY)
                && (relativeX != 0f || relativeY != 0f)) {
            dx = relativeX;
            dy = relativeY;
        } else if (valid && deviceId == device
                && Float.isFinite(x) && Float.isFinite(y)) {
            dx = x - previousX;
            dy = y - previousY;
        }
        remember(device, x, y);
        return new Delta(dx, dy);
    }
}
