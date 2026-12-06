package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.Transfer;

/**
 * Intake and transfer with the same pairing as Match.
 * Right trigger collects: intake forward, transfer backward.
 * B ejects the intake and stops the transfer.
 * Left trigger feeds: intake and transfer both forward.
 */
@TeleOp(name = "Test: Transfer and Intake", group = "Test")
public class TransferIntakeTest extends LinearOpMode {

    private static final double TRIGGER_PRESSED = 0.5;

    @Override
    public void runOpMode() {
        Intake intake = new Intake(hardwareMap);
        Transfer transfer = new Transfer(hardwareMap);

        telemetry.addLine("Right trigger: intake forward, transfer back.");
        telemetry.addLine("B ejects the intake and stops the transfer.");
        telemetry.addLine("Left trigger: both feed the shooter.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.left_trigger > TRIGGER_PRESSED) {
                intake.setPower(RobotConstants.INTAKE_MAX_POWER);
                transfer.setPower(RobotConstants.TRANSFER_POWER);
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

            telemetry.addData("Intake", "%.2f", intake.getPower());
            telemetry.addData("Transfer", "%.2f", transfer.getPower());
            telemetry.update();
        }

        intake.setPower(0.0);
        transfer.setPower(0.0);
    }
}
