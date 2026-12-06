package org.firstinspires.ftc.teamcode.drive;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.config.RobotConstants;

/**
 * Field pose from the mecanum encoders and the Control Hub IMU named {@code imu}.
 * Heading 0 faces +X and increases counterclockwise, matching the path drawing.
 * The hub is assumed logo-up and USB-forward. A clockwise turn lowers the heading.
 */
public final class FieldLocalizer {
    public static final String IMU_NAME = "imu";

    private final MecanumDrive drive;
    private final IMU imu;

    private double x;
    private double y;
    private double headingDegrees;
    private double headingReference;
    private double yawReference;
    private double forwardTicks;
    private double strafeTicks;
    private double forwardTicksPerInch = RobotConstants.FORWARD_TICKS_PER_INCH;
    private double strafeTicksPerInch = RobotConstants.STRAFE_TICKS_PER_INCH;
    private double lastFrontLeft;
    private double lastFrontRight;
    private double lastBackLeft;
    private double lastBackRight;
    private boolean hasTicks;

    public FieldLocalizer(HardwareMap hardwareMap, MecanumDrive drive) {
        this.drive = drive;
        imu = hardwareMap.get(IMU.class, IMU_NAME);
        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD));
        imu.initialize(parameters);
    }

    public void setForwardTicksPerInch(double ticksPerInch) {
        forwardTicksPerInch = ticksPerInch;
    }

    public void setStrafeTicksPerInch(double ticksPerInch) {
        strafeTicksPerInch = ticksPerInch;
    }

    /** Place the pose and zero the distance counters. Heading is the field heading now. */
    public void setPose(double x, double y, double headingDegrees) {
        drive.resetEncoders();
        imu.resetYaw();
        this.x = x;
        this.y = y;
        this.headingDegrees = wrapDegrees(headingDegrees);
        this.headingReference = this.headingDegrees;
        this.yawReference = readYaw();
        this.forwardTicks = 0.0;
        this.strafeTicks = 0.0;
        snapshotTicks();
    }

    public void update() {
        double frontLeft = drive.getFrontLeftTicks();
        double frontRight = drive.getFrontRightTicks();
        double backLeft = drive.getBackLeftTicks();
        double backRight = drive.getBackRightTicks();
        if (!hasTicks) {
            lastFrontLeft = frontLeft;
            lastFrontRight = frontRight;
            lastBackLeft = backLeft;
            lastBackRight = backRight;
            hasTicks = true;
            headingDegrees = wrapDegrees(headingReference + wrapDegrees(readYaw() - yawReference));
            return;
        }

        double deltaFrontLeft = frontLeft - lastFrontLeft;
        double deltaFrontRight = frontRight - lastFrontRight;
        double deltaBackLeft = backLeft - lastBackLeft;
        double deltaBackRight = backRight - lastBackRight;
        lastFrontLeft = frontLeft;
        lastFrontRight = frontRight;
        lastBackLeft = backLeft;
        lastBackRight = backRight;

        double forwardDelta = (deltaFrontLeft + deltaFrontRight + deltaBackLeft + deltaBackRight) / 4.0;
        double strafeDelta = (deltaFrontLeft - deltaFrontRight - deltaBackLeft + deltaBackRight) / 4.0;
        forwardTicks += forwardDelta;
        strafeTicks += strafeDelta;

        headingDegrees = wrapDegrees(headingReference + wrapDegrees(readYaw() - yawReference));
        double heading = Math.toRadians(headingDegrees);
        double forward = forwardDelta / forwardTicksPerInch;
        double strafe = strafeDelta / strafeTicksPerInch;
        x += forward * Math.cos(heading) + strafe * Math.sin(heading);
        y += forward * Math.sin(heading) - strafe * Math.cos(heading);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getHeadingDegrees() {
        return headingDegrees;
    }

    public double getForwardTicks() {
        return forwardTicks;
    }

    public double getStrafeTicks() {
        return strafeTicks;
    }

    private void snapshotTicks() {
        lastFrontLeft = drive.getFrontLeftTicks();
        lastFrontRight = drive.getFrontRightTicks();
        lastBackLeft = drive.getBackLeftTicks();
        lastBackRight = drive.getBackRightTicks();
        hasTicks = true;
    }

    private double readYaw() {
        double yaw = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        return RobotConstants.IMU_REVERSED ? -yaw : yaw;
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
}
