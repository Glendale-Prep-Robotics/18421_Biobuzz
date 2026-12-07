package com.example.meepmeeptesting;



//import static jdk.internal.classfile.impl.DirectCodeBuilder.build;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.Vector2d;
import com.noahbres.meepmeep.MeepMeep;
import com.noahbres.meepmeep.roadrunner.DefaultBotBuilder;
import com.noahbres.meepmeep.roadrunner.entity.RoadRunnerBotEntity;

import java.awt.Image;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

public class RedAutonomous1 {
    public static void main(String[] args) {
        MeepMeep meepMeep = new MeepMeep(700);

        Image img = null;
        try {
            img = ImageIO.read(new File("/Users/varunpratap/Documents/field2.png"));
        } catch (IOException e) {
            System.err.println("Failed to load background image: " + e.getMessage());
        }


        Pose2d redStartingPosition = new Pose2d(60,-10,Math.toRadians(180));
        Pose2d blueStartingPosition = new Pose2d(-55,24.5,Math.toRadians(0));

        Vector2d blueShootingPosition = new Vector2d(-32.5,43.5);
        Vector2d beforeBlueGarden = new Vector2d (-65,45);//new Pose2d(-59, 63, Math.toRadians(180));
        Vector2d blueGarden = new Vector2d(-65, 64);
        double collectToGardenY = 50; // park with spline 315 tangent to 0 tangent then move to park in Yr
        Vector2d blueAcrossField = new Vector2d(30, 60.5);
        Vector2d blueToPark = new Vector2d(37, 65);


        RoadRunnerBotEntity myBot = new DefaultBotBuilder(meepMeep)
                //Set Bot constraints: maxVel, maxAccel, maxAngVel, maxAngAccel, track width
                .setConstraints(60, 60, Math.toRadians(180), Math.toRadians(180), 15)
                .build();



        myBot.runAction(myBot.getDrive().actionBuilder(blueStartingPosition)
                 .setTangent(Math.toRadians(10))
                 .strafeToLinearHeading(blueShootingPosition, Math.toRadians(310))
                 .waitSeconds(1) //remove for time?
                .strafeToLinearHeading(beforeBlueGarden, Math.toRadians(90))
                .strafeToLinearHeading(blueGarden, Math.toRadians(90))
                //.splineToLinearHeading(new Pose2d(-60, 56,Math.toRadians(90)), Math.toRadians(90))
                .strafeToLinearHeading(new Vector2d(38, 38), Math.toRadians(180))
                .strafeToLinearHeading(new Vector2d(38, 15), Math.toRadians(180))
                .strafeToLinearHeading(new Vector2d(38, 62), Math.toRadians(0))
                .build());











        ;if (img != null) {
            meepMeep.setBackground(img);
        }
        meepMeep.setDarkMode(true)
                .setBackgroundAlpha(0.95f)
                .addEntity(myBot)
                .start();
    }

    private static void splineToLinearHeading(Pose2d pose2d, double radians) {
    }
}