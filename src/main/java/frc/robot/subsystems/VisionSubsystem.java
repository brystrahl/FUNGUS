package frc.robot.subsystems;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.Vision;
import java.util.List;
import java.util.Optional;
import org.photonvision.PhotonCamera;
import org.photonvision.targeting.PhotonPipelineResult;
import org.photonvision.targeting.PhotonTrackedTarget;

public class VisionSubsystem extends SubsystemBase {

    private final PhotonCamera m_camera = new PhotonCamera(Vision.kCameraName);
    private PhotonPipelineResult m_latestResult = new PhotonPipelineResult();

    @Override
    public void periodic() {
        // PhotonVision 2026: consume all buffered results and keep the newest
        List<PhotonPipelineResult> unread = m_camera.getAllUnreadResults();
        if (!unread.isEmpty()) {
            m_latestResult = unread.get(unread.size() - 1);
        }

        SmartDashboard.putBoolean("Vision/HasTargets",  hasTargets());
        SmartDashboard.putBoolean("Vision/Connected",   isCameraConnected());
        SmartDashboard.putNumber ("Vision/BestYawDeg",  getBestTargetYawDeg().orElse(0.0));
        SmartDashboard.putNumber ("Vision/BestTagId",   getBestTargetFiducialId().orElse(-1));
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public boolean hasTargets() {
        return m_latestResult.hasTargets();
    }

    public boolean isCameraConnected() {
        return m_camera.isConnected();
    }

    public Optional<PhotonTrackedTarget> getBestTarget() {
        if (!hasTargets()) return Optional.empty();
        return Optional.ofNullable(m_latestResult.getBestTarget());
    }

    public Optional<Double> getBestTargetYawDeg() {
        return getBestTarget().map(PhotonTrackedTarget::getYaw);
    }

    public Optional<Integer> getBestTargetFiducialId() {
        return getBestTarget().map(PhotonTrackedTarget::getFiducialId);
    }

    /**
     * Switch the camera pipeline (e.g. 0 = AprilTag, 1 = note detection).
     * Wire this to a button in RobotContainer if you use multiple pipelines.
     */
    public void setPipeline(int pipelineIndex) {
        m_camera.setPipelineIndex(pipelineIndex);
    }
}
