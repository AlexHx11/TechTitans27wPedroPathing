package org.firstinspires.ftc.teamcode.techTitans.bot.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Shooter {

    // Shooter constants
    private final DcMotorEx leftShooterMotor;
    private final DcMotorEx rightShooterMotor;

    final double shooterPower = 0.65;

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

        rightShooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        leftShooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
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
                leftShooterMotor.setPower(shooterPower);
                rightShooterMotor.setPower(shooterPower);
            case NOT_SHOOTING:
                leftShooterMotor.setPower(0);
                rightShooterMotor.setPower(0);
        }

    }

    public void stop() {
        leftShooterMotor.setPower(0);
    }


}
