package org.firstinspires.ftc.teamcode.techTitans.bot.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Intake {

    // intake motor
    public final DcMotorEx intakeMotor;
    private final double intakePower = 0.75;
    private final double outtakePower = -0.75;
    public double seeableVar;
    Telemetry telemetry;

    // states
    private enum IntakeState {
        INTAKE_ON,
        INTAKE_OFF,
        OUTTAKE_ON
    }
    public IntakeState currState = IntakeState.INTAKE_OFF;

    public Intake(HardwareMap hwMap, Telemetry telemetry) {
        intakeMotor = hwMap.get(DcMotorEx.class, "intakeMotor");
        this.telemetry = telemetry;

        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    // Setters
    public void turnIntakeOn() { currState = IntakeState.INTAKE_ON; }

    public void turnOuttakeOn() { currState = IntakeState.OUTTAKE_ON; }

    public void turnIntakeOff() { currState = IntakeState.INTAKE_OFF; }

    // Update
    public void update() {

        switch (currState) {
            case INTAKE_ON:
                intakeMotor.setPower(intakePower);
                telemetry.addData("case intake power: ", intakePower);
                seeableVar = intakePower;
                break;

           case OUTTAKE_ON:
                intakeMotor.setPower(outtakePower);
                break;

            case INTAKE_OFF:
                intakeMotor.setPower(0);
                break;
        }
    }

    public void stop() {
        intakeMotor.setPower(0);
    }
}
