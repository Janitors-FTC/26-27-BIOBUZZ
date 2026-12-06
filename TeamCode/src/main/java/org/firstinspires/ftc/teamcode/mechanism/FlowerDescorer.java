package org.firstinspires.ftc.teamcode.mechanism;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

/**
 * Slant flower descorer on a servo.
 * The servo direction is reversed so a higher angle raises the arm.
 * Init and the raised pose sit {@code raise} degrees above the down angle.
 * {@code flowerEncoder} is the servo's analog wire.
 */
public final class FlowerDescorer {
    public static final String SERVO_NAME = "flowerDescorer";
    public static final String ENCODER_NAME = "flowerEncoder";

    private static final double ENCODER_MAX_VOLTAGE = 3.3;

    private final Servo servo;
    private final AnalogInput encoder;
    private double targetDegrees;

    public FlowerDescorer(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, SERVO_NAME);
        encoder = hardwareMap.get(AnalogInput.class, ENCODER_NAME);
        servo.setDirection(Servo.Direction.REVERSE);
        setDown(false);
    }

    public void setDown(boolean down) {
        targetDegrees = RobotConstants.FLOWER_DESCORER_DOWN_DEGREES
                + (down ? 0.0 : RobotConstants.FLOWER_DESCORER_RAISE_DEGREES);
        servo.setPosition(degreesToPosition(targetDegrees));
    }

    public double getTargetDegrees() {
        return targetDegrees;
    }

    public double getPosition() {
        return servo.getPosition();
    }

    public double getEncoderVoltage() {
        return encoder.getVoltage();
    }

    /** Absolute servo angle from the analog wire, 0 to 360 as voltage rises. */
    public double getEncoderDegrees() {
        double fraction = getEncoderVoltage() / ENCODER_MAX_VOLTAGE;
        fraction = Math.max(0.0, Math.min(1.0, fraction));
        return fraction * 360.0;
    }

    private static double degreesToPosition(double degrees) {
        double position = degrees / RobotConstants.FLOWER_DESCORER_RANGE_DEGREES;
        return Math.max(0.0, Math.min(1.0, position));
    }
}
