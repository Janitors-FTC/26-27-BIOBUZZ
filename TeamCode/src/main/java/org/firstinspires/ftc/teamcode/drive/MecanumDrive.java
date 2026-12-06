package org.firstinspires.ftc.teamcode.drive;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

/**
 * Mecanum drive. Left stick forward and strafe, right stick turn.
 * The left motors are reversed so a positive forward command drives the robot forward.
 */
public final class MecanumDrive {
    public static final String FRONT_LEFT = "lf";
    public static final String BACK_LEFT = "lb";
    public static final String FRONT_RIGHT = "rf";
    public static final String BACK_RIGHT = "rb";

    private final DcMotor frontLeft;
    private final DcMotor backLeft;
    private final DcMotor frontRight;
    private final DcMotor backRight;

    private double frontLeftPower;
    private double backLeftPower;
    private double frontRightPower;
    private double backRightPower;

    public MecanumDrive(HardwareMap hardwareMap) {
        frontLeft = hardwareMap.get(DcMotor.class, FRONT_LEFT);
        backLeft = hardwareMap.get(DcMotor.class, BACK_LEFT);
        frontRight = hardwareMap.get(DcMotor.class, FRONT_RIGHT);
        backRight = hardwareMap.get(DcMotor.class, BACK_RIGHT);

        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        drive(0.0, 0.0, 0.0);
    }

    /**
     * @param forward positive drives forward
     * @param strafe positive strafes right
     * @param turn positive turns clockwise
     */
    public void drive(double forward, double strafe, double turn) {
        frontLeftPower = forward + strafe + turn;
        frontRightPower = forward - strafe - turn;
        backLeftPower = forward - strafe + turn;
        backRightPower = forward + strafe - turn;

        double max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));
        if (max > 1.0) {
            frontLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;
            backRightPower /= max;
        }

        frontLeft.setPower(frontLeftPower);
        frontRight.setPower(frontRightPower);
        backLeft.setPower(backLeftPower);
        backRight.setPower(backRightPower);
    }

    /**
     * Drive toward a field pose from the Pedro localizer.
     * Heading 0 faces +X and increases counterclockwise.
     */
    public void approach(double x, double y, double headingRadians,
                         double goalX, double goalY, double goalHeadingRadians) {
        double dx = goalX - x;
        double dy = goalY - y;
        double cos = Math.cos(headingRadians);
        double sin = Math.sin(headingRadians);
        double forward = dx * cos + dy * sin;
        double strafe = dx * sin - dy * cos;
        double turn = wrapRadians(headingRadians - goalHeadingRadians);
        double cap = RobotConstants.ARC_MAX_POWER;
        drive(
                clamp(forward * RobotConstants.ARC_DRIVE_KP, -cap, cap),
                clamp(strafe * RobotConstants.ARC_DRIVE_KP, -cap, cap),
                clamp(turn * RobotConstants.ARC_TURN_KP, -cap, cap));
    }

    public double getFrontLeftPower() {
        return frontLeftPower;
    }

    public double getFrontRightPower() {
        return frontRightPower;
    }

    public double getBackLeftPower() {
        return backLeftPower;
    }

    public double getBackRightPower() {
        return backRightPower;
    }

    /** Zero the wheel encoders, then leave the motors in open-loop power. */
    public void resetEncoders() {
        DcMotor[] motors = {frontLeft, backLeft, frontRight, backRight};
        for (DcMotor motor : motors) {
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        }
        for (DcMotor motor : motors) {
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
    }

    public double getFrontLeftTicks() {
        return frontLeft.getCurrentPosition();
    }

    public double getFrontRightTicks() {
        return frontRight.getCurrentPosition();
    }

    public double getBackLeftTicks() {
        return backLeft.getCurrentPosition();
    }

    public double getBackRightTicks() {
        return backRight.getCurrentPosition();
    }

    private static double wrapRadians(double radians) {
        double wrapped = radians % (2.0 * Math.PI);
        if (wrapped > Math.PI) {
            wrapped -= 2.0 * Math.PI;
        } else if (wrapped <= -Math.PI) {
            wrapped += 2.0 * Math.PI;
        }
        return wrapped;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
