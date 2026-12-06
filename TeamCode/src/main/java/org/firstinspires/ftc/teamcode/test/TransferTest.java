package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.mechanism.Transfer;

/**
 * Transfer by itself, using the same two directions as Match.
 * Right trigger runs it back toward the intake. Left trigger feeds the shooter.
 */
@TeleOp(name = "Test: Transfer", group = "Test")
public class TransferTest extends LinearOpMode {

    private static final double TRIGGER_PRESSED = 0.5;

    @Override
    public void runOpMode() {
        Transfer transfer = new Transfer(hardwareMap);

        telemetry.addLine("Right trigger: collect direction.");
        telemetry.addLine("Left trigger: feed the shooter.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.left_trigger > TRIGGER_PRESSED) {
                transfer.setPower(RobotConstants.TRANSFER_POWER);
            } else if (gamepad1.right_trigger > TRIGGER_PRESSED) {
                transfer.setPower(RobotConstants.TRANSFER_INTAKE_POWER);
            } else {
                transfer.setPower(0.0);
            }

            telemetry.addData("Transfer", "%.2f", transfer.getPower());
            telemetry.addLine("Positive feeds the shooter. Negative collects.");
            telemetry.update();
        }

        transfer.setPower(0.0);
    }
}
