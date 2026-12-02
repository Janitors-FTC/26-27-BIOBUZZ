package org.firstinspires.ftc.teamcode.auton;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.drive.TankDrive;

/**
 * Backs away from the wall, then strafes into the parking area.
 * Mirrored routines strafe the other way.
 */
public abstract class ParkAuto extends LinearOpMode {

    private static final double DRIVE_POWER = 0.5;

    private final boolean mirrored;

    protected ParkAuto(boolean mirrored) {
        this.mirrored = mirrored;
    }

    @Override
    public void runOpMode() {
        TankDrive drive = new TankDrive(hardwareMap);

        telemetry.addLine("Parking Auto Ready");
        telemetry.addData("Alliance", mirrored ? "Blue" : "Red");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) {
            return;
        }

        drive.moveInches(-17.0, 0, DRIVE_POWER, this);
        if (!opModeIsActive()) {
            return;
        }

        // Red strafes left. Blue strafes right.
        double strafe = mirrored ? 51.0 : -51.0;
        drive.moveInches(0, strafe, DRIVE_POWER, this);
        drive.stop();

        telemetry.addLine("Parking Complete");
        telemetry.update();
    }
}
