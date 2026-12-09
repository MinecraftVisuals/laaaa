package com.lightningdeath;

import java.util.*;

/** Run: javac -d out src/main/java/com/lightningdeath/{KillBeamTimeline,BeamGeometry}.java tools/BeamGeometryTest.java && java -cp out com.lightningdeath.BeamGeometryTest */
public class BeamGeometryTest {
    record V(float x, float y, float z, float r, float g, float b, float a) {}

    static int failures = 0;
    static void check(boolean ok, String msg) { if (!ok) { failures++; if (failures <= 10) System.out.println("FAIL: " + msg); } }

    public static void main(String[] args) {
        KillBeamTimeline.Sample s = new KillBeamTimeline.Sample();
        float[] sky = {0, 0, 2};
        double worstColour = 0; int sampled = 0;
        float[][] cams = {{0, 5}, {5, 0}, {-3, -4}, {0, -8}, {0, 0}};   // camera->effect horizontal vectors
        for (float[] cam : cams) {
            float dx = cam[0], dz = cam[1], len = (float) Math.hypot(dx, dz);
            float rx = len > 1e-3 ? -dz / len : 1, rz = len > 1e-3 ? dx / len : 0;
            for (float tau = 0f; tau < 1.7f; tau += 0.05f) {
                if (!KillBeamTimeline.fill(tau, s)) continue;
                List<V> vs = new ArrayList<>();
                int quads = BeamGeometry.build(s, dx, dz, (x, y, z, r, g, b, a) -> vs.add(new V(x, y, z, r, g, b, a)));
                check(vs.size() == quads * 4, "vertex count != 4*quads at tau=" + tau);
                int ringStart = quads - (s.ringAlpha > 0.002f && s.ringDiameter > 0.05f ? BeamGeometry.RING_SEGMENTS : 0);

                // --- beam quads: winding + coverage
                for (int q = 0; q < ringStart; q++) {
                    V a = vs.get(q * 4), b = vs.get(q * 4 + 1), c = vs.get(q * 4 + 2), d = vs.get(q * 4 + 3);
                    float[] u = {a.x * rx + a.z * rz, b.x * rx + b.z * rz, c.x * rx + c.z * rz, d.x * rx + d.z * rz};
                    float[] y = {a.y, b.y, c.y, d.y};
                    double area = 0;
                    for (int i = 0; i < 4; i++) { int j = (i + 1) % 4; area += u[i] * y[j] - u[j] * y[i]; }
                    check(area > 0, "beam quad not counter-clockwise for viewer at tau=" + tau + " cam=" + Arrays.toString(cam));
                    // vertices must lie in a plane facing the camera (perpendicular to the view direction)
                    if (len > 1e-3) check(Math.abs((a.x * dx + a.z * dz) / len) < 1e-4 && Math.abs((c.x * dx + c.z * dz) / len) < 1e-4, "beam not facing camera");
                }
                for (float uu = -1.2f; uu <= 1.2f; uu += 0.013f) {
                    int cover = 0; float[] col = sky.clone();
                    for (int q = 0; q < ringStart; q++) {
                        V a = vs.get(q * 4), c = vs.get(q * 4 + 2);
                        float u0 = a.x * rx + a.z * rz, u1 = c.x * rx + c.z * rz;
                        if (uu >= u0 && uu < u1) {
                            cover++;
                            for (int k = 0; k < 3; k++) col[k] = new float[] {a.r, a.g, a.b}[k] * 255f * a.a + col[k] * (1 - a.a);
                        }
                    }
                    check(cover <= 1, "overlapping beam quads at u=" + uu + " tau=" + tau);
                    // expected composite over the End sky from the timeline model
                    float au = Math.abs(uu);
                    int region = au < s.coreWidth / 2 ? 2 : au < s.midWidth / 2 ? 1 : au < s.haloWidth / 2 ? 0 : -1;
                    if (region >= 0 && Math.abs(au - s.coreWidth / 2) > 0.02 && Math.abs(au - s.midWidth / 2) > 0.02 && Math.abs(au - s.haloWidth / 2) > 0.02) {
                        float[] exp = KillBeamTimeline.composite(s, region, sky);
                        double e = (Math.abs(exp[0] - col[0]) + Math.abs(exp[1] - col[1]) + Math.abs(exp[2] - col[2])) / 3;
                        worstColour = Math.max(worstColour, e); sampled++;
                    } else if (region < 0) check(cover == 0, "geometry outside halo at u=" + uu);
                }

                // --- ring quads: winding from above + alpha gradient
                for (int q = ringStart; q < quads; q++) {
                    V a = vs.get(q * 4), b = vs.get(q * 4 + 1), c = vs.get(q * 4 + 2), d = vs.get(q * 4 + 3);
                    V[] p = {a, b, c, d}; double area = 0;
                    for (int i = 0; i < 4; i++) { int j = (i + 1) % 4; area += p[i].x * (-p[j].z) - p[j].x * (-p[i].z); }
                    check(area > 0, "ring quad not counter-clockwise from above");
                    check(a.a > b.a && d.a > c.a, "ring alpha should fall off outward");
                }
            }
        }
        System.out.printf("samples=%d  worst colour error vs model=%.3f/255  failures=%d%n", sampled, worstColour, failures);
        check(worstColour < 1.0, "composite does not match timeline model");
        System.out.println(failures == 0 ? "PASS" : "FAIL");
        if (failures != 0) System.exit(1);
    }
}
