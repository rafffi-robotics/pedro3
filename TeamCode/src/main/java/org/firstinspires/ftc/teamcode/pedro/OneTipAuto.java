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
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

@Autonomous(name = "onetip", group = "Autonomous")
public class OneTipAuto extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 270);
    private final Pose path1 = poseFactory.of(56, 36, 270);
    private final Pose point2 = poseFactory.of(137.1967, 30.4104, 176.0619);
    private DcMotorEx flywheel;
    private ServoEx pollenGate;
    private final Intake intake = new Intake();

    private static final int FLYWHEEL_VEL = 1650;


    private void shootPreload() {
        flywheel.setVelocity(FLYWHEEL_VEL);

        // wait until up to speed (3 s timeout so it never hangs)
        long t0 = System.currentTimeMillis();
        while (opModeIsActive()
                && System.currentTimeMillis() - t0 < 3000
                && Math.abs(flywheel.getVelocity()) < FLYWHEEL_VEL - 50) {
            telemetry.addData("flywheel", flywheel.getVelocity());
            telemetry.update();
        }

        pollenGate.set(0.3);     // open (same as your teleop A button)
        intake.setPower(1);      // feed balls, remove if not needed
        sleep(2000);

        pollenGate.set(0.6);     // close
        intake.setPower(0);
        flywheel.setVelocity(0);
    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                follow(follower, path2())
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
        pollenGate.set(0.6);         // start closed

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
        return Paths.line(path1, point2).reverseTangent();
    }
}

