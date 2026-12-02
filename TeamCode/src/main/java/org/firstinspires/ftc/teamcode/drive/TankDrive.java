package org.firstinspires.ftc.teamcode.drive;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Mecanum drive. Left stick forward and strafe, right stick turn.
 * The left motors are reversed so a positive forward command drives the robot forward.
 */
public final class TankDrive {
    /** Encoder counts per inch. Measure with Test: Drive Encoder Count, then change this. */
    public static final double TICKS_PER_INCH = 30.0;

    /** Distance between the left and right wheels. A turn's wheel travel uses this. */
    public static final double TRACK_WIDTH_INCHES = 15.0;

    private static final double SLOW_POWER = 0.2;
    private static final double SLOW_WITHIN_INCHES = 4.0;
    private static final double TIMEOUT_BASE_SECONDS = 4.0;
    private static final double TIMEOUT_PER_INCH = 0.1;
    private static final long SETTLE_MILLISECONDS = 200;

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

    public TankDrive(HardwareMap hardwareMap) {
        frontLeft = hardwareMap.get(DcMotor.class, FRONT_LEFT);
        backLeft = hardwareMap.get(DcMotor.class, BACK_LEFT);
        frontRight = hardwareMap.get(DcMotor.class, FRONT_RIGHT);
        backRight = hardwareMap.get(DcMotor.class, BACK_RIGHT);

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);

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

    /**
     * Encoder move using the same wheel mix as {@link #drive(double, double, double)}.
     * Positive forward drives forward. Positive strafe drives right.
     */
    public void moveInches(double forward, double strafe, double power, LinearOpMode opMode) {
        runToTicks(
                inchesToTicks(forward + strafe),
                inchesToTicks(forward - strafe),
                inchesToTicks(forward - strafe),
                inchesToTicks(forward + strafe),
                power,
                opMode);
    }

    /**
     * Positive degrees turn clockwise. A left turn is negative.
     */
    public void turnDegrees(double degrees, double power, LinearOpMode opMode) {
        double wheelInches = Math.toRadians(degrees) * (TRACK_WIDTH_INCHES / 2.0);
        int left = inchesToTicks(wheelInches);
        int right = inchesToTicks(-wheelInches);
        runToTicks(left, right, left, right, power, opMode);
    }

    private void runToTicks(int frontLeftTicks, int frontRightTicks, int backLeftTicks, int backRightTicks,
                            double power, LinearOpMode opMode) {
        DcMotor[] motors = {frontLeft, frontRight, backLeft, backRight};
        int[] targets = {frontLeftTicks, frontRightTicks, backLeftTicks, backRightTicks};

        for (DcMotor motor : motors) {
            motor.setPower(0);
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        }
        for (int i = 0; i < motors.length; i++) {
            motors[i].setTargetPosition(targets[i]);
            motors[i].setMode(DcMotor.RunMode.RUN_TO_POSITION);
            motors[i].setPower(power);
        }

        double maxTicks = 0;
        for (int target : targets) {
            maxTicks = Math.max(maxTicks, Math.abs(target));
        }
        double timeout = TIMEOUT_BASE_SECONDS + maxTicks / TICKS_PER_INCH * TIMEOUT_PER_INCH;
        double start = opMode.getRuntime();

        while (opMode.opModeIsActive()) {
            boolean busy = false;
            double remaining = 0;
            for (DcMotor motor : motors) {
                if (motor.isBusy()) {
                    busy = true;
                }
                remaining = Math.max(remaining,
                        Math.abs(motor.getTargetPosition() - motor.getCurrentPosition()));
            }
            if (!busy || opMode.getRuntime() - start > timeout) {
                break;
            }

            double speed = remaining / TICKS_PER_INCH < SLOW_WITHIN_INCHES ? SLOW_POWER : power;
            for (DcMotor motor : motors) {
                motor.setPower(speed);
            }
            opMode.telemetry.addData("Remaining", "%.1f inches", remaining / TICKS_PER_INCH);
            opMode.telemetry.update();
            opMode.idle();
        }

        stop();
        opMode.sleep(SETTLE_MILLISECONDS);
    }

    public void stop() {
        frontLeftPower = 0;
        frontRightPower = 0;
        backLeftPower = 0;
        backRightPower = 0;
        for (DcMotor motor : new DcMotor[] {frontLeft, frontRight, backLeft, backRight}) {
            motor.setPower(0);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
    }

    private static int inchesToTicks(double inches) {
        return (int) (inches * TICKS_PER_INCH);
    }
}
