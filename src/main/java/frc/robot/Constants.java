package frc.robot;

public final class Constants {
    public static final class Drive {
        // Driver tuning
        public static final double kMaxSpeedMetersPerSecond = 4.0; // smaller number makes robot drive slower
        public static final double kDriveTurnModifier = 0.7; // smaller number makes robot turn slower
        public static final double kMaxAngularSpeedRadPerSec = Math.PI * kDriveTurnModifier;
        public static final double kStickDeadband = 0.25;
        public static final double kTwistDeadband = 0.4;
    }

    public static final class OperatorConstants {
        public static final int kDriverControllerPort = 0;
        public static final int kDriveXAxis = 0; // Logitech X
        public static final int kDriveYAxis = 1; // Logitech Y
        public static final int kDriveRotAxis = 2; // Logitech twist
    }

    public static final class IntakeConstants {
        // Motor CAN IDs
        public static final int kPivotMotorId = 16;
        public static final int kRollerMotorId = 15;

        // Current limits (amps)
        public static final int kPivotCurrentLimit  = 50;
        public static final int kRollerCurrentLimit = 30;

        // Pivot position control (RIO PID, motor rotations)
        public static final double kPivotUpPosition = 0.0;
        public static final double kPivotDownPosition = 6.2; // tune this for height - 0 is all the way up
        public static final double kPivotKp = 0.02;
        public static final double kPivotUpKp = 0.06;
        public static final double kPivotKi = 0.0;
        public static final double kPivotKd = 0.0;
        public static final double kPivotMaxOutput = 0.2;
        public static final double kPivotPositionTolerance = 1.0;

        public static final double kPivotOutCmd      = 0.35;
        public static final double kPivotInCmd       = -0.35;
        public static final double kRollerIntakeCmd  = 1.0;
        public static final double kRollerStopCmd    = 0.0;
    }

    public static final class ShooterConstants {
        // Motor CAN IDs
        public static final int kShooterMotorId = 14;
        public static final int kIndexerMotorId = 17;

        // Current limits (amps)
        public static final int kShooterCurrentLimit = 60;
        public static final int kIndexerCurrentLimit = 40;

        // Commands / tuning
        public static final double kShooterCmd          = 0.70;
        public static final double kIndexerFeedCmd      = 0.60;
    }

    public static final class Vision {
        public static final String kCameraName = "FrontCam";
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
        public static final double kAutoIntakeDurationSec = 5.0;
        public static final double kAutoShootDurationSec = 5.0;
    }
}
