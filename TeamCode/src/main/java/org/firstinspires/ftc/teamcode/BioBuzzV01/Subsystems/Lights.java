package org.firstinspires.ftc.teamcode.BioBuzzV01.Subsystems;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.BioBuzzV01.AbstractClasses.Subsystem;

public class Lights extends Subsystem {
    public static final int intake_stop_time_ms = 0;
    public static final double intake_stop_time_sec = 0;
    private ColorSensor sampleDetect;






    private Servo lightsServo1;
//    private Servo lightsServo2;
    public enum Pos{
        BLOCK(.65),
        HALFOPEN(.3),
        OPEN(.25);



        public final double pos;
        private Pos(double pos) {
            this.pos = pos;
        }

    }
    public Lights(HardwareMap hardwareMap, LinearOpMode linearOpMode, ElapsedTime timer) {
        super(hardwareMap, linearOpMode, timer);
    }

    @Override
    public void init() {
        lightsServo1 = hardwareMap.servo.get("lights1");
        sampleDetect = hardwareMap.get(ColorSensor.class, "color");
    }

    @Override
    public void motorInit() {

    }

    @Override
    public void teleopServoInit() {
        lightsServo1.setPosition(.2800);
    }

    @Override
    public void autonomousServoInit() {
//        lightsServo1.setPosition(.65);
    }


    public void setlightbar(double value){
        lightsServo1.setPosition(value);
    }
    public void Noball(){
//        lightsServo1.setPosition(.65);
    }
//    public void halfopen(){
//        lightsServo1.setPosition(.3);
//    }


    public Action lightsAction(Lights.Pos lightsPos){
            return new Action() {
                @Override
                public boolean run(@NonNull TelemetryPacket telemetryPacket) {
                    lightsServo1.setPosition(lightsPos.pos);
                    return false;
                }
            };
        }
    public int getSampleAlpha() {
        return sampleDetect.alpha();

    }
    public int getSampleRed() {
        return sampleDetect.red();

    }
    public int getSampleGreen() {
        return sampleDetect.green();

    }
    public int getSampleBlue() {
        return sampleDetect.blue();

    }
    public int getBlueColor() {
        return sampleDetect.blue();
    }
}
