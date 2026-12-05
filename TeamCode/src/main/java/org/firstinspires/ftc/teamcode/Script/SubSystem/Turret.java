package org.firstinspires.ftc.teamcode.Script.SubSystem;

import com.qualcomm.robotcore.util.Range;

/**
 * Turret with two modes:
 *  - MANUAL   : turret_Left() / turret_Right() move the turret while called (buttons)
 *  - AUTO AIM : points at the closest goal using the robot's field pose (x, y, heading)
 *
 * Angle convention: 0 deg = turret facing the front of the robot, positive = counter-clockwise (left).
 * Field convention : inches, heading in radians, 0 rad = facing +X, counter-clockwise positive.
 *
 * Call update(x, y, heading) once per loop (even in manual mode, it also keeps the timing).
 */
public class Turret {
    private final ROBOT robot;

    // ######################### //
    //        -TUNING-           //
    // ######################### //
    public static double SERVO_RANGE_DEG = 270.0;       // Speed Swift full travel (position 0.0 -> 1.0)
    public static double GEAR_RATIO = 0.8333;           // Turret degrees per servo degree
    public static double FORWARD_POSITION = 0.5;        // TODO: servo position where the turret faces the front of the robot
    public static double SERVO_DIRECTION = 1.0;         // TODO: set to -1.0 if "left" moves the turret to the right
    public static double MANUAL_SPEED = 1.0;            // Servo position units per second in manual mode (0.4 = full range in 2.5 s)

    // ######################### //
    //        -GOALS-            //
    // ######################### //
    // TODO: set the real goal positions (inches, same field frame as the Pinpoint pose set in ROBOT)
    public static double LEFT_GOAL_X = 0.0;
    public static double LEFT_GOAL_Y = 144.0;
    public static double RIGHT_GOAL_X = 144.0;
    public static double RIGHT_GOAL_Y = 144.0;

    // ######################### //
    //        -STATE-            //
    // ######################### //
    private double position = FORWARD_POSITION;         // Last commanded servo position (no feedback on a servo)
    private boolean autoAim = false;
    private String targetGoal = "NONE";

    private long lastTimeNanos = 0;
    private double dt = 0;                              // Seconds since the previous update()

    public Turret(ROBOT robot) {
        this.robot = robot;
        write(FORWARD_POSITION);
    }

    // ######################### //
    //        -MODES-            //
    // ######################### //
    public void setAutoAim(boolean enabled) {
        autoAim = enabled;
        if (!enabled) targetGoal = "NONE";
    }

    public void toggleAutoAim() {
        setAutoAim(!autoAim);
    }

    public boolean isAutoAim() {
        return autoAim;
    }

    // ######################### //
    //        -MANUAL-           //
    // ######################### //
    /** Turn the turret left (counter-clockwise). Only works in manual mode. */
    public void turret_Left() {
        if (!autoAim) write(position + SERVO_DIRECTION * MANUAL_SPEED * dt);
    }

    /** Turn the turret right (clockwise). Only works in manual mode. */
    public void turret_Right() {
        if (!autoAim) write(position - SERVO_DIRECTION * MANUAL_SPEED * dt);
    }

    // ######################### //
    //        -AUTO AIM-         //
    // ######################### //
    /**
     * Call every loop.
     * @param x       robot X on the field (inches)
     * @param y       robot Y on the field (inches)
     * @param heading robot heading (radians, counter-clockwise positive)
     */
    public void update(double x, double y, double heading) {
        long now = System.nanoTime();
        dt = (lastTimeNanos == 0) ? 0 : Math.min((now - lastTimeNanos) / 1e9, 0.05);   // Capped so a lag spike can't make a big jump
        lastTimeNanos = now;

        if (!autoAim) return;

        // 1. Pick the closest goal
        double leftDistance = Math.hypot(LEFT_GOAL_X - x, LEFT_GOAL_Y - y);
        double rightDistance = Math.hypot(RIGHT_GOAL_X - x, RIGHT_GOAL_Y - y);
        boolean left = leftDistance <= rightDistance;
        double goalX = left ? LEFT_GOAL_X : RIGHT_GOAL_X;
        double goalY = left ? LEFT_GOAL_Y : RIGHT_GOAL_Y;
        targetGoal = left ? "LEFT" : "RIGHT";

        // 2. Direction to the goal on the field, then remove the robot's rotation
        double fieldAngle = Math.atan2(goalY - y, goalX - x);
        double turretAngle = Math.toDegrees(normalizeRadians(fieldAngle - heading));

        // 3. Convert to a servo position (write() clamps to the servo's reachable range)
        write(angleToPosition(turretAngle));
    }

    // ######################### //
    //        -HELPERS-          //
    // ######################### //
    private double degreesPerPositionUnit() {
        return SERVO_RANGE_DEG * GEAR_RATIO;                // 270 * 0.8333 = ~225 turret degrees over the full servo range
    }

    private double angleToPosition(double turretAngleDeg) {
        return FORWARD_POSITION + SERVO_DIRECTION * turretAngleDeg / degreesPerPositionUnit();
    }

    private double positionToAngle(double servoPosition) {
        return SERVO_DIRECTION * (servoPosition - FORWARD_POSITION) * degreesPerPositionUnit();
    }

    /** Wraps an angle to (-PI, PI]. */
    private static double normalizeRadians(double angle) {
        return Math.atan2(Math.sin(angle), Math.cos(angle));
    }

    /** Clamps to the servo range and commands both servos (they drive the same gear, so same position). */
    private void write(double newPosition) {
        // TODO: add a tighter mechanical limit here if the turret can hit something or wrap its wires
        position = Range.clip(newPosition, 0.0, 1.0);
        robot.turret_1.setPosition(position);
        robot.turret_2.setPosition(position);
    }

    // ######################### //
    //        -TELEMETRY-        //
    // ######################### //
    /** Commanded turret angle in degrees (not measured). */
    public double getAngleDeg() {
        return positionToAngle(position);
    }

    public double getPosition() {
        return position;
    }

    /** "LEFT", "RIGHT" or "NONE" (manual mode). */
    public String getTargetGoal() {
        return targetGoal;
    }
}
