package org.firstinspires.ftc.teamcode.auton;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.drive.TankDrive;

/**
 * Drives forward 60 inches at a slow power, then stops.
 */
@Autonomous(name = "auto: forward 60", group = "Auton")
public class ForwardAuto extends LinearOpMode {

    private static final double FORWARD_INCHES = 60.0;
    private static final double DRIVE_POWER = 0.3;

    @Override
    public void runOpMode() {
        TankDrive drive = new TankDrive(hardwareMap);

        telemetry.addLine("Forward 60 inches");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) {
            return;
        }

        drive.moveInches(FORWARD_INCHES, 0, DRIVE_POWER, this);
        drive.stop();

        telemetry.addLine("Stopped at 60 inches");
        telemetry.update();
    }
}
