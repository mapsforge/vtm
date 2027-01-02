/*
 * Copyright 2027 Christian Pesch
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Lesser General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License along with
 * this program. If not, see <http://www.gnu.org/licenses/>.
 */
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
