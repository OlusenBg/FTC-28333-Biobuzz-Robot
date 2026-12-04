package org.firstinspires.ftc.teamcode.Script.SubSystem;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class ROBOT {

    // 1. Declare Motor and Servo variables
    public DcMotorEx shooter;
    public DcMotor intake1;
    public DcMotor intake2;
    public DcMotor drive_FL;
    public DcMotor drive_FR;
    public DcMotor drive_BL;
    public DcMotor drive_BR;

    public Servo turret_1;
    public Servo turret_2;
    public Servo stopper;
    public Servo adjustable_Hood;

    public IMU imu;                       // Control Hub built-in IMU (robot heading)
    public GoBildaPinpointDriver pinpoint; // Odometry computer (field x, y, heading); null if not found in the config

    public VoltageSensor voltageSensor;   // Battery voltage (used by the shooter PIDF); may be null

    public void init(HardwareMap hwMap) {

        if (hwMap.voltageSensor.iterator().hasNext()) {
            voltageSensor = hwMap.voltageSensor.iterator().next();
        }

        // ######################### //
        //        -SHOOTER-          //
        // ######################### //
        shooter = hwMap.get(DcMotorEx.class, "Shooter_M");                                // Control Hub Configuration name (To link it)
        shooter.setDirection(DcMotor.Direction.REVERSE);                                            // Direction
        shooter.setPower(0);                                                                        // Set the Speed of the Motor
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);                              // Brake when idling or let spin (Break takes more  energy)
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);                                       // Encoders won't generally be used because we use odometry points

        // ######################### //
        //         -INTAKE-          //
        // ######################### //
        intake1 = hwMap.get(DcMotor.class, "Intake_1");
        intake1.setDirection(DcMotorSimple.Direction.FORWARD);
        intake1.setPower(0);
        intake1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        intake2 = hwMap.get(DcMotor.class, "Intake_2");
        intake2.setDirection(DcMotorSimple.Direction.FORWARD);
        intake2.setPower(0);
        intake2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);



        // ######################### //
        //        -Front Left-       //
        // ######################### //
        drive_FL = hwMap.get(DcMotor.class, "Drive_FL");
        drive_FL.setDirection(DcMotorSimple.Direction.REVERSE);                                     // Reversed so forward power moves left side forward
        drive_FL.setPower(0);
        drive_FL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        drive_FL.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // ######################### //
        //        -Front Right-      //
        // ######################### //
        drive_FR = hwMap.get(DcMotor.class, "Drive_FR");
        drive_FR.setDirection(DcMotorSimple.Direction.FORWARD);
        drive_FR.setPower(0);
        drive_FR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        drive_FR.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // ######################### //
        //        -Back Left-        //
        // ######################### //
        drive_BL = hwMap.get(DcMotor.class, "Drive_BL");
        drive_BL.setDirection(DcMotorSimple.Direction.REVERSE);                                     // Reversed so forward power moves left side forward
        drive_BL.setPower(0);
        drive_BL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        drive_BL.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // ######################### //
        //        -Back Right-       //
        // ######################### //
        drive_BR = hwMap.get(DcMotor.class, "Drive_BR");
        drive_BR.setDirection(DcMotorSimple.Direction.FORWARD);
        drive_BR.setPower(0);
        drive_BR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        drive_BR.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // ######################### //
        //        -Turret 1-         //
        // ######################### //
        turret_1 = hwMap.get(Servo.class, "Turret_1");
        turret_1.setDirection(Servo.Direction.FORWARD);                                              // Use REVERSE if servo moves backwards
        turret_1.setPosition(0.0);

        // ######################### //
        //        -Turret 2-         //
        // ######################### //
        turret_2 = hwMap.get(Servo.class, "Turret_2");
        turret_2.setDirection(Servo.Direction.FORWARD);                                              // Use REVERSE if servo moves backwards
        turret_2.setPosition(0.0);

        // ######################### //
        //        -IMU (Heading)-    //
        // ######################### //
        imu = hwMap.get(IMU.class, "imu");                                                          // Default name of the Control Hub's built-in IMU
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,                                    // TODO: set to the way the REV logo really faces on the robot
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD)));                             // TODO: set to the way the USB port really points on the robot
        imu.resetYaw();                                                                             // Current direction = 0 degrees

        // ######################### //
        //        -PINPOINT-         //
        // ######################### //
        pinpoint = hwMap.tryGet(GoBildaPinpointDriver.class, "pinpoint");                           // TODO: must match the Pinpoint name in the Control Hub configuration
        if (pinpoint != null) {                                                                     // Not found = null, the turret then stays in manual mode instead of crashing
            pinpoint.setOffsets(0.0, 0.0, DistanceUnit.MM);                                         // TODO: measure the X (forward) / Y (left) pod offsets from the robot center
            pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD); // TODO: swing arm pod? use goBILDA_SWINGARM_POD
            pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                    GoBildaPinpointDriver.EncoderDirection.FORWARD);                                // TODO: check the pod directions (see PinpointTuner)
            pinpoint.resetPosAndIMU();
            pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 72.0, 72.0, AngleUnit.DEGREES, 0.0)); // TODO: robot starting pose on the field (x, y in inches, heading in degrees)
        }


        // ######################### //
        //        -Stopper-          //
        // ######################### //
        stopper = hwMap.get(Servo.class, "Stopper_S");
        stopper.setDirection(Servo.Direction.FORWARD);                                              // Use REVERSE if servo moves backwards
        stopper.setPosition(0.0);                                                                   // Set initial position (0.0 to 1.0)
    }
}