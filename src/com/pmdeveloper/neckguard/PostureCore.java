package com.pmdeveloper.neckguard;

/**
 * Cervical spine load biomechanics & posture scoring core for NeckGuard.
 */
public final class PostureCore {
    private PostureCore() {}

    public static final class PostureReading {
        public final double forwardFlexionDeg; // 0 = upright eye-level, 60 = severe hunch
        public final double cervicalLoadKg;
        public final String zone; // GOOD, WARN, ALERT

        public PostureReading(double forwardFlexionDeg, double cervicalLoadKg, String zone) {
            this.forwardFlexionDeg = forwardFlexionDeg;
            this.cervicalLoadKg = cervicalLoadKg;
            this.zone = zone;
        }
    }

    /**
     * Computes forward neck flexion (deg from vertical holding) & estimated cervical load in kg
     * piecewise-interpolated from the Hansraj cervical stress model.
     */
    public static PostureReading evaluate(double gx, double gy, double gz) {
        double g = Math.sqrt(gx * gx + gy * gy + gz * gz);
        if (g < 0.1) return new PostureReading(0, 5.0, "GOOD");
        // Phone upright pitch: atan2(gy, sqrt(gx^2 + gz^2)) -> 90 deg is vertical, 0 deg is flat on table
        double uprightDeg = Math.toDegrees(Math.atan2(Math.max(0.0, gy), Math.sqrt(gx * gx + gz * gz)));
        double flexion = Math.max(0.0, Math.min(75.0, 75.0 - uprightDeg));

        double load;
        if (flexion <= 15.0) {
            load = 5.0 + (flexion / 15.0) * (12.2 - 5.0);
        } else if (flexion <= 30.0) {
            load = 12.2 + ((flexion - 15.0) / 15.0) * (18.1 - 12.2);
        } else if (flexion <= 45.0) {
            load = 18.1 + ((flexion - 30.0) / 15.0) * (22.2 - 18.1);
        } else {
            load = 22.2 + Math.min(1.0, (flexion - 45.0) / 15.0) * (27.2 - 22.2);
        }
        String zone = flexion <= 18.0 ? "GOOD" : (flexion <= 34.0 ? "WARN" : "ALERT");
        return new PostureReading(flexion, load, zone);
    }

    public static int computeDailyScore(int goodTicks, int totalTicks) {
        if (totalTicks <= 0) return 92;
        return Math.max(20, Math.min(100, (int) Math.round((goodTicks * 100.0) / totalTicks)));
    }
}
