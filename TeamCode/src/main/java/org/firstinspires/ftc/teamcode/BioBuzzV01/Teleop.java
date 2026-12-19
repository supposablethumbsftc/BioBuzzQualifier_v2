package org.firstinspires.ftc.teamcode.BioBuzzV01;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;
import org.firstinspires.ftc.teamcode.BioBuzzV01.AbstractClasses.MatchInformation;
import org.firstinspires.ftc.teamcode.BioBuzzV01.Subsystems.CSRobotV01;
import org.firstinspires.ftc.teamcode.BioBuzzV01.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.BioBuzzV01.Subsystems.Thumbz;

import java.util.List;

@TeleOp
public class Teleop extends OpMode {
    MatchInformation matchInfo;
    /**
     * Gamepad 1 controls the driving (field centric)
     * Gamepad 2 controls the lift and the arm (triggers control lift right for up and down for left)
     * for the arm dpad down makes arm go down and dpad up goes up
     * Gamepad 1 controls the up down movement of wrist(x is up, a is down, and b is middle)
     * Gamepad 2 controls the other wrist movements (Right bumper is up, left bumper is down)
     * Gamepad 2 controls the twisting (dpad down is left, dpad up is right)
     */
    public CSRobotV01 robot;
    double SpeedFactor = 1;
    double StrafeSpeedFactor = 1;
    boolean firstLoop = true;
    boolean StateMachine = false;
    boolean DetectPixelColor1 = false;
    boolean fieldCentric = true;
    double heading = 0;
    double headingOffset = 0;
    int liftencoder = 0;
    double turretPos = 0.5;

    boolean shooter_is_on = false;
    boolean shooter_is_on_low = false;
    boolean shooter_is_on_high = false;
    boolean bangbang = false;
    double targetvel = 0;

    boolean intake_is_in = false;
    boolean intake_is_out = false;
    boolean transfer_is_on = false;
    double turretoffset = 0;
    double shootervelocity = 0;
    double distance = 0;
    int AprilTagID = 0;
    double AprilTagTx = 0;
    Limelight3A limelight;

    ElapsedTime SM_Timer = new ElapsedTime();
    public enum ShooterState {
        SSM_START,
        SSM_OPEN1,
        SSM_OPEN2,
        SSM_OPEN3,
        SSM_BLOCK1,
        SSM_BLOCK2,
        SSM_BLOCK3


    };
    ShooterState shooterState = ShooterState.SSM_START;

    private LynxModule controlHub;
    public double voltage = 0;

//
//    public class SensorTouch extends Teleop {
//        TouchSensor touchSensor;  // Touch sensor Object

