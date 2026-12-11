package org.firstinspires.ftc.teamcode;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.SleepAction;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.hardware.Robot;

@Autonomous(name="Autonomous Blue")
public final class AutoBlue extends LinearOpMode {

    Pose2d blueStartingPosition = new Pose2d(-55,24.5,Math.toRadians(0));

    Vector2d blueShootingPosition = new Vector2d(-32.5,43.5);
    //Vector2d blueGarden = new Vector2d (-57,43.5);//new Pose2d(-59, 63, Math.toRadians(180));
    Vector2d beforeBlueGarden = new Vector2d (-65,45);//new Pose2d(-59, 63, Math.toRadians(180));
    Vector2d blueGarden = new Vector2d(-65, 64);
    double collectToGardenY = 86.5; // park with spline 315 tangent to 0 tangent then move to park in Yr
    Vector2d blueAcrossField = new Vector2d(38, 38);
    Vector2d blueToShooting2 = new Vector2d(38,15);
    Vector2d blueToPark = new Vector2d(38, 62);

    Robot r;


    @Override
    public void runOpMode() throws InterruptedException {

        r = new Robot(hardwareMap, blueStartingPosition);

        // build paths
        TrajectoryActionBuilder blueToShootingPosition = r.driveTrain.actionBuilder(blueStartingPosition)
                .setTangent(Math.toRadians(10))
                .strafeToLinearHeading(blueShootingPosition, Math.toRadians(310))
                .waitSeconds(1) //remove for time?
                .endTrajectory();

        TrajectoryActionBuilder approachingBlueGarden =blueToShootingPosition.fresh()
                .setTangent(315)
                .splineTo(beforeBlueGarden,Math.toRadians(180))
                .endTrajectory();

        TrajectoryActionBuilder goingToGarden = approachingBlueGarden.fresh()
                .setTangent(Math.toRadians(130))
                .splineToLinearHeading(new Pose2d(blueGarden.x,blueGarden.y,Math.toRadians(90)), Math.toRadians(180))
                .endTrajectory();


        TrajectoryActionBuilder collectToGarden = goingToGarden.fresh()
                .setTangent(Math.toRadians(90))
                .lineToY(collectToGardenY)
            .endTrajectory();

        TrajectoryActionBuilder blueGardenToAcrossField = collectToGarden.fresh()
                .setTangent(Math.toRadians(315))
                .splineTo(blueAcrossField, Math.toRadians(0))
                //.splineToLinearHeading(new Pose2d(-35, -15, Math.toRadians(0)), Math.toRadians(0))
                .endTrajectory();

        TrajectoryActionBuilder blueShooting2 = blueGardenToAcrossField.fresh()
                .setTangent(Math.toRadians(180))
                .splineTo(blueToShooting2,Math.toRadians(180))
                .endTrajectory();


        TrajectoryActionBuilder acrossFieldToBlueToPark = blueShooting2.fresh()
                .setTangent(0)
                .splineTo(blueToPark, Math.toRadians(270))
                .endTrajectory();

        // building traj
        Action blueToShootingAction = blueToShootingPosition.build();
        Action beforeBlueGardenAction = approachingBlueGarden.build();
        Action goingToGardenAction = goingToGarden.build();
        Action collectToGardenAction = collectToGarden.build();
        Action blueGardenToAcrossFieldAction = blueGardenToAcrossField.build();
        Action blueToShootingAction2 = blueShooting2.build();
        Action acrossFieldToBlueToParkAction = acrossFieldToBlueToPark.build();



        // start opmode
        waitForStart();

        Actions.runBlocking(
            new SequentialAction(
                r.activateShooter(),
                blueToShootingAction,
                r.shoot(),
                new SleepAction(2),
                    beforeBlueGardenAction,
                goingToGardenAction, //add in extra shooting?
                new SleepAction(2),
                collectToGardenAction,
                new SleepAction(2),
                blueGardenToAcrossFieldAction,
                    blueToShootingAction2,
                new SleepAction(2),
                acrossFieldToBlueToParkAction
            )
        );
    }
}
