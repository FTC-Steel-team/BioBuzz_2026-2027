package org.firstinspires.ftc.teamcode.production;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.StarterBotPaths;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@Autonomous(name = "StarterBot Auto", group = "StarterBot")
public class StarterbotAuto extends OpMode {

    // Hardware mapping variables
    DcMotorEx front_left_drive;
    DcMotorEx front_right_drive;
    DcMotorEx back_left_drive;
    DcMotorEx back_right_drive;
    DcMotorEx launcher;
    GoBildaPinpointDriver pinpoint;
    CRServo windmill;
    private ElapsedTime launchTimer;

    // Setting the values for the launcher's target and minimum velocities
    final double  MIN_VEL = 1200.00;
    final double TARGET_VEL = 1250.00;


    // PedroPathing variables
    Follower follower;

    // Creating the enum for the auto
    private enum AutonomousState{
        LAUNCH, // For when the robot launches at the beginning
        PATH, // For when the robot follows the path
        PARK // For when the robot is done with the launching and the path
    }

    private AutonomousState Autonomousstate;

    @Override
    public void init(){

        // Hardware mapping
        front_left_drive = hardwareMap.get(DcMotorEx.class, "left_front_drive");
        front_right_drive = hardwareMap.get(DcMotorEx.class, "right_front_drive");
        back_left_drive = hardwareMap.get(DcMotorEx.class, "left_back_drive");
        back_right_drive = hardwareMap.get(DcMotorEx.class, "right_back_drive");
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmill = hardwareMap.get(CRServo.class, "windmillServo");

        windmill.setDirection(DcMotorSimple.Direction.REVERSE);

        // PedroPathing setup
        follower = Constants.create(hardwareMap);
        follower.setPose(StarterBotPaths.start);

        // Setting up the state of the robot
        Autonomousstate = AutonomousState.LAUNCH;

        // Setting up the timer
        launchTimer = new ElapsedTime();

    }


    @Override
    public void loop(){
        switch(Autonomousstate){
            case LAUNCH:
                if (launcher.getVelocity() < MIN_VEL){
                    launcher.setVelocity(TARGET_VEL);
                    launchTimer.reset();
                } else if(launcher.getVelocity() >= MIN_VEL){
                    windmill.setPower(1.00);
                }

                if(launchTimer.seconds() >= 10){
                    launcher.setVelocity(0.00);
                    windmill.setPower(0.00);
                    schedule(follow(follower, StarterBotPaths.path1()));
                    Autonomousstate = AutonomousState.PATH;
                }
                break;

            case PATH:


                follower.update();
                Scheduler.execute();
                if(!follower.isBusy()){
                    Autonomousstate = AutonomousState.PARK;
                }

                break;

            case PARK:
                front_left_drive.setVelocity(0.00);
                front_right_drive.setVelocity(0.00);
                back_left_drive.setVelocity(0.00);
                back_right_drive.setVelocity(0.00);
                windmill.setPower(0);
                launcher.setVelocity(0.00);

                break;
        }
    }

    @Override
    public void stop(){
        front_left_drive.setVelocity(0.00);
        front_right_drive.setVelocity(0.00);
        back_left_drive.setVelocity(0.00);
        back_right_drive.setVelocity(0.00);
        windmill.setPower(0);
        launcher.setVelocity(0.00);

    }

}
