/*
 * Copyright 2026 Samuele Cornia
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
package org.oscim.backend.canvas;

/**
 * Whether map elements are displayed and how, as in Mapsforge:
 * <ul>
 * <li>{@link #IFSPACE}: displayed if there is space for it. Default.</li>
 * <li>{@link #ORDER}: displayed at the expense of {@link #IFSPACE} elements.</li>
 * <li>{@link #ALWAYS}: always displayed, regardless of overlaps.</li>
 * <li>{@link #NEVER}: never displayed.</li>
 * </ul>
 */
public enum Display {
    IFSPACE, ORDER, ALWAYS, NEVER
}
