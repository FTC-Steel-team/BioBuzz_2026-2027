package org.firstinspires.ftc.teamcode.production;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;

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
        front_left_drive = hardwareMap.get(DcMotorEx.class, "front_left_drive");
        front_right_drive = hardwareMap.get(DcMotorEx.class, "front_right_drive");
        back_left_drive = hardwareMap.get(DcMotorEx.class, "back_left_drive");
        back_right_drive = hardwareMap.get(DcMotorEx.class, "back_right_drive");
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        // PedroPathing setup
        follower = Constants.create(hardwareMap);


    }

    @Override
    public void loop(){

    }

}
