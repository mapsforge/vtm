/*
 * Copyright 2026 Samuele Cornia
 *
 * This file is part of the OpenScienceMap project (http://www.opensciencemap.org).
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
package org.oscim.layers.tile.vector.labeling;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;

public class WayDecoratorTest {

    private static final float DELTA = 0.001f;

    // y grows downwards: right of a way to the east is south
    @Test
    public void positiveIsRight() {
        float[] way = {0, 0, 10, 0};
        assertArrayEquals(new float[]{0, 3, 10, 3}, WayDecorator.parallelPath(way, 0, 4, 3), DELTA);
        assertArrayEquals(new float[]{0, -3, 10, -3}, WayDecorator.parallelPath(way, 0, 4, -3), DELTA);
    }

    @Test
    public void cornerKeepsDistance() {
        float[] way = {0, 0, 10, 0, 10, 10};
        assertArrayEquals(new float[]{0, 3, 7, 3, 7, 10}, WayDecorator.parallelPath(way, 0, 6, 3), DELTA);
    }

    @Test
    public void readsOnlyItsPart() {
        float[] ways = {50, 50, 60, 60, 0, 0, 0, 10};
        assertArrayEquals(new float[]{-3, 0, -3, 10}, WayDecorator.parallelPath(ways, 4, 4, 3), DELTA);
    }

    @Test
    public void repeatedPoint() {
        float[] way = {0, 0, 10, 0, 10, 0};
        assertArrayEquals(new float[]{0, 3, 10, 3, 10, 3}, WayDecorator.parallelPath(way, 0, 6, 3), DELTA);
    }

    @Test
    public void turningBackIsNotMoved() {
        float[] way = {0, 0, 10, 0, 0, 0};
        assertArrayEquals(way, WayDecorator.parallelPath(way, 0, 6, 3), DELTA);
    }
}
