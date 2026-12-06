package org.firstinspires.ftc.teamcode.drive;

import java.util.ArrayList;
import java.util.List;

/**
 * Samples a straight line or Bezier into field points the mecanum can drive.
 * Each point is x inches, y inches, and heading degrees.
 * Coordinates are x, y pairs: start, any control points, then the end.
 */
public final class FieldCurves {
    private FieldCurves() {
    }

    public static double[][] sample(double spacingInches, double startHeading, double endHeading,
                                    double... coordinates) {
        return sample(spacingInches, startHeading, endHeading, false, false, coordinates);
    }

    /**
     * @param tangentHeading use the direction of travel instead of a start-to-end blend
     * @param reverseHeading add 180 degrees when the heading follows the path backward
     */
    public static double[][] sample(double spacingInches, double startHeading, double endHeading,
                                    boolean tangentHeading, boolean reverseHeading,
                                    double... coordinates) {
        List<double[]> points = new ArrayList<>();
        double previousX = Double.NaN;
        double previousY = Double.NaN;
        for (int step = 0; step <= 100; step++) {
            double t = step / 100.0;
            double[] point = point(t, coordinates);
            if (!points.isEmpty()) {
                double distance = Math.hypot(point[0] - previousX, point[1] - previousY);
                if (step < 100 && distance < spacingInches) {
                    continue;
                }
            }
            double heading = heading(t, startHeading, endHeading, tangentHeading, reverseHeading,
                    previousX, previousY, point[0], point[1]);
            points.add(new double[] {point[0], point[1], heading});
            previousX = point[0];
            previousY = point[1];
        }
        if (tangentHeading && points.size() > 1) {
            points.get(0)[2] = points.get(1)[2];
        }
        return points.toArray(new double[points.size()][]);
    }

    private static double heading(double t, double startHeading, double endHeading,
                                  boolean tangentHeading, boolean reverseHeading,
                                  double previousX, double previousY, double x, double y) {
        if (!tangentHeading) {
            return startHeading + (endHeading - startHeading) * t;
        }
        if (Double.isNaN(previousX)) {
            return startHeading;
        }
        double travel = Math.toDegrees(Math.atan2(y - previousY, x - previousX));
        return reverseHeading ? travel + 180.0 : travel;
    }

    private static double[] point(double t, double[] coordinates) {
        int count = coordinates.length / 2;
        double x;
        double y;
        if (count == 3) {
            double remain = 1.0 - t;
            x = remain * remain * coordinates[0]
                    + 2.0 * remain * t * coordinates[2]
                    + t * t * coordinates[4];
            y = remain * remain * coordinates[1]
                    + 2.0 * remain * t * coordinates[3]
                    + t * t * coordinates[5];
        } else if (count == 4) {
            double remain = 1.0 - t;
            x = remain * remain * remain * coordinates[0]
                    + 3.0 * remain * remain * t * coordinates[2]
                    + 3.0 * remain * t * t * coordinates[4]
                    + t * t * t * coordinates[6];
            y = remain * remain * remain * coordinates[1]
                    + 3.0 * remain * remain * t * coordinates[3]
                    + 3.0 * remain * t * t * coordinates[5]
                    + t * t * t * coordinates[7];
        } else {
            x = (1.0 - t) * coordinates[0] + t * coordinates[2];
            y = (1.0 - t) * coordinates[1] + t * coordinates[3];
        }
        return new double[] {x, y};
    }
}
