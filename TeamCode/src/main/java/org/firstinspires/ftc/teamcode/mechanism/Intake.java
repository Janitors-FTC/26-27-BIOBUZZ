package org.firstinspires.ftc.teamcode.mechanism;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

/**
 * Intake. The motor direction is forward. Collecting and shooting both run it at full forward power.
 */
public final class Intake {
    public static final String MOTOR_NAME = "intake";

    private final DcMotor motor;

    public Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, MOTOR_NAME);
        motor.setDirection(DcMotor.Direction.FORWARD);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setPower(0.0);
    }

    /**
     * Runs the intake from the driver controls.
     * The trigger feeds in proportion to the pull. Holding eject runs the intake in reverse.
     *
     * @param trigger 0.0 released, 1.0 fully pressed
     */
    public void setInput(double trigger, boolean eject) {
        setInput(trigger, eject, RobotConstants.INTAKE_MAX_POWER);
    }

    /**
     * Same controls as {@link #setInput(double, boolean)}, with a chosen full-power value.
     *
     * @param maxPower power at a full trigger pull, and the reverse power while ejecting
     */
    public void setInput(double trigger, boolean eject, double maxPower) {
        double max = Math.max(0.0, Math.min(1.0, maxPower));
        if (eject) {
            motor.setPower(-max);
            return;
        }
        double command = Math.max(0.0, Math.min(1.0, trigger));
        double power = RobotConstants.INTAKE_MIN_POWER
                + (max - RobotConstants.INTAKE_MIN_POWER) * command;
        motor.setPower(power);
    }

    public void setPower(double power) {
        motor.setPower(Math.max(-1.0, Math.min(1.0, power)));
    }

    public double getPower() {
        return motor.getPower();
    }
}
