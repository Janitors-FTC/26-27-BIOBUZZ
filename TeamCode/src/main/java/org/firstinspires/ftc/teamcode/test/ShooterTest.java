package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
import org.firstinspires.ftc.teamcode.mechanism.ShooterBlocker;
import org.firstinspires.ftc.teamcode.mechanism.Transfer;

/**
 * Runs both shooter motors so their power can be tried one step at a time.
 * Gamepad 1 A raises the shooter power. Y lowers it.
 * Right trigger runs the intake. B ejects.
 * Right bumper runs the transfer while it is held.
 * Left trigger toggles the shooter blocker between rest and run.
 */
@TeleOp(name = "Test: Shooter", group = "Test")
public class ShooterTest extends LinearOpMode {

    private static final double POWER_STEP = 0.05;
    private static final double TRIGGER_PRESSED = 0.5;

    @Override
    public void runOpMode() {
        Shooter shooter = new Shooter(hardwareMap);
        Intake intake = new Intake(hardwareMap);
        Transfer transfer = new Transfer(hardwareMap);
        ShooterBlocker blocker = new ShooterBlocker(hardwareMap);

        telemetry.addLine("Both shooter motors run after start.");
        telemetry.addLine("A raises shooter power. Y lowers it.");
        telemetry.addLine("Right trigger runs the intake. B ejects.");
        telemetry.addLine("Right bumper runs the transfer. Left trigger toggles the blocker.");
        telemetry.update();
        waitForStart();

        double power = RobotConstants.SHOOTER_POWER;
        shooter.setPower(power);
        boolean lastA = false;
        boolean lastY = false;
        boolean blockerRunning = false;
        boolean lastLeftTrigger = false;

        while (opModeIsActive()) {
            intake.setInput(gamepad1.right_trigger, gamepad1.b);
            transfer.setRunning(gamepad1.right_bumper);

            boolean leftTrigger = gamepad1.left_trigger > TRIGGER_PRESSED;
            if (leftTrigger && !lastLeftTrigger) {
                blockerRunning = !blockerRunning;
                blocker.setRunning(blockerRunning);
            }
            lastLeftTrigger = leftTrigger;

            if (gamepad1.a && !lastA) {
                power = Math.min(1.0, power + POWER_STEP);
            }
            if (gamepad1.y && !lastY) {
                power = Math.max(0.0, power - POWER_STEP);
            }
            lastA = gamepad1.a;
            lastY = gamepad1.y;
            power = Math.round(power * 100.0) / 100.0;
            shooter.setPower(power);

            telemetry.addData("Shooter", "%.2f", power);
            telemetry.addData("Intake", "%.2f", intake.getPower());
            telemetry.addData("Transfer", "%.2f", transfer.getPower());
            telemetry.addData("Blocker", "%.0f deg", blocker.getTargetDegrees());
            telemetry.addLine("A +0.05. Y -0.05. Right bumper: transfer.");
            telemetry.update();
        }

        shooter.setPower(0.0);
        transfer.setRunning(false);
    }
}
