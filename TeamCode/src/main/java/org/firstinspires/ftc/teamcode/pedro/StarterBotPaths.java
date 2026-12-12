package org.firstinspires.ftc.teamcode.pedro;

// This class is essentially a collection of all of our starter bot paths
// They will be created here, and they can be retrieved through the class

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;

public class StarterBotPaths {

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(56, 9, 270);
    public static final Pose path1 = poseFactory.of(15, 90, 270);
    public static final Pose path1Control1 = poseFactory.of(28, 25, 0);

    public static Path path1() {
        return Paths.curve(start, path1Control1, path1).constant(path1);
    }

    ////===========================================NEW THING=======================================


    private final Pose point1 = poseFactory.of(33, 9, 180);
    private final Pose point1Control1 = poseFactory.of(45, 41, 0);
    private final Pose point1Segment1Heading = poseFactory.of(33, 9, 90);
    private final Pose point1Segment2Start = poseFactory.of(33, 9, 90);
    private final Pose point1Segment2End = poseFactory.of(33, 9, 180);
    private final Pose point1Segment3Heading = poseFactory.of(33, 9, 180);
    private final Pose point2 = poseFactory.of(9, 9, 180);
    private final Pose point3 = poseFactory.of(56, 9, 90);
    private final Pose point3Control1 = poseFactory.of(40, 53, 0);
    private final Pose point3Segment1Heading = poseFactory.of(56, 9, 180);
    private final Pose point3Segment2Start = poseFactory.of(56, 9, 180);
    private final Pose point3Segment2End = poseFactory.of(56, 9, 90);
    private final Pose point3Segment3Heading = poseFactory.of(56, 9, 90);
    private final Pose point4 = poseFactory.of(10, 96, 90);
    private final Pose point4Control1 = poseFactory.of(14.8247, 34.0333, 0);

    public Path path2ElectricBoogaloo() {
        return Paths.curve(start, point1Control1, point1).heading(Interpolator.piecewise().until(0.2538, Interpolator.constant(point1Segment1Heading)).until(0.75, Interpolator.linear(point1Segment2Start, point1Segment2End)).until(1, Interpolator.constant(point1Segment3Heading)));
    }

    public Path path2() {
        return Paths.line(point1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3).heading(Interpolator.piecewise().until(0.5, Interpolator.constant(point3Segment1Heading)).until(0.8908, Interpolator.linear(point3Segment2Start, point3Segment2End)).until(1, Interpolator.constant(point3Segment3Heading)));
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4).constant(point4);
    }

}
