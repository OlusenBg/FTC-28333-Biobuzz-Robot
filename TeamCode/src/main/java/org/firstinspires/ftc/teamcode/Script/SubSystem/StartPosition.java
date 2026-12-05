package org.firstinspires.ftc.teamcode.Script.SubSystem;

/**
 * The 4 possible robot starting positions on the field.
 * x, y in inches and heading in degrees (counter-clockwise positive, 0 = facing +X),
 * in the same field frame as the goal positions in Turret.java.
 *
 * TODO: replace ALL the placeholder numbers below with the real starting poses
 *       (measure them on the field: place the robot at each start and read the pose).
 */
public enum StartPosition {
    //          label     x     y    heading
    BLUE_1("Blue 1", 72.0, 72.0, 0.0),     // TODO
    BLUE_2("Blue 2", 72.0, 72.0, 0.0),     // TODO
    RED_1("Red 1",   72.0, 72.0, 0.0),     // TODO
    RED_2("Red 2",   72.0, 72.0, 0.0);     // TODO

    public final String label;
    public final double x;
    public final double y;
    public final double headingDeg;

    StartPosition(String label, double x, double y, double headingDeg) {
        this.label = label;
        this.x = x;
        this.y = y;
        this.headingDeg = headingDeg;
    }
}
