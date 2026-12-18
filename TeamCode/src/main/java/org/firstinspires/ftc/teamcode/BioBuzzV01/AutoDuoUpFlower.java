package org.firstinspires.ftc.teamcode.BioBuzzV01;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;
import org.firstinspires.ftc.teamcode.BioBuzzV01.AbstractClasses.MatchInformation;
import org.firstinspires.ftc.teamcode.BioBuzzV01.Subsystems.CSRobotV01;
import org.firstinspires.ftc.teamcode.MecanumDrive;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Autonomous (name="Duo Up Flower",group="test")
public class AutoDuoUpFlower extends LinearOpMode {

    //    public boolean firstLoop;
    public CSRobotV01 robot;
    public ElapsedTime timer;
    private LynxModule controlHub;
    public double voltage = 0;
    double targetvel = 0;
    ElapsedTime Bang_Timer = new ElapsedTime();
    MatchInformation matchInfo;

    @Override
    public void runOpMode() {
        matchInfo = new MatchInformation();
        robot = new CSRobotV01(hardwareMap, this, matchInfo);
        timer = new ElapsedTime(ElapsedTime.Resolution.MILLISECONDS);
        robot.motorInit();
//        robot.arm.QuickArmInit();
        robot.autonomousServoInit();
        MecanumDrive boxermechanumdrive = new MecanumDrive(hardwareMap, new Pose2d(
                0, 0, Math.toRadians(0)
        ));
        int AprilTagID = 0;
        boolean tagfound = false;

        Limelight3A limelight;

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        telemetry.setMsTransmissionInterval(11);
        limelight.pipelineSwitch(5);
        limelight.start();

        List<LynxModule> hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) {
            if (hub.isParent()) {
                controlHub = hub;
                break;
            }
        }


        waitForStart();

//--------------------------------------------------------------------------
//        Up – Duo
//        Assume working with partner that starts in down position and can score/tip goal back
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
        //shooter
        robot.turret.setturretpos(.01);
        robot.intake.takein();
        robot.transfer.takein();
        robot.pause(2000);
        robot.shooter.nearV(voltage);
        robot.pause(2000);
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

//// shoot four pollen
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

       // robot.shooter.stop();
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
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        // .splineToLinearHeading(new Pose2d(0,-4,Math.toRadians(0)), Math.toRadians(90))
                        .splineToLinearHeading(new Pose2d(0, 0, Math.toRadians(0)), Math.toRadians(-180))
                        .build());
        //   delay 7 or April 7
        robot.turret.setturretpos(.1);
        Set<Integer> targetTags = new HashSet<>(Arrays.asList(35, 43, 42, 34));
        timer.reset();
        tagfound = false;
        while (!tagfound && timer.milliseconds() < 7000 && opModeIsActive()) {
            LLResult result = limelight.getLatestResult();

            if (result != null && result.isValid()) {
                List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();

                for (LLResultTypes.FiducialResult fr : fiducials) {
                    int tagId = fr.getFiducialId();

                    if (targetTags.contains(tagId)) {
                        tagfound = true;
                        int foundTagID = tagId;
                        telemetry.addData("Matched Tag", tagId);
                        break; // Stop checking fiducials once a target tag is matched
                    }
                }
            }
        }
            telemetry.update();
        


            if (tagfound) {
                robot.turret.setturretpos(0.01);
                robot.pause(1000);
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

//                robot.thumbz.open();
//
//                robot.pause(2000);
//                // shoot four pollen
//                robot.thumbz.open();
//                robot.pause(70);
//                robot.thumbz.block();
//                robot.pause(400);
//                robot.thumbz.open();
//                robot.pause(70);
//                robot.thumbz.block();
//                robot.pause(400);
//                robot.thumbz.open();
//                robot.pause(70);
//                robot.thumbz.block();
//                robot.pause(400);
//                robot.thumbz.open();
//                robot.pause(70);
//                robot.thumbz.block();
//                robot.pause(400);
//
//                //try again if stuck
//                robot.thumbz.open();
//                robot.pause(500);
//                robot.thumbz.block();
//                robot.pause(500);
//               // robot.shooter.stop();
            }
        //                flower x=8, y=6, -90

        robot.funnel.on();
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .splineToLinearHeading(new Pose2d(46, -40, Math.toRadians(0)), Math.toRadians(-45))
//                        .splineToLinearHeading(new Pose2d(17, 2, Math.toRadians(-90)), Math.toRadians(-90))
                        .build());
        robot.pause(4000);

        //        return to shoot

        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .splineToLinearHeading(new Pose2d(0, 0, Math.toRadians(0)), Math.toRadians(135))
                        .build());
        robot.funnel.off();
        /*
//                shoot

        robot.shooter.nearV(voltage);
        robot.pause(1000);
        robot.thumbz.open();
        robot.pause(2000);
        robot.thumbz.block();
        robot.pause(500);
        robot.shooter.nearV(voltage);
        */

            //Parking
            Actions.runBlocking(
                    boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                            .splineToLinearHeading(new Pose2d(28, -48, Math.toRadians(0)), Math.toRadians(-60))
//                            .splineToLinearHeading(new Pose2d(24, -94, Math.toRadians(0)), Math.toRadians(-90))
                            .splineToLinearHeading(new Pose2d(40, -90, Math.toRadians(0)), Math.toRadians(-90))
                            .splineToLinearHeading(new Pose2d(48, -90, Math.toRadians(0)), Math.toRadians(0))
                            .splineToLinearHeading(new Pose2d(45, -90, Math.toRadians(0)), Math.toRadians(180))
                            .build());




    }
}