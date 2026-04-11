package frc.robot.subsystems;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj.Filesystem;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.Drive;
import java.io.File;
import swervelib.SwerveDrive;
import swervelib.parser.SwerveParser;
import swervelib.telemetry.SwerveDriveTelemetry;
import swervelib.telemetry.SwerveDriveTelemetry.TelemetryVerbosity;

public class SwerveSubsystem extends SubsystemBase {

    private final SwerveDrive m_swerveDrive;
    private final Field2d m_field = new Field2d();

    public SwerveSubsystem() {
        File swerveDir = new File(Filesystem.getDeployDirectory(), "swerve");

        SwerveDriveTelemetry.verbosity = TelemetryVerbosity.HIGH;

        try {
            m_swerveDrive = new SwerveParser(swerveDir)
                .createSwerveDrive(Drive.kMaxSpeedMetersPerSecond);
        } catch (Exception ex) {
            throw new RuntimeException(
                "Failed to load YAGSL config from: " + swerveDir.getAbsolutePath(),
                ex);
        }

        SmartDashboard.putData("Field", m_field);
    }

    @Override
    public void periodic() {
        m_field.setRobotPose(getPose());
        m_swerveDrive.updateOdometry();

        SmartDashboard.putNumber("Drive/HeadingDeg", getHeadingDegrees());
        SmartDashboard.putNumber("Drive/PoseX", getPose().getX());
        SmartDashboard.putNumber("Drive/PoseY", getPose().getY());
    }

    public void drive(
            double xSpeedMetersPerSec,
            double ySpeedMetersPerSec,
            double rotRadPerSec,
            boolean fieldRelative) {
        m_swerveDrive.drive(
            new Translation2d(xSpeedMetersPerSec, ySpeedMetersPerSec),
            rotRadPerSec,
            fieldRelative,
            true);
    }

    public void stop() {
        m_swerveDrive.drive(new Translation2d(), 0.0, false, true);
    }

    public void setChassisSpeeds(ChassisSpeeds speeds) {
        m_swerveDrive.setChassisSpeeds(speeds);
    }

    public ChassisSpeeds getRobotRelativeSpeeds() {
        return m_swerveDrive.getRobotVelocity();
    }

    public void zeroGyro() {
        m_swerveDrive.zeroGyro();
    }

    public double getHeadingDegrees() {
        return m_swerveDrive.getOdometryHeading().getDegrees();
    }

    public Pose2d getPose() {
        return m_swerveDrive.getPose();
    }

    public void resetOdometry(Pose2d pose) {
        m_swerveDrive.resetOdometry(pose);
    }

}


