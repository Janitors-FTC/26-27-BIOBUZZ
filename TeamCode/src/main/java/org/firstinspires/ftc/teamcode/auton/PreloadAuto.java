package org.firstinspires.ftc.teamcode.auton;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.drive.TankDrive;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;

/**
 * Shoots the preload, feeds for 5 seconds, nudges forward, turns left, then drives 60 inches.
 */
@Autonomous(name = "preload and auto", group = "Auton")
public class PreloadAuto extends LinearOpMode {

    private static final long INTAKE_DELAY_MILLISECONDS = 3000;
    private static final long INTAKE_RUN_MILLISECONDS = 5000;
    private static final double NUDGE_INCHES = 5.0;
    private static final double TURN_LEFT_DEGREES = -30.0;
    private static final double FORWARD_INCHES = 60.0;
    private static final double DRIVE_POWER = 0.3;

    @Override
    public void runOpMode() {
        TankDrive drive = new TankDrive(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        Intake intake = new Intake(hardwareMap);

        telemetry.addLine("Preload and auto ready");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) {
            return;
        }

        shooter.setRunning(true);
        sleep(INTAKE_DELAY_MILLISECONDS);
        if (!opModeIsActive()) {
            shooter.setRunning(false);
            return;
        }

        intake.setInput(1.0, false);
        sleep(INTAKE_RUN_MILLISECONDS);
        intake.setInput(0.0, false);
        shooter.setRunning(false);
        if (!opModeIsActive()) {
            return;
        }

        drive.moveInches(NUDGE_INCHES, 0, DRIVE_POWER, this);
        if (!opModeIsActive()) {
            return;
        }

        drive.turnDegrees(TURN_LEFT_DEGREES, DRIVE_POWER, this);
        if (!opModeIsActive()) {
            return;
        }

        drive.moveInches(FORWARD_INCHES, 0, DRIVE_POWER, this);
        drive.stop();

        telemetry.addLine("Preload and auto complete");
        telemetry.update();
    }
}
