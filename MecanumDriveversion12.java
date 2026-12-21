package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Mecanum Drive version 12", group = "TeleOp")
public class MecanumDriveversion12 extends LinearOpMode {

    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private double drive, strafe, rotate;
    private double speedMultiplier = 1.0;
    private boolean isRotationInverted = false; // Changed default to false, as the standard is CCW turn for positive right stick X

    @Override
    public void runOpMode() {
        initializeHardware();
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Controls", "RT: Slow Mode | LB: Medium Mode | Y: Toggle Rotation");
        telemetry.addData("Rotation", isRotationInverted ? "INVERTED" : "NORMAL");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            getJoystickInput();
            checkToggleRotation();
            setMotorPowers();
            updateTelemetry();
        }
    }

    private void initializeHardware() {
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        // Motor Directions: Correct for standard FTC Mecanum chassis (Left reversed)
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        setMotorModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    private void getJoystickInput() {
        // Drive (Forward/Backward) - Y-stick is typically inverted
        drive = gamepad1.left_stick_y;
        // Strafe (Left/Right)
        strafe = -gamepad1.left_stick_x;
        // Rotate (Turn)
        rotate = -gamepad1.right_stick_x;

        // Apply Deadzone (The previous check on drive was incorrect)
        double deadzone = 0.1;
        
        // FIX: Use Math.abs() for all deadzone checks.
        // If the absolute value is less than the deadzone, set input to 0.
        if (Math.abs(drive) < deadzone) drive = 0;
        if (Math.abs(strafe) < deadzone) strafe = 0;
        if (Math.abs(rotate) < deadzone) rotate = 0;

        // Invert rotation if toggled
        if (isRotationInverted) {
            rotate *= -1;
        }

        // Speed Multiplier (Smooth control)
        if (gamepad1.right_trigger > 0.1) {
            speedMultiplier = 0.5; // Slow mode (Right Trigger)
        } else if (gamepad1.left_bumper) {
            speedMultiplier = 0.75; // Medium mode (Left Bumper)
        } else {
            speedMultiplier = 1.0; // Full speed
        }
    }

    // Debouncing logic for the rotation toggle
    private boolean yPressed = false; 
    private void checkToggleRotation() {
        if (gamepad1.y && !yPressed) {
            isRotationInverted = !isRotationInverted;
            yPressed = true; // Set flag to true after press
        } else if (!gamepad1.y) {
            yPressed = false; // Reset flag when button is released
        }
    }

    private void setMotorPowers() {
        // MECANUM KINEMATICS EQUATIONS
        double frontLeftPower = -(drive + strafe + rotate) * speedMultiplier;
        double frontRightPower = (drive - strafe - rotate) * speedMultiplier;
        double backLeftPower = (drive - strafe + rotate) * speedMultiplier;
        double backRightPower = (drive + strafe - rotate) * speedMultiplier;

        // Normalize powers to prevent exceeding 1.0
        double maxPower = Math.max(
            Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
            Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
        );

        // please note the following: The check for maxPower > 0.7 and then normalizing is unconventional.
        // Typically, you normalize if maxPower > 1.0 to preserve full speed range.
        // you will adjust to normalize only if a motor is commanded above 1.0.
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
        telemetry.addData("Speed Mode", "%.2fx", speedMultiplier);
        telemetry.addData("Rotation", isRotationInverted ? "INVERTED" : "NORMAL");
        telemetry.addData("FL Power", "%.2f", frontLeft.getPower());
        telemetry.addData("FR Power", "%.2f", frontRight.getPower());
        telemetry.addData("BL Power", "%.2f", backLeft.getPower());
        telemetry.addData("BR Power", "%.2f", backRight.getPower());
        telemetry.update();
    }
}
