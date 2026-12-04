package org.firstinspires.ftc.teamcode.Script.OpMode.Teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Drivetrain;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Intake;
import org.firstinspires.ftc.teamcode.Script.SubSystem.ROBOT;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Shooter;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Stopper;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Turret;

/*
 * ===================== CONTROLS (Gamepad 1) =====================
 *  Left Stick (Y / X)  : Drive forward-back / strafe
 *  Right Stick (X)     : Rotate
 *  Left Bumper (hold)  : Intake IN
 *  B (hold)            : Intake OUT (reverse)
 *  Right Bumper        : Stopper toggle (ON = blocking)
 *  X                   : Shooter toggle
 *  D-Pad Left / Right  : Turret left / right (manual mode only)
 *  Y                   : Turret mode toggle (MANUAL / AUTO AIM)
 * ================================================================
 */
@TeleOp(name = "Main TeleOp", group = "TeleOp")

public class Main_Teleop extends LinearOpMode {

    // --- Match State ---
    private boolean endgameRumbled = false;

    // --- Toggle States ---
    private boolean shooterToggled = false;
    private boolean stopperToggled = false;
    private boolean autoAimToggled = false;

    // --- Previous Button States (for toggle edge detection) ---
    private boolean lastShooterButton = false;
    private boolean lastStopperButton = false;
    private boolean lastAutoAimButton = false;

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

        telemetry.addData("Status", "Initialized & Ready");
        telemetry.update();
        waitForStart();

        resetRuntime(); // Reset match timer at Start
        long lastLoopTime = System.currentTimeMillis();

        while (opModeIsActive()) {

            long currentTime = System.currentTimeMillis();
            double loopMs = currentTime - lastLoopTime;
            lastLoopTime = currentTime;


            // ######################### //
            // 1. Drivetrain Control     //
            // ######################### //
            drivetrain.drive(
                    -gamepad1.left_stick_y,
                    gamepad1.left_stick_x,
                    gamepad1.right_stick_x
            );


            // ######################### //
            // 2. Stopper Control        //
            // ######################### //
            if (gamepad1.right_bumper && !lastStopperButton) {
                stopperToggled = !stopperToggled;
            }
            lastStopperButton = gamepad1.right_bumper;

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
            // A. Robot pose from the Pinpoint (field x, y in inches, heading in radians)
            double robotX = 0, robotY = 0, robotHeading = 0;
            boolean poseAvailable = robot.pinpoint != null;
            if (poseAvailable) {
                robot.pinpoint.update();
                robotX = robot.pinpoint.getPosX(DistanceUnit.INCH);
                robotY = robot.pinpoint.getPosY(DistanceUnit.INCH);
                robotHeading = robot.pinpoint.getHeading(AngleUnit.RADIANS);
            }

            // B. Mode toggle (Auto Aim needs the Pinpoint, otherwise stay manual)
            if (gamepad1.y && !lastAutoAimButton) {
                autoAimToggled = !autoAimToggled;
            }
            lastAutoAimButton = gamepad1.y;
            turret.setAutoAim(autoAimToggled && poseAvailable);

            // C. Update first (aims in auto mode, keeps the timing for manual mode)
            turret.update(robotX, robotY, robotHeading);

            // D. Manual buttons (ignored while in auto aim)
            if (gamepad1.dpad_left) {
                turret.turret_Left();
            } else if (gamepad1.dpad_right) {
                turret.turret_Right();
            }

            String turretState = turret.isAutoAim() ? "AUTO AIM -> " + turret.getTargetGoal() : "MANUAL";


            // ######################### //
            // 5. Shooter Control        //
            // ######################### //
            if (gamepad1.x && !lastShooterButton) {
                shooterToggled = !shooterToggled;
            }
            lastShooterButton = gamepad1.x;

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
