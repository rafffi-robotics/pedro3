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

@Autonomous(name = "psrtnersuto", group = "Autonomous")
public class partnerAuto extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(61, 133.5, 90);
    private final Pose path1 = poseFactory.of(60.985, 119.0826, 90);
    private final Pose point2 = poseFactory.of(6.1858, 111.0131, 9);


    private DcMotorEx flywheel;
    private ServoEx pollenGate;
    private final Intake intake = new Intake();
    private static final int FLYWHEEL_VEL = 1580;


    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                shootPreload(),
                follow(follower, path1()),
                follow(follower,path2())
        );
    }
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
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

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
        return Paths.line(start, path1).constant(path1);
    }

    public Path path2() {
        return Paths.line(path1, point2).constant(point2);
    }
}