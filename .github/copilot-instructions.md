<!-- .github/copilot-instructions.md for FUNGUS robot project -->
# Copilot / AI agent instructions — FUNGUS (Java WPILib robot)

Purpose
- Give concise, repository-specific guidance so an AI coding agent can be productive editing, testing, and extending this WPILib-based robot project.

Big picture (what to read first)
- This is a Java WPILib robot project. Primary source lives under `src/main/java/frc/robot`.
- Key entry points:
  - `src/main/java/frc/robot/Robot.java` — robot lifecycle (init/periodic hooks).
  - `src/main/java/frc/robot/RobotContainer.java` — subsystem instantiation and operator bindings (singleton-like wiring).
  - `src/main/java/frc/robot/Constants.java` — centralized hardware/behavior constants; update when hardware or tuning values change.
  - `src/main/java/frc/robot/subsystems/*` — concrete subsystem implementations (examples: `IntakeSubsystem.java`, `SwerveSubsystem.java`, `ShooterSubsystem.java`, `VisionSubsystem.java`).

Important deploy/config assets
- `src/main/deploy/` contains runtime JSONs and PathPlanner assets that the robot expects at runtime:
  - `deploy/pathplanner/` — path files and autos (e.g., `*.auto`, `*.path`, `navgrid.json`).
  - `deploy/swerve/modules/*.json` and `deploy/swerve/physicalproperties.json` — swerve module calibration and physical constants.

Third-party / integration points
- `vendordeps/` contains vendor dependency snapshots (PathPlanner, Phoenix/CTRE, REV, photonlib, etc.). Keep versions consistent when touching hardware code.
- The code uses PathPlanner and swerve libraries (see deploy/pathplanner and swerve JSONs). When changing motion profiles or coordinate frames, update both Java and these JSON assets.

Developer workflows (commands to run — Windows PowerShell)
- Use the Gradle wrapper in the repo root. On Windows PowerShell:
  - Build: `./gradlew.bat build` (or `.uild.gradle` via VS Code tasks).
  - Run unit tests: `./gradlew.bat test`.
  - Deploy to RoboRIO (requires network/credentials/hardware): `./gradlew.bat deploy`.
- Note: WPILib simulator tasks are normally driven from the WPILib VS Code extension; if you need simulator help, prefer using the extension or check WPILib docs.

Project conventions and patterns (what the agent should follow)
- Subsystems live under `frc.robot.subsystems` and are the canonical place for hardware abstraction. Avoid scattering hardware access outside these classes.
- `RobotContainer` wires subsystems and commands — prefer adding new bindings here rather than creating global singletons elsewhere.
- Keep tuning constants in `Constants.java`. If you add new motor IDs / CAN addresses / PID constants, add them there and reference them from the subsystem.
- Deploy JSON files are authoritative for swerve geometry and pathplanner routes. When changing physical constants, update `deploy/swerve/*.json` and check for corresponding Java constants.

Examples (concrete references)
- If you change intake motor behavior, update:
  - `src/main/java/frc/robot/subsystems/IntakeSubsystem.java`
  - any new IDs in `src/main/java/frc/robot/Constants.java`
  - tests or automated flows that involve intake in `src/main/deploy/pathplanner/autos` if applicable.
- For swerve tuning or module swaps, update:
  - `src/main/deploy/swerve/modules/*.json`
  - `SwerveSubsystem.java` in `src/main/java/frc/robot/subsystems/`

What the AI should verify before proposing a change
- Run `./gradlew.bat build` locally (or via CI) to ensure compilation errors are not introduced.
- If modifying runtime JSONs, ensure the JSON structure matches existing examples in `src/main/deploy/swerve/` and `src/main/deploy/pathplanner/`.
- When changing public APIs of subsystems (method signatures), update all callers in `RobotContainer`, tests, and other subsystems.

Edge cases & constraints
- Robot code interacts with hardware; avoid making unsafe assumptions about motor directions, CAN IDs, or sensor presence. If hardware specifics are unknown, add a TODO and keep changes isolated.
- Many integrations are version-sensitive (see `vendordeps/*.json`); do not upgrade vendor libraries without coordinating tests and version checks.

If you add code
- Add constants to `Constants.java` for any new hardware IDs or tuning values.
- Wire new subsystems in `RobotContainer.java` and expose minimal public methods on the subsystem class.
- Keep changes small and build-verify locally before requesting merges.

Where to look for more context
- Generated/compiled output: `build/classes/java/main/frc/robot/...` (useful to inspect compiled class layout).
- Gradle config: `build.gradle` and `gradlew(.bat)` in the repo root show tasks and platform behaviors.

If anything in this file is unclear or you want the agent to follow a stricter template for PRs, tell me which sections to expand or examples to include.
