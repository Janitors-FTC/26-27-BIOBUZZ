package org.firstinspires.ftc.teamcode.drive;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.mechanism.Turret;

/**
 * Shot distance is the turret-to-hive distance when the robot is against the low wall
 * at {@code (56, 8)} with heading 90 degrees. Each hive has the semicircle of that
 * radius on its wall side: the start hive opens toward decreasing Y, the other hive
 * toward increasing Y. The goal puts the turret on the closest point of the nearer
 * hive's semicircle and leaves the robot's heading alone. The turret aims itself.
 */
public final class ShotArc {
    /** Turret-to-hive distance of the wall reference pose, in Pedro inches. */
    public static final double SHOT_DISTANCE_INCHES = shotDistance();

    private String hiveName = "start";
    private double turretX;
    private double turretY;
    private Pose goal = Pose.zero();

    public Pose goalPose(double robotX, double robotY, double headingRadians, int previousHive) {
        int hiveIndex = Turret.selectHive(robotX, robotY, headingRadians, previousHive);
        boolean start = hiveIndex == 0;
        hiveName = start ? "start" : "other";
        double hiveX = start ? RobotConstants.HIVE_START_X : RobotConstants.HIVE_OTHER_X;
        double hiveY = start ? RobotConstants.HIVE_START_Y : RobotConstants.HIVE_OTHER_Y;
        double bulgeY = start ? -1.0 : 1.0;

        double currentTurretX = Turret.shooterX(robotX, headingRadians);
        double currentTurretY = Turret.shooterY(robotY, headingRadians);
        double[] point = closestPoint(hiveX, hiveY, 0.0, bulgeY, currentTurretX, currentTurretY);
        turretX = point[0];
        turretY = point[1];

        double centerX = turretX + Math.cos(headingRadians) * RobotConstants.SHOOTER_BEHIND_CENTER_INCHES;
        double centerY = turretY + Math.sin(headingRadians) * RobotConstants.SHOOTER_BEHIND_CENTER_INCHES;
        goal = new Pose(centerX, centerY, headingRadians);
        return goal;
    }

    public Pose getGoal() {
        return goal;
    }

    public String getHiveName() {
        return hiveName;
    }

    public double getTurretX() {
        return turretX;
    }

    public double getTurretY() {
        return turretY;
    }

    private static double shotDistance() {
        double heading = Math.toRadians(RobotConstants.SHOT_REFERENCE_HEADING_DEGREES);
        double x = Turret.shooterX(RobotConstants.SHOT_REFERENCE_X, heading);
        double y = Turret.shooterY(RobotConstants.SHOT_REFERENCE_Y, heading);
        return Math.hypot(RobotConstants.HIVE_START_X - x, RobotConstants.HIVE_START_Y - y);
    }

    /**
     * Closest point on the semicircle that bulges along {@code (bulgeX, bulgeY)}.
     * A point past the diameter snaps to the nearer endpoint.
     */
    private static double[] closestPoint(double hiveX, double hiveY, double bulgeX, double bulgeY,
                                         double turretX, double turretY) {
        double dx = turretX - hiveX;
        double dy = turretY - hiveY;
        double distance = Math.hypot(dx, dy);
        double pointX;
        double pointY;
        if (distance < 1e-6) {
            pointX = hiveX + bulgeX * SHOT_DISTANCE_INCHES;
            pointY = hiveY + bulgeY * SHOT_DISTANCE_INCHES;
        } else {
            pointX = hiveX + dx / distance * SHOT_DISTANCE_INCHES;
            pointY = hiveY + dy / distance * SHOT_DISTANCE_INCHES;
        }
        double side = (pointX - hiveX) * bulgeX + (pointY - hiveY) * bulgeY;
        if (side >= 0.0) {
            return new double[] {pointX, pointY};
        }

        double endX = bulgeY;
        double endY = -bulgeX;
        double firstX = hiveX + endX * SHOT_DISTANCE_INCHES;
        double firstY = hiveY + endY * SHOT_DISTANCE_INCHES;
        double secondX = hiveX - endX * SHOT_DISTANCE_INCHES;
        double secondY = hiveY - endY * SHOT_DISTANCE_INCHES;
        double firstDistance = Math.hypot(turretX - firstX, turretY - firstY);
        double secondDistance = Math.hypot(turretX - secondX, turretY - secondY);
        if (firstDistance <= secondDistance) {
            return new double[] {firstX, firstY};
        }
        return new double[] {secondX, secondY};
    }
}
