package com.slopeconnector.hotfix;

public final class SmoothElevationHarness {
    public static void main(String[] args) {
        ArcPath.Result result = SmoothElevationArcPath.build(12.0, 4.0);
        if (!result.valid() || result.samples().size() < 32) throw new AssertionError("invalid smootherstep elevation result");
        int n = result.samples().size();
        ArcPath.Sample first = result.samples().get(0);
        ArcPath.Sample last = result.samples().get(n-1);
        if (Math.abs(first.s()) > 1e-9 || Math.abs(first.o()) > 1e-9) throw new AssertionError("bad start");
        if (Math.abs(last.s()-12.0)>1e-6 || Math.abs(last.o()-4.0)>1e-6) throw new AssertionError("bad end");
        if (Math.abs(first.ns()) > 1e-10 || Math.abs(last.ns()) > 1e-10) throw new AssertionError("endpoint tangent not level");

        // Finite MC prism segments immediately next to both endpoints must already be extremely
        // shallow; no flat-landing shoulder and no late vertical snap are allowed.
        double startGrade1 = grade(result.samples().get(0), result.samples().get(1));
        double startGrade2 = grade(result.samples().get(1), result.samples().get(2));
        double endGrade1 = grade(result.samples().get(n-2), result.samples().get(n-1));
        double endGrade2 = grade(result.samples().get(n-3), result.samples().get(n-2));
        if (Math.abs(startGrade1) > 0.002 || Math.abs(endGrade1) > 0.002)
            throw new AssertionError("first/last physical segment is too steep");
        if (Math.abs(startGrade2) < Math.abs(startGrade1) || Math.abs(endGrade2) < Math.abs(endGrade1))
            throw new AssertionError("grade should grow smoothly away from endpoints");

        ArcPath.Sample middle=result.samples().get(n/2);
        if (Math.abs(middle.ns()) < 0.10) throw new AssertionError("middle never develops meaningful grade");
        double previous=-1.0;
        for (ArcPath.Sample sample:result.samples()) {
            if (sample.distance()+1e-9<previous) throw new AssertionError("non-monotonic arc distance");
            previous=sample.distance();
        }
        System.out.println("smooth elevation finite-segment harness passed");
    }

    private static double grade(ArcPath.Sample a, ArcPath.Sample b) {
        double ds=b.s()-a.s();
        return Math.abs(ds)<1e-12?Double.POSITIVE_INFINITY:(b.o()-a.o())/ds;
    }
}
