package org.firstinspires.ftc.teamcode.teleop;

import com.pedropathing.localization.Localizer;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.localizers.OctoQuadLocalizer;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.drive.MecanumDrive;
import org.firstinspires.ftc.teamcode.drive.ShotArc;
import org.firstinspires.ftc.teamcode.mechanism.FlowerDescorer;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
import org.firstinspires.ftc.teamcode.mechanism.ShooterBlocker;
import org.firstinspires.ftc.teamcode.mechanism.Transfer;
import org.firstinspires.ftc.teamcode.mechanism.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Match control. Drive and the mechanisms run together.
 *
 * Gamepad 1 left stick drives and strafes. Right stick turns.
 * Gamepad 1 right trigger collects: intake forward, transfer backward. B ejects the intake.
 * Gamepad 1 left trigger starts the shooter, waits, then opens the blocker and runs
 * the intake and transfer forward. Press it again to stop the shot.
 * Gamepad 1 right bumper toggles the flower descorer down and up.
 * Gamepad 1 left bumper pauses the turret on its current angle.
 * Gamepad 1 A drives the turret onto the closer hive's shot arc. The sticks cancel it.
 * The turret aims at the closer hive from the Pedro pose. Pose starts at 0, 0, heading 0.
 */
@TeleOp(name = "Match", group = "Match")
public class MatchTeleOp extends LinearOpMode {

    private static final double TRIGGER_PRESSED = 0.5;
    private static final double STICK_CANCEL = 0.2;

