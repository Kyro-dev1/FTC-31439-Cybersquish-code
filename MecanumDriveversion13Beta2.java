// package org.firstinspires.ftc.teamcode.opmodes;
// 
// import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
// import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
// import com.qualcomm.robotcore.hardware.DcMotor;
// import com.qualcomm.robotcore.hardware.DcMotorSimple;
// import com.qualcomm.robotcore.hardware.DistanceSensor; 
// import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit; 
// import com.qualcomm.hardware.rev.Rev2mDistanceSensor; 
// 
// @TeleOp(name = "Mecanum Drive version13 Beta (Dist Hold, Then Rotate)", group = "TeleOp")
// public class MecanumDriveversion13Beta2 extends LinearOpMode {
// 
//     // --- DRIVE MOTOR DECLARATIONS ---
//     private DcMotor frontLeft, frontRight, backLeft, backRight;
//     private double drive, strafe, rotate;
//     private double speedMultiplier = 1.0;
//     private boolean yIsActive = false; 
//     private boolean distanceMet = false; 
//     // --- SENSOR & P-CONTROL DECLARATIONS ---
//     private DistanceSensor distanceSensor;
//     
//     private final double TARGET_DISTANCE_CM = 100.0; 
//     private final double P_GAIN = -0.015;        
//     private final double MAX_AUTO_SPEED = 0.3;   
//     private final double DIST_TOLERANCE_CM = 2.0;
//     
//     // --- ROTATION CONSTANT ---
//     private final double ROTATION_POWER = -0.3; 
//     private double currentDistance = 0.0; 
// 
//     // --- SUBSYSTEM MOTOR DECLARATIONS ---
//     // private DcMotor bumperIntake;
//     // private DcMotor processor;
//     private DcMotor launcherMotor1, launcherMotor2;
// 
//     // --- SUBSYSTEM CONTROL VARIABLES ---
//     private double intakePower = 0.0;
//     private boolean aPressed = false; 
//     private final double INTAKE_SPEED = 0.6;
//     private double launcherPower = 1.0;
// 
//     @Override
//     public void runOpMode() {
//         initializeHardware();
// 
//         telemetry.addData("Status", "Initialized. Full System Ready.");
//         telemetry.addData("Controls", "Y: Maintain 110cm, then Rotate Right | A/B: Intake");
//         telemetry.update();
// 
//         waitForStart();
// 
//         while (opModeIsActive()) {
// 
//             // --- DRIVE MODE SWITCHING ---
//             if (gamepad1.y) {
//                 if (!yIsActive) {
//                     // Reset state when Y is first pressed
//                     yIsActive = true;
//                     distanceMet = false; 
//                 }
//                 maintainDistanceAndRotate(TARGET_DISTANCE_CM);
//             } else {
//                 if (yIsActive) {
//                     // Y was just released. Stop and revert to manual mode defaults.
//                     setMotorPower(0);
//                     setDriveMotorModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//                     yIsActive = false;
//                     distanceMet = false; 
//                 }
//                 
//               
//                 getDriveInput();
//                 setMotorPowers();
//             }
// 
//             
//             controlIntake();
//             // controlProcessor();
//             controlLauncher();
//             updateTelemetry();
//         }
//     }
// 
//     
//     private void maintainDistanceAndRotate(double targetCm) {
//         
//         if (distanceSensor == null) {
//             telemetry.addData("Mode", "DIST ERROR (Sensor Missing)");
//             setMotorPower(0);
//             return;
//         }
// 
//         double finalDrivePower = 0.0;
//         double finalRotatePower = 0.0;
//         
//         //READ THE FINAL Distance
//         currentDistance = distanceSensor.getDistance(DistanceUnit.CM);
// 
//         if (Double.isNaN(currentDistance)) {
//             setMotorPower(0);
//             telemetry.addData("Mode", "DIST ERROR (No Target)");
//             return;
//         }
// 
//         double errorDist = targetCm - currentDistance; 
//         
//         
//         if (Math.abs(errorDist) > DIST_TOLERANCE_CM) {
//             
//             
//             distanceMet = false; // Reset flag
//             
//             double rawDrivePower = errorDist * P_GAIN; 
//             finalDrivePower = Math.max(-MAX_AUTO_SPEED, Math.min(MAX_AUTO_SPEED, rawDrivePower));
//             finalRotatePower = 0.0; 
//             
//             telemetry.addData("Mode", "DIST ADJUSTING");
//             
//         } else {
//             
//             
//             distanceMet = true; 
//             finalDrivePower = 0.0;
//             finalRotatePower = ROTATION_POWER; 
//             
//             telemetry.addData("Mode", "DIST HELD - ROTATING RIGHT");
//         }
//         
//       
//         
//         setDriveMotorModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER); 
//         
//         
//         
//         double frontLeftPower = -(finalDrivePower + 0.0 + finalRotatePower);
//         double frontRightPower = (finalDrivePower - 0.0 - finalRotatePower);
//         double backLeftPower = (finalDrivePower - 0.0 + finalRotatePower);
//         double backRightPower = (finalDrivePower + 0.0 - finalRotatePower);
// 
//         frontLeft.setPower(frontLeftPower);
//         frontRight.setPower(frontRightPower);
//         backLeft.setPower(backLeftPower);
//         backRight.setPower(backRightPower);
// 
//         // Telemetry update for tracking
//         telemetry.addData("Target/Current Distance (CM)", "%.1f / %.1f", targetCm, currentDistance);
//         telemetry.addData("Error/Drive Power", "E:%.1f | D:%.2f", errorDist, finalDrivePower);
//         telemetry.addData("Rotation Power", "%.2f", finalRotatePower);
//     }
//     
//     
//     private void controlIntake() {
//         if (gamepad1.b) {
//             intakePower = -INTAKE_SPEED; 
//             aPressed = false;
//         } else if (gamepad1.a && !aPressed) {
//             aPressed = true;
//             if (intakePower == 0.0) {
//                 intakePower = INTAKE_SPEED; 
//             } else if (intakePower == INTAKE_SPEED) {
//                 intakePower = -INTAKE_SPEED; 
//             } else {
//                 intakePower = 0.0; 
//             }
//         } else if (!gamepad1.a && !gamepad1.b) {
//             aPressed = false;
//             if (intakePower < 0) {
//                 intakePower = 0.0;
//             }
//         }
//         bumperIntake.setPower(intakePower);
//     }
// 
//     // private void controlProcessor() {
//     //     double rawPower = gamepad1.left_trigger;
//     //     if (rawPower < 0.05) {
//     //         rawPower = 0.0;
//     //     }
//     //     processor.setPower(rawPower);
//     // }
// 
//     private void controlLauncher() {
//         double triggerValue = gamepad1.right_trigger;
//         if (triggerValue > 0.075) {
//             launcherPower = triggerValue; 
//         } else {
//             launcherPower = 0.0;
//         }
//         launcherMotor1.setPower(launcherPower);
//         launcherMotor2.setPower(launcherPower);
//     }
// 
//    
//     private void initializeHardware() {
//         // --- Drive Motors ---
//         frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
//         frontRight = hardwareMap.get(DcMotor.class, "frontRight");
//         backLeft = hardwareMap.get(DcMotor.class, "backLeft");
//         backRight = hardwareMap.get(DcMotor.class, "backRight");
// 
//         
//         frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
//         backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
//         frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
//         backRight.setDirection(DcMotorSimple.Direction.FORWARD);
//         setDriveMotorModes(DcMotor.RunMode.RUN_WITHOUT_ENCODER); 
//         
//         // --- Distance Sensor ---
//         try {
//             
//             distanceSensor = hardwareMap.get(DistanceSensor.class, "distanceSensor");
//         } catch (Exception e) {
//             telemetry.log().add("ERROR: Could not find distanceSensor. Distance control will not function!");
//             distanceSensor = null;
//         }
// 
//         // --- Subsystem Motors ---
//         bumperIntake = hardwareMap.get(DcMotor.class, "bumperIntake");
//         // processor = hardwareMap.get(DcMotor.class, "processor");
//         launcherMotor1 = hardwareMap.get(DcMotor.class, "launcher1");
//         launcherMotor2 = hardwareMap.get(DcMotor.class, "launcher2");
// 
//         bumperIntake.setDirection(DcMotorSimple.Direction.FORWARD);
//         // processor.setDirection(DcMotorSimple.Direction.FORWARD);
//         launcherMotor1.setDirection(DcMotorSimple.Direction.FORWARD);
//         launcherMotor2.setDirection(DcMotorSimple.Direction.REVERSE);
// 
//         // Encoder/Zero Power Setup
//         setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//         launcherMotor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//         launcherMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//     }
//     
//     // TeleOp Manual Drive Input
//     private void getDriveInput() {
//         drive = gamepad1.left_stick_y; 
//         strafe = -gamepad1.left_stick_x; 
//         rotate = -gamepad1.right_stick_x;
// 
//         final double deadzone = 0.1;
//         if (Math.abs(drive) < deadzone) drive = 0;
//         if (Math.abs(strafe) < deadzone) strafe = 0;
//         if (Math.abs(rotate) < deadzone) rotate = 0;
// 
//         if (gamepad1.right_bumper) {
//             speedMultiplier = 0.5;
//         } else if (gamepad1.left_bumper) {
//             speedMultiplier = 0.75;
//         } else {
//             speedMultiplier = 1.0;
//         }
//     }
// 
//     // TeleOp Manual Drive Power Application
//     private void setMotorPowers() {
//         double frontLeftPower = -(drive + strafe + rotate) * speedMultiplier;
//         double frontRightPower = (drive - strafe - rotate) * speedMultiplier;
//         double backLeftPower = (drive - strafe + rotate) * speedMultiplier;
//         double backRightPower = (drive + strafe - rotate) * speedMultiplier;
// 
//         
//         double maxPower = Math.max(
//                 Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
//                 Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
//         );
// 
//         if (maxPower > 1.0) {
//             frontLeftPower /= maxPower;
//             frontRightPower /= maxPower;
//             backLeftPower /= maxPower;
//             backRightPower /= maxPower;
//         }
// 
//         frontLeft.setPower(frontLeftPower);
//         frontRight.setPower(frontRightPower);
//         backLeft.setPower(backLeftPower);
//         backRight.setPower(backRightPower);
//     }
// 
//     private void setDriveMotorModes(DcMotor.RunMode mode) {
//         frontLeft.setMode(mode);
//         frontRight.setMode(mode);
//         backLeft.setMode(mode);
//         backRight.setMode(mode);
//     }
//     
//     private void setMotorPower(double power) {
//         frontLeft.setPower(power);
//         frontRight.setPower(power);
//         backLeft.setPower(power);
//         backRight.setPower(power);
//     }
// 
//     private void setZeroPowerBehavior(DcMotor.ZeroPowerBehavior behavior) {
//         frontLeft.setZeroPowerBehavior(behavior);
//         frontRight.setZeroPowerBehavior(behavior);
//         backLeft.setZeroPowerBehavior(behavior);
//         backRight.setZeroPowerBehavior(behavior);
//         bumperIntake.setZeroPowerBehavior(behavior);
//         // processor.setZeroPowerBehavior(behavior);
//         launcherMotor1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//         launcherMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//     }
// 
//     private void updateTelemetry() {
//         telemetry.addData("--- Drive Status ---", "");
//         telemetry.addData("Mode", yIsActive ? "DISTANCE HOLDING / ROTATING" : "MANUAL DRIVE");
//         if (!yIsActive) {
//             telemetry.addData("Speed Mode", "%.2fx", speedMultiplier);
//         }
// 
//         telemetry.addData("--- Subsystems (G1) ---", "");
//         telemetry.addData("Intake Power", "%.2f (A/B)", bumperIntake.getPower());
//         // telemetry.addData("Processor Power", "%.2f (LT)", processor.getPower());
//         telemetry.addData("Launcher Power", "%.2f (RT)", launcherMotor1.getPower());
//         telemetry.update();
//     }
// }
