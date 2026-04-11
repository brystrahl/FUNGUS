package frc.robot;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.shuffleboard.Shuffleboard;
import edu.wpi.first.wpilibj.shuffleboard.ShuffleboardTab;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.RunCommand;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import com.pathplanner.lib.config.PIDConstants;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.controllers.PPHolonomicDriveController;
import frc.robot.Constants.Drive;
import frc.robot.Constants.OperatorConstants;
import frc.robot.Constants.AutoConstants;
import frc.robot.subsystems.ShooterSubsystem;
import frc.robot.subsystems.SwerveSubsystem;

public class RobotContainer {

    // Subsystems
    private final SwerveSubsystem  m_swerve  = new SwerveSubsystem();
    private final ShooterSubsystem m_shooter = new ShooterSubsystem();

    // Field-relative toggle state (default: on)
    private boolean m_fieldRelative = true;

    // (Intake removed)

    // Autonomous selector
    private SendableChooser<Command> m_autoChooser;

    // Xbox controller initializing
    private final CommandXboxController m_driverController = new CommandXboxController(OperatorConstants.kDriverControllerPort);

    /* 
    // Joystick (Logitech Extreme 3D Pro)
    private final Joystick m_driverController =
        new Joystick(OperatorConstants.kDriverControllerPort);
    */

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

        // (Shooter Shuffleboard entries can be added here if desired)

        // USB camera registration removed per request. If you later want a
        // local RIO-attached camera visible in Shuffleboard, re-add a
        // CameraServer.startAutomaticCapture(...) call here.

        ShuffleboardTab autoTab = Shuffleboard.getTab("Auton");
        autoTab.add("Auto Selector", m_autoChooser);
    }

    // ── Default Commands ──────────────────────────────────────────────────────

    private void configureDefaultCommands() {
        m_swerve.setDefaultCommand(new RunCommand(() -> {
            double xInput = -MathUtil.applyDeadband(
                m_driverController.getLeftY(),
                Drive.kStickDeadband);
            double yInput = -MathUtil.applyDeadband(
                m_driverController.getLeftX(),
                Drive.kStickDeadband);
            double rotInput = -MathUtil.applyDeadband(
                m_driverController.getRightX(),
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

        m_driverController.rightTrigger().whileTrue(new RunCommand(
                () -> m_shooter.runShooter(Constants.ShooterConstants.kShooterCmd),
                m_shooter));
        
        m_driverController.rightTrigger().whileFalse(new InstantCommand(m_shooter::stopShooter, m_shooter));

/* 
        new JoystickButton(m_driverController, 1)
            .whileTrue(new RunCommand(
                () -> m_shooter.runShooter(Constants.ShooterConstants.kShooterCmd),
                m_shooter))
            .onFalse(new InstantCommand(m_shooter::stopShooter, m_shooter));
*/

        // Intake removed: left bumper intake toggle omitted.

/*             
        // BUTTON 2 (Thumb): Run intake rollers while held.
        new JoystickButton(m_driverController, 2)
            .onTrue(new InstantCommand(() -> {
                m_intakeActive = !m_intakeActive;
                m_intake.setRollerActive(m_intakeActive);
            }, m_intake));
*/            

    // Intake removed: pivot out binding omitted.

/*         
        new JoystickButton(m_driverController, 5)
            .onTrue(new InstantCommand(m_intake::setPivotOut, m_intake));
*/            

    // Intake removed: pivot in binding omitted.

/*         
        new JoystickButton(m_driverController, 3)
            .onTrue(new InstantCommand(m_intake::setPivotIn, m_intake));
*/

        m_driverController.button(7).onTrue(new InstantCommand(m_swerve::zeroGyro, m_swerve));
        // BUTTON 12: Zero gyro (also resets field-relative heading reference).
 
/*         
        new JoystickButton(m_driverController, 12)
            .onTrue(new InstantCommand(m_swerve::zeroGyro, m_swerve));
*/

        m_driverController.y().whileTrue(new RunCommand(
                () -> m_shooter.runIndexer(Constants.ShooterConstants.kIndexerFeedCmd),
                m_shooter));
        m_driverController.y().onFalse(new InstantCommand(m_shooter::stopIndexer, m_shooter));   
        // BUTTON 7: Run indexer forwards while held

/*         
        new JoystickButton(m_driverController, 7)
            .whileTrue(new RunCommand(
                () -> m_shooter.runIndexer(Constants.ShooterConstants.kIndexerFeedCmd),
                m_shooter))
            .onFalse(new InstantCommand(m_shooter::stopIndexer, m_shooter));
*/            

        m_driverController.leftTrigger().whileTrue(new RunCommand(
                () -> m_shooter.runIndexer(-Constants.ShooterConstants.kIndexerFeedCmd),
                m_shooter));
        m_driverController.leftTrigger().onFalse(new InstantCommand(m_shooter::stopIndexer, m_shooter));

    // BUTTON A: intake removed; no binding.

/*    
        // BUTTON 8: Run indexer in reverse while held
        new JoystickButton(m_driverController, 8)
            .whileTrue(new RunCommand(
                () -> m_shooter.runIndexer(-Constants.ShooterConstants.kIndexerFeedCmd),
                m_shooter))
            .onFalse(new InstantCommand(m_shooter::stopIndexer, m_shooter));
*/            

    }
    // ── Autonomous ────────────────────────────────────────────────────────────

    public Command getAutonomousCommand() {
        return m_autoChooser.getSelected();
    }

    private void configureAuto() {
        // Register named commands used by PathPlanner autos
        NamedCommands.registerCommand("shoot",
            new RunCommand(() -> m_shooter.runShooter(Constants.ShooterConstants.kShooterCmd), m_shooter)
                .withTimeout(AutoConstants.kAutoShootDurationSec)
                .andThen(m_shooter::stopShooter));
         NamedCommands.registerCommand("indexer",
             new RunCommand(() -> m_shooter.runIndexer(0), m_shooter)
                .withTimeout(AutoConstants.kAutoIndexerDurationSec)
                .andThen(m_shooter::stopIndexer));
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


