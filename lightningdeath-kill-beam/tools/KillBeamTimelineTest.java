package com.lightningdeath;

import java.nio.file.*;
import java.util.*;

/** Compares the model against EVERY raw 60 fps measurement taken from the video. Usage: java ...Test raw.csv */
public class KillBeamTimelineTest {
    public static void main(String[] a) throws Exception {
        float[] sky = {0, 0, 2};
        KillBeamTimeline.Sample s = new KillBeamTimeline.Sample();
        double worst = 0, sum = 0; int cnt = 0; double wW = 0;
        // csv: tau,haloW,midW,coreW,haloRGB(3),midRGB(3),coreRGB(3)  (haloW<=0 means not measurable)
        for (String line : Files.readAllLines(Path.of(a[0]))) {
            String[] p = line.split(",");
            float tau = Float.parseFloat(p[0]);
            double[] v = new double[p.length]; for (int i = 0; i < p.length; i++) v[i] = Double.parseDouble(p[i]);
            KillBeamTimeline.fill(tau, s);
            float[] m = KillBeamTimeline.composite(s, 1, sky), c = KillBeamTimeline.composite(s, 2, sky);
            double e = 0; int n = 0;
            for (int k = 0; k < 3; k++) { e += Math.abs(m[k] - v[7 + k]); e += Math.abs(c[k] - v[10 + k]); n += 2; }
            e /= n; worst = Math.max(worst, e); sum += e; cnt++;
            if (v[2] > 0) wW = Math.max(wW, Math.abs(s.midWidth - v[2]));
            if (v[3] > 0) wW = Math.max(wW, Math.abs(s.coreWidth - v[3]));
        }
        System.out.printf("frames=%d  mean colour error=%.1f/255  worst=%.1f/255  worst width error=%.3f blocks%n", cnt, sum / cnt, worst, wW);
        if (worst > 40 || wW > 0.15) { System.out.println("FAIL"); System.exit(1); }
        System.out.println("PASS");
    }
}
