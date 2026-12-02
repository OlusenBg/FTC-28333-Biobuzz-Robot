package org.firstinspires.ftc.teamcode.Script.SubSystem;

public class Turret {
    private final ROBOT robot;

    double position = 0.5;

    public Turret(ROBOT robot) {this.robot = robot;}
    public void turret_Left(){
        position += 0.1;
        robot.turret_1.setPosition(position);
        robot.turret_2.setPosition(position);
    }
    public void turret_Right(){
        position -= 0.1;
        robot.turret_1.setPosition(position);
        robot.turret_2.setPosition(position);
    }
}