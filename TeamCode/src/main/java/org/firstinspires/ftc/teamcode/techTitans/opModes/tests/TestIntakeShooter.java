package org.firstinspires.ftc.teamcode.techTitans.opModes.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name="testboththings")
public class TestIntakeShooter extends OpMode {
    DcMotorEx leftShooter;
    DcMotorEx rightShooter;
    DcMotorEx intake;

    public void init() {
        leftShooter = hardwareMap.get(DcMotorEx.class, "leftShooter");
        rightShooter = hardwareMap.get(DcMotorEx.class, "rightShooter");
        intake = hardwareMap.get(DcMotorEx.class, "intakeMotor");
    }

    public void loop() {
        leftShooter.setPower(1.0);
        rightShooter.setPower(1.0);
        intake.setPower(1.0);
    }

}
