package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Mecanum Drive version 13", group = "TeleOp")
public class MecanumDriveversion13 extends LinearOpMode {

    // --- DRIVE MOTOR DECLARATIONS ---
    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private double drive, strafe, rotate;
    private double speedMultiplier = 1.0;
    private boolean isRotationInverted = false; 
    private boolean yPressed = false;

    // --- SUBSYSTEM MOTOR DECLARATIONS ---
    private DcMotor bumperIntake;
    private DcMotor processor;
    private DcMotor launcherMotor1, launcherMotor2;

    // --- SUBSYSTEM CONTROL VARIABLES ---
    private double intakePower = 0.0;
    private boolean aPressed = false;
    private final double INTAKE_SPEED = 1.0;
    private double launcherPower = 1.0;

    @Override
    public void runOpMode() {
        initializeHardware();

        telemetry.addData("Status", "Initialized");
        telemetry.addData("G1 Controls", "Left Stick/RT Stick: Drive | RB: Slow | LB: Med");
        telemetry.addData("G1 Subsystem Controls", "A: Intake Toggle | B: Intake Reverse | LT: Processor | RT: Launcher | Y: Toggle Rot");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            getDriveInput();
            checkToggleRotation();
            setMotorPowers();
            controlIntake();
            controlProcessor();
            controlLauncher();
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

        bumperIntake = hardwareMap.get(DcMotor.class, "bumperIntake");
        processor = hardwareMap.get(DcMotor.class, "processor");
        launcherMotor1 = hardwareMap.get(DcMotor.class, "launcher1");
        launcherMotor2 = hardwareMap.get(DcMotor.class, "launcher2");

        bumperIntake.setDirection(DcMotorSimple.Direction.FORWARD);
        processor.setDirection(DcMotorSimple.Direction.FORWARD);
        launcherMotor1.setDirection(DcMotorSimple.Direction.FORWARD);
        launcherMotor2.setDirection(DcMotorSimple.Direction.REVERSE);

        setMotorModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER); 
        setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); 

        bumperIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        processor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        launcherMotor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER); 
        launcherMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcherMotor1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT); 
        launcherMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }

    private void getDriveInput() {
        drive = gamepad1.left_stick_y;
        strafe = -gamepad1.left_stick_x;
        rotate = -gamepad1.right_stick_x;

        double deadzone = 0.1;
        if (Math.abs(drive) < deadzone) drive = 0;
        if (Math.abs(strafe) < deadzone) strafe = 0;
        if (Math.abs(rotate) < deadzone) rotate = 0;

        if (isRotationInverted) {
            rotate *= -1;
        }

        // Updated: Right bumper for slow mode
        if (gamepad1.right_bumper) {
            speedMultiplier = 0.5;
        } else if (gamepad1.left_bumper) {
            speedMultiplier = 0.75;
        } else {
            speedMultiplier = 1.0;
        }
    }

    private void checkToggleRotation() {
        if (gamepad1.y && !yPressed) {
            isRotationInverted = !isRotationInverted;
            yPressed = true;
        } else if (!gamepad1.y) {
            yPressed = false;
        }
    }

    private void setMotorPowers() {
        double frontLeftPower  = -(drive + strafe + rotate) * speedMultiplier;
        double frontRightPower = (drive - strafe - rotate) * speedMultiplier;
        double backLeftPower   = (drive - strafe + rotate) * speedMultiplier;
        double backRightPower  = (drive + strafe - rotate) * speedMultiplier;

        double maxPower = Math.max(
            Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
            Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
        );

        if (maxPower > 1.0) {
            frontLeftPower  /= maxPower;
            frontRightPower /= maxPower;
            backLeftPower   /= maxPower;
            backRightPower  /= maxPower;
        }

        frontLeft.setPower(frontLeftPower);
        frontRight.setPower(frontRightPower);
        backLeft.setPower(backLeftPower);
        backRight.setPower(backRightPower);
    }

    private void controlIntake() {
        if (gamepad1.b) {
            intakePower = -INTAKE_SPEED;
            aPressed = false;
        } else if (gamepad1.a && !aPressed) {
            aPressed = true;
            if (intakePower == 0.0) {
                intakePower = INTAKE_SPEED;
            } else if (intakePower == INTAKE_SPEED) {
                intakePower = -INTAKE_SPEED;
            } else {
                intakePower = 0.0;
            }
        } else if (!gamepad1.a && !gamepad1.b) {
            aPressed = false;
            if (intakePower < 0) {
                intakePower = 0.0;
            }
        }

        bumperIntake.setPower(intakePower);
    }

    private void controlProcessor() {
        double rawPower = gamepad1.left_trigger;

        if (rawPower < 0.05) {
            rawPower = 0.0;
        }

        processor.setPower(rawPower);
    }

    private void controlLauncher() {
        double triggerValue = gamepad1.right_trigger;

        if (triggerValue > 0.075){
            launcherPower = triggerValue;
        } else {
            launcherPower = 0.0;
        }

        launcherMotor1.setPower(launcherPower);
        launcherMotor2.setPower(launcherPower);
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
        telemetry.addData("--- Drive (G1) ---", "");
        telemetry.addData("Speed Mode", "%.2fx", speedMultiplier);
        telemetry.addData("Rotation", isRotationInverted ? "INVERTED" : "NORMAL");

        telemetry.addData("--- Subsystems (G1) ---", "");
        telemetry.addData("Intake Power", "%.2f (A pressed: %b)", bumperIntake.getPower(), gamepad1.a);
        telemetry.addData("Processor Power", "%.2f (LT: %.2f)", processor.getPower(), gamepad1.left_trigger);
        telemetry.addData("Launcher Power", "%.2f (RT: %.2f)", launcherMotor1.getPower(), gamepad1.right_trigger);
        telemetry.update();
    }
}
