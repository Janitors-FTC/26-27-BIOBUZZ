package org.firstinspires.ftc.teamcode.auton;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.drive.TankDrive;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
import org.firstinspires.ftc.teamcode.mechanism.ShooterBlocker;

/**
 * Drives back and sideways, then shoots using the teleop shooter power.
 * Mirrored routines strafe the other way.
 */
public abstract class EncoderAuto extends LinearOpMode {

    private static final double DRIVE_POWER = 0.5;
    private static final long SHOOTER_SPINUP_MILLISECONDS = 1500;
    private static final long INTAKE_FEED_MILLISECONDS = 3000;

    private final boolean mirrored;

    protected EncoderAuto(boolean mirrored) {
        this.mirrored = mirrored;
    }

    @Override
    public void runOpMode() {
        TankDrive drive = new TankDrive(hardwareMap);
        Intake intake = new Intake(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        ShooterBlocker blocker = new ShooterBlocker(hardwareMap);

        telemetry.addLine("Shooting Auto Ready");
        telemetry.addData("Alliance", mirrored ? "Blue" : "Red");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) {
            return;
        }

        // Red strafes left. Blue strafes right.
        double strafe = mirrored ? 47.0 : -47.0;
        drive.moveInches(-82.0, strafe, DRIVE_POWER, this);
        if (!opModeIsActive()) {
            return;
        }

        shooter.setRunning(true);
        blocker.setRunning(true);
        sleep(SHOOTER_SPINUP_MILLISECONDS);
        if (!opModeIsActive()) {
            stopShot(intake, shooter, blocker);
            return;
        }

        intake.setInput(1.0, false);
        sleep(INTAKE_FEED_MILLISECONDS);
        stopShot(intake, shooter, blocker);
        drive.stop();

        telemetry.addLine("Shooting Auto Complete");
        telemetry.update();
    }

    private static void stopShot(Intake intake, Shooter shooter, ShooterBlocker blocker) {
        intake.setInput(0.0, false);
        shooter.setRunning(false);
        blocker.setRunning(false);
    }
}
