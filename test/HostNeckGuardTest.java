import com.pmdeveloper.neckguard.PostureCore;

public class HostNeckGuardTest {
    public static void main(String[] args) {
        // 1. Neutral upright hold -> low load (~5 kg), GOOD zone
        PostureCore.PostureReading up = PostureCore.evaluate(0.0, 9.5, 2.4); // ~75 deg upright -> 0 deg flexion
        assert up.cervicalLoadKg <= 8.0 && "GOOD".equals(up.zone) : "Upright load off: " + up.cervicalLoadKg;

        // 2. Heavy downward text-neck (~60 deg forward tilt, screen near flat) -> ~27 kg, ALERT zone
        PostureCore.PostureReading hunch = PostureCore.evaluate(0.0, 2.5, 9.48); // ~14.7 deg upright -> ~60 deg flexion
        assert hunch.cervicalLoadKg >= 24.0 && "ALERT".equals(hunch.zone) : "Hunch load off: " + hunch.cervicalLoadKg + " zone=" + hunch.zone;

        // 3. Daily posture score calculation
        assert PostureCore.computeDailyScore(85, 100) == 85 : "Score calc off";

        System.out.println("HostNeckGuardTest: ALL 3 TESTS PASSED");
    }
}
