package com.wdiscute.starcatcher.sky;

import com.wdiscute.starcatcher.registry.SCDataEntries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class StarSky
{
    public static boolean hasConstellations(Level level)
    {
        return SCDataEntries.DIMENSION_TAGS.get().stream()
                .anyMatch(o -> o.second().equals("constellations") && o.first().equals(level.dimension().identifier()));
    }

    //star frame position (degrees) to a unit vector in the sky frame
    public static Vector3f toSkyFrame(float angle, float height)
    {
        float a = angle * Mth.DEG_TO_RAD;
        float h = height * Mth.DEG_TO_RAD;
        return new Vector3f(Mth.sin(h), Mth.cos(h) * Mth.cos(a), Mth.cos(h) * Mth.sin(a));
    }

    //sky frame unit vector to a world direction at this time of day
    public static Vector3f toWorld(Vector3f sky, float timeOfDay)
    {
        float t = timeOfDay * Mth.TWO_PI;
        float cos = (float) Math.cos(t);
        float sin = (float) Math.sin(t);

        //rotate around X
        float x = sky.x;
        float y = sky.y * cos - sky.z * sin;
        float z = sky.y * sin + sky.z * cos;

        //rotate -90 around Y
        return new Vector3f(-z, y, x);
    }

    public static Vector3f toWorld(float angle, float height, float timeOfDay)
    {
        return toWorld(toSkyFrame(angle, height), timeOfDay);
    }

    //sky frame unit vector to a star frame position, x = angle and y = height
    public static Vec2 fromSkyFrame(double x, double y, double z)
    {
        float height = (float) Math.toDegrees(Math.asin(Math.clamp(x, -1, 1)));
        float angle = (float) Math.toDegrees(Math.atan2(z, y));
        if (angle < 0) angle += 360;

        return new Vec2(angle, height);
    }

    //world direction at this time of day to a star frame position, x = angle and y = height
    public static Vec2 fromWorld(Vec3 dir, float timeOfDay)
    {
        Vec3 n = dir.normalize();

        //undo the -90 around Y
        double x = n.z;
        double y = n.y;
        double z = -n.x;

        //undo the rotation around X
        double t = timeOfDay * Mth.TWO_PI;
        double skyY = y * Math.cos(t) + z * Math.sin(t);
        double skyZ = -y * Math.sin(t) + z * Math.cos(t);

        return fromSkyFrame(x, skyY, skyZ);
    }

    //fully visible from 45 degrees above the horizon up, fades to nothing at the horizon
    public static float horizonFade(Vector3f worldDir)
    {
        float altitude = (float) Math.toDegrees(Math.asin(Math.clamp(worldDir.y, -1, 1)));
        return Math.clamp(altitude / 45f, 0, 1);
    }
}
