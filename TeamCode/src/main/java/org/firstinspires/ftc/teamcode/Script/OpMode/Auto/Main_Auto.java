package org.firstinspires.ftc.teamcode.Script.OpMode.Auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Drivetrain;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Intake;
import org.firstinspires.ftc.teamcode.Script.SubSystem.ROBOT;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Shooter;
import org.firstinspires.ftc.teamcode.Script.SubSystem.StartPosition;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Stopper;

// NOTE: Pedro Pathing path-following is NOT set up yet (Constants.create()
// deliberately throws until the localizer/drivetrain tuners have been run on
// the real robot - see teamcode/pedro/procedures). This autonomous uses simple
// timed drive power instead of a tuned Follower so it doesn't crash on start.
// Replace the timed moves below with real Paths once Pedro Pathing is tuned.
@Autonomous(name = "Main Auto", group = "Auto")
public class Main_Auto extends LinearOpMode {

    @Override
    public void runOpMode() {
        ROBOT robot = new ROBOT();
        robot.init(hardwareMap);

        Drivetrain drivetrain = new Drivetrain(robot);
        Intake intake = new Intake(robot);
        Shooter shooter = new Shooter(robot);
        Stopper stopper = new Stopper(robot);

        // ######################### //
        //   -START POSITION SELECT-  //
        // ######################### //
        // A = Blue 1 | X = Blue 2 | B = Red 1 | Y = Red 2
        StartPosition startPosition = null;
        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.a) startPosition = StartPosition.BLUE_1;
            if (gamepad1.x) startPosition = StartPosition.BLUE_2;
            if (gamepad1.b) startPosition = StartPosition.RED_1;
            if (gamepad1.y) startPosition = StartPosition.RED_2;

            telemetry.addData("Status", "Initialized & Ready (timed autonomous, no path following)");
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

        if (opModeIsActive()) {

            // 1. Drive forward for 1 second
            drivetrain.drive(0.5, 0, 0);
            sleep(1000);
            drivetrain.drive(0, 0, 0);

            // 2. Spin up the shooter and wait for it to reach speed
            shooter.shooter_On();
            long shooterStart = System.currentTimeMillis();
           /* while (opModeIsActive() && !shooter.isReadyToShoot()
                    && System.currentTimeMillis() - shooterStart < 3000) {
                telemetry.addData("Shooter Velocity", shooter.getVelocity());
                telemetry.update();
            }
*/
            // 3. Release the stopper to fire, then stop everything
            stopper.stopper_Off();
            long fireStart = System.currentTimeMillis();
            while (opModeIsActive() && System.currentTimeMillis() - fireStart < 1500) {
                shooter.shooter_On();                                                               // The PIDF has to be called every loop to keep regulating
            }

            shooter.shooter_Off();
            stopper.stopper_On();
            intake.intake1_Off();
            intake.intake2_off();

            telemetry.addData("Status", "Autonomous Complete");
            telemetry.update();
        }
    }
}
