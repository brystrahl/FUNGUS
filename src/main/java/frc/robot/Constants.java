package frc.robot;

public final class Constants {
    public static final class Drive {
        // Driver tuning
        public static final double kMaxSpeedMetersPerSecond = 5.2; // smaller number makes robot drive slower
        public static final double kDriveTurnModifier = 2.0; // smaller number makes robot turn slower was 0.7
        public static final double kMaxAngularSpeedRadPerSec = Math.PI * kDriveTurnModifier;
        public static final double kStickDeadband = 0.05; //0.25
        public static final double kTwistDeadband = 0.05; //0.4
    }

    public static final class OperatorConstants {
        public static final int kDriverControllerPort = 0;
        public static final int kDriveXAxis = 0; // Logitech X
        public static final int kDriveYAxis = 1; // Logitech Y
        public static final int kDriveRotAxis = 2; // Logitech twist
    }

    // Intake removed: no intake-related constants

    public static final class ShooterConstants {
        // Motor CAN IDs
        public static final int kShooterMotorId = 14;
        public static final int kIndexerMotorId = 17;

        // Current limits (amps)
        public static final int kShooterCurrentLimit = 60;
        public static final int kIndexerCurrentLimit = 40;

        // Commands / tuning
        public static final double kShooterCmd          = 0.60;
        public static final double kIndexerFeedCmd      = 0.70;
    }

    public static final class Vision {
        // Camera names published by the driver station / PhotonVision. If you
        // have two webcams, list both names here in order of preference.
        // Change these to match the camera names configured in PhotonVision.
        public static final String[] kCameraNames = { "FrontCam", "RearCam" };
        // PhotonVision host/address and HTTP port. When running PhotonVision on
        // a Raspberry Pi set this to the Pi's hostname or IP on the robot
        // network (e.g. "photonvision.local" or "10.xx.yy.2").
        public static final String kPhotonVisionHost = "photonvision.local";
        public static final int    kPhotonVisionPort = 5800;
    }

    public static final class AutoConstants {
        // PathPlanner PID values (tune on-robot)
        public static final double kTranslationP = 5.0;
        public static final double kTranslationI = 0.0;
        public static final double kTranslationD = 0.0;

        public static final double kRotationP = 4.0;
        public static final double kRotationI = 0.0;
        public static final double kRotationD = 0.0;

    // Named command durations (seconds)
        public static final double kAutoShootDurationSec = 5.0;
        public static final double kAutoIndexerDurationSec = 5.0;
    }
}
