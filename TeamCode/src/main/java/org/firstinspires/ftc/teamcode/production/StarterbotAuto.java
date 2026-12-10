package org.firstinspires.ftc.teamcode.production;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.StarterBotPaths;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@TeleOp(name = "StarterBot Auto", group = "StarterBot")
public class StarterbotAuto extends OpMode {

    // Hardware mapping variables
    DcMotorEx front_left_drive;
    DcMotorEx front_right_drive;
    DcMotorEx back_left_drive;
    DcMotorEx back_right_drive;
    GoBildaPinpointDriver pinpoint;

    // PedroPathing variables
    Follower follower;

    @Override
    public void init(){

        // Hardware mapping
        front_left_drive = hardwareMap.get(DcMotorEx.class, "left_front_drive");
        front_right_drive = hardwareMap.get(DcMotorEx.class, "right_front_drive");
        back_left_drive = hardwareMap.get(DcMotorEx.class, "left_back_drive");
        back_right_drive = hardwareMap.get(DcMotorEx.class, "right_back_drive");
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        // PedroPathing setup
        follower = Constants.create(hardwareMap);
        follower.setPose(StarterBotPaths.red_box);

        // Resetting PinPoint direction
        pinpoint.resetPosAndIMU();

    }

    @Override
    public void start(){
        schedule(follow(follower, StarterBotPaths.redgoal_to_redbox()));
    }


    @Override
    public void loop(){
        follower.update();
        Scheduler.execute();
    }

    @Override
    public void stop(){
        front_left_drive.setVelocity(0.00);
        front_right_drive.setVelocity(0.00);
        back_left_drive.setVelocity(0.00);
        back_right_drive.setVelocity(0.00);

    }

}
