package org.firstinspires.ftc.teamcode.drive;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/**
 * Drives the encoder pose along sampled field points.
 * The IMU holds the heading stored on each point.
 */
public final class EncoderDriver {
    private static final double LOOKAHEAD_INCHES = 8.0;
    private static final double ARRIVE_INCHES = 2.0;
    private static final double ARRIVE_DEGREES = 5.0;

    private final MecanumDrive drive;
    private final FieldLocalizer localizer;
    private Runnable eachLoop = () -> { };

    public EncoderDriver(MecanumDrive drive, FieldLocalizer localizer) {
        this.drive = drive;
        this.localizer = localizer;
    }

    public void setEachLoop(Runnable eachLoop) {
        this.eachLoop = eachLoop == null ? () -> { } : eachLoop;
    }

    public void follow(double[][] path, LinearOpMode opMode, double timeoutSeconds) {
        if (path.length == 0) {
            drive.drive(0.0, 0.0, 0.0);
            return;
        }
        int cursor = 0;
        double start = opMode.getRuntime();
        while (opMode.opModeIsActive() && opMode.getRuntime() - start < timeoutSeconds) {
            localizer.update();
            eachLoop.run();
            while (cursor < path.length - 1 && distance(path[cursor]) < LOOKAHEAD_INCHES) {
                cursor++;
            }
            double x = path[cursor][0];
            double y = path[cursor][1];
            double heading = path[cursor][2];
            double error = distance(path[cursor]);
            double headingError = Math.abs(FieldLocalizer.wrapDegrees(
                    heading - localizer.getHeadingDegrees()));
            if (cursor == path.length - 1 && error < ARRIVE_INCHES && headingError < ARRIVE_DEGREES) {
                break;
            }
            drive.approach(
                    localizer.getX(),
                    localizer.getY(),
                    Math.toRadians(localizer.getHeadingDegrees()),
                    x,
                    y,
                    Math.toRadians(heading));
            opMode.sleep(10);
        }
        drive.drive(0.0, 0.0, 0.0);
    }

    /**
     * Drive a robot-relative distance and finish at the heading the robot has now.
     * Positive forward is the way the robot faces. Positive strafe is to its right.
     */
    public void driveInches(double forwardInches, double strafeInches, LinearOpMode opMode, double timeoutSeconds) {
        localizer.update();
        double heading = Math.toRadians(localizer.getHeadingDegrees());
        double x = localizer.getX()
                + forwardInches * Math.cos(heading)
                + strafeInches * Math.sin(heading);
        double y = localizer.getY()
                + forwardInches * Math.sin(heading)
                - strafeInches * Math.cos(heading);
        follow(new double[][] {{x, y, localizer.getHeadingDegrees()}}, opMode, timeoutSeconds);
    }

    private double distance(double[] point) {
        return Math.hypot(point[0] - localizer.getX(), point[1] - localizer.getY());
    }
}
