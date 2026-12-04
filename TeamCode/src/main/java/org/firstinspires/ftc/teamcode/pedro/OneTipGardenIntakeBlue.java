package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
//comment for push

@Autonomous(name = "gardenblue", group = "Autonomous")
public class OneTipGardenIntakeBlue extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees().mirrorX(70.75).mirrorY(141.5/2);


    private final Pose start = poseFactory.of(47.6917, 9.8693, 270);
    private final Pose path1 = poseFactory.of(48, 21.876, 270);
    private final Pose point2 = poseFactory.of(14.1541, 23.2932, 177.6023);
    private final Pose point3 = poseFactory.of(11.4539, 10, -87.2791);
    private final Pose point3Control1 = poseFactory.of(10.9765, 20.0463,    0);
    private final Pose point4 = poseFactory.of(16.5516, 97.2847, -76.9368);
    private final Pose point4Control1 = poseFactory.of(24.0985, 64.7591, 0);




    private DcMotorEx flywheel;
    private ServoEx pollenGate;
    private final Intake intake = new Intake();
    private static final int FLYWHEEL_VEL = 1630;


    private void shootPreload() {
        if (flywheel.getVelocity()< FLYWHEEL_VEL -50 ) {

            flywheel.setVelocity(FLYWHEEL_VEL +120 );}
        else
        { flywheel.setVelocity(FLYWHEEL_VEL);}

        long t0 = System.currentTimeMillis();
        while (opModeIsActive()
                && System.currentTimeMillis() - t0 < 3000
                && Math.abs(flywheel.getVelocity()) < FLYWHEEL_VEL - 50) {
            telemetry.addData("flywheel", flywheel.getVelocity());
            telemetry.update();
        }

        pollenGate.set(0.2);

        sleep(2000);

        pollenGate.set(0.1);

        flywheel.setVelocity(0);
    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                // intake on as path2 starts
                follow(follower, path2()),
                instant(() -> intake.setPower(1)),
                // sit still, still intaking
                // intake off
                follow(follower, path3()),
                waitMs(1000),
                instant(() -> intake.setPower(0)),
                follow(follower, path4())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        intake.init(hardwareMap);
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setDirection(DcMotorEx.Direction.REVERSE);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        pollenGate = new ServoEx(hardwareMap, "pollenGate");
        PIDFCoefficients c = new PIDFCoefficients(36.2012, 0, .1, 13);
        PIDFCoefficients trialPIDF = new PIDFCoefficients(c.p, c.i, c.d, c.f);
        flywheel.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, trialPIDF);
        pollenGate.set(0.1);

        waitForStart();
        shootPreload();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }



    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(path1, point2).tangent();
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3).tangent();
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4).reverseTangent();
    }


}