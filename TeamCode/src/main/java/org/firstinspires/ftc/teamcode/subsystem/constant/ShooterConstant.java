package org.firstinspires.ftc.teamcode.subsystem.constant;

/**
 * Gains for the shooter PIDF controller (org.firstinspires.ftc.teamcode.math.PIDFController).
 * Error is in RPM and the output is motor power (-1..1).
 * NOTE: these are STARTING GUESSES, they must be tuned on the real robot.
 */
public class ShooterConstant {
    public static double kP = 0.0003;
    public static double kI = 0.0;
    public static double kD = 0.0;
    public static double kF = 1.0 / 6000.0;   // ~full power at the free speed of a 6000 RPM motor
    public static double kS = 0.0;

    /** Battery voltage the gains were tuned at. */
    public static double nominalVoltage = 12.0;
}
