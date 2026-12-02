package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.drive.TankDrive;

/**
 * Push the robot 24 inches and read the average ticks per inch.
 */
@TeleOp(name = "Test: Drive Encoder Count", group = "Test")
public class DriveEncoderCount extends LinearOpMode {

    private static final double PUSH_INCHES = 24.0;

    @Override
    public void runOpMode() {
        DcMotorEx[] motors = {
                hardwareMap.get(DcMotorEx.class, TankDrive.FRONT_LEFT),
                hardwareMap.get(DcMotorEx.class, TankDrive.FRONT_RIGHT),
                hardwareMap.get(DcMotorEx.class, TankDrive.BACK_LEFT),
                hardwareMap.get(DcMotorEx.class, TankDrive.BACK_RIGHT)
        };

        telemetry.addLine("Push the robot 24 inches after start.");
        telemetry.update();
        waitForStart();

        int[] start = new int[motors.length];
        for (int i = 0; i < motors.length; i++) {
            start[i] = motors[i].getCurrentPosition();
        }

        while (opModeIsActive()) {
            double ticks = 0;
            for (int i = 0; i < motors.length; i++) {
                ticks += Math.abs(motors[i].getCurrentPosition() - start[i]);
            }
            telemetry.addData("Ticks per inch", "%.2f", ticks / motors.length / PUSH_INCHES);
            telemetry.addData("Autos use", "%.1f", TankDrive.TICKS_PER_INCH);
            telemetry.update();
        }
    }
}
