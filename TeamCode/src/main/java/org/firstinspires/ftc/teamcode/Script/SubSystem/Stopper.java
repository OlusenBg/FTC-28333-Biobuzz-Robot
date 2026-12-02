package org.firstinspires.ftc.teamcode.Script.SubSystem;

public class Stopper {
    private final ROBOT robot;

    double blocking = 0.30;
    double notBlocking = 0.45;

    public Stopper (ROBOT robot) {this.robot = robot;}

    public void stopper_On() {

            robot.stopper.setPosition(blocking);

    }

    public void stopper_Off() {
        robot.stopper.setPosition(notBlocking);
    }

}