package org.firstinspires.ftc.teamcode.mechanism;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

/**
 * Infinite turret on an Axon in continuous-rotation mode.
 * Servo mode stops near 350 degrees, so it cannot keep turning as the robot yaws.
 * The fourth wire is an analog angle. Gear ratio is 1:1, so that angle is the turret angle.
 * Zero is the turret facing the same way as the robot. Degrees increase to the right.
 * The loop always takes the shorter way around. 90, 450, a . nd -270 are the same aim.
 */
public final class Turret {
    public static final String SERVO_NAME = "turret";
    public static final String ENCODER_NAME = "turretEncoder";

    private final CRServo servo;
    private final AnalogInput encoder;

    private double analogMin = RobotConstants.TURRET_ANALOG_MIN_VOLTAGE;
    private double analogMax = RobotConstants.TURRET_ANALOG_MAX_VOLTAGE;
    private double zeroOffset = RobotConstants.TURRET_ZERO_DEGREES;
    private boolean encoderReversed = RobotConstants.TURRET_ENCODER_REVERSED;
    private boolean motorReversed = RobotConstants.TURRET_REVERSED;

    private boolean holding = true;
    private boolean manual;
    private double targetDegrees;
    private double currentDegrees;
    private double power;
    private int hiveIndex = -1;
    private String hiveName = "none";
    private double hiveDistance;

    public Turret(HardwareMap hardwareMap) {
        servo = hardwareMap.get(CRServo.class, SERVO_NAME);
        encoder = hardwareMap.get(AnalogInput.class, ENCODER_NAME);
        servo.setDirection(DcMotorSimple.Direction.FORWARD);
        servo.setPower(0.0);
    }

    /**
     * Aim at the closer hive. Pose is the drivebase center: x and y in Pedro inches,
     * heading in Pedro radians. Heading 0 faces +X and increases counterclockwise.
     */
    public void track(double robotX, double robotY, double headingRadians) {
        manual = false;
        holding = false;
        Aim aim = aim(robotX, robotY, headingRadians, hiveIndex);
        hiveIndex = aim.hiveIndex;
        hiveName = aim.hiveName;
        hiveDistance = aim.distanceInches;
        targetDegrees = aim.turretDegrees;
    }

    public void setTargetDegrees(double degrees) {
        manual = false;
        holding = false;
        targetDegrees = wrapDegrees(degrees);
    }

    /** Stop commanding an angle. The servo power goes to zero on the next {@link #update()}. */
    public void hold() {
        manual = false;
        holding = true;
        hiveName = "none";
    }

    /** Positive power turns the turret right. Stays in effect until an angle command. */
    public void setPower(double power) {
        manual = true;
        holding = false;
        currentDegrees = readDegrees();
        command(power);
    }

    public void update() {
        currentDegrees = readDegrees();
        if (manual) {
            return;
        }
        if (holding) {
            command(0.0);
            return;
        }

        double error = wrapDegrees(targetDegrees - currentDegrees);
        if (Math.abs(error) <= RobotConstants.TURRET_TOLERANCE_DEGREES) {
            command(0.0);
            return;
        }
        double output = RobotConstants.TURRET_KP * error;
        if (Math.abs(output) < RobotConstants.TURRET_MIN_POWER) {
            output = Math.copySign(RobotConstants.TURRET_MIN_POWER, error);
        }
        command(output);
    }

    public void setZeroOffset(double rawDegrees) {
        zeroOffset = rawDegrees;
    }

    public double getZeroOffset() {
        return zeroOffset;
    }

    public void setVoltageRange(double minVoltage, double maxVoltage) {
        analogMin = minVoltage;
        analogMax = maxVoltage;
    }

    public double getAnalogMin() {
        return analogMin;
    }

    public double getAnalogMax() {
        return analogMax;
    }

    public void setEncoderReversed(boolean reversed) {
        encoderReversed = reversed;
    }

    public boolean isEncoderReversed() {
        return encoderReversed;
    }

    public void setMotorReversed(boolean reversed) {
        motorReversed = reversed;
    }

    public boolean isMotorReversed() {
        return motorReversed;
    }

    public double getVoltage() {
        return encoder.getVoltage();
    }

    /** Analog angle before the forward offset, from 0 to 360 as voltage rises. */
    public double getRawDegrees() {
        return rawDegrees(encoder.getVoltage());
    }

    public double getDegrees() {
        return currentDegrees;
    }

