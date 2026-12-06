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
 * Zero faces the back of the robot. 180 faces the front. Degrees increase to the right.
 * The loop always takes the shorter way around. 90, 450, and -270 are the same aim.
 * Forward is the saved raw angle, and that angle plus or minus any multiple of 360.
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
    private double integral;
    private double filteredSpeed;
    private double lastDegrees;
    private double lastError;
    private double lastDt = 0.02;
    private long lastNanos;
    private boolean hasSample;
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
        Aim aim = aim(robotX, robotY, headingRadians, hiveIndex);
        hiveIndex = aim.hiveIndex;
        hiveName = aim.hiveName;
        hiveDistance = aim.distanceInches;
        setTargetDegrees(aim.turretDegrees);
    }

    public void setTargetDegrees(double degrees) {
        double wrapped = wrapDegrees(degrees);
        boolean changed = manual || holding
                || Math.abs(wrapDegrees(wrapped - targetDegrees)) > 0.5;
        manual = false;
        holding = false;
        targetDegrees = wrapped;
        if (changed) {
            clearApproach();
        }
    }

    /** Stop commanding an angle. The servo power goes to zero on the next {@link #update()}. */
    public void hold() {
        manual = false;
        holding = true;
        hiveName = "none";
        clearApproach();
    }

    /** Positive power turns the turret right. Stays in effect until an angle command. */
    public void setPower(double power) {
        manual = true;
        holding = false;
        clearApproach();
        currentDegrees = readDegrees();
        command(power);
    }

    public void update() {
        currentDegrees = readDegrees();
        double speed = sampleSpeed();
        if (manual) {
            return;
        }
        if (holding) {
            command(0.0);
            return;
        }

        double error = wrapDegrees(targetDegrees - currentDegrees);
        if (lastError != 0.0 && Math.signum(error) != Math.signum(lastError)) {
            integral = 0.0;
        }
        lastError = error;
        if (Math.abs(error) <= RobotConstants.TURRET_TOLERANCE_DEGREES) {
            integral = 0.0;
            command(0.0);
            return;
        }

        boolean stuck = Math.abs(speed) < RobotConstants.TURRET_STUCK_SPEED;
        if (stuck) {
            integral += error * lastDt;
            double cap = RobotConstants.TURRET_INTEGRAL_MAX / RobotConstants.TURRET_KI;
            integral = clamp(integral, -cap, cap);
        } else if (Math.signum(speed) == Math.signum(error)) {
            integral *= Math.exp(-lastDt / 0.25);
        }

        double output = RobotConstants.TURRET_KP * error + RobotConstants.TURRET_KI * integral;
        if (Math.abs(output) < RobotConstants.TURRET_MIN_POWER) {
            output = Math.copySign(RobotConstants.TURRET_MIN_POWER, error);
        }
        output -= RobotConstants.TURRET_KD * speed;
        command(output);
    }

    public void setZeroOffset(double rawDegrees) {
        zeroOffset = mod360(rawDegrees);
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

    /** Positive when the turret still has to turn right to reach the target. */
    public double getErrorDegrees() {
        return wrapDegrees(targetDegrees - currentDegrees);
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

    private void clearApproach() {
        integral = 0.0;
        filteredSpeed = 0.0;
        lastError = 0.0;
        hasSample = false;
    }

    private double sampleSpeed() {
        long now = System.nanoTime();
        lastDt = hasSample ? (now - lastNanos) / 1.0e9 : 0.02;
        lastDt = clamp(lastDt, 0.001, 0.05);
        if (hasSample) {
            double speed = wrapDegrees(currentDegrees - lastDegrees) / lastDt;
            speed = clamp(speed, -240.0, 240.0);
            filteredSpeed += 0.35 * (speed - filteredSpeed);
        }
        lastDegrees = currentDegrees;
        lastNanos = now;
        hasSample = true;
        return filteredSpeed;
    }

    private void command(double output) {
        power = clamp(output, -RobotConstants.TURRET_MAX_POWER, RobotConstants.TURRET_MAX_POWER);
        servo.setPower(motorReversed ? -power : power);
    }

    private double readDegrees() {
        double relative = wrapDegrees(rawDegrees(encoder.getVoltage()) - mod360(zeroOffset));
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
        double fromFront = Math.toDegrees(headingRadians - fieldRadians);
        double turretDegrees = wrapDegrees(RobotConstants.TURRET_FORWARD_DEGREES - fromFront);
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

    /** Folds an angle into [0, 360). 290.3 and -69.7 land on the same value. */
    static double mod360(double degrees) {
        double wrapped = degrees % 360.0;
        if (wrapped < 0.0) {
            wrapped += 360.0;
        }
        return wrapped;
    }

    static double wrapDegrees(double degrees) {
        double wrapped = mod360(degrees);
        if (wrapped > 180.0) {
            wrapped -= 360.0;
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
