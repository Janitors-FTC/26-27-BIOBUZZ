package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.mechanism.Intake;

/**
 * Right trigger runs the intake. Power follows how far the trigger is pressed.
 * A raises the full-trigger power by 0.05. Y lowers it.
 * B ejects at that same power.
 */
@TeleOp(name = "Test: Intake", group = "Test")
public class IntakeTest extends LinearOpMode {

    private static final double POWER_STEP = 0.05;

    @Override
    public void runOpMode() {
        Intake intake = new Intake(hardwareMap);

        telemetry.addLine("Right trigger feeds. B ejects.");
        telemetry.addLine("A raises full power. Y lowers it.");
        telemetry.update();
        waitForStart();

        double power = RobotConstants.INTAKE_MAX_POWER;
        boolean lastA = false;
        boolean lastY = false;

        while (opModeIsActive()) {
            if (gamepad1.a && !lastA) {
                power = Math.min(1.0, power + POWER_STEP);
            }
            if (gamepad1.y && !lastY) {
                power = Math.max(0.0, power - POWER_STEP);
            }
            lastA = gamepad1.a;
            lastY = gamepad1.y;
            power = Math.round(power * 100.0) / 100.0;
            intake.setInput(gamepad1.right_trigger, gamepad1.b, power);

            telemetry.addData("Full power", "%.2f", power);
            telemetry.addData("Trigger", "%.2f", gamepad1.right_trigger);
            telemetry.addData("Motor", "%.2f", intake.getPower());
            telemetry.addLine("A +0.05. Y -0.05.");
            telemetry.update();
        }
    }
}
