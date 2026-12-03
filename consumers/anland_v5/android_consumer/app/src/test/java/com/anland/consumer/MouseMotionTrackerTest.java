package com.anland.consumer;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class MouseMotionTrackerTest {
    private final MouseMotionTracker tracker = new MouseMotionTracker();

    private void assertDelta(float x, float y, MouseMotionTracker.Delta delta) {
        assertEquals(x, delta.x, 0f);
        assertEquals(y, delta.y, 0f);
    }

    @Test public void relativeMotionContinuesAtAndroidCoordinateBoundary() {
        tracker.remember(1, 1919f, 1079f);
        assertDelta(12f, 8f, tracker.update(1, 1919f, 1079f, 12f, 8f));
        assertDelta(9f, 0f, tracker.update(1, 1919f, 1079f, 9f, 0f));
    }

    @Test public void absoluteOnlyDragWorksWithoutAnyBatchedHistory() {
        assertDelta(0f, 0f, tracker.update(1, 100f, 200f, 0f, 0f));
        assertDelta(7f, -3f, tracker.update(1, 107f, 197f, 0f, 0f));
        assertDelta(4f, 5f, tracker.update(1, 111f, 202f, 0f, 0f));
    }

    @Test public void relativeAxesTakePriorityOverAbsoluteCoordinateChanges() {
        tracker.remember(1, 10f, 20f);
        assertDelta(3f, -2f, tracker.update(1, 900f, 800f, 3f, -2f));
        assertDelta(1f, 2f, tracker.update(1, 901f, 802f, 0f, 0f));
    }

    @Test public void resetAndDeviceSwitchDoNotCreatePointerJumps() {
        tracker.remember(1, 100f, 200f);
        assertDelta(0f, 0f, tracker.update(2, 900f, 800f, 0f, 0f));
        tracker.reset();
        assertDelta(0f, 0f, tracker.update(2, 500f, 400f, 0f, 0f));
    }

    @Test public void invalidCoordinatesDoNotPoisonNextDrag() {
        tracker.remember(1, 10f, 20f);
        assertDelta(0f, 0f, tracker.update(1, Float.NaN, 20f, 0f, 0f));
        assertDelta(0f, 0f, tracker.update(1, 100f, 200f, 0f, 0f));
        assertDelta(2f, 1f, tracker.update(1, 102f, 201f, 0f, 0f));
    }
}
