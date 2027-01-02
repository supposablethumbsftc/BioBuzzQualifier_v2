package com.example.meepmeeptesting;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.noahbres.meepmeep.MeepMeep;
import com.noahbres.meepmeep.roadrunner.DefaultBotBuilder;
import com.noahbres.meepmeep.roadrunner.entity.RoadRunnerBotEntity;

import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
public class MeepMeepTesting {
    public static void main(String[] args) {
        MeepMeep meepMeep = new MeepMeep(800);

        RoadRunnerBotEntity myBot = new DefaultBotBuilder(meepMeep)
                // Set your robot's physical dimensions (in inches) and constraints here:
                .setDimensions(18, 18)
                .setConstraints(50, 50, Math.PI, Math.PI, 14.75)
                .build();


        myBot.runAction(myBot.getDrive().actionBuilder(new Pose2d(-63, 14, Math.toRadians(90)))
                // First movement
                .strafeToLinearHeading(new Vector2d(-63, 60.5), Math.toRadians(90))
                .waitSeconds(0.1)
                .strafeToLinearHeading(new Vector2d(-63, 14), Math.toRadians(90))

                // Limelight check + Shoot #1
                .waitSeconds(3.55)

                // Drive to far side
                .splineToConstantHeading(new Vector2d(-15, 40), Math.atan2(40 - 14, 35 - (-63)))
                .splineToConstantHeading(new Vector2d(35, 38), Math.atan2(22 - 38, 35 - (-15)))
                .splineToConstantHeading(new Vector2d(55, 22), Math.atan2(22 - 38, 55 - 35))

                // Shoot far side #1
                .waitSeconds(3.05)

                // Collect from Flower
                .splineToLinearHeading(new Pose2d(35, 22, Math.toRadians(0)), Math.atan2(22-22, 35-55))
//                .splineToLinearHeading(new Pose2d(35, 18, Math.toRadians(0)), Math.toRadians(135))
                .splineToLinearHeading(new Pose2d(53, 22, Math.toRadians(0)), Math.toRadians(0))
                .waitSeconds(3.0)
//                .lineToX(45)
//                .splineToLinearHeading(new Pose2d(45, 18, Math.toRadians(0)), Math.atan2(18-22, 45-53))
                .splineToLinearHeading(new Pose2d(45, 22, Math.toRadians(0)), Math.atan2(22-18, 55-45))

                // Move back for far shot
                .splineToLinearHeading(new Pose2d(55, 22, Math.toRadians(90)), Math.toRadians(-90))

                // Shoot far side #2
                .waitSeconds(3.05)

                // Move to collect from far flower
                .splineToConstantHeading(new Vector2d(-23, 42), Math.atan2(42-22, -23- 55))
                .splineToConstantHeading(new Vector2d(-23,60.5), Math.toRadians(90))
//                .splineToConstantHeading(new Vector2d(0, 42), Math.atan2(43-42, 0 - 10))
                .waitSeconds(3.0)
                .splineToConstantHeading(new Vector2d(35, 42), Math.atan2(35 - (-23),35 - (-23)))
                .splineToConstantHeading(new Vector2d(45, 32), Math.atan2(32 - 42, 45 - 35))
                .splineToConstantHeading(new Vector2d(55, 22), Math.atan2(0, 55- 45))

                // Shoot far side #3
                .waitSeconds(3.05)

                // Parking
                .strafeToLinearHeading(new Vector2d(27, 62), Math.toRadians(90))
                .strafeToLinearHeading(new Vector2d(27, 59), Math.toRadians(90))
                .build());

        try {
            meepMeep.setBackground(ImageIO.read(new File("MeepMeepTesting/biobuzz.png")));
        } catch (IOException e) {
            e.printStackTrace();
        }

        meepMeep.setDarkMode(true)
                .setBackgroundAlpha(0.95f)
                .addEntity(myBot)
                .start();
    }
}