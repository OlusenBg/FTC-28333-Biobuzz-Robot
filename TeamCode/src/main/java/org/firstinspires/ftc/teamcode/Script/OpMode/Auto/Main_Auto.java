package org.firstinspires.ftc.teamcode.Script.OpMode.Auto;

import static com.pedropathing.api.Paths.*;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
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

    Pose startPosition;
    Pose flower1;
    Pose shoot1;
    Pose endPosition;

    // Poses (Pedro 3 uses radians by default in new Pose(x, y, heading))
    Pose start1Red = new Pose(56, 8, Math.toRadians(90));
    Pose flower1Red = new Pose(8, 47, Math.toRadians(180));
    Pose shoot1Red = new Pose(55,120,Math.toRadians(270));
    Pose endPosRed = new Pose(14,120,Math.toRadians(270));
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
        if (gamepad1.a) { // makes sure the poses are right
            startPosition = start1Red;
            flower1 = flower1Red;
            shoot1 = shoot1Red;
            endPosition = endPosRed;
        }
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

                    shooter.shooter_On();
                    if (!follower.isBusy() && stateTimer.seconds() > 0.1){
                        stopper.stopper_Off();
                        intake.intake2_On();
                        intake.intake1_On();
                    }
                    if (!follower.isBusy() && stateTimer.seconds() > 1){
                        intake.intake2_off();
                        intake.intake1_Off();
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
                            stopper.stopper_Off();
                            intake.intake2_off();
                            intake.intake1_Off();
                            follower.follow(getStraightLine(flower1, shoot1));
                            setPathState(2);

                        }
                    } else if (follower.isBusy()) {
                        // Reset timer while still driving so the 0.25s dwell starts upon arrival
                        stateTimer.reset();
                    }

                    break;
                case 2:
                    if (!follower.isBusy()){
                        if (stateTimer.seconds() > 4){
                            intake.intake1_On();
                            intake.intake2_On();
                        }
                        if (stateTimer.seconds() > 5){
                            follower.follow(getStraightLine(shoot1,endPosition));
                            setPathState(3);
                        }

                    }
                    else if (follower.isBusy()){
                        stateTimer.reset();
                    }
                    break;

                case 3:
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