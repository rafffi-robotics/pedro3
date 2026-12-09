package org.firstinspires.ftc.teamcode.mainTeleop;
import static java.lang.Thread.sleep;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.Range;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;
import com.seattlesolvers.solverslib.util.Timing;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.autoaim;
import org.firstinspires.ftc.teamcode.subsystems.autoaim2;
import org.firstinspires.ftc.teamcode.test.InternalPid;

import java.util.concurrent.TimeUnit;


@TeleOp()
public class WolcotTeleopRed extends OpMode {

    MecanumDrive drive = new MecanumDrive();
    Intake intake = new Intake();
    public DcMotorEx flywheel;
    public DcMotorEx flywheelNectar;
    public ServoEx pollenGate;
    public ServoEx nectarGate;
    public int flywheelTargetVel = 0;
    public int nectarTargetVel = 0;
    private Timing.Timer pollengateTimer = new Timing.Timer(2000, TimeUnit.MILLISECONDS);
    private Timing.Timer nectargateTimer = new Timing.Timer(2000, TimeUnit.MILLISECONDS);
    private double pollentuner = 0;



    InternalPid internalPid = new InternalPid();
    autoaim aim = new autoaim();
    autoaim2 aim2 = new autoaim2();
    boolean autoAimEnabled = false;
    double forward, strafe, rotate;


    @Override
    public void init() {

        drive.init(hardwareMap);
        intake.init(hardwareMap);
        aim2.init(hardwareMap, telemetry);
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setDirection(DcMotorEx.Direction.REVERSE);
        flywheelNectar = hardwareMap.get(DcMotorEx.class, "flywheelNectar");
        nectarGate = new ServoEx(hardwareMap, "nectarGate");

        pollenGate = new ServoEx(hardwareMap, "pollenGate");
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheelNectar.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        PIDFCoefficients c = new PIDFCoefficients(100.2012, 0, .1, 13);
        PIDFCoefficients trialPIDF = new PIDFCoefficients(c.p, c.i, c.d, c.f);
        // PIDFCoefficients nectarPIDF = new PIDFCoefficients(.1, .2, .001, 12);
// p is 10 i maybe 0 d 0.001
        //4.0, 0, 0.002, 14.7
        flywheel.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, trialPIDF);
        // flywheelNectar.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, nectarPIDF);


        telemetry.addData("P", c.p);
        telemetry.addData("I", c.i);
        telemetry.addData("D", c.d);
        telemetry.addData("F", c.f);
    }

    @Override
    public void start() {
//hi
        aim2.startred();
        pollenGate.set(.1);
    }

    @Override
    public void loop() {
        flywheelTargetVel = Range.clip(flywheelTargetVel, 0, 1600);
        nectarTargetVel = Range.clip(nectarTargetVel, 0, 1700);
//
        if (gamepad1.yWasPressed()) {
            autoAimEnabled = !autoAimEnabled;
            if (autoAimEnabled) aim2.onEnable();
        }
        telemetry.addData("AUTO AIM", autoAimEnabled ? "ON" : "OFF");

        forward = -gamepad1.left_stick_y;
        strafe = gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;

        if (autoAimEnabled) {
            rotate = aim2.calculateRotate(rotate);

        }
        drive.driveRobotRelative(forward, strafe, rotate);

//        aim2.tune(gamepad2);

//        aim2.debug();
        if (flywheel.getVelocity()< flywheelTargetVel -50 ) {

            flywheel.setVelocity(flywheelTargetVel +60);}
        else
        { flywheel.setVelocity(flywheelTargetVel);}
        flywheelNectar.setVelocity(nectarTargetVel);
        if (gamepad1.right_trigger > 0.1) {
            intake.setPower(1);
        } else if (gamepad1.left_trigger > 0.1) {
            intake.setPower(-1);
        } else {
            intake.setPower(0);
        }
        if (gamepad1.dpadUpWasPressed()) {
            flywheelTargetVel = flywheelTargetVel + 1600;
        }
        if (gamepad1.dpadDownWasPressed()) {
            flywheelTargetVel = flywheelTargetVel - 1600;
        }
        if (gamepad1.dpadRightWasPressed()) {
            nectarTargetVel = nectarTargetVel + 1700;
        }
        if (gamepad1.dpadLeftWasPressed()) {
            nectarTargetVel = nectarTargetVel - 1700;
        }
        if (gamepad1.aWasPressed()) {
            pollenGate.set(.2);
            pollengateTimer.start();
            autoAimEnabled = false;
        }
        if (pollengateTimer.done() && pollenGate.get() != 0) {
            pollenGate.set(.1);

        }

        if (gamepad1.bWasPressed()) {
            nectarGate.set(.6);
            nectargateTimer.start();
        }
        if (nectargateTimer.done() && nectarGate.get() != 0) {
            nectarGate.set(.3);
        }
// PIDF TUNING
        PIDFCoefficients c = flywheel.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);

        if (gamepad2.dpadUpWasPressed()){
            c.p += .1;
        }
        if (gamepad2.dpadDownWasPressed()){
            c.p-= .1;
        }
        if(gamepad2.dpadRightWasPressed()){
            c.f+=.1;
        }
        if(gamepad2.dpadLeftWasPressed()){
            c.f-=.1;
        }
        if(gamepad2.rightBumperWasPressed()){
            c.d+=.1;
        }
        if(gamepad2.leftBumperWasPressed()){
            c.d-=.1;
        }
        flywheel.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, c);

        telemetry.addData("targetvel", flywheelTargetVel);
        telemetry.addData("flywheel velo", flywheel.getVelocity());
        telemetry.addData("Target Velocity:", nectarTargetVel);
        telemetry.addData("Actual Velocity:", flywheelNectar.getVelocity());

        telemetry.addLine("PIDF TUNING:");
        telemetry.addLine("Dpad up/down = P");
        telemetry.addLine("Dpad L/R = F");
        telemetry.addLine("Right / Left bumper = D");
        telemetry.addData("P", c.p);
        telemetry.addData("I", c.i);
        telemetry.addData("D", c.d);
        telemetry.addData("F", c.f);


    }


}
