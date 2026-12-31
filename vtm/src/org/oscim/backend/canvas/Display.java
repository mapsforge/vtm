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
