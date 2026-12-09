package com.lightningdeath;

/**
 * Kill-beam animation measured frame-by-frame from the reference video (60 fps, camera-corrected).
 * Time is seconds since the burst starts (video t = 0.75 s). Sizes are in blocks.
 * Every layer is straight-alpha RGBA, composited "over" in order halo -> mid -> core; on the dark
 * End sky this reproduces the video's measured pixel colours (see KillBeamTimelineTest).
 * Pure Java, no Minecraft dependency, so it can be unit tested and reused by any renderer.
 */
public final class KillBeamTimeline {
    private KillBeamTimeline() {}

    public static final float DURATION = 1.50f;   // seconds the beam is visible (30 ticks)
    public static final float RING_DURATION = 0.62f;
    public static final float RING_THICKNESS = 0.30f; // soft outward glow, bright inner edge

    /** One sampled instant: full widths (blocks) and RGBA (0-255 colour, 0-1 alpha) per layer. */
    public static final class Sample {
        public float haloWidth, midWidth, coreWidth;
        public final float[] halo = new float[4], mid = new float[4], core = new float[4];
        public float ringDiameter, ringAlpha;
    }

    static final float[] T = {0.0000f, 0.0500f, 0.1000f, 0.1500f, 0.2000f, 0.2500f, 0.3000f, 0.3500f, 0.4000f, 0.4500f, 0.5000f, 0.5500f, 0.6000f, 0.6500f, 0.7000f, 0.7500f, 0.8000f, 0.8500f, 0.9000f, 0.9500f, 1.0000f, 1.0500f, 1.1000f, 1.1500f, 1.2000f, 1.2500f, 1.3000f, 1.3500f, 1.4000f, 1.4500f};
    static final float[] HALO_W = {1.7485f, 1.7485f, 1.7102f, 1.6626f, 1.6137f, 1.5588f, 1.5600f, 1.5394f, 1.5188f, 1.4717f, 1.4476f, 1.4114f, 1.3993f, 1.3752f, 1.3511f, 1.3028f, 1.2908f, 1.2666f, 1.2305f, 1.2063f, 1.2063f, 1.1581f, 1.1581f, 1.1581f, 1.1581f, 1.1581f, 1.1581f, 1.1581f, 1.1581f, 1.1581f};
    static final float[] MID_W = {0.8629f, 0.8629f, 0.8240f, 0.8160f, 0.7950f, 0.7914f, 0.7686f, 0.7468f, 0.7359f, 0.7359f, 0.7238f, 0.6876f, 0.6876f, 0.6876f, 0.6755f, 0.6514f, 0.6273f, 0.6032f, 0.6032f, 0.5790f, 0.5790f, 0.5549f, 0.5308f, 0.5428f, 0.5308f, 0.5187f, 0.4946f, 0.4946f, 0.4946f, 0.4946f};
    static final float[] CORE_W = {0.2999f, 0.2952f, 0.2889f, 0.2810f, 0.2848f, 0.2756f, 0.2762f, 0.2528f, 0.2533f, 0.2533f, 0.2533f, 0.2413f, 0.2413f, 0.2413f, 0.2413f, 0.2292f, 0.2292f, 0.2292f, 0.2171f, 0.2051f, 0.2051f, 0.1930f, 0.1809f, 0.1809f, 0.1809f, 0.1809f, 0.1689f, 0.1689f, 0.1689f, 0.1689f};
    static final float[] HALO_R = {150.0000f, 151.0000f, 153.0000f, 151.0000f, 151.0000f, 151.0000f, 150.0000f, 150.0000f, 151.0000f, 152.0000f, 151.0000f, 149.0000f, 154.0000f, 149.0000f, 147.0000f, 151.0000f, 148.0000f, 150.0000f, 145.0000f, 145.0000f, 145.0000f, 145.0000f, 145.0000f, 145.0000f, 150.0000f, 150.0000f, 150.0000f, 150.0000f, 150.0000f, 150.0000f};
    static final float[] HALO_G = {77.0000f, 81.0000f, 77.0000f, 78.0000f, 77.0000f, 77.0000f, 77.0000f, 76.0000f, 77.0000f, 77.0000f, 80.0000f, 79.0000f, 78.0000f, 78.0000f, 78.0000f, 79.0000f, 78.0000f, 78.0000f, 72.0000f, 72.0000f, 72.0000f, 72.0000f, 72.0000f, 72.0000f, 77.0000f, 77.0000f, 77.0000f, 77.0000f, 77.0000f, 77.0000f};
    static final float[] HALO_B = {255.0000f, 252.0000f, 252.0000f, 252.0000f, 252.0000f, 252.0000f, 252.0000f, 252.0000f, 252.0000f, 252.0000f, 252.0000f, 252.0000f, 251.0000f, 250.0000f, 250.0000f, 249.0000f, 248.0000f, 247.0000f, 245.0000f, 243.0000f, 238.0000f, 230.0000f, 212.0000f, 98.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f};
    static final float[] HALO_A = {0.0000f, 0.4000f, 0.4262f, 0.4356f, 0.4411f, 0.4386f, 0.4376f, 0.4377f, 0.4346f, 0.4339f, 0.4072f, 0.3646f, 0.3410f, 0.3024f, 0.2711f, 0.2454f, 0.2172f, 0.1991f, 0.1696f, 0.1382f, 0.1068f, 0.0754f, 0.0440f, 0.0126f, 0.0000f, 0.0000f, 0.0000f, 0.0000f, 0.0000f, 0.0000f};
    static final float[] MID_R = {178.0000f, 238.0000f, 249.0000f, 251.0000f, 252.0000f, 252.0000f, 251.0000f, 251.0000f, 251.0000f, 251.0000f, 240.0000f, 225.0000f, 210.0000f, 194.0000f, 177.0000f, 163.0000f, 158.0000f, 153.0000f, 149.0000f, 146.0000f, 145.0000f, 144.0000f, 142.0000f, 147.0000f, 153.0000f, 148.0000f, 148.0000f, 155.0000f, 138.0000f, 0.0000f};
    static final float[] MID_G = {120.0000f, 176.0000f, 186.0000f, 188.0000f, 189.0000f, 190.0000f, 190.0000f, 189.0000f, 189.0000f, 189.0000f, 179.0000f, 165.0000f, 151.0000f, 137.0000f, 123.0000f, 109.0000f, 99.0000f, 91.0000f, 87.0000f, 82.0000f, 78.0000f, 79.0000f, 76.0000f, 78.0000f, 79.0000f, 78.0000f, 83.0000f, 82.0000f, 69.0000f, 0.0000f};
    static final float[] MID_B = {255.0000f, 254.0000f, 254.0000f, 255.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 255.0000f, 254.0000f, 255.0000f, 255.0000f, 254.0000f, 254.0000f, 253.0000f, 250.0000f, 246.0000f, 244.0000f, 242.0000f, 242.0000f, 245.0000f, 251.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 0.0000f};
    static final float[] MID_A = {0.8063f, 0.9914f, 0.9927f, 0.9960f, 0.9939f, 0.9927f, 0.9924f, 0.9922f, 0.9924f, 0.9937f, 0.9954f, 0.9908f, 0.9945f, 0.9940f, 0.9911f, 0.9884f, 0.9580f, 0.9056f, 0.8288f, 0.7563f, 0.6741f, 0.5997f, 0.5197f, 0.4281f, 0.3557f, 0.2962f, 0.2295f, 0.1901f, 0.0840f, 0.0001f};
    static final float[] CORE_R = {230.0000f, 255.0000f, 255.0000f, 254.0000f, 254.0000f, 254.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 255.0000f, 254.0000f, 254.0000f, 255.0000f, 255.0000f, 255.0000f, 254.0000f, 244.0000f, 224.0000f, 212.0000f, 202.0000f, 191.0000f, 182.0000f, 174.0000f, 181.0000f, 196.0000f};
    static final float[] CORE_G = {238.0000f, 254.0000f, 254.0000f, 254.0000f, 253.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 253.0000f, 253.0000f, 254.0000f, 254.0000f, 245.0000f, 228.0000f, 207.0000f, 192.0000f, 179.0000f, 169.0000f, 161.0000f, 153.0000f, 157.0000f, 163.0000f};
    static final float[] CORE_B = {218.0000f, 254.0000f, 255.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 255.0000f, 255.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 255.0000f, 255.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 254.0000f, 249.0000f, 240.0000f, 229.0000f, 217.0000f, 206.0000f, 221.0000f, 255.0000f};
    static final float[] CORE_A = {0.8535f, 0.9991f, 0.9992f, 0.9976f, 0.9972f, 0.9975f, 0.9986f, 0.9992f, 0.9993f, 0.9993f, 0.9995f, 0.9991f, 0.9996f, 0.9991f, 0.9973f, 0.9965f, 0.9985f, 0.9990f, 0.9966f, 0.9975f, 0.9963f, 0.9956f, 0.9908f, 0.9490f, 0.8551f, 0.7437f, 0.6084f, 0.4950f, 0.3857f, 0.2730f};
    static final float[] RING_T = {0.0000f, 0.0333f, 0.0667f, 0.1000f, 0.1170f, 0.1670f, 0.2170f, 0.2670f, 0.3170f, 0.3670f, 0.4170f, 0.4670f, 0.5170f};
    static final float[] RING_D = {0.0000f, 1.1200f, 2.0000f, 2.7700f, 3.1700f, 3.8500f, 4.4700f, 4.9800f, 5.4000f, 5.7200f, 5.9400f, 6.0400f, 6.1500f};
    static final float[] RING_AT = {0.0000f, 0.1200f, 0.3700f, 0.4700f, 0.5200f, 0.5700f, 0.6200f};
    static final float[] RING_A = {0.9000f, 0.9100f, 0.8000f, 0.6200f, 0.5000f, 0.3900f, 0.0000f};

