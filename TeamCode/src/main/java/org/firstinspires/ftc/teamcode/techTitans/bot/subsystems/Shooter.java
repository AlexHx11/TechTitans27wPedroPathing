package org.firstinspires.ftc.teamcode.techTitans.bot.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Shooter {

    // Shooter constants
    private final DcMotorEx leftShooterMotor;
    private final DcMotorEx rightShooterMotor;
    private final DcMotorEx intakeMotor;

    final double shooterVelocity = 850;
    final double intakePower = 0.8;

    // states
    private enum ShootingState {
        SHOOTING,
        NOT_SHOOTING
    }

    ShootingState currentState = ShootingState.NOT_SHOOTING;

    // constructor
    public Shooter(HardwareMap hwMap) {
        leftShooterMotor = hwMap.get(DcMotorEx.class, "leftShooter");
        rightShooterMotor = hwMap.get(DcMotorEx.class, "rightShooter");
        intakeMotor = hwMap.get(DcMotorEx.class, "intakeMotor");

        rightShooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        leftShooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        leftShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        leftShooterMotor.setVelocityPIDFCoefficients(7.105, 0, 0, 14.051);
        rightShooterMotor.setVelocityPIDFCoefficients(7.105, 0, 0, 14.051);
    }

    // setter methods
    public void turnShooterOn() {
        currentState = ShootingState.SHOOTING;
    }

    public void turnShooterOff() {
        currentState = ShootingState.NOT_SHOOTING;
    }

    public void update() {

        switch (currentState) {

            case SHOOTING:
                leftShooterMotor.setVelocity(shooterVelocity);
                rightShooterMotor.setVelocity(shooterVelocity);
                intakeMotor.setPower(intakePower);

            case NOT_SHOOTING:
                leftShooterMotor.setPower(0);
                rightShooterMotor.setPower(0);
                intakeMotor.setPower(0);

        }

    }

    public void stop() {
        leftShooterMotor.setPower(0);
    }


}
