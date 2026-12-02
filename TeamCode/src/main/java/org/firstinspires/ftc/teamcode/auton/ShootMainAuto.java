package org.firstinspires.ftc.teamcode.auton;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;

/**
 * Starts the shooter, then runs the intake 3 seconds later. Both stay on.
 */
@Autonomous(name = "auto: shoot main", group = "Auton")
public class ShootMainAuto extends LinearOpMode {

    private static final long INTAKE_DELAY_MILLISECONDS = 3000;

    @Override
    public void runOpMode() {
        Shooter shooter = new Shooter(hardwareMap);
        Intake intake = new Intake(hardwareMap);

        telemetry.addLine("Shoot main ready");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) {
            return;
        }

        shooter.setRunning(true);
        sleep(INTAKE_DELAY_MILLISECONDS);
        if (!opModeIsActive()) {
            shooter.setRunning(false);
            return;
        }

        intake.setInput(1.0, false);
        while (opModeIsActive()) {
            telemetry.addData("Shooter", "%.2f", shooter.getPower());
            telemetry.addData("Intake", "%.2f", intake.getPower());
            telemetry.update();
            idle();
        }

        intake.setInput(0.0, false);
        shooter.setRunning(false);
    }
}
