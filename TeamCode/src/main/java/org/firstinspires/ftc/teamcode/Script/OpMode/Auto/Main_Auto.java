package org.firstinspires.ftc.teamcode.Script.OpMode.Auto;

import static com.pedropathing.api.Paths.*;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Script.SubSystem.Drivetrain;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Intake;
import org.firstinspires.ftc.teamcode.Script.SubSystem.ROBOT;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Shooter;
import org.firstinspires.ftc.teamcode.Script.SubSystem.Stopper;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Main Auto", group = "Auto")
public class Main_Auto extends LinearOpMode {

    private Follower follower;
    private ElapsedTime stateTimer = new ElapsedTime();
    private int pathState = 0;

    // Poses (Pedro 3 uses radians by default in new Pose(x, y, heading))
    Pose start1Red = new Pose(56, 8, Math.toRadians(90));
    Pose flower1 = new Pose(8, 47, Math.toRadians(180));

    @Override
    public void runOpMode() {
        ROBOT robot = new ROBOT();
        robot.init(hardwareMap);

        Drivetrain drivetrain = new Drivetrain(robot);
        Intake intake = new Intake(robot);
        Shooter shooter = new Shooter(robot);
        Stopper stopper = new Stopper(robot);

        // 1. Initialize Follower (requires Constants.create() to be tuned first)
        follower = Constants.create(hardwareMap);

        // 2. Start Position Selection (default to start1Red so it is never null)
        Pose startPosition = start1Red;
        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.b) startPosition = start1Red;

            telemetry.addData("Status", "Initialized & Ready");
            telemetry.addData("Start Pose", startPosition);
            telemetry.update();
        }
        if (isStopRequested()) return;

        // 3. Tell Pedro Pathing where the robot is starting on the field
        follower.setPose(startPosition);
        follower.update();
        setPathState(0);

        // 4. Main Autonomous Loop
        while (opModeIsActive()) {
            // REQUIRED every loop so Pedro drives the motors and updates localization
            follower.update();

            switch (pathState) {
                case 0:
                    // Turn on intake AND start driving to flower1 at the same time
                    // Replace intake.on() with your actual Intake method name

                    shooter.shooter_On();
                    if (!follower.isBusy() && stateTimer.seconds() > 0.1){
                        stopper.stopper_Off();
                        intake.intake2_On();
                        intake.intake1_On();
                    }
                    if (!follower.isBusy() && stateTimer.seconds() > 1){
                        follower.follow(getStraightLine(startPosition, flower1));
                        setPathState(1);
                    }


                    break;

                case 1:
                    if (!follower.isBusy() && stateTimer.seconds() > 1.5) {
                        if (stateTimer.seconds() > 1.55) {
                            stopper.stopper_On();
                            intake.intake2_On();
                            intake.intake1_On();
                        }
                        if (stateTimer.seconds() > 3){
                            setPathState(2);
                        }
                    } else if (follower.isBusy()) {
                        // Reset timer while still driving so the 0.25s dwell starts upon arrival
                        stateTimer.reset();
                    }
                    break;

                case 2:
                    // Next path (e.g., drive to shoot/score)
                    // follower.follow(getStraightLine(flower1, scorePose));
                    // setPathState(3);
                    break;
            }

            telemetry.addData("State", pathState);
            telemetry.addData("X", follower.pose().x());
            telemetry.addData("Y", follower.pose().y());
            telemetry.addData("Heading (deg)", Math.toDegrees(follower.pose().heading()));
            telemetry.update();
        }
    }

    private void setPathState(int newState) {
        pathState = newState;
        stateTimer.reset();
    }

    public Path getStraightLine(Pose startPos, Pose endPos) {
        return line(startPos, endPos).linear(startPos, endPos);
    }
}