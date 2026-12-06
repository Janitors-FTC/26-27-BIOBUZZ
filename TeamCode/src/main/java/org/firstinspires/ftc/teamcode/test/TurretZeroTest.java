package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanism.Turret;

/**
 * Finds the turret's forward angle and which way the Axon and its analog wire count.
 *
 * Spin at least one full turn with the left stick, then right bumper uses the voltage
 * the wire actually reached. Face the turret forward and press A. That raw angle is
 * the zero to paste into RobotConstants. It will not be exactly 0, 90, or 180.
 * That angle plus or minus 360 is still facing forward. B, X, Y, and dpad left then
 * go to 0, 90, 180, and -90. Dpad up flips the encoder. Dpad down flips the motor.
 */
@TeleOp(name = "Test: Turret Zero", group = "Test")
public class TurretZeroTest extends LinearOpMode {

    private static final double STICK_DEADZONE = 0.08;
    private static final double MANUAL_POWER = 0.45;
    private static final double SMALLEST_SPAN_VOLTS = 0.5;

    @Override
    public void runOpMode() {
        Turret turret = new Turret(hardwareMap);

        telemetry.addLine("Stick turns the turret. Right on the stick is right.");
        telemetry.addLine("After start: spin one turn, right bumper, face forward, A.");
        telemetry.update();
        waitForStart();

        double minVoltage = Double.POSITIVE_INFINITY;
        double maxVoltage = Double.NEGATIVE_INFINITY;
        boolean closedLoop = false;
        boolean spanApplied = false;
        String spanNote = "Spin one full turn, then right bumper.";
        double target = 0.0;
        boolean lastA = false;
        boolean lastB = false;
        boolean lastX = false;
        boolean lastY = false;
        boolean lastUp = false;
        boolean lastDown = false;
        boolean lastLeft = false;
        boolean lastBumper = false;

        while (opModeIsActive()) {
            double voltage = turret.getVoltage();
            minVoltage = Math.min(minVoltage, voltage);
            maxVoltage = Math.max(maxVoltage, voltage);

            if (gamepad1.a && !lastA) {
                turret.setZeroOffset(turret.getRawDegrees());
                target = 0.0;
                closedLoop = true;
            }
            if (gamepad1.b && !lastB) {
                target = 0.0;
                closedLoop = true;
            }
            if (gamepad1.x && !lastX) {
                target = 90.0;
                closedLoop = true;
            }
            if (gamepad1.y && !lastY) {
                target = 180.0;
                closedLoop = true;
            }
            if (gamepad1.dpad_left && !lastLeft) {
                target = -90.0;
                closedLoop = true;
            }
            if (gamepad1.dpad_up && !lastUp) {
                turret.setEncoderReversed(!turret.isEncoderReversed());
                target = turret.sampleDegrees();
            }
            if (gamepad1.dpad_down && !lastDown) {
                turret.setMotorReversed(!turret.isMotorReversed());
            }
            if (gamepad1.right_bumper && !lastBumper) {
                if (maxVoltage - minVoltage >= SMALLEST_SPAN_VOLTS) {
                    turret.setVoltageRange(minVoltage, maxVoltage);
                    target = turret.sampleDegrees();
                    spanApplied = true;
                    spanNote = "Span locked. Face forward, then press A.";
                } else {
                    spanNote = "Spin a full turn first. The voltage barely moved.";
                }
            }
            lastA = gamepad1.a;
            lastB = gamepad1.b;
            lastX = gamepad1.x;
            lastY = gamepad1.y;
            lastUp = gamepad1.dpad_up;
            lastDown = gamepad1.dpad_down;
            lastLeft = gamepad1.dpad_left;
            lastBumper = gamepad1.right_bumper;

            double stick = gamepad1.left_stick_x;
            if (Math.abs(stick) > STICK_DEADZONE) {
                closedLoop = true;
                turret.setPower(stick * MANUAL_POWER);
                target = turret.getDegrees();
            } else if (closedLoop) {
                turret.setTargetDegrees(target);
                turret.update();
            } else {
                turret.hold();
                turret.update();
            }

            telemetry.addData("Voltage", "%.3f", voltage);
            telemetry.addData("Seen min/max", "%.3f  %.3f", minVoltage, maxVoltage);
            telemetry.addData("Span in use", "%.3f to %.3f", turret.getAnalogMin(), turret.getAnalogMax());
            telemetry.addData("Span", spanApplied ? "locked" : "still 0 to 3.3");
            telemetry.addData("Raw degrees", "%.1f", turret.getRawDegrees());
            telemetry.addData("Zero to paste", "%.1f", turret.getZeroOffset());
            telemetry.addData("Also forward", "%.1f", turret.getZeroOffset() - 360.0);
            telemetry.addData("Turret", "%.1f deg", turret.getDegrees());
            telemetry.addData("Target", closedLoop ? String.format("%.0f", target) : "holding still");
            telemetry.addData("Off target", "%.1f deg", turret.getErrorDegrees());
            telemetry.addData("Power", "%.2f", turret.getPower());
            telemetry.addData("Encoder reversed", turret.isEncoderReversed()); 
            telemetry.addData("Motor reversed", turret.isMotorReversed());
            telemetry.addLine(spanNote);
            telemetry.addLine("Angle should rise while the stick turns it right.");
            telemetry.addLine("A saves zero. B 0, X 90, Y 180, dpad left -90.");
            telemetry.addLine("Dpad up flips the encoder. Dpad down flips the motor.");
            telemetry.update();
        }

        turret.hold();
        turret.update();
    }
}
