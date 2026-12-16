package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class autoaim2{
    private Telemetry telemetry;
    private final AprilBoy april = new AprilBoy();

    double kP = 0.00144, kD = 0.0001;
    double goalx = 8.5, angletolerance = 0.3;
    double error = 0, lastError = 0, lastTime = 0;
    double searchPower = 0.15;     // slow enough that the Limelight can catch a tag
    int searchDir = 1;             // +1 or -1; which way to spin while searching
    double lastTxSign = 0;

    double[] stepSizes = {0.01, 0.001, 0.0001, 0.00001};
    int stepIndex = 1;

    public void init(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;
        april.init(hardwareMap);
    }

    public void startblue() {
        april.startblue();
        reset();
    }
    public void startred() {
        april.startred();
        reset();
    }

    public void reset() {
        lastError = 0;
        lastTime = System.nanoTime() / 1e9;
    }


    public double calculateRotate(double manualRotate) {
        april.update();

        if (!april.isValid()) {

                reset();
                telemetry.addLine("AIM: searching...");

                // spin toward where the tag was last seen, otherwise use the default direction
                double dir = (lastTxSign != 0) ? lastTxSign : searchDir;
                return searchPower * dir;
        }

        error =  april.getTx()- goalx;      // flip to (goalx - tx) if it turns away


        lastTxSign = Math.signum(error);   // remember which side the tag was on
        telemetry.addData("Aim error", error);


        if (Math.abs(error) < angletolerance) return 0;

        double now = System.nanoTime() / 1e9;
        double dT = now - lastTime;
        double dTerm = (dT > 1e-3) ? (error - lastError) / dT * kD : 0;
        lastError = error;
        lastTime = now;

        return Range.clip(error * kP + dTerm, -0.4, 0.4);
    }

    public void onEnable() {
        reset();
        lastTxSign = 0;
    }
    public void debug() { april.debug(telemetry); }
    /** Call every loop with gamepad2 so it doesn't steal gamepad1 presses. */
    public void tune(Gamepad pad) {
        if (pad.bWasPressed()) stepIndex = (stepIndex + 1) % stepSizes.length;
        if (pad.dpadLeftWasPressed())  kP = Math.max(0, kP - stepSizes[stepIndex]);
        if (pad.dpadRightWasPressed()) kP += stepSizes[stepIndex];
        if (pad.dpadUpWasPressed())    kD += stepSizes[stepIndex];
        if (pad.dpadDownWasPressed())  kD = Math.max(0, kD - stepSizes[stepIndex]);

        telemetry.addData("kP", "%.5f (GP2 D-Pad L/R)", kP);
        telemetry.addData("kD", "%.5f (GP2 D-Pad U/D)", kD);
        telemetry.addData("Step", "%.5f (GP2 B)", stepSizes[stepIndex]);

    }
}
