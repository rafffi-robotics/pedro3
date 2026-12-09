package org.firstinspires.ftc.teamcode.subsystems;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

public class AprilBoy  {
   //4 private IMU imu;

    private Limelight3A limelight;
    public boolean autoaim;
    public double tx;
    private LLResult latest;

    public void init(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");


        //imu = hardwareMap.get(IMU.class, "IMU");
        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.FORWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.UP);
       // imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));
    }


    public void startblue() {
        limelight.start();
        limelight.pipelineSwitch(1);
    }
    public void startred() {
        limelight.start();
        limelight.pipelineSwitch(7);
    }


    public void loop() {
//            YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
//            limelight.updateRobotOrientation(orientation.getYaw());
        LLResult llResult = limelight.getLatestResult();
        if (llResult != null && llResult.isValid()) {

                    Pose3D botpose = llResult.getBotpose();
                    tx = llResult.getTx();




        }

    }

    public void update() {
        latest = limelight.getLatestResult();
        if (latest != null && latest.isValid() && latest.getStaleness() < 100) {

            tx = latest.getTx();



        }

    }

    public double getTx() {
        return tx;
    }
    public boolean isValid() {

        return latest != null && latest.isValid() && latest.getStaleness() < 100;
    }
    public void debug(Telemetry t) {
        t.addData("LL connected", limelight.isConnected());
        t.addData("LL running", limelight.isRunning());
        LLResult r = limelight.getLatestResult();
        t.addData("Result null?", r == null);
        t.addData("valid", isValid());
        t.addData("raw tx", latest != null ? latest.getTx() : Double.NaN);
        t.addData("staleness ms", latest != null ? latest.getStaleness() : -1);
        if (r != null) {
            t.addData("Valid", r.isValid());
            t.addData("Pipeline", r.getPipelineIndex());
            t.addData("Fiducials", r.getFiducialResults().size());
            t.addData("tx", r.getTx());
        }
    }
}

