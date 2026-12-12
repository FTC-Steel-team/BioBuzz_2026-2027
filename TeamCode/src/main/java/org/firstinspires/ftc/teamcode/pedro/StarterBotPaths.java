package org.firstinspires.ftc.teamcode.pedro;

// This class is essentially a collection of all of our starter bot paths
// They will be created here, and they can be retrieved through the class

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class StarterBotPaths {

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(57, 9, 0);
    public static final Pose path1 = poseFactory.of(15, 90, 0);
    public static final Pose path1Control1 = poseFactory.of(28, 25, 0);

    public static Path path1() {
        return Paths.curve(start, path1Control1, path1).constant(path1);
    }
}
