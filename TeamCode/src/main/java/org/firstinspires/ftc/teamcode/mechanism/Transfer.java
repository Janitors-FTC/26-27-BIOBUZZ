package org.firstinspires.ftc.teamcode.mechanism;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

/**
 * Feeds a ball from the intake path into the shooter.
 * The intake motor no longer does this.
 */
public final class Transfer {
    public static final String MOTOR_NAME = "transfer";

    private final DcMotor motor;

    public Transfer(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, MOTOR_NAME);
        motor.setDirection(RobotConstants.TRANSFER_REVERSED
                ? DcMotor.Direction.REVERSE
                : DcMotor.Direction.FORWARD);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setPower(0.0);
    }

    public void setRunning(boolean running) {
        motor.setPower(running ? RobotConstants.TRANSFER_POWER : 0.0);
    }

    public double getPower() {
        return motor.getPower();
    }
}
