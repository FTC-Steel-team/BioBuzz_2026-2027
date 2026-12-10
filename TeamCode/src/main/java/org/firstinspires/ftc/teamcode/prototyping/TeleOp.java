package org.firstinspires.ftc.teamcode.prototyping;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.firstinspires.ftc.teamcode.driveclasses.FieldCentricDrive;
import org.firstinspires.ftc.teamcode.driveclasses.MecanumDrive;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name = "TeleOp")
public class TeleOp extends OpMode {
    //Dictates weather the system uses a blocker servo or dual feeders
    // Temp
    static final boolean USE_BLOCKER = false;
    static final double SLOW_MODE = 0.4;
    static final double INTAKE_POWER = 1.0;
    static final double FEEDER_POWER = 1.0;
    static final double LAUNCH_VELOCITY = 1125;
    static final double CLOSE_VELOCITY = 900;
    static final double VELOCITY_TOLERANCE = 50;
    static final double BLOCKER_CLOSED = 0.0;
    static final double BLOCKER_OPEN = 0.5;
    static final double FEED_TIME_SECONDS = 0.4;
    static final int MAX_QUEUED_SHOTS = 3;

    enum LaunchState {IDLE, SPIN_UP, FEEDING}

    DcMotor leftFront, rightFront, leftBack, rightBack, leftIntake, rightIntake;

    private MecanumDrive mecanum;
    private FieldCentricDrive fieldCentric;
    private MecanumDrive driveTrain;

    DcMotorEx leftFlywheel, rightFlywheel;
    CRServo leftFeeder, rightFeeder;
    Servo blocker;
    GoBildaPinpointDriver pinpoint;
    double targetVelocity = 0;
    LaunchState launchState = LaunchState.IDLE;
    int shotsQueued = 0;
    ElapsedTime feedTimer = new ElapsedTime();

    @Override
    public void init() {
        leftFront = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFront = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBack = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBack = hardwareMap.get(DcMotor.class, "right_back_drive");
        leftIntake = hardwareMap.get(DcMotor.class, "left_intake");
        rightIntake = hardwareMap.get(DcMotor.class, "right_intake");
        leftFlywheel = hardwareMap.get(DcMotorEx.class, "left_flywheel");
        rightFlywheel = hardwareMap.get(DcMotorEx.class, "right_flywheel");
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");


        if (USE_BLOCKER) {
            blocker = hardwareMap.get(Servo.class, "blocker");
        } else {
            leftFeeder = hardwareMap.get(CRServo.class, "left_feeder");
            rightFeeder = hardwareMap.get(CRServo.class, "right_feeder");
            leftFeeder.setDirection(DcMotorSimple.Direction.REVERSE);
        }
        leftFront.setDirection(DcMotorSimple.Direction.FORWARD);
        rightFront.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBack.setDirection(DcMotorSimple.Direction.REVERSE);
        rightBack.setDirection(DcMotorSimple.Direction.FORWARD);
        rightIntake.setDirection(DcMotorSimple.Direction.REVERSE);
        rightFlywheel.setDirection(DcMotorSimple.Direction.REVERSE);

        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        leftFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        pinpoint.setOffsets(0, -139.7, DistanceUnit.MM);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.resetPosAndIMU();

        mecanum = new MecanumDrive(rightFront, leftFront, rightBack, leftBack);
        fieldCentric = new FieldCentricDrive(rightFront, leftFront, rightBack, leftBack, pinpoint);
        driveTrain = fieldCentric;

        feed(false);

        telemetry.addData("Status", "Initialized");
    }

