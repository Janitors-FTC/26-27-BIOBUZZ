package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.drive.MecanumDrive;

/**
 * Gamepad 1 left stick drives and strafes. Right stick turns.
 */
@TeleOp(name = "Test: Mecanum Drive", group = "Test")
public class MecanumDriveTest extends LinearOpMode {

    @Override
    public void runOpMode() {
        MecanumDrive drive = new MecanumDrive(hardwareMap);

        telemetry.addLine("Left stick: forward and strafe");
        telemetry.addLine("Right stick: turn");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            drive.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

            telemetry.addData("Front", "%.2f  %.2f", drive.getFrontLeftPower(), drive.getFrontRightPower());
            telemetry.addData("Back", "%.2f  %.2f", drive.getBackLeftPower(), drive.getBackRightPower());
            telemetry.update();
        }
    }
}
