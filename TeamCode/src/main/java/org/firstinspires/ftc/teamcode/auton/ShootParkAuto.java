package org.firstinspires.ftc.teamcode.auton;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.drive.MecanumDrive;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
import org.firstinspires.ftc.teamcode.mechanism.Transfer;
import org.firstinspires.ftc.teamcode.mechanism.Turret;

/**
 * Shoot the preloaded balls, drive forward for a set time, then strafe left and park.
 * Start at x 35 in, y 8 in, heading 90. The turret aims at the closer hive during init.
 * Tune {@code AUTO_FORWARD_SECONDS} and {@code AUTO_STRAFE_SECONDS}.
 */
@Autonomous(name = "Auto: Shoot and Park", group = "Auto")
public class ShootParkAuto extends LinearOpMode {

    private static final double START_X = 35.0;
    private static final double START_Y = 8.0;
    private static final double START_HEADING_DEGREES = 90.0;

    @Override
    public void runOpMode() {
        MecanumDrive drive = new MecanumDrive(hardwareMap);
        Intake intake = new Intake(hardwareMap);
        Transfer transfer = new Transfer(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        Turret turret = new Turret(hardwareMap);

        turret.track(START_X, START_Y, Math.toRadians(START_HEADING_DEGREES));
        while (opModeInInit()) {
            turret.update();
            telemetry.addData("Hive", "%s  %.0f in", turret.getHiveName(), turret.getHiveDistance());
            telemetry.addData("Turret", "%.1f now, %.1f target",
                    turret.getDegrees(), turret.getTargetDegrees());
            telemetry.addData("Forward seconds", "%.2f", RobotConstants.AUTO_FORWARD_SECONDS);
            telemetry.addData("Strafe seconds", "%.2f", RobotConstants.AUTO_STRAFE_SECONDS);
            telemetry.update();
        }
        if (!opModeIsActive()) {
            stopAll(drive, shooter, intake, transfer, turret);
            return;
        }

        shoot(turret, shooter, intake, transfer);
        runDrive(drive, turret, RobotConstants.AUTO_DRIVE_POWER, 0.0, RobotConstants.AUTO_FORWARD_SECONDS);
        runDrive(drive, turret, 0.0, -RobotConstants.AUTO_DRIVE_POWER, RobotConstants.AUTO_STRAFE_SECONDS);
        stopAll(drive, shooter, intake, transfer, turret);
    }

    private void runDrive(MecanumDrive drive, Turret turret, double forward, double strafe, double seconds) {
        double done = getRuntime() + seconds;
        while (opModeIsActive() && getRuntime() < done) {
            drive.drive(forward, strafe, 0.0);
            turret.update();
            sleep(10);
        }
        drive.drive(0.0, 0.0, 0.0);
    }

    private void shoot(Turret turret, Shooter shooter, Intake intake, Transfer transfer) {
        shooter.setRunning(true);
        intake.setPower(0.0);
        transfer.setPower(0.0);
        double feedAt = getRuntime() + RobotConstants.SHOOTER_SPINUP_SECONDS;
        while (opModeIsActive() && getRuntime() < feedAt) {
            turret.update();
            sleep(10);
        }
        double done = getRuntime() + RobotConstants.AUTO_FEED_SECONDS;
        while (opModeIsActive() && getRuntime() < done) {
            intake.setPower(RobotConstants.INTAKE_MAX_POWER);
            transfer.setPower(RobotConstants.TRANSFER_POWER);
            turret.update();
            sleep(10);
        }
        shooter.setRunning(false);
        intake.setPower(0.0);
        transfer.setPower(0.0);
    }

    private void stopAll(MecanumDrive drive, Shooter shooter, Intake intake, Transfer transfer, Turret turret) {
        drive.drive(0.0, 0.0, 0.0);
        shooter.setRunning(false);
        intake.setPower(0.0);
        transfer.setPower(0.0);
        turret.hold();
        turret.update();
    }
}
