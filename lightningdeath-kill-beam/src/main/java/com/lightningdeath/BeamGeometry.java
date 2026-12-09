package com.lightningdeath;

/**
 * Turns one {@link KillBeamTimeline.Sample} into flat coloured quads. Pure Java (no Minecraft types) so it can be unit tested.
 *
 * The beam is a camera-facing vertical strip, because that is exactly what the reference video measured (apparent width,
 * independent of view angle). It is cut into NON-overlapping regions (core / middle / halo, left and right), and each region
 * gets the pre-composited colour+alpha of the layers stacked there. That gives the same result as drawing three overlapping
 * layers in order, but needs no draw ordering or depth tricks.
 *
 * All coordinates are local: origin = death position at the feet, +Y up. Quads are wound counter-clockwise as seen by the
 * viewer (beam) or from above (ring), i.e. front-facing, so face culling cannot hide them.
 */
public final class BeamGeometry {
    private BeamGeometry() {}

    public static final float BEAM_HEIGHT = 384f;
    public static final int RING_SEGMENTS = 64;
    public static final float RING_Y = 0.03f;
    public static final float RING_OUTER_PAD = 0.08f;   // soft edge reaches slightly outside the measured diameter
    public static final float RING_INNER_PAD = 0.22f;   // bright edge sits this far inside it

    public interface Sink {
        void vertex(float x, float y, float z, float r, float g, float b, float a);
    }

    /** @param dx,dz horizontal vector from the camera to the effect (decides which way the beam strip faces) */
    public static int build(KillBeamTimeline.Sample s, float dx, float dz, Sink out) {
        int quads = 0;
        float len = (float) Math.sqrt(dx * dx + dz * dz);
        float rx = 1f, rz = 0f;                 // screen-right direction on the ground plane
        if (len > 1e-3f) { rx = -dz / len; rz = dx / len; }

        if (s.halo[3] > 0f || s.mid[3] > 0f || s.core[3] > 0f) {
            float hw = s.haloWidth / 2f, mw = s.midWidth / 2f, cw = s.coreWidth / 2f;
            float[] h = over(s, 0), hm = over(s, 1), all = over(s, 2);
            quads += strip(out, rx, rz, -hw, -mw, h);
            quads += strip(out, rx, rz, mw, hw, h);
            quads += strip(out, rx, rz, -mw, -cw, hm);
            quads += strip(out, rx, rz, cw, mw, hm);
            quads += strip(out, rx, rz, -cw, cw, all);
        }
        if (s.ringAlpha > 0.002f && s.ringDiameter > 0.05f) {
            float r = s.ringDiameter / 2f;
            float rOut = r + RING_OUTER_PAD, rIn = Math.max(0f, r - RING_INNER_PAD);
            float a = Math.min(1f, s.ringAlpha);
            for (int i = 0; i < RING_SEGMENTS; i++) {
                double t0 = 2 * Math.PI * i / RING_SEGMENTS, t1 = 2 * Math.PI * (i + 1) / RING_SEGMENTS;
                float c0 = (float) Math.cos(t0), s0 = (float) Math.sin(t0), c1 = (float) Math.cos(t1), s1 = (float) Math.sin(t1);
                // counter-clockwise seen from above: x = cos, z = -sin
                out.vertex(c0 * rIn, RING_Y, -s0 * rIn, 1f, 1f, 1f, a);   // inner, t0  (bright edge)
                out.vertex(c0 * rOut, RING_Y, -s0 * rOut, 1f, 1f, 1f, 0f); // outer, t0  (soft edge)
                out.vertex(c1 * rOut, RING_Y, -s1 * rOut, 1f, 1f, 1f, 0f); // outer, t1
                out.vertex(c1 * rIn, RING_Y, -s1 * rIn, 1f, 1f, 1f, a);   // inner, t1
                quads++;
            }
        }
        return quads;
    }

    private static int strip(Sink out, float rx, float rz, float u0, float u1, float[] c) {
        if (c[3] < 0.002f || u1 - u0 < 1e-4f) return 0;
        out.vertex(rx * u0, 0f, rz * u0, c[0], c[1], c[2], c[3]);
        out.vertex(rx * u1, 0f, rz * u1, c[0], c[1], c[2], c[3]);
        out.vertex(rx * u1, BEAM_HEIGHT, rz * u1, c[0], c[1], c[2], c[3]);
        out.vertex(rx * u0, BEAM_HEIGHT, rz * u0, c[0], c[1], c[2], c[3]);
        return 1;
    }

    /** Straight RGBA (0-1) equal to layers 0..upTo (halo, mid, core) composited "over" each other, back to front. */
    static float[] over(KillBeamTimeline.Sample s, int upTo) {
        float[][] layers = {s.halo, s.mid, s.core};
        float pr = 0, pg = 0, pb = 0, pa = 0;
        for (int i = 0; i <= upTo; i++) {
            float a = layers[i][3];
            pr = layers[i][0] / 255f * a + pr * (1 - a);
            pg = layers[i][1] / 255f * a + pg * (1 - a);
            pb = layers[i][2] / 255f * a + pb * (1 - a);
            pa = a + pa * (1 - a);
        }
        if (pa < 1e-5f) return new float[] {0, 0, 0, 0};
        return new float[] {Math.min(1f, pr / pa), Math.min(1f, pg / pa), Math.min(1f, pb / pa), Math.min(1f, pa)};
    }
}
