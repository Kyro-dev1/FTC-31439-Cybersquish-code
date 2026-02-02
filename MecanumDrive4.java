package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "Mecanum Drive v4 (Stable Arm)", group = "TeleOp")
public class MecanumDrivev4 extends LinearOpMode {

    // Drive motors
    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private double drive, strafe, rotate;
    private double speedMultiplier = 0.5;
    private boolean isRotationInverted = true;
    
    // Arm motor with improved control
    private DcMotorEx lowerArm;
    private final double COUNTS_PER_DEGREE = 28.0 * 5.0 * (1.0/360.0); // Corrected calculation
    private double targetArmAngle = 0;
    private final double[] PRESET_ANGLES = {0, 45, 90, 120};
    
    // Stable PID Constants (optimized values)
    private final double kP = 0.01;   // Slightly increased for better response
    private final double kI = 0.0002; // Very small integral to prevent windup
    private final double kD = 0.002;  // Increased derivative for better damping
    private final double HOLD_POWER = 0.05; // Reduced holding power
    
    // Control variables
    private double lastError = 0;
    private double integralSum = 0;
    private ElapsedTime pidTimer = new ElapsedTime();
    private ElapsedTime armUpdateTimer = new ElapsedTime();

    @Override
    public void runOpMode() {
        initializeHardware();
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Arm Controls", "DPAD: Adjust | X/Y/B: Presets");
        telemetry.update();

        waitForStart();
        pidTimer.reset();

        // Initial arm movement to prevent jerking
        lowerArm.setPower(0);
        sleep(75); // Short delay to ensure stability
        
        while (opModeIsActive()) {
            getJoystickInput();
            checkToggleRotation();
            
            // Update arm at fixed 50ms intervals (20Hz)
            if (armUpdateTimer.milliseconds() > 50) {
                handleArmControls();
                updateArmPositionStable();
                armUpdateTimer.reset();
            }
            
            setMotorPowers();
            updateTelemetry();
        }
    }

    private void initializeHardware() {
        // Initialize drive motors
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
        
        // Initialize arm motor with more careful setup
        lowerArm = hardwareMap.get(DcMotorEx.class, "lowerArm");
        lowerArm.setDirection(DcMotorSimple.Direction.FORWARD);
        lowerArm.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        lowerArm.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        lowerArm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        lowerArm.setPower(0); // Start with zero power
    }

    private void handleArmControls() {
        // Manual adjustment with slower rate
        if (gamepad1.dpad_up) targetArmAngle += 1.0;
        if (gamepad1.dpad_down) targetArmAngle -= 1.0;
        
        // Angle presets
        if (gamepad1.x) targetArmAngle = PRESET_ANGLES[0];
        if (gamepad1.y) targetArmAngle = PRESET_ANGLES[1];
        if (gamepad1.b) targetArmAngle = PRESET_ANGLES[2];
        
        // Constrain angle
        targetArmAngle = Range.clip(targetArmAngle, 0, 120);
    }

    private void updateArmPositionStable() {
        double currentAngle = lowerArm.getCurrentPosition() * COUNTS_PER_DEGREE;
        double error = targetArmAngle - currentAngle;
        
        // Only update PID at consistent intervals
        double deltaTime = pidTimer.seconds();
        pidTimer.reset();
        
        // Calculate PID terms with improved stability
        double proportional = error * kP;
        
        // Conditional integral term with anti-windup
        if (Math.abs(error) < 15 && Math.abs(error) > 2) {
            integralSum += error * deltaTime;
            integralSum = Range.clip(integralSum, -0.3/kI, 0.3/kI);
        } else {
            integralSum = 0;
        }
        double integral = integralSum * kI;
        
        // Low-pass filtered derivative term
        double derivative = (0.6 * ((error - lastError) / deltaTime)) * kD;
        lastError = error;
        
        // Calculate output with power constraints
        double output = Range.clip(proportional + integral + derivative, -0.5, 0.5);
        
        // Deadband and minimum holding power
        if (Math.abs(error) < 2) {
            output = 0; // Deadband to prevent hunting
        } else if (Math.abs(error) < 5) {
            output = Math.copySign(HOLD_POWER, error); // Gentle hold
        }
        
        // Apply power with smoothing
        double currentPower = lowerArm.getPower();
        double smoothedPower = 0.5 * output + 0.3 * currentPower;
        lowerArm.setPower(smoothedPower);
    }

    private void getJoystickInput() {
        drive = gamepad1.left_stick_y;
        strafe = -gamepad1.left_stick_x;
        rotate = isRotationInverted ? -gamepad1.right_stick_x : gamepad1.right_stick_x;
        
        if (gamepad1.right_bumper) speedMultiplier = 0.5;
        else if (gamepad1.left_bumper) speedMultiplier = 0.75;
        else speedMultiplier = 0.5;
    }

    private void checkToggleRotation() {
        if (gamepad1.start && gamepad1.back) {
            isRotationInverted = !isRotationInverted;
            sleep(200); // Debounce
        }
    }

    private void setMotorPowers() {
        double frontLeftPower = Range.clip(drive + strafe + rotate, -1.0, 1.0) * speedMultiplier;
        double frontRightPower = Range.clip(drive - strafe - rotate, -1.0, 1.0) * speedMultiplier;
        double backLeftPower = Range.clip(drive - strafe + rotate, -1.0, 1.0) * speedMultiplier;
        double backRightPower = Range.clip(drive + strafe - rotate, -1.0, 1.0) * speedMultiplier;
        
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
        telemetry.addData("Rotation", isRotationInverted ? "INVERTED" : "NORMAL");
        telemetry.addData("Arm Target", "%.1f°", targetArmAngle);
        telemetry.addData("Arm Current", "%.1f°", lowerArm.getCurrentPosition() * COUNTS_PER_DEGREE);
        telemetry.addData("Arm Power", "%.3f", lowerArm.getPower());
        telemetry.addData("Arm Error", "%.1f°", targetArmAngle - (lowerArm.getCurrentPosition() * COUNTS_PER_DEGREE));
        telemetry.update();
    }
}
