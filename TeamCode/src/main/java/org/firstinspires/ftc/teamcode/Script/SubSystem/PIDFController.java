package org.firstinspires.ftc.teamcode.Script.SubSystem;

import static org.firstinspires.ftc.teamcode.Script.SubSystem.ShooterConstant.kD;
import static org.firstinspires.ftc.teamcode.Script.SubSystem.ShooterConstant.kF;
import static org.firstinspires.ftc.teamcode.Script.SubSystem.ShooterConstant.kI;
import static org.firstinspires.ftc.teamcode.Script.SubSystem.ShooterConstant.kP;
import static org.firstinspires.ftc.teamcode.Script.SubSystem.ShooterConstant.kS;
import static org.firstinspires.ftc.teamcode.Script.SubSystem.ShooterConstant.nominalVoltage;

public class PIDFController {

    private double target = 0;
    private double error = 0;
    private double previousError = 0;
    private double integral = 0;
    private double derivative = 0;

    private long previousTime = 0;

    public PIDFController() {
    }

    /** Calculate without voltage compensation for callers without a voltage reading. */
    public double calculate(double target, double currentSpeed) {
        return calculate(target, currentSpeed, Double.NaN);
    }

    /** Apply gains tuned at nominalVoltage to the currently measured battery voltage. */
    public double calculate(double target, double currentSpeed, double batteryVoltage) {
        this.target = target;
        long currentTime = System.nanoTime();
        double voltageScale = 1.0;
        double referenceVoltage = nominalVoltage;
        if (Double.isFinite(referenceVoltage) && referenceVoltage > 0.0
                && Double.isFinite(batteryVoltage) && batteryVoltage > 0.0) {
            double candidateScale = referenceVoltage / batteryVoltage;
            if (Double.isFinite(candidateScale) && candidateScale > 0.0) {
                voltageScale = candidateScale;
            }
        }

        error = target - currentSpeed;

        if (previousTime != 0) {
            double dt = (currentTime - previousTime) / 1e9;

            if (dt > 0) {
                derivative = (error - previousError) / dt;

                double candidateIntegral = integral + error * dt;

                double candidateOutput =
                        (kP * error
                                + kI * candidateIntegral
                                + kD * derivative
                                + kF * target
                                + kS * Math.signum(target)) * voltageScale;

                // Anti-windup: only keep integrating if the output isn't saturated
                if ((candidateOutput <= 1 || error < 0)
                        && (candidateOutput >= -1 || error > 0)) {
                    integral = candidateIntegral;
                }
            }
        }

        previousError = error;
        previousTime = currentTime;

        double output = (kP * error
                + kI * integral
                + kD * derivative
                + kF * target
                + kS * Math.signum(target)) * voltageScale;

        return Math.max(-1, Math.min(1, output));
    }

    public double getError() {
        return error;
    }

    public double getTarget() {
        return target;
    }

    public boolean atTarget(double tolerance) {
        return Math.abs(error) <= tolerance;
    }

    public void reset() {
        error = 0;
        previousError = 0;
        integral = 0;
        derivative = 0;
        previousTime = 0;
    }
}
