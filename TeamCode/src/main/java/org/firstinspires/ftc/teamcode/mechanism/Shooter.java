package org.firstinspires.ftc.teamcode.mechanism;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

/**
 * Two shooter motors. {@code shooter2} is reversed so both flywheels throw the same way.
 * Speed is the fixed power in {@link RobotConstants#SHOOTER_POWER} until shot RPM follows distance.
 */
public final class Shooter {
    public static final String MOTOR_1 = "shooter1";
    public static final String MOTOR_2 = "shooter2";

    private final DcMotor motor1;
    private final DcMotor motor2;
    private double power;

    public Shooter(HardwareMap hardwareMap) {
        motor1 = hardwareMap.get(DcMotor.class, MOTOR_1);
        motor2 = hardwareMap.get(DcMotor.class, MOTOR_2);
        motor1.setDirection(DcMotor.Direction.FORWARD);
        motor2.setDirection(DcMotor.Direction.REVERSE);
        for (DcMotor motor : new DcMotor[] {motor1, motor2}) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        setRunning(false);
    }

    public void setRunning(boolean running) {
        setPower(running ? RobotConstants.SHOOTER_POWER : 0.0);
    }

    public void setPower(double power) {
        this.power = Math.max(0.0, Math.min(1.0, power));
        motor1.setPower(this.power);
        motor2.setPower(this.power);
    }

    public double getPower() {
        return power;
    }
}
