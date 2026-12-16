package org.firstinspires.ftc.teamcode.Script.SubSystem;

import com.qualcomm.robotcore.hardware.DcMotor;
import org.firstinspires.ftc.teamcode.math.PIDFController;

public class Shooter {

    private static final double TICKS_PER_REVOLUTION = 28.0;

    private final ROBOT robot; 
    private final PIDFController pidf = new PIDFController();

    // Target Speed (ticks/second, same unit as getVelocity())
    public double TARGET_VELOCITY = 1700.0;

    private double batteryVoltage = Double.NaN;

    public Shooter(ROBOT robot) {
        this.robot = robot;

        // The PIDF controller supplies the motor power directly, so the
        // built-in velocity controller must be bypassed.
        robot.shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        robot.shooter.setPower(0);
    }

    // Runs the controller. Must be called every loop while the flywheel should spin.
    private void runAtTicksPerSecond(double targetTicksPerSecond) {
        if (targetTicksPerSecond <= 0) {
            robot.shooter.setPower(0);
            pidf.reset();
            return;
        }

        double targetRpm = ticksToRpm(targetTicksPerSecond);
        double currentRpm = ticksToRpm(robot.shooter.getVelocity());

        batteryVoltage = Double.NaN;
        if (robot.voltageSensor != null) {
            double reading = robot.voltageSensor.getVoltage();
            if (Double.isFinite(reading) && reading > 0.0) {
                batteryVoltage = reading;
            }
        }

        robot.shooter.setPower(pidf.calculate(targetRpm, currentRpm, batteryVoltage));
    }

    private static double ticksToRpm(double ticksPerSecond) {
        return ticksPerSecond * 60.0 / TICKS_PER_REVOLUTION;
    }

    // 1. Turn Flywheel On (call every loop)
    public void shooter_On(){
        runAtTicksPerSecond(TARGET_VELOCITY);
    }

    // 2. Turn Flywheel Off
    public void shooter_Off(){
        runAtTicksPerSecond(0);
    }

    // 3. Get Current Speed (For Telemetry), in ticks/second
    public double getVelocity(){
        return robot.shooter.getVelocity();
    }

    // 4. Check if Flywheel is on the right speed
    public boolean isReadyToShoot(){
        return Math.abs(robot.shooter.getVelocity() - TARGET_VELOCITY) < 50;
    }

    // 5. Set Shooter Speed For the R2 Key (call every loop)
    public void setShooterSpeed(double triggerValue) {
        runAtTicksPerSecond(triggerValue * TARGET_VELOCITY);
    }
}