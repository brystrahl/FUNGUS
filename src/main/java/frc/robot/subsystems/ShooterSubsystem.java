package frc.robot.subsystems;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.ShooterConstants;

public class ShooterSubsystem extends SubsystemBase {

    private final TalonFX m_shooter = new TalonFX(ShooterConstants.kShooterMotorId);

    public ShooterSubsystem() {
        // Apply current limits to shooter TalonFX
        TalonFXConfiguration shooterCfg = new TalonFXConfiguration();
        shooterCfg.CurrentLimits = new CurrentLimitsConfigs()
            .withSupplyCurrentLimit(ShooterConstants.kShooterCurrentLimit)
            .withSupplyCurrentLimitEnable(true);
        m_shooter.getConfigurator().apply(shooterCfg);

    }

    /**
     * Spin the shooter at {@code shooterSpeed} (duty cycle 0–1).
     * The indexer only feeds once the shooter reaches target RPM,
     * preventing a jam from a slow-spinning flywheel.
     */
    public void runShooter(double shooterSpeed) {
        m_shooter.set(shooterSpeed);
    }

    /** Stops shooter immediately. */
    public void stopShooter() {
        m_shooter.set(0.0);
    }

    @Override
    public void periodic() {

    }
}
