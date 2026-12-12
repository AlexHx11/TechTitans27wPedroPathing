package org.firstinspires.ftc.teamcode.techTitans.opModes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp(name = "Top/Bottom Flywheel PIDF Test", group = "Tuning")
public class ShooterPIDFAndVelocityTest extends LinearOpMode {

    private DcMotorEx topMotor;
    private DcMotorEx bottomMotor;

    // Starting gains - tune based on measured velocity and tests
    private double kF = 10.0;
    private double kP = 1.0;
    private double kI = 0.0;
    private double kD = 0.0;

    // Target velocity in encoder ticks per second
    private double targetVelocity = 1800.0;
    private double maxObservedVelocity = 0.0;
    private boolean flywheelActive = false;

    @Override
    public void runOpMode() {
        topMotor = hardwareMap.get(DcMotorEx.class, "leftShooter");
        bottomMotor = hardwareMap.get(DcMotorEx.class, "rightShooter");

        // Adjust directions so positive velocity spins both rollers in the launch direction
        topMotor.setDirection(DcMotorEx.Direction.REVERSE);
        bottomMotor.setDirection(DcMotorEx.Direction.FORWARD);

        topMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        bottomMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        setMotorsRunMode(DcMotor.RunMode.RUN_USING_ENCODER);

        PIDFCoefficients origPidf = topMotor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
        applyPidf();

        telemetry.addLine("Ready: [A] Measure max vel | [X] Spin | [Y] Stop");
        telemetry.addLine("D-Pad Up/Down: kP | Left/Right: kF | Bumpers: targetVelocity");
        telemetry.addData("Orig Top PIDF", "P=%.4f I=%.4f D=%.4f F=%.4f",
                origPidf.p, origPidf.i, origPidf.d, origPidf.f);
        telemetry.update();

        waitForStart();

        boolean prevA = false, prevX = false, prevY = false;
        boolean prevDpadUp = false, prevDpadDown = false;
        boolean prevDpadLeft = false, prevDpadRight = false;
        boolean prevLb = false, prevRb = false;

        while (opModeIsActive()) {
            boolean a = gamepad1.a;
            boolean x = gamepad1.x;
            boolean y = gamepad1.y;
            boolean dpadUp = gamepad1.dpad_up;
            boolean dpadDown = gamepad1.dpad_down;
            boolean dpadLeft = gamepad1.dpad_left;
            boolean dpadRight = gamepad1.dpad_right;
            boolean lb = gamepad1.left_bumper;
            boolean rb = gamepad1.right_bumper;

            // Measure raw peak velocity across both motors under RUN_WITHOUT_ENCODER
            if (a && !prevA) {
                flywheelActive = false;
                setMotorsRunMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                setMotorsPower(1.0);

                long startMs = System.currentTimeMillis();
                while (opModeIsActive() && System.currentTimeMillis() - startMs < 1500) {
                    double topV = Math.abs(topMotor.getVelocity());
                    double bottomV = Math.abs(bottomMotor.getVelocity());
                    double peak = Math.max(topV, bottomV);
                    if (peak > maxObservedVelocity) {
                        maxObservedVelocity = peak;
                    }
                    telemetry.addData("Measuring Max Vel...", "Top=%.1f | Bot=%.1f | Peak=%.1f",
                            topV, bottomV, maxObservedVelocity);
                    telemetry.update();
                }

                setMotorsPower(0.0);
                setMotorsRunMode(DcMotor.RunMode.RUN_USING_ENCODER);
                if (maxObservedVelocity > 0) {
                    kF = 32767.0 / maxObservedVelocity;
                    kP = 0.1 * kF;
                    applyPidf();
                }
            }

            if (x && !prevX) {
                setMotorsRunMode(DcMotor.RunMode.RUN_USING_ENCODER);
                flywheelActive = true;
                applyPidf();
            }

            if (y && !prevY) {
                flywheelActive = false;
                setMotorsVelocity(0.0);
                setMotorsPower(0.0);
            }

            boolean changed = false;
            if (dpadUp && !prevDpadUp) { kP += 0.1; changed = true; }
            if (dpadDown && !prevDpadDown) { kP = Math.max(0.0, kP - 0.1); changed = true; }
            if (dpadRight && !prevDpadRight) { kF += 0.5; changed = true; }
            if (dpadLeft && !prevDpadLeft) { kF = Math.max(0.0, kF - 0.5); changed = true; }

            if (lb && !prevLb) { targetVelocity = Math.max(0.0, targetVelocity - 100.0); }
            if (rb && !prevRb) { targetVelocity += 100.0; }

            if (changed) {
                applyPidf();
            }

            double commandedVel = flywheelActive ? targetVelocity : 0.0;
            setMotorsVelocity(commandedVel);

            double topVel = topMotor.getVelocity();
            double bottomVel = bottomMotor.getVelocity();
            double topErr = commandedVel - topVel;
            double bottomErr = commandedVel - bottomVel;

            telemetry.addData("Active", flywheelActive);
            telemetry.addData("Target Vel (t/s)", "%.1f", commandedVel);
            telemetry.addData("Top Vel / Err", "%.1f / %.1f", topVel, topErr);
            telemetry.addData("Bottom Vel / Err", "%.1f / %.1f", bottomVel, bottomErr);
            telemetry.addData("Max Observed (t/s)", "%.1f", maxObservedVelocity);
            telemetry.addData("Gains (P, I, D, F)", "%.3f, %.4f, %.3f, %.3f", kP, kI, kD, kF);
            telemetry.update();

            prevA = a; prevX = x; prevY = y;
            prevDpadUp = dpadUp; prevDpadDown = dpadDown;
            prevDpadLeft = dpadLeft; prevDpadRight = dpadRight;
            prevLb = lb; prevRb = rb;
        }
    }

    private void applyPidf() {
        topMotor.setVelocityPIDFCoefficients(kP, kI, kD, kF);
        bottomMotor.setVelocityPIDFCoefficients(kP, kI, kD, kF);
    }

    private void setMotorsRunMode(DcMotor.RunMode mode) {
        topMotor.setMode(mode);
        bottomMotor.setMode(mode);
    }

    private void setMotorsPower(double power) {
        topMotor.setPower(power);
        bottomMotor.setPower(power);
    }

    private void setMotorsVelocity(double ticksPerSec) {
        topMotor.setVelocity(ticksPerSec);
        bottomMotor.setVelocity(ticksPerSec);
    }
}