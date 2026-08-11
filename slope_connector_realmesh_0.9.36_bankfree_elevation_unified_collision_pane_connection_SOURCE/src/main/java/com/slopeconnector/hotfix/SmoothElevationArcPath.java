package com.slopeconnector.hotfix;

import java.util.ArrayList;
import java.util.List;

/**
 * Bank-free smooth elevation profile for two-point UP/DOWN connections.
 *
 * <p>The old explicit flat landing produced a visible shoulder once the finite prism samples reached
 * the end of that landing.  This version uses one 7th-order smoother-step over the entire usable run.
 * The first three derivatives vanish at both endpoint blocks, so the grade starts and ends much more
 * gently while still being controlled only by rise/run.</p>
 */
public final class SmoothElevationArcPath {
    private static final double EPS = 1.0E-9;
    private static final double SAMPLES_PER_BLOCK = 8.0;

    private SmoothElevationArcPath() {}

    public static Object buildObject(double run, double rise) { return build(run, rise); }
    public static boolean isValid(Object result) { return result instanceof ArcPath.Result path && path.valid(); }

    static ArcPath.Result build(double run, double rise) {
        if (!Double.isFinite(run) || !Double.isFinite(rise) || run < 0.05) {
            return ArcPath.Result.error("Z轴坡道的水平距离过短，无法生成平滑连接。");
        }
        double estimated = Math.hypot(run, rise);
        int segments = Math.max(24, Math.min(4096, (int)Math.ceil(estimated * SAMPLES_PER_BLOCK)));
        List<ArcPath.Sample> samples = new ArrayList<>(segments + 1);
        double distance = 0.0;
        double prevS = 0.0;
        double prevO = 0.0;

        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            double t2=t*t, t3=t2*t, t4=t3*t, t5=t4*t, t6=t5*t, t7=t6*t;
            // 7th-order smoother-step: h(0)=0, h(1)=1 and h', h'', h''' are zero at both ends.
            double h = 35.0*t4 - 84.0*t5 + 70.0*t6 - 20.0*t7;
            // dh/dt = 140 t^3 (1-t)^3; convert to dh/ds by dividing by run.
            double oneMinus = 1.0 - t;
            double dhDs = (140.0 * t3 * oneMinus * oneMinus * oneMinus) / run;
            if (i == 0 || i == segments) dhDs = 0.0;

            double s = run * t;
            double o = rise * h;
            double grade = rise * dhDs;
            double tangentLength = Math.hypot(1.0, grade);
            double ns = -grade / tangentLength;
            double no = 1.0 / tangentLength;

            if (i > 0) distance += Math.hypot(s - prevS, o - prevO);
            samples.add(new ArcPath.Sample(s, o, ns, no, distance));
            prevS = s;
            prevO = o;
        }
        return new ArcPath.Result(List.copyOf(samples), "");
    }
}
