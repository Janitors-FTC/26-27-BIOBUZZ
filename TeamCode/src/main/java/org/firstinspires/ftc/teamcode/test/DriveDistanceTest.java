package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.drive.EncoderDriver;
import org.firstinspires.ftc.teamcode.drive.FieldLocalizer;
import org.firstinspires.ftc.teamcode.drive.MecanumDrive;

/**
 * Measures encoder counts for 24 inches, then checks a closed-loop move.
 * X zeros the counts. Drive forward 24 inches and press A.
 * Strafe right 24 inches and press B. Dpad runs a 24 inch check.
 */
@TeleOp(name = "Test: Drive Distance", group = "Test")
public class DriveDistanceTest extends LinearOpMode {

    private static final double MEASURED_INCHES = 24.0;
    private static final double STICK_DEADZONE = 0.08;

    @Override
    public void runOpMode() {
        MecanumDrive drive = new MecanumDrive(hardwareMap);
        FieldLocalizer localizer = new FieldLocalizer(hardwareMap, drive);
        EncoderDriver driver = new EncoderDriver(drive, localizer);

        telemetry.addLine("X zeros the counts.");
        telemetry.addLine("Drive forward 24 in, then A.");
        telemetry.addLine("Strafe right 24 in, then B.");
        telemetry.addLine("Dpad up/down/right/left checks 24 in.");
        telemetry.addLine("A clockwise turn should lower the heading.");
        telemetry.update();
        waitForStart();

        localizer.setPose(0.0, 0.0, 0.0);
        double measuredForward = RobotConstants.FORWARD_TICKS_PER_INCH;
        double measuredStrafe = RobotConstants.STRAFE_TICKS_PER_INCH;
        boolean lastA = false;
        boolean lastB = false;
        boolean lastX = false;
        boolean lastUp = false;
        boolean lastDown = false;
        boolean lastRight = false;
        boolean lastLeft = false;

        while (opModeIsActive()) {
            if (gamepad1.x && !lastX) {
                localizer.setPose(0.0, 0.0, 0.0);
            }
            if (gamepad1.a && !lastA && Math.abs(localizer.getForwardTicks()) > 50.0) {
                measuredForward = Math.abs(localizer.getForwardTicks()) / MEASURED_INCHES;
                localizer.setForwardTicksPerInch(measuredForward);
            }
            if (gamepad1.b && !lastB && Math.abs(localizer.getStrafeTicks()) > 50.0) {
                measuredStrafe = Math.abs(localizer.getStrafeTicks()) / MEASURED_INCHES;
                localizer.setStrafeTicksPerInch(measuredStrafe);
            }
            lastA = gamepad1.a;
            lastB = gamepad1.b;
            lastX = gamepad1.x;

            if (gamepad1.dpad_up && !lastUp) {
                driver.driveInches(MEASURED_INCHES, 0.0, this, 6.0);
            } else if (gamepad1.dpad_down && !lastDown) {
                driver.driveInches(-MEASURED_INCHES, 0.0, this, 6.0);
            } else if (gamepad1.dpad_right && !lastRight) {
                driver.driveInches(0.0, MEASURED_INCHES, this, 6.0);
            } else if (gamepad1.dpad_left && !lastLeft) {
                driver.driveInches(0.0, -MEASURED_INCHES, this, 6.0);
            } else {
                drive.drive(
                        -stick(gamepad1.left_stick_y),
                        stick(gamepad1.left_stick_x),
                        stick(gamepad1.right_stick_x));
                localizer.update();
            }
            lastUp = gamepad1.dpad_up;
            lastDown = gamepad1.dpad_down;
            lastRight = gamepad1.dpad_right;
            lastLeft = gamepad1.dpad_left;

            telemetry.addData("Heading", "%.1f deg", localizer.getHeadingDegrees());
            telemetry.addData("Forward ticks", "%.0f", localizer.getForwardTicks());
            telemetry.addData("Strafe ticks", "%.0f", localizer.getStrafeTicks());
            telemetry.addData("Pose", "%.1f in, %.1f in", localizer.getX(), localizer.getY());
            telemetry.addData("Paste forward", "%.1f", measuredForward);
            telemetry.addData("Paste strafe", "%.1f", measuredStrafe);
            telemetry.addLine("Dpad too far: raise the number. Too short: lower it.");
            telemetry.update();
        }

        drive.drive(0.0, 0.0, 0.0);
    }

    private static double stick(double value) {
        return Math.abs(value) < STICK_DEADZONE ? 0.0 : value;
    }
}
