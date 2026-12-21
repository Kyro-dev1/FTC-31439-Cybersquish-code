package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "Mecanum Drive v3", group = "TeleOp")
public class MecanumDrivev3 extends LinearOpMode {
    // Drive motors
    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private double drive, strafe, rotate;
    
    // Arm motor
    private DcMotorEx lowerArm;
    private final double ARM_GEAR_RATIO = 5.0; // Adjust based on your gearing
    private final double COUNTS_PER_ARM_REV = 28 * ARM_GEAR_RATIO; // 28:1 motor * gear ratio
    private final double COUNTS_PER_DEGREE = COUNTS_PER_ARM_REV / 360.0;
    
    // Arm control parameters
    private double targetArmAngle = 0;
    private final double ARM_P = 0.01; // Proportional constant for PID
    private final double ARM_MIN_POWER = 0.05;
    private final double ARM_MAX_POWER = 0.7;
    private final double[] PRESET_ANGLES = {0, 45, 90, 135}; // Common arm positions
    
    // Speed control
    private static final double MAX_SPEED = 0.7;
    private static final double SLOW_MODE_FACTOR = 0.4;
    private static final double DEADZONE_THRESHOLD = 0.1;

    @Override
    public void runOpMode() {
        initializeHardware();
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Arm Controls", "DPAD Up/Down: Adjust Angle | X/Y/B: Presets");
        telemetry.update();

        waitForStart();

        ElapsedTime armTimer = new ElapsedTime();
        while (opModeIsActive()) {
            // Handle drive controls
            getJoystickInput();
            setMotorPowers();
            
            // Handle arm controls every 20ms for smoother operation
            if (armTimer.milliseconds() > 20) {
                handleArmControls();
                updateArmPosition();
                armTimer.reset();
            }
            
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
        
        // Initialize arm motor
        lowerArm = hardwareMap.get(DcMotorEx.class, "lowerArm");
        lowerArm.setDirection(DcMotorSimple.Direction.FORWARD);
        lowerArm.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        lowerArm.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        lowerArm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    private void handleArmControls() {
        // Manual angle adjustment
        if (gamepad1.dpad_up) targetArmAngle += 2;
        if (gamepad1.dpad_down) targetArmAngle -= 2;
        
        // Angle presets
        if (gamepad1.x) targetArmAngle = PRESET_ANGLES[0]; // 0°
        if (gamepad1.y) targetArmAngle = PRESET_ANGLES[1]; // 45°
        if (gamepad1.b) targetArmAngle = PRESET_ANGLES[2]; // 90°
        
        // Constrain angle between 0-180° (adjust as needed)
        targetArmAngle = Math.max(0, Math.min(180, targetArmAngle));
    }
//this bum section, dont even get me started...
    private void updateArmPosition() {
        double currentAngle = lowerArm.getCurrentPosition() / COUNTS_PER_DEGREE;
        double error = targetArmAngle - currentAngle;
        
        // Simple PID control
        double power = error * ARM_P;
        
        // Constrain power and maintain minimum power to hold position
        power = Math.copySign(
            Range.clip(Math.abs(power), ARM_MIN_POWER, ARM_MAX_POWER),
            power
        );
        
        lowerArm.setPower(power);
    }

    private void getJoystickInput() {
        drive = gamepad1.left_stick_y;
        strafe = -gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;

        // Apply deadzone
        drive = applyDeadzone(drive);
        strafe = applyDeadzone(strafe);
        rotate = applyDeadzone(rotate);
    }

    private double applyDeadzone(double value) {
        return Math.abs(value) < DEADZONE_THRESHOLD ? 0 : value;
    }

    private void setMotorPowers() {
        double frontLeftPower = drive + strafe + rotate;
        double frontRightPower = drive - strafe - rotate;
        double backLeftPower = drive - strafe + rotate;
        double backRightPower = drive + strafe - rotate;

        double speedMultiplier = gamepad1.right_trigger > 0.5 ? SLOW_MODE_FACTOR : MAX_SPEED;

        frontLeft.setPower(frontLeftPower * speedMultiplier);
        frontRight.setPower(frontRightPower * speedMultiplier);
        backLeft.setPower(backLeftPower * speedMultiplier);
        backRight.setPower(backRightPower * speedMultiplier);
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
        telemetry.addData("Drive Mode", gamepad1.right_trigger > 0.5 ? "SLOW" : "NORMAL");
        telemetry.addData("Arm Target Angle", "%.1f°", targetArmAngle);
        telemetry.addData("Arm Current Angle", "%.1f°", 
                         lowerArm.getCurrentPosition() / COUNTS_PER_DEGREE);
        telemetry.addData("Arm Power", "%.2f", lowerArm.getPower());
        telemetry.update();
    }
}
