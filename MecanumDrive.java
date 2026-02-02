package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Mecanum Drive", group = "TeleOp")
public class MecanumDrive extends LinearOpMode {

    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private double drive, strafe, rotate;
    private double speedMultiplier = 0.7;

    @Override
    public void runOpMode() {
        initializeHardware();
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            getJoystickInput();
            setMotorPowers();
            updateTelemetry();
        }
    }

    private void initializeHardware() {
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        setMotorModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    private void getJoystickInput() {
        drive = -gamepad1.left_stick_y;
        strafe = -gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;

        // Apply deadzone
        if (Math.abs(drive) < 0.1) drive = 0;
        if (Math.abs(strafe) < 0.1) strafe = 0;
        if (Math.abs(rotate) < 0.1) rotate = 0;

        // Speed control
        if (gamepad1.right_bumper) speedMultiplier = 0.5; // Slow mode
        else if (gamepad1.left_bumper) speedMultiplier = 0.75; // Medium mode
        else speedMultiplier = 1.0; // Full speed
    }

    private void setMotorPowers() {
        double frontLeftPower = (drive + strafe + rotate) * speedMultiplier;
        double frontRightPower = (drive - strafe - rotate) * speedMultiplier;
        double backLeftPower = (drive - strafe + rotate) * speedMultiplier;
        double backRightPower = (drive + strafe - rotate) * speedMultiplier;

        // Normalize powers to prevent exceeding 1.0
        double maxPower = Math.max(
            Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
            Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
        );

        if (maxPower > 1.0) {
            frontLeftPower /= maxPower;
            frontRightPower /= maxPower;
            backLeftPower /= maxPower;
            backRightPower /= maxPower;
        }

        frontLeft.setPower(frontLeftPower);
        frontRight.setPower(frontRightPower);
        backLeft.setPower(backLeftPower);
        backRight.setPower(backRightPower);
    }

    private void setMotorModes(DcMotor.RunMode mode) {
        frontLeft.setMode(mode);
        frontRight.setMode(mode);
        backLeft.setMode(mode);
        backRight.setMode(mode);
    }

    private void setZeroPowerBehavior(DcMotor.ZeroPowerBehavior behavior) {
        frontLeft.setZeroPowerBehavior(behavior);
        frontRight.setZeroPowerBehavior(behavior);
        backLeft.setZeroPowerBehavior(behavior);
        backRight.setZeroPowerBehavior(behavior);
    }

    private void updateTelemetry() {
        telemetry.addData("Mode", "Speed: %.1fx", speedMultiplier);
        telemetry.addData("Front Left", "%.2f", frontLeft.getPower());
        telemetry.addData("Front Right", "%.2f", frontRight.getPower());
        telemetry.addData("Back Left", "%.2f", backLeft.getPower());
        telemetry.addData("Back Right", "%.2f", backRight.getPower());
        telemetry.update();
    }
}
