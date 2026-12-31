package org.firstinspires.ftc.teamcode.BioBuzzV01;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.SleepAction;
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

@Autonomous (name="Solo2Tip",group="test")
public class AutoSolo2Tip extends LinearOpMode {

    //    public boolean firstLoop;
    public CSRobotV01 robot;
    public ElapsedTime timer;
    double targetvel = 0;
    private LynxModule controlHub;
    public double voltage = 0;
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
        //shooter .strafeToLinearHeading(new Vector2d
        robot.turret.setturretpos(.01);
        robot.intake.takein();
        robot.transfer.takein();
        robot.pause(1000);
        robot.shooter.nearV(voltage);
        robot.pause(2500);
        targetvel = robot.shooter.getVelocity();
        timer.reset();
        robot.thumbz.open();
        while (timer.milliseconds() < 2000) {
            if (robot.shooter.getVelocity() > targetvel) {
                robot.shooter.setVelocity(.2);
            } else { //<= targetvel
                robot.shooter.setVelocity(1);
            }    }
        robot.shooter.nearV(voltage);
        robot.thumbz.block();
        robot.pause(250);

//// shoot four pollen
       // robot.shooter.stop();
        robot.turret.setturretpos(.5);
        // close Blockers

//               Collect in corner
        //Turn on intake

        //Drive in Corner 48 to left back 1 1/2
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .strafeToLinearHeading(new Vector2d(46.5,2), Math.toRadians(0))
                        .stopAndAdd(new SleepAction(.1))
                        .strafeToLinearHeading(new Vector2d(0, 0), Math.toRadians(0))
                        .build());
        //   delay 7 or April 7
        robot.turret.setturretpos(.1);
        Set<Integer> targetTags = new HashSet<>(Arrays.asList(35, 43, 42, 34));
        timer.reset();
        tagfound = false;
        while (!tagfound && timer.milliseconds() < 500 && opModeIsActive()) {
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
                robot.pause(400);
                //        shoot
                robot.shooter.nearV(voltage);
                robot.pause(400);
                targetvel = robot.shooter.getVelocity();
                timer.reset();
                robot.thumbz.open();
                while (timer.milliseconds() < 2000) {
                    if (robot.shooter.getVelocity() > targetvel) {
                        robot.shooter.setVelocity(.2);
                    } else { //<= targetvel
                        robot.shooter.setVelocity(1);
                    }    }
                robot.shooter.nearV(voltage);
                robot.thumbz.block();
                robot.pause(250);

            }
            //Drive to far side
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .strafeToLinearHeading(new Vector2d(30,-48), Math.toRadians(0))
                        .strafeToLinearHeading(new Vector2d(24,-98), Math.toRadians(0))
                        .strafeToLinearHeading(new Vector2d(8,-118), Math.toRadians(0))
//                        .splineToLinearHeading(new Pose2d(30,-48,Math.toRadians(0)), Math.toRadians(-110))
//                        .splineToLinearHeading(new Pose2d(24,-98,Math.toRadians(0)), Math.toRadians(-90))
//                        .splineToLinearHeading(new Pose2d(8,-118,Math.toRadians(15)), Math.toRadians(-180))
                        .build());

            //shoot far side #1
        robot.turret.setturretpos(.96);
        robot.pause(400);
        robot.shooter.nearV(voltage);
        robot.pause(400);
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
        robot.thumbz.block();
        robot.pause(250);

        //Collect from Flower

        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .splineToLinearHeading(new Pose2d(8, -98, Math.toRadians(-90)), Math.toRadians(45))
                        .build());

        robot.funnel.on();
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .splineToLinearHeading(new Pose2d(4, -98, Math.toRadians(-90)), Math.toRadians(45))
                        .splineToLinearHeading(new Pose2d(4, -116, Math.toRadians(-90)), Math.toRadians(-90))
                        .stopAndAdd(new SleepAction(3))
                        .splineToLinearHeading(new Pose2d(4, -98, Math.toRadians(-90)), Math.toRadians(45))
                        .splineToLinearHeading(new Pose2d(8, -98, Math.toRadians(-90)), Math.toRadians(45))
                        .build());
        robot.funnel.off();
//                move back for far shot
        Actions.runBlocking(
                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
//                        .splineToLinearHeading(new Pose2d(17, 12, Math.toRadians(-90)), Math.toRadians(45))
                        .splineToLinearHeading(new Pose2d(8, -118, Math.toRadians(0)), Math.toRadians(180))
                        .build());
        //shoot far side #2
        robot.turret.setturretpos(.96);
        robot.pause(400);
        robot.shooter.nearV(voltage);
        robot.pause(400);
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
        robot.thumbz.block();
        robot.pause(250);
        robot.funnel.on();
        //move to collect form far flower
        Actions.runBlocking(

                boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                        .strafeToLinearHeading(new Vector2d(48,-46), Math.toRadians(0))
                        .strafeToLinearHeading(new Vector2d(28,-46), Math.toRadians(0))
                        .stopAndAdd(new SleepAction(3))
                        .strafeToLinearHeading(new Vector2d(48,-46), Math.toRadians(0))
                        .strafeToLinearHeading(new Vector2d(48,-98), Math.toRadians(0))
                        .strafeToLinearHeading(new Vector2d(8,-118), Math.toRadians(0))
//                            .splineToLinearHeading(new Pose2d(28, -48, Math.toRadians(0)), Math.toRadians(-60))
//                            .splineToLinearHeading(new Pose2d(40, -90, Math.toRadians(0)), Math.toRadians(-90))
//                            .splineToLinearHeading(new Pose2d(48, -90, Math.toRadians(0)), Math.toRadians(0))
//                            .splineToLinearHeading(new Pose2d(45, -90, Math.toRadians(0)), Math.toRadians(180))
                        .build());

        //shoot far side #3
        robot.turret.setturretpos(.96);
        robot.pause(400);
        robot.shooter.nearV(voltage);
        robot.pause(400);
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
        robot.thumbz.block();
        robot.pause(250);
        robot.funnel.off();
            //Parking
            Actions.runBlocking(
                    boxermechanumdrive.actionBuilder(boxermechanumdrive.localizer.getPose())
                            .strafeToLinearHeading(new Vector2d(48,-90), Math.toRadians(0))
                            .strafeToLinearHeading(new Vector2d(45,-90), Math.toRadians(0))
//                            .splineToLinearHeading(new Pose2d(28, -48, Math.toRadians(0)), Math.toRadians(-60))
//                            .splineToLinearHeading(new Pose2d(40, -90, Math.toRadians(0)), Math.toRadians(-90))
//                            .splineToLinearHeading(new Pose2d(48, -90, Math.toRadians(0)), Math.toRadians(0))
//                            .splineToLinearHeading(new Pose2d(45, -90, Math.toRadians(0)), Math.toRadians(180))
                            .build());




    }
}