    @Override
    public void loop() {

        // Drive Class
        driveTrain.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        // Drive train mode switching
        if (gamepad1.dpad_right){
            driveTrain = mecanum;
        } else if (gamepad1.dpad_left) {
            pinpoint.resetPosAndIMU();
            driveTrain = fieldCentric;
        }

        // reset position on right stick press
        if (gamepad1.right_stick_button) {
            // I know this line of code is ugly, but I didn't want to pull data from the pinpoint every frame
            // (yes I know that && probably culls uneccassary statements but this is more clear)
            if (
                    pinpoint.getVelX(DistanceUnit.CM) < 0.2 &&
                    pinpoint.getVelY(DistanceUnit.CM) < 0.2 &&
                    pinpoint.getHeadingVelocity(UnnormalizedAngleUnit.DEGREES) < 5
            ) { // if the robot is oving it'|| throw off the position mesurements
                pinpoint.resetPosAndIMU();
            }
        }

        // stores the speed at which to intake
        double intake = (gamepad2.right_trigger - gamepad2.left_trigger) * INTAKE_POWER;

        // uses the previous power to set the acctual motor speed
        leftIntake.setPower(intake);
        rightIntake.setPower(intake);

        // sets the value of the launchers target velocity (potential conflict here, close velocity overides far velocity)
        if (gamepad2.y) targetVelocity = LAUNCH_VELOCITY;
        if (gamepad2.x) targetVelocity = CLOSE_VELOCITY;
        // Completely stops the launchers
        if (gamepad2.b) {
            targetVelocity = 0;
            shotsQueued = 0;
        }
        // adds shots to the queue, so that when launching, it can fire mutiple in automatic sucessions
        if (gamepad2.rightBumperWasPressed() && shotsQueued < MAX_QUEUED_SHOTS) shotsQueued++;

        // Temp, launcher controls should be moved to a seperate class
        // feeds and launches from the flywheels (We should probabbly turn our laucher into it's own class)
        launch();
        // sets the flywheel velocities
        leftFlywheel.setVelocity(targetVelocity);
        rightFlywheel.setVelocity(targetVelocity);

        //localization
        pinpoint.update();
        Pose2D pos = pinpoint.getPosition();

        //Telemetry
        telemetry.addData("X (in)", "%.1f", pos.getX(DistanceUnit.INCH));
        telemetry.addData("Y (in)", "%.1f", pos.getY(DistanceUnit.INCH));
        telemetry.addData("Heading (deg)", "%.1f", pos.getHeading(AngleUnit.DEGREES));
        telemetry.addData("Launch state", launchState);
        telemetry.addData("Shots queued", shotsQueued);
        telemetry.addData("Target velocity", targetVelocity);
        telemetry.addData("Left flywheel", leftFlywheel.getVelocity());
        telemetry.addData("Right flywheel", rightFlywheel.getVelocity());
        telemetry.update();

    }

    @Override
    public void stop() {
        // makes sure the robot isn't moving at all when it stops
        leftFront.setPower(0);
        rightFront.setPower(0);
        leftBack.setPower(0);
        rightBack.setPower(0);
        leftIntake.setPower(0);
        rightIntake.setPower(0);
        leftFlywheel.setVelocity(0);
        rightFlywheel.setVelocity(0);
        feed(false);
    }

    void launch() {
        switch (launchState) {
            case IDLE:
                if (shotsQueued > 0) {
                    if (targetVelocity == 0) targetVelocity = LAUNCH_VELOCITY;
                    launchState = LaunchState.SPIN_UP;
                }
                break;
            case SPIN_UP:
                double minVelocity = targetVelocity - VELOCITY_TOLERANCE;
                if (shotsQueued == 0) {
                    launchState = LaunchState.IDLE;
                } else if (leftFlywheel.getVelocity() >= minVelocity && rightFlywheel.getVelocity() >= minVelocity) {
                    feed(true);
                    feedTimer.reset();
                    launchState = LaunchState.FEEDING;
                }
                break;
            case FEEDING:
                if (feedTimer.seconds() > FEED_TIME_SECONDS) {
                    feed(false);
                    shotsQueued--;
                    launchState = LaunchState.IDLE;
                }
                break;
        }
    }

    void feed(boolean on) {
        if (USE_BLOCKER) {
            blocker.setPosition(on ? BLOCKER_OPEN : BLOCKER_CLOSED);
        } else {
            leftFeeder.setPower(on ? FEEDER_POWER : 0);
            rightFeeder.setPower(on ? FEEDER_POWER : 0);
        }
    }
}











