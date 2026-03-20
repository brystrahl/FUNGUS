package frc.robot.subsystems;

import com.revrobotics.spark.SparkMax;
import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.IntakeConstants;

public class IntakeSubsystem extends SubsystemBase {

    private final SparkMax m_pivot  = new SparkMax(IntakeConstants.kPivotMotorId,  MotorType.kBrushless);
    private final SparkMax m_roller = new SparkMax(IntakeConstants.kRollerMotorId, MotorType.kBrushless);
    private final RelativeEncoder m_pivotEncoder = m_pivot.getEncoder();
    private final PIDController m_pivotPid = new PIDController(
        IntakeConstants.kPivotKp,
        IntakeConstants.kPivotKi,
        IntakeConstants.kPivotKd);

    private double m_pivotTarget = IntakeConstants.kPivotUpPosition;

    public IntakeSubsystem() {
        SparkMaxConfig pivotCfg = new SparkMaxConfig();
        pivotCfg.smartCurrentLimit(IntakeConstants.kPivotCurrentLimit);
        pivotCfg.inverted(true);
        m_pivot.configure(pivotCfg, ResetMode.kResetSafeParameters, PersistMode.kNoPersistParameters);

        // Roller config: current-limited for game-piece stalls
        SparkMaxConfig rollerCfg = new SparkMaxConfig();
        rollerCfg.smartCurrentLimit(IntakeConstants.kRollerCurrentLimit);
        m_roller.configure(rollerCfg, ResetMode.kResetSafeParameters, PersistMode.kNoPersistParameters);

        // Assume intake starts up at the "up" position.
        m_pivotEncoder.setPosition(IntakeConstants.kPivotUpPosition);
        m_pivotPid.setTolerance(IntakeConstants.kPivotPositionTolerance);

        SmartDashboard.putNumber("Intake/PivotKp", IntakeConstants.kPivotKp);
    }

    public void setRollerActive(boolean active) {
        m_roller.set(active
            ? IntakeConstants.kRollerIntakeCmd
            : IntakeConstants.kRollerStopCmd);
    }

    public void setPivotOut() {
        m_pivotTarget = IntakeConstants.kPivotDownPosition;
    }

    public void setPivotIn() {
        m_pivotTarget = IntakeConstants.kPivotUpPosition;
    }

    /**
     * Sets the intake system state.
     *
     * <p>When {@code active} is true the pivot deploys and the roller spins.
     * When false the roller stops and the pivot retracts.
     *
     * <p>NOTE: The pivot runs open-loop with a current limit to protect against
     * stalling at the hard stop. Once position feedback is wired up, replace
     * the duty-cycle calls with closed-loop position control.
     */
    public void setSystemState(boolean active) {
        if (active) {
            setPivotOut();
            setRollerActive(true);
        } else {
            setRollerActive(false);
           setPivotIn();
        }
    }

    @Override
    public void periodic() {
        double currentPosition = m_pivotEncoder.getPosition();
        double currentKp = m_pivotTarget <= currentPosition
            ? IntakeConstants.kPivotUpKp
            : IntakeConstants.kPivotKp;
        m_pivotPid.setP(currentKp);

        double pivotOutput = m_pivotPid.calculate(
            currentPosition, m_pivotTarget);
        pivotOutput = MathUtil.clamp(
            pivotOutput,
            -IntakeConstants.kPivotMaxOutput,
            IntakeConstants.kPivotMaxOutput);
        m_pivot.set(pivotOutput);

        SmartDashboard.putNumber("Intake/PivotCurrentAmps",  m_pivot.getOutputCurrent());
        SmartDashboard.putNumber("Intake/RollerCurrentAmps", m_roller.getOutputCurrent());
        SmartDashboard.putNumber("Intake/PivotPosition",     m_pivotEncoder.getPosition());
        SmartDashboard.putNumber("Intake/PivotKp",           currentKp);
        SmartDashboard.putNumber("Intake/PivotTarget",       m_pivotTarget);
        SmartDashboard.putBoolean("Intake/PivotAtTarget",    m_pivotPid.atSetpoint());
        SmartDashboard.putNumber("Intake/MotorOutput", pivotOutput);
    }
}