    /** Read the analog wire now and return the turret angle. */
    public double sampleDegrees() {
        currentDegrees = readDegrees();
        return currentDegrees;
    }

    public double getTargetDegrees() {
        return targetDegrees;
    }

    public double getPower() {
        return power;
    }

    public String getHiveName() {
        return hiveName;
    }

    /** 0 is the start hive, 1 is the other hive, and -1 is no choice yet. */
    public int getHiveIndex() {
        return hiveIndex;
    }

    public double getHiveDistance() {
        return hiveDistance;
    }

    public boolean isHolding() {
        return holding;
    }

    private void command(double output) {
        power = clamp(output, -RobotConstants.TURRET_MAX_POWER, RobotConstants.TURRET_MAX_POWER);
        servo.setPower(motorReversed ? -power : power);
    }

    private double readDegrees() {
        double relative = wrapDegrees(rawDegrees(encoder.getVoltage()) - zeroOffset);
        if (encoderReversed) {
            relative = wrapDegrees(-relative);
        }
        return relative;
    }

    private double rawDegrees(double voltage) {
        double span = analogMax - analogMin;
        if (span <= 0.0) {
            return 0.0;
        }
        double fraction = (voltage - analogMin) / span;
        return clamp(fraction, 0.0, 1.0) * 360.0;
    }

    /** Shooter position in Pedro inches. The shooter sits behind the drivebase center. */
    public static double shooterX(double robotX, double headingRadians) {
        return robotX - Math.cos(headingRadians) * RobotConstants.SHOOTER_BEHIND_CENTER_INCHES;
    }

    /** Shooter position in Pedro inches. The shooter sits behind the drivebase center. */
    public static double shooterY(double robotY, double headingRadians) {
        return robotY - Math.sin(headingRadians) * RobotConstants.SHOOTER_BEHIND_CENTER_INCHES;
    }

    /**
     * @return 0 for the start hive, 1 for the other hive
     */
    public static int selectHive(double robotX, double robotY, double headingRadians, int previousHive) {
        double x = shooterX(robotX, headingRadians);
        double y = shooterY(robotY, headingRadians);
        double startDistance = Math.hypot(RobotConstants.HIVE_START_X - x, RobotConstants.HIVE_START_Y - y);
        double otherDistance = Math.hypot(RobotConstants.HIVE_OTHER_X - x, RobotConstants.HIVE_OTHER_Y - y);
        return closerHive(startDistance, otherDistance, previousHive);
    }

    private static Aim aim(double robotX, double robotY, double headingRadians, int previousHive) {
        double shooterX = shooterX(robotX, headingRadians);
        double shooterY = shooterY(robotY, headingRadians);
        int index = selectHive(robotX, robotY, headingRadians, previousHive);
        double hiveX = index == 0 ? RobotConstants.HIVE_START_X : RobotConstants.HIVE_OTHER_X;
        double hiveY = index == 0 ? RobotConstants.HIVE_START_Y : RobotConstants.HIVE_OTHER_Y;
        double fieldRadians = Math.atan2(hiveY - shooterY, hiveX - shooterX);
        double turretDegrees = wrapDegrees(Math.toDegrees(headingRadians - fieldRadians));
        double distance = Math.hypot(hiveX - shooterX, hiveY - shooterY);
        String name = index == 0 ? "start" : "other";
        return new Aim(turretDegrees, distance, name, index);
    }

    private static int closerHive(double startDistance, double otherDistance, int previousHive) {
        if (previousHive != 0 && previousHive != 1) {
            return otherDistance < startDistance ? 1 : 0;
        }
        double current = previousHive == 0 ? startDistance : otherDistance;
        double alternate = previousHive == 0 ? otherDistance : startDistance;
        if (alternate + RobotConstants.HIVE_SWITCH_MARGIN_INCHES < current) {
            return 1 - previousHive;
        }
        return previousHive;
    }

    static double wrapDegrees(double degrees) {
        double wrapped = degrees % 360.0;
        if (wrapped > 180.0) {
            wrapped -= 360.0;
        } else if (wrapped <= -180.0) {
            wrapped += 360.0;
        }
        return wrapped;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static final class Aim {
        private final double turretDegrees;
        private final double distanceInches;
        private final String hiveName;
        private final int hiveIndex;

        private Aim(double turretDegrees, double distanceInches, String hiveName, int hiveIndex) {
            this.turretDegrees = turretDegrees;
            this.distanceInches = distanceInches;
            this.hiveName = hiveName;
            this.hiveIndex = hiveIndex;
        }
    }
}
