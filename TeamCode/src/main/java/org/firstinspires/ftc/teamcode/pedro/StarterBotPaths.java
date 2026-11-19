package org.firstinspires.ftc.teamcode.pedro;

// This class is essentially a collection of all of our starter bot paths
// They will be created here, and they can be retrieved through the class

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class StarterBotPaths {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 10, 90);
    private final Pose path1 = poseFactory.of(15.0025, 91, 270);
    private final Pose path1Control1 = poseFactory.of(17, 35, 0);

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).constant(path1);
    }
}
