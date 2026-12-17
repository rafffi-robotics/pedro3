package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;

import org.firstinspires.ftc.teamcode.subsystems.Intake;

@Autonomous(name = "safteyshotsblue", group = "Autonomous")
public class SafteyshotsBlue extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(48.75, 8.75, 270);
    private final Pose path1 = poseFactory.of(47.75, 35.75, 180);
    private final Pose point2Start = poseFactory.of(47.75, 35.75, 270);
    private final Pose point2 = poseFactory.of(8.75, 11.75, 270);
    private final Pose point2Control1 = poseFactory.of(24.75, 47.75, 0);
    private final Pose point3 = poseFactory.of(49.75, 8.75, 270);
    private final Pose point4Start = poseFactory.of(49.75, 8.75, 270);
    private final Pose point4 = poseFactory.of(5.75, 101.75, 270);

    private DcMotorEx flywheel;
    private ServoEx pollenGate;
    private final Intake intake = new Intake();
    private static final int FLYWHEEL_VEL = 1580;

    // Autonomous routine
//    private Command shootPreload() {
//        return sequential();
//        flywheel.setVelocity(FLYWHEEL_VEL);
//
//        long t0 = System.currentTimeMillis();
//        while (opModeIsActive()
//                && System.currentTimeMillis() - t0 < 3000
//                && Math.abs(flywheel.getVelocity()) < FLYWHEEL_VEL - 50) {
//            telemetry.addData("flywheel", flywheel.getVelocity());
//            telemetry.update();
//        }

//        pollenGate.set(0.2);
//
//        sleep(2000);
//
//        pollenGate.set(0.1);
//
//        flywheel.setVelocity(0);
//    }

    private Command shootPreload() {
        return sequential(
                instant(() -> flywheel.setVelocity(FLYWHEEL_VEL)),
                // spin up, giving up after 3 seconds
                race(
                        waitUntil(() -> Math.abs(flywheel.getVelocity()) >= FLYWHEEL_VEL - 50),
                        waitMs(3000)
                ),
                instant(() -> pollenGate.set(0.2)),
                waitMs(2000),
                instant(() -> {
                    pollenGate.set(0.1);
                    flywheel.setVelocity(0);
                })
        );
    }
    public Command autoRoutine() {
        return sequential(
                shootPreload(),
                waitMs(4000),
                follow(follower, path1()),
                follow(follower, path2()),
                instant(() -> intake.setPower(1)),
                waitMs(1000),
                follow(follower, path3()),
                shootPreload(),
                waitMs(6000),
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
        PIDFCoefficients c = new PIDFCoefficients(100.2012, 0, .1, 15.2);
        PIDFCoefficients trialPIDF = new PIDFCoefficients(c.p, c.i, c.d, c.f);
        flywheel.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, trialPIDF);
        pollenGate.set(0.1);

        waitForStart();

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
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.line(point4Start, point4).linear(point4Start, point4);
    }
}













