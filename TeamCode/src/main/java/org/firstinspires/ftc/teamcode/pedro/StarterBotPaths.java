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

    public static final Pose red_goal = poseFactory.of(56, 10, 90);
    public static final Pose red_box = poseFactory.of(15.0025, 91, 270);
    public static final Pose redgoal_redbox_control1 = poseFactory.of(17, 35, 0);

    public static Path redgoal_to_redbox() {
        return Paths.curve(red_goal, redgoal_redbox_control1, red_box).constant(redgoal_redbox_control1);
    }
}
