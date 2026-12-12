package org.firstinspires.ftc.teamcode.driveclasses;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class FieldCentricDrive extends MecanumDrive{

    private final HardwareDevice imu;
    private double offsetHeading = 0.00;

    // We overload the constructors to allow this class to accept both normal IMU and Pinpoint
    public FieldCentricDrive (DcMotor rightFrontDrive, DcMotor leftFrontDrive, DcMotor rightBackDrive, DcMotor leftBackDrive, IMU imu) {
        super(rightFrontDrive, leftFrontDrive, rightBackDrive, leftBackDrive);
        this.imu = imu;
    }

    public FieldCentricDrive (DcMotor rightFrontDrive, DcMotor leftFrontDrive, DcMotor rightBackDrive, DcMotor leftBackDrive, GoBildaPinpointDriver imu) {
        super(rightFrontDrive, leftFrontDrive, rightBackDrive, leftBackDrive);
        this.imu = imu;
    }

    // This is a helper function responsible for the IMU agnostic yaw retreval
    private double getYaw(AngleUnit angleUnits){
        if (imu instanceof GoBildaPinpointDriver) {
            return ((GoBildaPinpointDriver) imu).getPosition().getHeading(angleUnits);
        } else if (imu instanceof IMU) {
            return ((IMU) imu).getRobotYawPitchRollAngles().getYaw(angleUnits);
        } else {
            throw new NullPointerException("What even happened? The IMU either hasn't been initialized, or is the worng class");
        }
    }

    public void setForward(double heading, AngleUnit angleUnits){
        if (angleUnits == AngleUnit.DEGREES) {
            offsetHeading = AngleUnit.DEGREES.toRadians(heading);
        } else {
            offsetHeading = heading;
        }
    }

    public void setForward(){
        setForward(getYaw(AngleUnit.DEGREES), AngleUnit.DEGREES);
    }

    @Override
    public void drive(double forward, double strafe, double turn){

        double robot_angle = getYaw(AngleUnit.RADIANS); // This gets the robot heading from the IMU agnostic of type

        // This section converts the inputs to a polar system (an angle and a magnitude) still relative to the robot's heading
        double theta = Math.atan2(forward, strafe);
        double r = Math.hypot(forward, strafe);

        // Adjusts the rotation element of the vector according to the robot's heading, making it relative to the field
        theta = AngleUnit.normalizeRadians(theta - robot_angle - offsetHeading); // normalized radians just makes it within a normal circle

        // Converts back to standard coordinates
        double new_forward = r * Math.sin(theta);
        double new_strafe = r * Math.cos(theta);

        // Pass those new coordinates to the drive mecanum function
        super.drive(new_forward, new_strafe, turn);
    }
}
