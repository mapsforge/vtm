package org.oscim.utils.geom;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class OBB2DTest {

    /**
     * Box of 12 x 15 at the given distance along and across its direction.
     */
    private static OBB2D box(double degrees, float along, float across, float dy) {
        float vx = (float) Math.cos(Math.toRadians(degrees));
        float vy = (float) Math.sin(Math.toRadians(degrees));
        OBB2D box = new OBB2D();
        box.setNormalized(vx * along - vy * across, vy * along + vx * across, vx, vy, 12, 15, dy);
        return box;
    }

    @Test
    public void boxesSideBySideOverlapOnlyWhenTheyTouch() {
        for (int degrees = 0; degrees < 360; degrees += 15) {
            OBB2D box = box(degrees, 0, 0, 0);
            assertTrue("along " + degrees, box.overlaps(box(degrees, 11, 0, 0)));
            assertFalse("along " + degrees, box.overlaps(box(degrees, 13, 0, 0)));
            assertTrue("across " + degrees, box.overlaps(box(degrees, 0, 14, 0)));
            assertFalse("across " + degrees, box.overlaps(box(degrees, 0, 16, 0)));
        }
    }

    @Test
    public void dyMovesBoxOnlyAcrossItsDirection() {
        for (int degrees = 0; degrees < 360; degrees += 15) {
            OBB2D box = box(degrees, 0, 0, 20);
            assertTrue("across " + degrees, box.overlaps(box(degrees, 0, 20, 0)));
            assertTrue("along " + degrees, box.overlaps(box(degrees, 11, 20, 0)));
            assertTrue("along " + degrees, box.overlaps(box(degrees, -11, 20, 0)));
            assertFalse("not moved " + degrees, box.overlaps(box(degrees, 0, 0, 0)));
        }
    }
}
