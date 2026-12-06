package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.mechanism.FlowerDescorer;
import org.firstinspires.ftc.teamcode.mechanism.Intake;

/**
 * Flower descorer and intake with the same controls as Match.
 * Right bumper toggles the descorer. It starts raised.
 * Right trigger runs the intake forward. B ejects it.
 */
@TeleOp(name = "Test: Flower and Intake", group = "Test")
public class FlowerDescorerIntakeTest extends LinearOpMode {

    private static final double TRIGGER_PRESSED = 0.5;

    @Override
    public void runOpMode() {
        FlowerDescorer descorer = new FlowerDescorer(hardwareMap);
        Intake intake = new Intake(hardwareMap);

        telemetry.addLine("Descorer starts raised.");
        telemetry.addLine("Right bumper toggles the descorer down and up.");
        telemetry.addLine("Right trigger runs the intake. B ejects.");
        telemetry.update();
        waitForStart();

        boolean down = false;
        boolean lastBumper = false;

        while (opModeIsActive()) {
            if (gamepad1.right_bumper && !lastBumper) {
                down = !down;
                descorer.setDown(down);
            }
            lastBumper = gamepad1.right_bumper;

            if (gamepad1.b) {
                intake.setPower(-RobotConstants.INTAKE_MAX_POWER);
            } else if (gamepad1.right_trigger > TRIGGER_PRESSED) {
                intake.setPower(RobotConstants.INTAKE_MAX_POWER);
            } else {
                intake.setPower(0.0);
            }

            telemetry.addData("Descorer", down ? "down" : "up");
            telemetry.addData("Descorer degrees", "%.1f", descorer.getTargetDegrees());
            telemetry.addData("Encoder", "%.1f deg  %.3f V",
                    descorer.getEncoderDegrees(), descorer.getEncoderVoltage());
            telemetry.addData("Intake", "%.2f", intake.getPower());
            telemetry.update();
        }

        intake.setPower(0.0);
    }
}
