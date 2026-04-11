package frc.robot.subsystems;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import java.util.Optional;

/**
 * Minimal Vision subsystem stub used when PhotonVision is not present.
 * This keeps the public API used by RobotContainer but does not depend on
 * PhotonVision libraries or HTTP streams.
 */
public class VisionSubsystem extends SubsystemBase {

    @Override
    public void periodic() {
        // Publish empty/no-target diagnostics so Shuffleboard keys exist.
        SmartDashboard.putBoolean("Vision/HasTargets", false);
        SmartDashboard.putBoolean("Vision/Connected", false);
        SmartDashboard.putNumber("Vision/BestYawDeg", 0.0);
        SmartDashboard.putNumber("Vision/BestTagId", -1);
    }

    public boolean hasTargets() { return false; }
    public boolean isCameraConnected() { return false; }
    public Optional<Double> getBestTargetYawDeg() { return Optional.empty(); }
    public Optional<Integer> getBestTargetFiducialId() { return Optional.empty(); }

    // Per-camera helpers return empties / defaults
    public String[] getCameraNames() { return new String[0]; }
    public boolean isCameraConnected(int index) { return false; }
    public Optional<Double> getLatestYawForCamera(int index) { return Optional.empty(); }
    public Optional<Integer> getLatestFiducialIdForCamera(int index) { return Optional.empty(); }
    public void setPipeline(int pipelineIndex) { /* no-op */ }
}
