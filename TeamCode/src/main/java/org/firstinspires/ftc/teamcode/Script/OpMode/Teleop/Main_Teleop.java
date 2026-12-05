package org.firstinspires.ftc.teamcode.Script.OpMode.Teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Drivetrain;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Intake;
import org.firstinspires.ftc.teamcode.Script.SubSystem.ROBOT;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Shooter;
import org.firstinspires.ftc.teamcode.Script.SubSystem.StartPosition;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Stopper;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Turret;

/*
 * ========================= CONTROLS =============================
 *  INIT (Gamepad 1) - pick the starting position BEFORE pressing start
 *  A = Blue 1   X = Blue 2   B = Red 1   Y = Red 2
 *
 *  GAMEPAD 1 (Driver)
 *  Left Stick (Y / X)  : Drive forward-back / strafe
 *  Right Stick (X)     : Rotate
 *  R3 (Right Stick Btn): Drive mode toggle (ROBOT CENTRIC / FIELD CENTRIC)
 *  Left Bumper (hold)  : Intake IN
 *  B (hold)            : Intake OUT (reverse)
 *
 *  GAMEPAD 2 (Operator)
 *  Right Bumper        : Stopper toggle (ON = blocking)
 *  X                   : Shooter toggle
 *  D-Pad Left / Right  : Turret left / right (manual mode only)
 *  Y                   : Turret mode toggle (MANUAL / AUTO AIM)
 * ================================================================
 */
@TeleOp(name = "Main TeleOp", group = "TeleOp")

public class Main_Teleop extends LinearOpMode {

    // --- Field Centric ---
    // TODO: heading (degrees) the robot has when the driver's "forward" points straight away from them.
    // 0 = facing +X (the Pinpoint start heading). Change it if the driver stands on another side of the field.
    private static final double DRIVER_FORWARD_HEADING_DEG = 0.0;

    // --- Match State ---
    private boolean endgameRumbled = false;

    // --- Toggle States ---
    private boolean shooterToggled = false;
    private boolean stopperToggled = false;
    private boolean autoAimToggled = false;
    private boolean fieldCentricToggled = false;

    // --- Previous Button States (for toggle edge detection) ---
    private boolean lastShooterButton = false;
    private boolean lastStopperButton = false;
    private boolean lastAutoAimButton = false;
    private boolean lastFieldCentricButton = false;

    @Override
    public void runOpMode() {

        // ######################### //
        //        -INIT-             //
        // ######################### //
        ROBOT robot = new ROBOT();
        robot.init(hardwareMap);
        Drivetrain drivetrain = new Drivetrain(robot);
        Intake intake = new Intake(robot);
        Shooter shooter = new Shooter(robot);
        Stopper stopper = new Stopper(robot);
        Turret turret = new Turret(robot);

        VoltageSensor batterySensor = null;
        if (hardwareMap.voltageSensor.iterator().hasNext()) {
            batterySensor = hardwareMap.voltageSensor.iterator().next();
        }

        // ######################### //
        //   -START POSITION SELECT-  //
        // ######################### //
        StartPosition startPosition = null;
        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.a) startPosition = StartPosition.BLUE_1;
            if (gamepad1.x) startPosition = StartPosition.BLUE_2;
            if (gamepad1.b) startPosition = StartPosition.RED_1;
            if (gamepad1.y) startPosition = StartPosition.RED_2;

