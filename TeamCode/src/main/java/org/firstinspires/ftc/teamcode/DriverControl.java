/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.teamcode.hardware.Outtake.Kd;
import static org.firstinspires.ftc.teamcode.hardware.Outtake.Kf;
import static org.firstinspires.ftc.teamcode.hardware.Outtake.Ki;
import static org.firstinspires.ftc.teamcode.hardware.Outtake.Kp;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.acmerobotics.roadrunner.Pose2d;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.hardware.Robot;

import java.util.List;

@TeleOp(name = "Driver Control", group = "Concept")
@Config
public class DriverControl extends OpMode{
    /**
     * TASKS
     * Robot turns on shooter at start, and off at end. - DONE
     * Toggle the intake on and off
     * Toggle direction of intake
     *
     * Gamepad mapping
     * A -
     * B -
     * X -
     * Y -
     * LeftBumper - toggle intake direction
     * RightBumper - open shooter gate (controlled by gamepad 2)
     * RightTrigger - shoot
     * LeftTrigger - toggle intake
     */
    private Limelight3A limelight;
    private IMU imu;
  private ElapsedTime runtime = new ElapsedTime();
  public Robot r = null;

  public static double SLOW_DRIVING_FACTOR = 2.0;
  double Tx = 0;
  public static double kT = 0.025;
  double Ta = 0;
  public static double kA = 0;
  public static double kD = 0;
  double Distance = 0;
  double Slope = 0;
  double Intercept = 0;

  @Override
  public void init() {
      telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
      r = new Robot(hardwareMap,new Pose2d(0,0,0));
      telemetry.addData("Status","Initialized");
      limelight = hardwareMap.get(Limelight3A.class, "Limelight");
      limelight.pipelineSwitch(3); // april tags pipeline 3 = #38-41 pipeline
      imu = hardwareMap.get(IMU.class, "imu");
      telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
      RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
              RevHubOrientationOnRobot.UsbFacingDirection.UP);
      imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));
  }

  @Override
  public void init_loop() {
 }

  @Override
  public void start() {
    runtime.reset();
    limelight.start();
    r.turnOnShooter();
  }

  @Override
  public void loop() {
      YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
      limelight.updateRobotOrientation(orientation.getYaw());
      LLResult llResult = limelight.getLatestResult();
      List<LLResultTypes.FiducialResult> fiducialResults = llResult.getFiducialResults();
      for (LLResultTypes.FiducialResult fr : fiducialResults) {
          telemetry.addData("Fiducial", "ID: %d", fr.getFiducialId());
          if (fr.getFiducialId() == 34 || fr.getFiducialId() == 33) { //RED ONLY SO FAR
              Tx = fr.getTargetXDegrees(); //DO WE NEED TO SET Tx = 0 if we do not see a result.
              Ta = fr.getTargetYDegrees();
          }
          else{
              Tx = 0;
              Ta = 0;
          }
      }
      if(llResult != null && llResult.isValid()) {
          Pose3D botPose = llResult.getBotpose_MT2();
          telemetry.addData("Tx", llResult.getTx());
          //telemetry.addData("Ty", llResult.getTy());
          telemetry.addData("Tx * kT", Tx * kT);
          telemetry.addData("Target Area", llResult.getTa());
          telemetry.addData("Ta * kA", Ta * kA);
          telemetry.addData("kD", kD);
          //telemetry.addData("BotPose", botPose.toString());
          //telemetry.addData("Yaw", botPose.getOrientation().getYaw());
      }
    telemetry.addData("Status", "Run Time: " + runtime.toString());
    Distance = getEstimatedDistance(Ta);
    boolean intakePower = gamepad2.leftTriggerWasPressed();
    boolean intakeDirection = gamepad2.leftBumperWasPressed();
    double drive = gamepad1.left_stick_y;
    double turn = gamepad1.right_stick_x;
    double strafe = gamepad1.left_stick_x;

    boolean shooting = gamepad2.right_trigger > .1;
    boolean intaking = gamepad2.left_trigger > .1;
    if (gamepad2.x){
        r.turnOnShooter();
    }
    if (gamepad2.b){
        r.turnOffShooter();
    }

    //Driving!
    if (gamepad1.a){
          r.driveRobot(Distance * kD, 0, Tx * kT);
      }
    else if (gamepad1.b){
        r.driveRobot(drive/SLOW_DRIVING_FACTOR,0,Tx *kT);
    }
    else {
        r.driveRobot(drive, strafe, turn);
    }
    //NOT DRIVING

    r.setIntakeState(intaking, shooting);
    //TODO Check if this behaves properly.  Might need a different condition for shooting
    r.toggleIntakeDirection(intakeDirection);
    r.shooterGate(shooting);
    r.intake.updateIntake();
    r.outtake.outtake.setVelocityPIDFCoefficients(Kp, Ki, Kd, Kf);

    telemetry.addData("Gamepad2 left trigger", intaking);
    telemetry.addData("Intake State", r.intake.intakeState);
    telemetry.addData("shooter vel: ", r.outtake.outtake.getVelocity());
    telemetry.addData("Status", "Run Time" + runtime.toString());


    PIDFCoefficients pidf = r.outtake.outtake.getPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER);

      telemetry.addData("P,I,D,F (orig)", "%.04f, %.04f, %.04f, %.04f",
              pidf.p, pidf.i, pidf.d, pidf.f);

  }

  @Override
  public void stop() {

  }
    double getEstimatedDistance(double Ta){
      return Slope  * Ta + Intercept;
    }
  
}
