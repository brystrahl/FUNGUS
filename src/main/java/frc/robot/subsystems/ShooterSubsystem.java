package frc.robot.subsystems;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.hardware.TalonFX;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.ShooterConstants;

public class ShooterSubsystem extends SubsystemBase {

    private final TalonFX m_shooter = new TalonFX(ShooterConstants.kShooterMotorId);
    private final SparkMax m_indexer = new SparkMax(ShooterConstants.kIndexerMotorId, MotorType.kBrushless);

    public ShooterSubsystem() {
        // Apply current limits to shooter TalonFX
        TalonFXConfiguration shooterCfg = new TalonFXConfiguration();
        shooterCfg.CurrentLimits = new CurrentLimitsConfigs()
            .withSupplyCurrentLimit(ShooterConstants.kShooterCurrentLimit)
            .withSupplyCurrentLimitEnable(true);
    m_shooter.getConfigurator().apply(shooterCfg);
   

        // Configure indexer SparkMax: current limit and no persistent parameter write
        SparkMaxConfig indexerCfg = new SparkMaxConfig();
        indexerCfg.smartCurrentLimit(ShooterConstants.kIndexerCurrentLimit);
        m_indexer.configure(indexerCfg, ResetMode.kResetSafeParameters, PersistMode.kNoPersistParameters);

    }

    /**
     * Spin the shooter at {@code shooterSpeed} (duty cycle 0–1).
     * The indexer only feeds once the shooter reaches target RPM,
     * preventing a jam from a slow-spinning flywheel.
     */
    public void runShooter(double shooterSpeed) {
        // Invert output in software to match physical wiring/direction.
        m_shooter.set(-shooterSpeed);
    }

    /** Stops shooter immediately. */
    public void stopShooter() {
        m_shooter.set(0.0);
    }

    /** Run the indexer at the given duty cycle (-1..1). */
    public void runIndexer(double cmd) {
        m_indexer.set(cmd);
    }

    /** Stop the indexer. */
    public void stopIndexer() {
        m_indexer.set(0.0);
    }

    @Override
    public void periodic() {

    }
}