            telemetry.addData("Status", "Initialized & Ready");
            telemetry.addLine("Select start: A = Blue 1 | X = Blue 2 | B = Red 1 | Y = Red 2");
            telemetry.addData("Start Position", startPosition == null ? "NOT SELECTED (using default pose!)" : startPosition.label);
            telemetry.update();
        }
        if (isStopRequested()) return;

        // Tell the Pinpoint where the robot really is on the field
        if (startPosition != null && robot.pinpoint != null) {
            robot.pinpoint.setPosition(new Pose2D(DistanceUnit.INCH,
                    startPosition.x, startPosition.y, AngleUnit.DEGREES, startPosition.headingDeg));
        }

        resetRuntime(); // Reset match timer at Start
        long lastLoopTime = System.currentTimeMillis();

        while (opModeIsActive()) {

            long currentTime = System.currentTimeMillis();
            double loopMs = currentTime - lastLoopTime;
            lastLoopTime = currentTime;


            // ######################### //
            // 0. Robot Pose (Pinpoint)  //
            // ######################### //
            // Field x, y in inches, heading in radians (counter-clockwise positive)
            double robotX = 0, robotY = 0, robotHeading = 0;
            boolean poseAvailable = robot.pinpoint != null;
            if (poseAvailable) {
                robot.pinpoint.update();
                robotX = robot.pinpoint.getPosX(DistanceUnit.INCH);
                robotY = robot.pinpoint.getPosY(DistanceUnit.INCH);
                robotHeading = robot.pinpoint.getHeading(AngleUnit.RADIANS);
            }


            // ######################### //
            // 1. Drivetrain Control     //
            // ######################### //
            // A. Drive mode toggle (Field Centric needs the Pinpoint heading, otherwise stay robot centric)
            if (gamepad1.right_stick_button && !lastFieldCentricButton) {
                fieldCentricToggled = !fieldCentricToggled;
            }
            lastFieldCentricButton = gamepad1.right_stick_button;
            boolean fieldCentric = fieldCentricToggled && poseAvailable;

            // B. Stick inputs (driver's view: y = forward, x = right)
            double driveY = -gamepad1.left_stick_y;
            double driveX = gamepad1.left_stick_x;

            // C. Field centric: rotate the stick vector by the opposite of the robot's heading
            if (fieldCentric) {
                double angle = robotHeading - Math.toRadians(DRIVER_FORWARD_HEADING_DEG);
                double rotatedX = driveX * Math.cos(-angle) - driveY * Math.sin(-angle);
                double rotatedY = driveX * Math.sin(-angle) + driveY * Math.cos(-angle);
                driveX = rotatedX;
                driveY = rotatedY;
            }

            drivetrain.drive(driveY, driveX, gamepad1.right_stick_x);


            // ######################### //
            // 2. Stopper Control        //
            // ######################### //
            if (gamepad2.right_bumper && !lastStopperButton) {
                stopperToggled = !stopperToggled;
            }
            lastStopperButton = gamepad2.right_bumper;

            String stopperState;
            if (stopperToggled) {
                stopper.stopper_On();
                stopperState = "ON (BLOCKING)";
            } else {
                stopper.stopper_Off();
                stopperState = "OFF";
            }


            // ######################### //
            // 3. Intake Control         //
            // ######################### //
            String intakeState;
            if (gamepad1.left_bumper) {
                intake.intake1_On();
                intake.intake2_On();
                intakeState = "INTAKING (IN)";
            } else if (gamepad1.b) {
                intake.intake_Reverse();                                                            // Reverses both intake motors
                intakeState = "REVERSING (OUT)";
            } else {
                intake.intake1_Off();
                intake.intake2_off();
                intakeState = "OFF";
            }


            // ######################### //
            // 4. Turret Control         //
            // ######################### //
            // A. Mode toggle (Auto Aim needs the Pinpoint, otherwise stay manual)
            if (gamepad2.y && !lastAutoAimButton) {
                autoAimToggled = !autoAimToggled;
            }
            lastAutoAimButton = gamepad2.y;
            turret.setAutoAim(autoAimToggled && poseAvailable);

            // B. Update first (aims in auto mode, keeps the timing for manual mode)
            turret.update(robotX, robotY, robotHeading);

            // C. Manual buttons (ignored while in auto aim)
            if (gamepad2.dpad_left) {
                turret.turret_Left();
            } else if (gamepad2.dpad_right) {
                turret.turret_Right();
            }

            String turretState = turret.isAutoAim() ? "AUTO AIM -> " + turret.getTargetGoal() : "MANUAL";


            // ######################### //
            // 5. Shooter Control        //
            // ######################### //
            if (gamepad2.x && !lastShooterButton) {
                shooterToggled = !shooterToggled;
            }
            lastShooterButton = gamepad2.x;

            String shooterState;
            if (shooterToggled) {
                shooter.shooter_On();
                shooterState = "ON";
            } else {
                shooter.shooter_Off();
                shooterState = "OFF";
            }


            // ######################### //
            // 6. Match Timer & Endgame  //
            // ######################### //
            double timeRemaining = Math.max(0, 120.0 - getRuntime());
            if (timeRemaining <= 30.0 && !endgameRumbled) {
                gamepad1.rumble(500);                                                               // Alert driver via rumble (30s remaining)
                endgameRumbled = true;
            }


            // ######################### //
            // 7. Telemetry (Driver Stn) //
            // ######################### //
            telemetry.addLine("=== DRIVER DASHBOARD ===");
            telemetry.addData("Match Time Left", "%.1f s %s", timeRemaining, timeRemaining <= 30 ? "[ENDGAME]" : "");
            telemetry.addData("Intake Status", intakeState);
            telemetry.addData("Stopper Status", stopperState);
            telemetry.addData("Shooter Status", shooterState);
            telemetry.addData("Drive Mode", fieldCentric ? "FIELD CENTRIC" : "ROBOT CENTRIC");
            telemetry.addData("Turret Mode", turretState);
            telemetry.addData("Turret Angle", "%.1f deg (pos %.3f)", turret.getAngleDeg(), turret.getPosition());
            if (poseAvailable) {
                telemetry.addData("Robot Pose", "x %.1f  y %.1f  h %.1f deg", robotX, robotY, Math.toDegrees(robotHeading));
            } else {
                telemetry.addData("Robot Pose", "No Pinpoint found (auto aim disabled)");
            }
            telemetry.addData("Shooter Velocity", "%.0f / %.0f (Ready: %b)",
                    shooter.getVelocity(), shooter.TARGET_VELOCITY, shooter.isReadyToShoot());
            if (batterySensor != null) {
                telemetry.addData("Battery Voltage", "%.2f V", batterySensor.getVoltage());
            } else {
                telemetry.addData("Battery Voltage", "No voltage sensor found in config");
            }

            telemetry.addLine("\n=== SYSTEM HEALTH ===");
            telemetry.addData("Loop Time", "%.1f ms (%.0f Hz)", loopMs, 1000.0 / Math.max(1, loopMs));


            telemetry.update();
        }
    }
}
