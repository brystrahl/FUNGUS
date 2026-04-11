package frc.robot;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.shuffleboard.Shuffleboard;
import edu.wpi.first.wpilibj.shuffleboard.ShuffleboardTab;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.RunCommand;
import edu.wpi.first.wpilibj2.command.button.JoystickButton;
import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import com.pathplanner.lib.config.PIDConstants;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.controllers.PPHolonomicDriveController;
import frc.robot.Constants.Drive;
import frc.robot.Constants.OperatorConstants;
import frc.robot.Constants.AutoConstants;
import frc.robot.subsystems.IntakeSubsystem;
import frc.robot.subsystems.ShooterSubsystem;
import frc.robot.subsystems.SwerveSubsystem;
// import frc.robot.subsystems.VisionSubsystem;

public class RobotContainer {

    // Subsystems
    private final SwerveSubsystem  m_swerve  = new SwerveSubsystem();
    private final IntakeSubsystem  m_intake  = new IntakeSubsystem();
    private final ShooterSubsystem m_shooter = new ShooterSubsystem();
    // private final VisionSubsystem  m_vision  = new VisionSubsystem();

    // Field-relative toggle state (default: on)
    private boolean m_fieldRelative = true;

    // Intake toggle state (default: off)
    private boolean m_intakeActive = false;

    // Autonomous selector
    private SendableChooser<Command> m_autoChooser;

    // Joystick (Logitech Extreme 3D Pro)
    private final Joystick m_driverController =
        new Joystick(OperatorConstants.kDriverControllerPort);

    public RobotContainer() {
        configureAuto();
        configureShuffleboard();
        configureDefaultCommands();
        configureBindings();
    }

    // ── Shuffleboard ──────────────────────────────────────────────────────────

    private void configureShuffleboard() {
        ShuffleboardTab driverTab = Shuffleboard.getTab("Driver");
        driverTab.addBoolean("Field Relative",    () -> m_fieldRelative);
        driverTab.addNumber("Gyro Heading (deg)", m_swerve::getHeadingDegrees);
        driverTab.addNumber("Pose X (m)",         () -> m_swerve.getPose().getX());
        driverTab.addNumber("Pose Y (m)",         () -> m_swerve.getPose().getY());
        driverTab.add("Zero Gyro",
            new InstantCommand(m_swerve::zeroGyro, m_swerve));

        ShuffleboardTab shooterTab = Shuffleboard.getTab("Shooter");

        ShuffleboardTab autoTab = Shuffleboard.getTab("Auton");
        autoTab.add("Auto Selector", m_autoChooser);

        // Vision temporarily disabled. Uncomment to re-enable.
        // ShuffleboardTab visionTab = Shuffleboard.getTab("Vision");
        // visionTab.addBoolean("Has Target",     m_vision::hasTargets);
        // visionTab.addNumber("Best Yaw (deg)",  () -> m_vision.getBestTargetYawDeg().orElse(0.0));
        // visionTab.addNumber("Best Tag ID",     () -> m_vision.getBestTargetFiducialId().orElse(-1));
        // visionTab.addBoolean("Cam Connected",  m_vision::isCameraConnected);
    }

    // ── Default Commands ──────────────────────────────────────────────────────

    private void configureDefaultCommands() {
        m_swerve.setDefaultCommand(new RunCommand(() -> {
            double xInput = -MathUtil.applyDeadband(
                m_driverController.getRawAxis(OperatorConstants.kDriveYAxis),
                Drive.kStickDeadband);
            double yInput = -MathUtil.applyDeadband(
                m_driverController.getRawAxis(OperatorConstants.kDriveXAxis),
                Drive.kStickDeadband);
            double rotInput = -MathUtil.applyDeadband(
                m_driverController.getRawAxis(OperatorConstants.kDriveRotAxis),
                Drive.kTwistDeadband);

            m_swerve.drive(
                xInput   * Drive.kMaxSpeedMetersPerSecond,
                yInput   * Drive.kMaxSpeedMetersPerSecond,
                rotInput * Drive.kMaxAngularSpeedRadPerSec,
                m_fieldRelative);
        }, m_swerve));
    }

    // ── Button Bindings ───────────────────────────────────────────────────────

    private void configureBindings() {
        // TRIGGER (1): Spin shooter; indexer engages only once shooter is at speed.
        new JoystickButton(m_driverController, 1)
            .whileTrue(new RunCommand(
                () -> m_shooter.runShooter(Constants.ShooterConstants.kShooterCmd),
                m_shooter))
            .onFalse(new InstantCommand(m_shooter::stopShooter, m_shooter));

        // BUTTON 2 (Thumb): Run intake rollers while held.
        new JoystickButton(m_driverController, 2)
            .onTrue(new InstantCommand(() -> {
                m_intakeActive = !m_intakeActive;
                m_intake.setRollerActive(m_intakeActive);
            }, m_intake));

        // // BUTTON 4: Pivot intake out.
        new JoystickButton(m_driverController, 5)
            .onTrue(new InstantCommand(m_intake::setPivotOut, m_intake));

        // // BUTTON 5: Pivot intake in.
        new JoystickButton(m_driverController, 3)
            .onTrue(new InstantCommand(m_intake::setPivotIn, m_intake));


        // BUTTON 12: Zero gyro (also resets field-relative heading reference).
        new JoystickButton(m_driverController, 12)
            .onTrue(new InstantCommand(m_swerve::zeroGyro, m_swerve));
    }

    // ── Autonomous ────────────────────────────────────────────────────────────

    public Command getAutonomousCommand() {
        return m_autoChooser.getSelected();
    }

    private void configureAuto() {
        // Register named commands used by PathPlanner autos
        NamedCommands.registerCommand("drop intake",
            new InstantCommand(m_intake::setPivotOut, m_intake));
        NamedCommands.registerCommand("run intake",
            new RunCommand(() -> m_intake.setRollerActive(true), m_intake)
                .withTimeout(AutoConstants.kAutoIntakeDurationSec)
                .andThen(() -> m_intake.setRollerActive(false)));
        NamedCommands.registerCommand("shoot",
            new RunCommand(() -> m_shooter.runShooter(Constants.ShooterConstants.kShooterCmd), m_shooter)
                .withTimeout(AutoConstants.kAutoShootDurationSec)
                .andThen(m_shooter::stopShooter));

        try {
            RobotConfig config = RobotConfig.fromGUISettings();

            AutoBuilder.configure(
                m_swerve::getPose,
                m_swerve::resetOdometry,
                m_swerve::getRobotRelativeSpeeds,
                m_swerve::setChassisSpeeds,
                new PPHolonomicDriveController(
                    new PIDConstants(
                        AutoConstants.kTranslationP,
                        AutoConstants.kTranslationI,
                        AutoConstants.kTranslationD),
                    new PIDConstants(
                        AutoConstants.kRotationP,
                        AutoConstants.kRotationI,
                        AutoConstants.kRotationD)),
                config,
                () -> DriverStation.getAlliance().orElse(Alliance.Blue) == Alliance.Red,
                m_swerve);

            m_autoChooser = AutoBuilder.buildAutoChooser();
        } catch (Exception ex) {
            DriverStation.reportError(
                "Failed to configure PathPlanner AutoBuilder: " + ex.getMessage(),
                ex.getStackTrace());
            m_autoChooser = new SendableChooser<>();
            m_autoChooser.setDefaultOption("None", Commands.none());
        }
    }
}
