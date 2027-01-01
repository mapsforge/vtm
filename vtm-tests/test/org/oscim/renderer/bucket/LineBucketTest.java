/*
 * Copyright 2027 jhotadhari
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
package org.oscim.renderer.bucket;

import org.junit.Test;
import org.oscim.theme.styles.LineStyle;

import static org.junit.Assert.assertTrue;

public class LineBucketTest {

    /**
     * Longest extrusion of a line, in half line widths.
     */
    private static double longestExtrusion(float... points) {
        LineBucket bucket = new LineBucket(0);
        bucket.line = new LineStyle(0, -1, 4f);
        bucket.addLine(points, points.length, false);

        bucket.vertexItems.countSize();
        double max = 0;
        for (VertexData.Chunk c = bucket.vertexItems.head(); c != null; c = c.next) {
            for (int i = 0; i + 3 < c.used; i += 4)
                max = Math.max(max, Math.hypot(c.vertices[i + 2], c.vertices[i + 3]) / LineBucket.DIR_SCALE);
        }
        return max;
    }

    @Test
    public void noSpikeWhereLineTurnsBack() {
        for (float length : new float[]{2, 0.4f, 0.125f, 0.01f}) {
            double max = longestExtrusion(0, 0, 10, 0, 10 - length, 0);
            assertTrue("segment of " + length + ": " + max, max < 1.5);
        }
    }
}
