#ifdef GLES
precision highp float;
#endif
uniform mat4 u_mvp;
uniform vec4 u_color;
uniform float u_pscale;
uniform float u_width;
// round and square caps: extend each segment at both ends, same scale as u_width, else 0
uniform float u_cap;
// offset to the right of the line direction, same scale as u_width
uniform float u_dy;
attribute vec4 a_pos0; // x:posX, y:posY, z:extrusX, w:extrusY
attribute vec4 a_pos1;
attribute vec2 a_len0; // x:lineLength, y:segment length, negative at the segment end
attribute vec2 a_len1;
attribute float a_flip; // flip state
varying vec2 v_st;
varying vec2 v_seg; // distance from the segment start and to its end, in periods

void main() {
    vec4 pos;
    vec2 dir;
    vec2 len;
    if (a_flip == 0.0) {
        //    vec2 dir = u_width * a_pos0.zw;
        pos = vec4(a_pos0.xy + ((u_width + u_dy) * a_pos0.zw), 0.0, 1.0);
        v_st = vec2(a_len0.x / u_pscale, 1.0);
        dir = a_pos0.zw;
        len = a_len0;
    } else {
        //    vec2 dir = u_width * a_pos1.zw;
        pos = vec4(a_pos1.xy - ((u_width - u_dy) * a_pos1.zw), 0.0, 1.0);
        v_st = vec2(a_len1.x / u_pscale, -1.0);
        dir = a_pos1.zw;
        len = a_len1;
    }
    // caps: move the vertex along the line, away from the segment
    float end = (len.y < 0.0) ? 1.0 : -1.0;
    float ext = u_cap * length(dir);
    pos.xy += u_cap * end * vec2(dir.y, -dir.x);
    v_st.s += end * ext / u_pscale;
    v_seg = ((end < 0.0) ? vec2(-ext, len.y + ext) : vec2(ext - len.y, -ext)) / u_pscale;
    gl_Position = u_mvp * pos;
}

$$

#ifdef GL_OES_standard_derivatives
#extension GL_OES_standard_derivatives : enable
#endif
#ifdef GLES
precision highp float;
#endif
uniform vec4 u_color;
uniform vec4 u_bgcolor;
uniform float u_pwidth;
uniform float u_plen;
varying vec2 v_st;
varying vec2 v_seg;
uniform sampler2D u_tex;
uniform int u_mode;

void main() {
    if (u_mode >= 3) {
        /* Dash array with round (3) or square (4) caps: the texture holds the distance
         * to the nearest dash in half periods, u_plen is the period in half line widths */
        /* nearest point of the segment, and how far beyond the segment this pixel is */
        vec2 outside = max(-v_seg, 0.0);
        float s = v_st.s + outside.x - outside.y;
        float dash = texture2D(u_tex, vec2(s, 0.5)).a * 0.5;
        /* a dash of the next or previous segment is drawn whole there, also around a bend */
        bool ahead = texture2D(u_tex, vec2(s + 0.01, 0.5)).a < texture2D(u_tex, vec2(s - 0.01, 0.5)).a;
        float room = max((ahead ? v_seg.y : v_seg.x) - (ahead ? outside.x : outside.y), 0.0);
        float along = (dash > room + 0.015) ? 2.0 : (dash + outside.x + outside.y) * u_plen;
        float across = abs(v_st.t);
        float d = (u_mode == 3) ? length(vec2(along, across)) : max(along, across);
        float fuzz = min(fwidth(v_st.t), 1.0);
        gl_FragColor = u_color * (1.0 - smoothstep(1.0 - fuzz, 1.0 + fuzz, d));
    } else if (u_mode >= 1) {
        /* Dash array or texture */
        float step = 2.0;
        if (u_mode == 2) { // dashed texture
            step = 1.0;
        }
        // use lineLength mod texture step (mod is always positive)
        // add 1.0 to avoid static line textures while zooming
        vec4 c = texture2D(u_tex, vec2(mod(v_st.s + 1.0, step), (v_st.t + 1.0) * 0.5));
        float fuzz = fwidth(c.a);
        gl_FragColor = (c * u_color) * smoothstep(0.5 - fuzz, 0.5 + fuzz, c.a);
    } else {
        /* No dash array or texture */
        /* distance on perpendicular to the line */
        float dist = abs(v_st.t);
        float fuzz = fwidth(v_st.t);
        float fuzz_p = fwidth(v_st.s);
        float line_w = smoothstep(0.0, fuzz, 1.0 - dist);
        float stipple_w = smoothstep(0.0, fuzz, u_pwidth - dist);
        /* triangle waveform in the range 0..1 for regular pattern */
        float phase = abs(mod(v_st.s, 2.0) - 1.0);
        /* interpolate between on/off phase, 0.5 = equal phase length */
        float stipple_p = smoothstep(0.5 - fuzz_p, 0.5 + fuzz_p, phase);
        gl_FragColor = line_w * mix(u_bgcolor, u_color, min(stipple_w, stipple_p));
    }
}
