package org.firstinspires.ftc.teamcode.production;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.driveclasses.MecanumDrive;

@Autonomous(name = "StarterBot Auto Backup", group = "StarterBot")
public class BackupAuto extends OpMode {

    // Hardware mapping variables
    DcMotorEx front_left_drive;
    DcMotorEx front_right_drive;
    DcMotorEx back_left_drive;
    DcMotorEx back_right_drive;
    DcMotorEx launcher;
    GoBildaPinpointDriver pinpoint;
    CRServo windmill;

    private MecanumDrive mecanumDrive;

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

        front_right_drive.setDirection(DcMotorSimple.Direction.REVERSE);
        back_right_drive.setDirection(DcMotorSimple.Direction.REVERSE);
        // Resetting PinPoint direction
        pinpoint.resetPosAndIMU();

        mecanumDrive = new MecanumDrive(front_right_drive,front_left_drive, back_right_drive, back_left_drive);

    }


    @Override
    public void loop(){
        mecanumDrive.drive(0.5,0,0);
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