    @Override
    public void init() {
        matchInfo = new MatchInformation();
        robot = new CSRobotV01(hardwareMap, null, matchInfo);
        robot.lights.setlightbar(.2800);
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(5);
        limelight.start();
        telemetry.setMsTransmissionInterval(11);   // Speed up telemetry updates, Just use for debugging.
        telemetry.setDisplayFormat(Telemetry.DisplayFormat.MONOSPACE);
        List<LynxModule> hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) {
            if (hub.isParent()) {
                controlHub = hub;
                break;
            }
        }
        voltage = controlHub.getInputVoltage(VoltageUnit.VOLTS);
        if (controlHub == null) {
            telemetry.addLine("ERROR: Control Hub not found!");
            telemetry.update();
            return;
        }
    }

    @Override
    public void loop() {
        if (firstLoop) {
            robot.motorInit();
            robot.teleopServoInit();
            firstLoop = false;
        }

     //   liftencoder = robot.lift.currentRightLiftPosition;

//        handleResetMotors();
        handleDrivetrain();
        handleTurret();
       // handleLift();
        handleTransfer();
        handleIntake();
        handleTelemetry();
        handleLightsColors();
        handleButtons();
        handleShooter();
        handleFunnel();
        handleShooterStateMachine();
        //voltage = controlHub.getInputVoltage(VoltageUnit.VOLTS);
    }


    private void handleLightsColors() {
        if (robot.lights.getSampleGreen()>900)
        robot.lights.setlightbar(.3325);
//        else if (robot.lights.getSampleBlue()>500)
//            robot.lights.();
//        else if (robot.lights.getSampleRed()>500)
//            robot.lights.();
        else
            robot.lights.setlightbar(.2800);
    }

    private void handleResetMotors() {
        if (gamepad1.left_stick_button && gamepad1.right_stick_button)
        {
//            robot.arm.EncoderInit();
         //   robot.lift.EncoderInit();
//            robot.arm.QuickArmInit();
          //  robot.lift.motorInit();
        }
    }
    private void handleDrivetrain() {
        if (Math.abs(gamepad1.left_stick_y) > 0.1 || Math.abs(gamepad1.left_stick_x) > 0.1 || Math.abs(gamepad1.right_stick_y) > 0.1 || Math.abs(gamepad1.right_stick_x) > 0.1) {

            double r;
            double robotAngle;
            //Drives/strafes robot based on absolute field position with gyro
            if (fieldCentric) {
                r = Math.hypot(-gamepad1.left_stick_x, gamepad1.left_stick_y);
                //adds
                robotAngle = (2 * Math.PI) - heading + Math.atan2(gamepad1.left_stick_y, -gamepad1.left_stick_x) - (Math.PI / 4);


            } else {
                r = Math.hypot(-gamepad1.left_stick_x, gamepad1.left_stick_y);
                robotAngle = Math.atan2(gamepad1.left_stick_y, -gamepad1.left_stick_x) - Math.PI / 4;


            }
            double rightX = -gamepad1.right_stick_x;
            double rightY = gamepad1.right_stick_y;
            final double vFL = StrafeSpeedFactor * r * Math.cos(robotAngle) + SpeedFactor * rightX + SpeedFactor * rightY;

            final double vFR = StrafeSpeedFactor * r * Math.sin(robotAngle) - SpeedFactor * rightX + SpeedFactor * rightY;
            final double vBL = StrafeSpeedFactor * r * Math.sin(robotAngle) + SpeedFactor * rightX + SpeedFactor * rightY;
            final double vBR = StrafeSpeedFactor * r * Math.cos(robotAngle) - SpeedFactor * rightX + SpeedFactor * rightY;

            robot.drivetrain.setSpeedForEachMotor(vFR, vFL, vBR, vBL);

        } else {
            robot.drivetrain.setSpeedForEachMotor(0, 0, 0, 0);
        }
    }

    private void handleTurret() {
        if (gamepad2.dpad_right || gamepad2.dpad_left) { // use limelight camera to track April tags on goals
            LLResult result = limelight.getLatestResult();
            if (result != null) {
                telemetry.addData("Limelight", "Data available!");
                if (result.isValid()) {
                    telemetry.addData("Limelight", "result is Valid!");
                    // Access fiducial results
                    List<LLResultTypes.FiducialResult> fiducialResults = result.getFiducialResults();
                    for (LLResultTypes.FiducialResult fr : fiducialResults) {
                        AprilTagID = fr.getFiducialId();
                        AprilTagTx = fr.getTargetXDegrees();
                        telemetry.addData("Fiducial", "ID: %d, Family: %s, X: %.2f, Y: %.2f, Area %.4f", fr.getFiducialId(), fr.getFamily(), fr.getTargetXDegrees(), fr.getTargetYDegrees(), fr.getTargetArea());
                        distance = 6.8*Math.pow(fr.getTargetArea(),-0.5);
                        telemetry.addData("Calculated distance","Distance %.4f", distance);
                        telemetry.addData("turret offset","turrent offset %.2f",turretoffset);
                        if (gamepad2.dpad_right && (AprilTagID == 31 || AprilTagID == 32 || AprilTagID == 35 || AprilTagID == 36)) {  //red right goal
                            if (gamepad2.dpad_up) {
                                shootervelocity = 0.29 * (1 + 0.0025 * (distance - 140));
//                                telemetry.addData("Shooter", "Velocity %.4f", shootervelocity);
//                                robot.shooter.setVelocity(shootervelocity);
                            }
                            if (gamepad2.right_bumper) {
                                turretoffset = -3;
                            } else if (gamepad2.left_bumper) {
                                turretoffset = 3;
                            } else {
                                turretoffset = 0;
                            }
                            telemetry.addData("Limelight", "Red tag detected");
                            if (AprilTagTx > turretoffset + .25) {
                                turretPos = turretPos - Math.abs((AprilTagTx-turretoffset)*0.00025);
                                    if (turretPos < .01) {
                                        turretPos=0.01;
                                    }
                                robot.turret.setturretpos(turretPos); // turn turret Right
                            } else if (AprilTagTx < turretoffset -0.25) {
                                turretPos = turretPos +  Math.abs((AprilTagTx-turretoffset)*0.00025);
                                if (turretPos > .99) {
                                    turretPos=0.99;
                                }
                                robot.turret.setturretpos(turretPos); // turn turret Left
                            } else { // already locked in
                               // robot.lights.red();
                                // hold position
                            }
                        } else if (gamepad2.dpad_left && (AprilTagID == 44 || AprilTagID == 43 || AprilTagID == 40 || AprilTagID == 39)) { //blue left goal
                            if (gamepad2.dpad_up) {
                                shootervelocity = 0.29 * (1 + 0.0025 * (distance - 140));
//                                telemetry.addData("Shooter", "Velocity %.4f", shootervelocity);
//                                robot.shooter.setVelocity(shootervelocity);
                            }
                            if (gamepad2.right_bumper) {
                                turretoffset = 3;
                            } else if (gamepad2.left_bumper) {
                                turretoffset = -3;
                            } else {
                                turretoffset = 0;
                            }
                            telemetry.addData("Limelight", "Blue tag detected");
                            if (AprilTagTx > turretoffset + .25) {
                                turretPos = turretPos -  Math.abs((AprilTagTx-turretoffset)*0.00025);
                                if (turretPos < .01) {
                                    turretPos=0.01;
                                }
                                robot.turret.setturretpos(turretPos); // turn turret Right
                            } else if (AprilTagTx < turretoffset-0.25) {
                                turretPos = turretPos +  Math.abs((AprilTagTx-turretoffset)*0.00025);
                                if (turretPos > .99) {
                                    turretPos=0.99;
                                }
                                robot.turret.setturretpos(turretPos); // turn turret Left
                            } else { // already locked in
                               // robot.lights.blue();
                                // hold position
                            }
                        } else {
                            // hold position
                        }
//                        telemetry.update();
                    }
                } else {
                    telemetry.addData("Limelight", "result is invalid");
                    // hold position
                }

//                telemetry.update();
                // hold position
            } else {
                telemetry.addData("Limelight", "No data available");
                // hold position
            }
        } else if (gamepad2.left_trigger > 0.05 && turretPos < 0.99) {
            turretPos = turretPos+0.005;
            robot.turret.setturretpos(turretPos);
//                 robot.cookie.ballleft();
        } else if (gamepad2.right_trigger > 0.05 && turretPos > 0.01) {
            turretPos = turretPos-.005;
            robot.turret.setturretpos(turretPos);
        } else if (gamepad1.y) {
            turretPos = 0.5;
            robot.turret.setturretpos(turretPos);
            }
        telemetry.addData("turretPos",turretPos );
//        telemetry.update();
        }



    private void handleFunnel() {
        if      (gamepad2.a) {
            robot.funnel.on();//funnel down
        } else if (gamepad2.b) {
            robot.funnel.half();//funnel up
        }else if (gamepad2.y) {
            robot.funnel.off();

        }
        }

    private void handleButtons() {
//---------------------- ABXY commands-----
//        if (!StateMachine){ //check if state machine active
        if (!gamepad2.x){ //check if state machine button is pressed instead
            if (gamepad1.a) {
                 robot.thumbz.open();
                voltage = controlHub.getInputVoltage(VoltageUnit.VOLTS);
                if (!bangbang){
                     bangbang = true;
                     targetvel = robot.shooter.getVelocity();
                 }
//            } else if (gamepad1.b) {
//                 robot.cookie.ballright();
//            } else if (gamepad1.x) {
//                robot.turret.setturretpos(0.25);
////                 robot.cookie.ballleft();
//            } else if (gamepad1.y) {
//                robot.turret.setturretpos(0.75);
//                 robot.cookie.ballcenter();
//             }else if(gamepad2.b){
//                 robot.cookie.ballhalfleft();
 //            }else if(gamepad2.a){
   //              robot.cookie.ballalmostleft();
             } else{
                 robot.thumbz.block();
                 if (bangbang){
                     bangbang = false;
                 }

            }
        }

    }

    private void handleShooter() {
//        if ((gamepad1.y) && shooter_is_on) {
//            shootervelocity = 0;
////            robot.shooter.setVelocity(shootervelocity);
//            shooter_is_on = false;
//            shooter_is_on_low = false;
//            shooter_is_on_high = false;
//        }else if (gamepad1.dpad_left&&(shootervelocity > .01)) {
        if (gamepad1.dpad_left&&(shootervelocity > .01)) {
            shootervelocity = shootervelocity - .00025;
            robot.shooter.setVelocity(shootervelocity);
            shooter_is_on = true;
            shooter_is_on_low = false;
            shooter_is_on_high = false;
        } else if (gamepad1.dpad_right&&(shootervelocity < 0.99)) {
            shootervelocity = shootervelocity + .00025;
//            robot.shooter.setVelocity(shootervelocity);
            shooter_is_on = true;
            shooter_is_on_low = false;
            shooter_is_on_high = false;
        } else if (gamepad1.dpad_down||shooter_is_on_low) {
            shootervelocity = 0.2885;// * (1+ 0.03*(12.00 - voltage));
//            robot.shooter.setVelocity(shootervelocity);
            shooter_is_on = true;
            shooter_is_on_low = true;
        } else if (gamepad1.dpad_up||shooter_is_on_high) {
            shootervelocity = 0.7;// * (1+ 0.03*(12.00 - voltage));
//            robot.shooter.setVelocity(shootervelocity);
            shooter_is_on = true;
            shooter_is_on_high = true;
        }
         if (bangbang) {
            if (robot.shooter.getVelocity() > targetvel){
                robot.shooter.setVelocity(.2);
            } else { //<= targetvel
                robot.shooter.setVelocity(1);
            }
        } else { // !bangbang
             robot.shooter.setVelocity(shootervelocity * (1 + 0.030 * (12.00 - voltage)));
//             robot.shooter.setVelocity(shootervelocity);
         }
    }
    private void handleLift() {
        if (gamepad1.right_trigger>.05 && gamepad2.right_trigger>.05) {
         //   robot.lift.moveLift(1);//ascention of robot
           // robot.liftlock.uplock();
        } else if (gamepad1.left_trigger>.05 && gamepad2.left_trigger>.05) {
         //   robot.lift.moveLift(-1);//descention of robot
           // robot.liftlock.downlock();
        }else{
          //  robot.lift.moveLift(0);
        }

    }


    private void handleTelemetry() {
      //  telemetry.addData("Lift Position",robot.lift.currentLiftPosition );
          telemetry.addData("shooter velocity",shootervelocity );
        telemetry.addData("shooter adjusted velocity",shootervelocity * (1 + 0.030 * (12.00 - voltage)));
          telemetry.addData("distance",distance );
          telemetry.addData("Control Hub Voltage", "%.2f V", voltage);
          telemetry.addData("turretPos",turretPos );
          telemetry.addData("Voltage:", voltage);
          telemetry.update();
    }

    private void handleIntake() {
    //    double currentLeftLiftPosition = robot.lift.currentLeftLiftPosition;
//if ((gamepad1.left_bumper && gamepad1.right_bumper) && intake_is_on) {
    if (gamepad1.left_bumper && gamepad1.right_bumper) {
            robot.intake.stop();
            intake_is_in = false;
        intake_is_out = false;
        } else if (gamepad1.left_bumper) {
            robot.intake.takeout();
            intake_is_out = true;
        } else if (gamepad1.right_bumper) {
            robot.intake.takein();
            intake_is_in = true;
        } else if (gamepad1.b){
            robot.intake.takeout();
    }else{
        if (intake_is_in){
            robot.intake.takein();
        }else if (intake_is_out){
            robot.intake.takeout();
        }
    }

    }
    private void handleTransfer() {
        //    double currentLeftLiftPosition = robot.lift.currentLeftLiftPosition;
//if ((gamepad1.left_bumper && gamepad1.right_bumper) && intake_is_on) {
        if (gamepad1.left_bumper && gamepad1.right_bumper) {
            robot.transfer.stop();
            transfer_is_on = false;
        } else if (gamepad1.left_bumper) {
            robot.transfer.takeout();
            transfer_is_on = true;
        } else if (gamepad1.right_bumper) {
            robot.transfer.takein();
            transfer_is_on = true;
        }

    }

    private void handleHeading() {

        if (gamepad1.left_stick_button) {
            headingOffset = -robot.drivetrain.getExternalHeading();
        }

        heading = robot.drivetrain.getExternalHeading() + headingOffset;

        if (heading < 0) {
            heading = (2 * Math.PI) + heading;
        } else if (heading >= (2 * Math.PI)) {
            heading = heading - (2 * Math.PI);
        }
    }

    /*
    // new stop the transfer and fire all in a bunch state machine
    private void handleShooterStateMachine() {
        if (gamepad2.x && !StateMachine) {
            StateMachine = true;
        }
        if (StateMachine){
            switch (shooterState) {
                case SSM_START:
                    //Idle
                    SM_Timer.reset();
                    shooterState = ShooterState.SSM_OPEN1;
                    break;
                case SSM_OPEN1:
                    //Stop Transfer
                    if (SM_Timer.milliseconds() >= robot.thumbz.thumbz_open_time1_ms) {
                        robot.transfer.stop();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_BLOCK1;
                    }
                    break;
                case SSM_BLOCK1:
                    // open the Thumbz
                    if (SM_Timer.milliseconds() >= robot.thumbz.thumbz_near_block_time1_ms) {
                        robot.thumbz.open();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_OPEN2;
                    }

                    break;
                case SSM_OPEN2:
                    // Shoot
                    if (SM_Timer.milliseconds() >= robot.thumbz.thumbz_open_time2_ms) {
                        robot.transfer.takein();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_BLOCK2;
                    }
                    break;
                case SSM_BLOCK2:
                    // Stop Shooting
                    if (SM_Timer.milliseconds() >= robot.thumbz.thumbz_near_block_time2_ms) {
                        robot.thumbz.block();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_OPEN3;
                    }

                    break;
                case SSM_OPEN3:
                    if (SM_Timer.milliseconds() >= robot.thumbz.thumbz_open_time3_ms) {
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_BLOCK3;
                    }
                    break;
                case SSM_BLOCK3:
                    if ( SM_Timer.milliseconds() >= robot.thumbz.thumbz_near_block_time3_ms) {
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_START;
                        StateMachine = false;
                    }

                    break;
                default:
                    shooterState = ShooterState.SSM_START;
            }
        }

        }
*/

    // original multi-fire state machine
    private void handleShooterStateMachine() {
        if (gamepad2.x ) {
            switch (shooterState) {
                case SSM_START:
                    robot.thumbz.open();
                    SM_Timer.reset();
                    shooterState = ShooterState.SSM_OPEN1;
                    break;
                case SSM_OPEN1:
                    if (SM_Timer.milliseconds() >= robot.thumbz.thumbz_open_time1_ms) {
                        robot.thumbz.block();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_BLOCK1;
                    }
                    break;
                case SSM_BLOCK1:
                    if (gamepad2.x && SM_Timer.milliseconds() >= robot.thumbz.thumbz_near_block_time1_ms) {
                        robot.thumbz.open();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_OPEN2;
                    }

                    break;
                case SSM_OPEN2:
                    if (SM_Timer.milliseconds() >= robot.thumbz.thumbz_open_time1_ms) {
                        voltage = controlHub.getInputVoltage(VoltageUnit.VOLTS);
                        robot.thumbz.block();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_BLOCK2;
                    }
                    break;
                case SSM_BLOCK2:
                    if (gamepad2.x && SM_Timer.milliseconds() >= robot.thumbz.thumbz_near_block_time1_ms) {
                        robot.thumbz.open();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_OPEN3;
                    }

                    break;
                case SSM_OPEN3:
                    if (SM_Timer.milliseconds() >= robot.thumbz.thumbz_open_time1_ms) {
                        robot.thumbz.block();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_BLOCK3;
                    }
                    break;
                case SSM_BLOCK3:
                    if (gamepad2.x && SM_Timer.milliseconds() >= robot.thumbz.thumbz_near_block_time1_ms) {
                        robot.thumbz.open();
                        SM_Timer.reset();
                        shooterState = ShooterState.SSM_START;
                    }

                    break;
                default:
                    shooterState = ShooterState.SSM_START;
            }
        } else {
            shooterState = ShooterState.SSM_START;
        }
    }

    }