    @Override
    public void runOpMode() {
        MecanumDrive drive = new MecanumDrive(hardwareMap);
        Intake intake = new Intake(hardwareMap);
        Transfer transfer = new Transfer(hardwareMap);
        ShooterBlocker blocker = new ShooterBlocker(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        FlowerDescorer descorer = new FlowerDescorer(hardwareMap);
        Turret turret = new Turret(hardwareMap);
        ShotArc shotArc = new ShotArc();

        Localizer localizer = null;
        String odometryNote = "Pose starts at 0, 0, heading 0.";
        try {
            localizer = new OctoQuadLocalizer(hardwareMap, Constants.localizerConfig);
            localizer.setPose(Pose.zero());
        } catch (Exception e) {
            odometryNote = e.getMessage() == null ? "Odometry did not start." : e.getMessage();
        }

        telemetry.addLine("Left stick: drive. Right stick: turn");
        telemetry.addLine("Right trigger: intake. B ejects.");
        telemetry.addLine("Left trigger: shooter, wait, then feed");
        telemetry.addLine("Right bumper: flower descorer. Left bumper: pause turret");
        telemetry.addLine("A: go to shot arc. Sticks cancel it.");
        telemetry.addLine(localizer == null ? "Odometry off. Turret will hold." : "Turret aims at the closer hive.");
        telemetry.update();
        waitForStart();

        boolean shooting = false;
        double feedAt = 0.0;
        boolean lastLeftTrigger = false;
        boolean descorerDown = false;
        boolean lastBumper = false;
        boolean turretPaused = false;
        boolean lastLeftBumper = false;
        boolean goToArc = false;
        boolean lastA = false;
        Pose pose = null;

        while (opModeIsActive()) {
            if (localizer != null) {
                try {
                    localizer.update();
                    pose = localizer.pose();
                } catch (Exception e) {
                    pose = null;
                    odometryNote = e.getMessage() == null ? "Odometry stopped." : e.getMessage();
                }
            }

            boolean stick = Math.abs(gamepad1.left_stick_x) > STICK_CANCEL
                    || Math.abs(gamepad1.left_stick_y) > STICK_CANCEL
                    || Math.abs(gamepad1.right_stick_x) > STICK_CANCEL;
            if (gamepad1.a && !lastA) {
                goToArc = !goToArc;
            }
            lastA = gamepad1.a;
            if (stick) {
                goToArc = false;
            }

            if (goToArc && pose != null) {
                Pose goal = shotArc.goalPose(pose.x(), pose.y(), pose.heading(), turret.getHiveIndex());
                drive.approach(pose.x(), pose.y(), pose.heading(), goal.x(), goal.y(), goal.heading());
            } else {
                if (goToArc) {
                    goToArc = false;
                    drive.drive(0.0, 0.0, 0.0);
                } else {
                    drive.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
                }
            }
            boolean leftTrigger = gamepad1.left_trigger > TRIGGER_PRESSED;
            if (leftTrigger && !lastLeftTrigger) {
                shooting = !shooting;
                shooter.setRunning(shooting);
                blocker.setRunning(false);
                if (shooting) {
                    feedAt = getRuntime() + RobotConstants.SHOOTER_SPINUP_SECONDS;
                }
            }
            lastLeftTrigger = leftTrigger;

            boolean feeding = shooting && getRuntime() >= feedAt;
            if (feeding) {
                blocker.setRunning(true);
                intake.setPower(RobotConstants.INTAKE_MAX_POWER);
                transfer.setPower(RobotConstants.TRANSFER_POWER);
            } else if (shooting) {
                intake.setPower(0.0);
                transfer.setPower(0.0);
            } else if (gamepad1.b) {
                intake.setPower(-RobotConstants.INTAKE_MAX_POWER);
                transfer.setPower(0.0);
            } else if (gamepad1.right_trigger > TRIGGER_PRESSED) {
                intake.setPower(RobotConstants.INTAKE_MAX_POWER);
                transfer.setPower(RobotConstants.TRANSFER_INTAKE_POWER);
            } else {
                intake.setPower(0.0);
                transfer.setPower(0.0);
            }

            if (gamepad1.right_bumper && !lastBumper) {
                descorerDown = !descorerDown;
                descorer.setDown(descorerDown);
            }
            lastBumper = gamepad1.right_bumper;

            if (gamepad1.left_bumper && !lastLeftBumper) {
                turretPaused = !turretPaused;
            }
            lastLeftBumper = gamepad1.left_bumper;

            if (pose != null && !turretPaused) {
                turret.track(pose.x(), pose.y(), pose.heading());
            } else {
                turret.hold();
            }
            turret.update();

            telemetry.addData("Front", "%.2f  %.2f", drive.getFrontLeftPower(), drive.getFrontRightPower());
            telemetry.addData("Back", "%.2f  %.2f", drive.getBackLeftPower(), drive.getBackRightPower());
            telemetry.addData("Intake", "%.2f", intake.getPower());
            telemetry.addData("Shooter", shooting ? (feeding ? "firing" : "spinning up") : "off");
            telemetry.addData("Shooter power", "%.2f", shooter.getPower());
            telemetry.addData("Transfer", "%.2f", transfer.getPower());
            telemetry.addData("Blocker", "%.0f deg", blocker.getTargetDegrees());
            telemetry.addData("Descorer", descorerDown ? "down" : "up");
            if (pose != null) {
                telemetry.addData("Pose", "%.1f in, %.1f in, %.0f deg",
                        pose.x(), pose.y(), Math.toDegrees(pose.heading()));
                telemetry.addData("Hive", "%s  %.0f in", turret.getHiveName(), turret.getHiveDistance());
                telemetry.addData("Turret", "%.0f now, %.0f target",
                        turret.getDegrees(), turret.getTargetDegrees());
                telemetry.addData("Turret aim", turretPaused ? "paused" : "tracking");
                if (goToArc) {
                    telemetry.addData("Arc", "%s  turret %.0f, %.0f",
                            shotArc.getHiveName(), shotArc.getTurretX(), shotArc.getTurretY());
                    telemetry.addData("Arc goal", "%.0f, %.0f, %.0f deg",
                            shotArc.getGoal().x(), shotArc.getGoal().y(),
                            Math.toDegrees(shotArc.getGoal().heading()));
                }
            } else {
                telemetry.addLine("Odometry off. Turret is holding.");
                telemetry.addData("Odometry", odometryNote);
                telemetry.addData("Turret", "%.0f deg", turret.getDegrees());
            }
            telemetry.update();
        }

        turret.hold();
        turret.update();
        shooter.setRunning(false);
        intake.setPower(0.0);
        transfer.setPower(0.0);
    }
}
