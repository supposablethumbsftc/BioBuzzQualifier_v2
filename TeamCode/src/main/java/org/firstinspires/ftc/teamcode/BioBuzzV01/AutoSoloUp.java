package org.firstinspires.ftc.teamcode.BioBuzzV01;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;
import org.firstinspires.ftc.teamcode.BioBuzzV01.AbstractClasses.MatchInformation;
import org.firstinspires.ftc.teamcode.BioBuzzV01.Subsystems.CSRobotV01;
import org.firstinspires.ftc.teamcode.MecanumDrive;

import java.util.List;

@Autonomous (name="Solo Up",group="test")
public class AutoSoloUp extends LinearOpMode {

    //    public boolean firstLoop;
    public CSRobotV01 robot;
    public ElapsedTime timer;
    private LynxModule controlHub;
    public double voltage = 0;
    double targetvel = 0;
    MatchInformation matchInfo;

    @Override
    public void runOpMode() {
        matchInfo = new MatchInformation();
        robot = new CSRobotV01(hardwareMap, this, matchInfo);
        timer = new ElapsedTime(ElapsedTime.Resolution.MILLISECONDS);
        robot.motorInit();
//        robot.arm.QuickArmInit();
        robot.autonomousServoInit();
        MecanumDrive boxermechanumdrive = new MecanumDrive(hardwareMap,new Pose2d(
                0, 0, Math.toRadians(0)
        ));
        List<LynxModule> hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) {
            if (hub.isParent()) {
                controlHub = hub;
                break;
            }
        }



        waitForStart();

//--------------------------------------------------------------------------
//        Up – Solo
//        Assume partner has no auto shooting and only parks
//--------------------------------------------------------------------------

//                shoot
        //Turn on shooter motor
        //Open Blockers
        // Pause - 3 sec
        //  Turn on shooter in overshoot to start ramping up
        voltage = controlHub.getInputVoltage(VoltageUnit.VOLTS);
        robot.shooter.setVelocity(1);
        robot.hood.on();//hood down
//        Turn on intake
        robot.turret.setturretpos(.01);
        robot.intake.takein();
        robot.transfer.takein();
        robot.pause(2000);


//        // shoot four pollen
        //        shoot
        robot.shooter.nearV(voltage);
        robot.pause(2000);
        robot.thumbz.open();
        targetvel = robot.shooter.getVelocity();
        timer.reset();
        robot.thumbz.open();
        while (timer.milliseconds() < 2000) {
            if (robot.shooter.getVelocity() > targetvel) {
                robot.shooter.setVelocity(.2);
            } else { //<= targetvel
                robot.shooter.setVelocity(1);
            }
        }
        robot.shooter.nearV(voltage);
        robot.pause(500);


//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//
//        //try again if stuck
//        robot.thumbz.open();
//        robot.pause(500);
//        robot.thumbz.block();
//        robot.pause(500);
//       // robot.shooter.stop();
//        robot.turret.setturretpos(.5);
        // close Blockers

//               Collect in corner
        //Turn on intake

        //Drive in Corner 48 to left back 1 1/2
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                       // .splineToLinearHeading(new Pose2d(0,-4,Math.toRadians(0)), Math.toRadians(90))
                        .splineToLinearHeading(new Pose2d(46.5,2,Math.toRadians(0)), Math.toRadians(0))
                        .build());
//                far shot
        robot.turret.setturretpos(.99);
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .splineToLinearHeading(new Pose2d(30,-48,Math.toRadians(0)), Math.toRadians(-110))
                      .splineToLinearHeading(new Pose2d(24,-98,Math.toRadians(0)), Math.toRadians(-90))
                        .splineToLinearHeading(new Pose2d(8,-118,Math.toRadians(15)), Math.toRadians(-180))
                        .build());
        robot.shooter.nearV(voltage);

       // robot.turret.setturretpos(.99);
       // robot.pause(1000);
        // shoot four pollen
        //        shoot
        robot.shooter.nearV(voltage);
        robot.pause(1000);
        targetvel = robot.shooter.getVelocity();
        timer.reset();
        robot.thumbz.open();
        while (timer.milliseconds() < 2000) {
            if (robot.shooter.getVelocity() > targetvel) {
                robot.shooter.setVelocity(.2);
            } else { //<= targetvel
                robot.shooter.setVelocity(1);
            }
        }
        robot.shooter.nearV(voltage);
        robot.thumbz.block();
        robot.pause(500);


//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//
//        //try again if stuck
//        robot.thumbz.open();
//        robot.pause(500);
//        robot.thumbz.block();
//        robot.pause(500);
     //   robot.shooter.stop();
//                Flower
        robot.funnel.on();
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .splineToLinearHeading(new Pose2d(12,-112,Math.toRadians(-90)), Math.toRadians(-10))
                        .splineToLinearHeading(new Pose2d(8,-120,Math.toRadians(-90)), Math.toRadians(-90))
                        .build());
        robot.pause(4000);
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .splineToLinearHeading(new Pose2d(8,-118,Math.toRadians(15)), Math.toRadians(110))
                        .build());

//                Shoot
        robot.turret.setturretpos(.99);
        // shoot four pollen
        //        shoot
        robot.shooter.nearV(voltage);
        robot.pause(1000);
        targetvel = robot.shooter.getVelocity();
        timer.reset();
        robot.thumbz.open();
        while (timer.milliseconds() < 2000) {
            if (robot.shooter.getVelocity() > targetvel) {
                robot.shooter.setVelocity(.2);
            } else { //<= targetvel
                robot.shooter.setVelocity(1);
            }
        }
        robot.shooter.nearV(voltage);
        robot.thumbz.block();
        robot.pause(500);


//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//        robot.thumbz.open();
//        robot.pause(70);
//        robot.thumbz.block();
//        robot.pause(400);
//
//        //try again if stuck
//        robot.thumbz.open();
//        robot.pause(500);
//        robot.thumbz.block();
//        robot.pause(500);

        robot.funnel.off();
//                park/collect nectar
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .splineToLinearHeading(new Pose2d(20,-94,Math.toRadians(0)), Math.toRadians(0))
                        .splineToLinearHeading(new Pose2d( 42,-85,Math.toRadians(0)), Math.toRadians(0))
                        .build());

    }

}