    private static float lerp(float[] xs, float[] ys, float x) {
        if (x <= xs[0]) return ys[0];
        int last = xs.length - 1;
        if (x >= xs[last]) return ys[last];
        int i = 1;
        while (xs[i] < x) i++;
        float f = (x - xs[i - 1]) / (xs[i] - xs[i - 1]);
        return ys[i - 1] + (ys[i] - ys[i - 1]) * f;
    }

    /** @return false once the whole effect (beam and ring) has ended. */
    public static boolean fill(float tau, Sample s) {
        boolean beam = tau >= 0f && tau < DURATION;
        if (beam) {
            s.haloWidth = lerp(T, HALO_W, tau);
            s.midWidth = lerp(T, MID_W, tau);
            s.coreWidth = lerp(T, CORE_W, tau);
            s.halo[0] = lerp(T, HALO_R, tau); s.halo[1] = lerp(T, HALO_G, tau); s.halo[2] = lerp(T, HALO_B, tau); s.halo[3] = lerp(T, HALO_A, tau);
            s.mid[0] = lerp(T, MID_R, tau);   s.mid[1] = lerp(T, MID_G, tau);   s.mid[2] = lerp(T, MID_B, tau);   s.mid[3] = lerp(T, MID_A, tau);
            s.core[0] = lerp(T, CORE_R, tau); s.core[1] = lerp(T, CORE_G, tau); s.core[2] = lerp(T, CORE_B, tau); s.core[3] = lerp(T, CORE_A, tau);
        } else {
            s.halo[3] = s.mid[3] = s.core[3] = 0f;
        }
        boolean ring = tau >= 0f && tau < RING_DURATION;
        s.ringDiameter = ring ? lerp(RING_T, RING_D, tau) : 0f;
        s.ringAlpha = ring ? lerp(RING_AT, RING_A, tau) : 0f;
        return beam || ring;
    }

    /** Colour a viewer sees in a region over the given background (0-255), for testing. region: 0 halo, 1 mid, 2 core. */
    public static float[] composite(Sample s, int region, float[] bg) {
        float[][] layers = {s.halo, s.mid, s.core};
        float[] c = bg.clone();
        for (int i = 0; i <= region; i++) {
            float a = layers[i][3];
            for (int k = 0; k < 3; k++) c[k] = layers[i][k] * a + c[k] * (1 - a);
        }
        return c;
    }
}
