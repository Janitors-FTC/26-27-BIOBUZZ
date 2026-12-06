package org.firstinspires.ftc.teamcode.config;

/**
 * Mechanism positions and limits. Pedro follower values stay in {@code pedro.Constants}.
 */
public final class RobotConstants {
    private RobotConstants() {
    }

    /** Intake power when the trigger is released. */
    public static final double INTAKE_MIN_POWER = 0.0;

    /** Intake power when the trigger is fully pressed. */
    public static final double INTAKE_MAX_POWER = 8.5;

    /**
     * Open-loop power for both shooter motors while the shooter is on.
     * This is the fixed shot until live odometry picks an RPM from distance.
     */
    public static final double SHOOTER_POWER = 1.0;

    /** How long the flywheels run before the transfer feeds a ball. */
    public static final double SHOOTER_SPINUP_SECONDS = 1.0;

    /** Transfer power while a shot is feeding. Positive is the shoot direction. */
    public static final double TRANSFER_POWER = 1.0;

    /** Transfer power while the intake is collecting. Opposite of the shoot direction. */
    public static final double TRANSFER_INTAKE_POWER = -1.0;

    /** The transfer motor is reversed so positive power feeds the shooter. */
    public static final boolean TRANSFER_REVERSED = true;

    /** Flower descorer angle when it is down. */
    public static final double FLOWER_DESCORER_DOWN_DEGREES = 0;

    /** Degrees above the down angle for init and the raised pose. */
    public static final double FLOWER_DESCORER_RAISE_DEGREES = 180.0;

    /**
     * Servo travel from position 0.0 to 1.0 on the flower descorer.
     * Match this to that servo's programmed range.
     */
    public static final double FLOWER_DESCORER_RANGE_DEGREES = 360.0;

    /** Drivebase length, front to back, without bumpers. Pedro's pose is this rectangle's center. */
    public static final double DRIVEBASE_LENGTH_MM = 362.13750;

    /** Shooter axle measured from the back edge of that drivebase, on the robot centerline. */
    public static final double SHOOTER_FROM_BACK_MM = 84.29533;

    /** Inches the shooter sits behind the drivebase center. Pedro's localizer is in inches. */
    public static final double SHOOTER_BEHIND_CENTER_INCHES =
            (DRIVEBASE_LENGTH_MM / 2.0 - SHOOTER_FROM_BACK_MM) / 25.4;

    /** Start-side hive, in Pedro inches. */
    public static final double HIVE_START_X = 58.0;
    public static final double HIVE_START_Y = 59.0;

    /** Far hive, in Pedro inches. */
    public static final double HIVE_OTHER_X = 58.0;
    public static final double HIVE_OTHER_Y = 86.0;

    /** The other hive must be this many inches closer before the turret switches. */
    public static final double HIVE_SWITCH_MARGIN_INCHES = 3.0;

    /**
     * Robot against the low wall, turret forward toward the start hive.
     * The shot arcs use the turret-to-hive distance of this pose.
     */
    public static final double SHOT_REFERENCE_X = 56.0;
    public static final double SHOT_REFERENCE_Y = 8.0;
    public static final double SHOT_REFERENCE_HEADING_DEGREES = 90.0;

    /** Inches of pose error that produce full approach power, before the power cap. */
    public static final double ARC_DRIVE_KP = 0.06;

    /** Radians of heading error that produce full approach power, before the power cap. */
    public static final double ARC_TURN_KP = 1.5;

    /** Largest wheel command while driving onto the shot arc. */
    public static final double ARC_MAX_POWER = 0.65;

    /**
     * Encoder counts for one inch of forward travel.
     * Test: Drive Distance prints the measured value to paste here.
     */
    public static final double FORWARD_TICKS_PER_INCH = 45.0;

    /**
     * Encoder counts for one inch of strafe.
     * Strafe usually needs its own number. The same test measures it.
     */
    public static final double STRAFE_TICKS_PER_INCH = 45.0;

    /** Flip Control Hub yaw when a clockwise turn makes the heading number rise. */
    public static final boolean IMU_REVERSED = false;

    /** Wheel power for the timed shoot-and-park drive. */
    public static final double AUTO_DRIVE_POWER = 0.5;

    /** Seconds all wheels drive forward after the shot. Tune this on the field. */
    public static final double AUTO_FORWARD_SECONDS = 3.0;

    /** Seconds the robot strafes left after the forward drive. Tune this on the field. */
    public static final double AUTO_STRAFE_SECONDS = 1.0;

    /** How long auto feeds balls after the shooter has spun up. */
    public static final double AUTO_FEED_SECONDS = 2.0;

    /** Shorter feed for the single preload ball. */
    public static final double AUTO_PRELOAD_FEED_SECONDS = 1.0;

    /**
     * Analog voltage at the two ends of one turret turn.
     * Test: Turret Zero prints the measured span. Paste it here.
     */
    public static final double TURRET_ANALOG_MIN_VOLTAGE = 0.0;
    public static final double TURRET_ANALOG_MAX_VOLTAGE = 3.3;

    /**
     * Raw analog degrees while the turret faces the back of the robot.
     * That direction, plus or minus 360, is angle 0. The front is 180.
     */
    public static final double TURRET_ZERO_DEGREES = 290.3;

    /** Turret angle that faces the front of the robot. Zero faces the back. */
    public static final double TURRET_FORWARD_DEGREES = 180.0;

    /** True when the analog angle falls as the turret turns right. */
    public static final boolean TURRET_ENCODER_REVERSED = false;

    /** True when positive power turns the turret left. */
    public static final boolean TURRET_REVERSED = false;

    /** Servo power per degree of aim error. */
    public static final double TURRET_KP = 0.01;

    /** Extra power built up each second for every degree the turret stays stuck. */
    public static final double TURRET_KI = 0.06;

    /** Power removed per degree per second of speed, so the turret coasts onto the target. */
    public static final double TURRET_KD = 0.001;

    /** Largest extra power the stuck-error term can add. */
    public static final double TURRET_INTEGRAL_MAX = 0.30;

    /** Power used to start the Axon when the proportional term is too small. */
    public static final double TURRET_MIN_POWER = 0.04;

    public static final double TURRET_MAX_POWER = 0.5;

    /** Aim error that counts as on target. The servo stops inside this band. */
    public static final double TURRET_TOLERANCE_DEGREES = 2.0;

    /** Slower than this, in degrees per second, counts as stuck. */
    public static final double TURRET_STUCK_SPEED = 7.0;
}
