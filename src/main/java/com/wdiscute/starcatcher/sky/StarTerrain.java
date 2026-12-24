package com.wdiscute.starcatcher.sky;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

public class StarTerrain
{
    //points in the sky being checked, by star, line or constellation
    public static Map<Object, Point> points = new HashMap<>();

    public static class Point
    {
        public Vector3f dir;
        public float distance;
        public boolean blocked;
        public int fade;
        public int fadeO;
        public int cooldown;
        public long lastUsedMS;
    }

    //0 when there's terrain further away than the star, 1 when there isn't
    public static float getVisibility(Object key, Vector3f dir, float distance, float partialTick)
    {
        Point point = points.get(key);

        //new points start already faded
        if (point == null)
        {
            point = new Point();
            point.blocked = isBlocked(dir, distance);
            if (!point.blocked)
                point.fade = StarSkyEntity.FADE_TICKS;
            point.fadeO = point.fade;
            point.cooldown = 1 + Utils.r.nextInt(SCConfig.STAR_TERRAIN_CHECK_DELAY.get());
            points.put(key, point);
        }

        point.dir = dir;
        point.distance = distance;
        point.lastUsedMS = System.currentTimeMillis();

        return Mth.lerp(partialTick, point.fadeO, point.fade) / StarSkyEntity.FADE_TICKS;
    }

    public static void tick()
    {
        //remove points that stopped rendering
        points.values().removeIf(o -> System.currentTimeMillis() - o.lastUsedMS > 1000);

        for (Point point : points.values())
        {
            //check for terrain
            point.cooldown--;
            if (point.cooldown <= 0)
            {
                point.blocked = isBlocked(point.dir, point.distance);
                point.cooldown = SCConfig.STAR_TERRAIN_CHECK_DELAY.get();
            }

            //fade in and out
            point.fadeO = point.fade;
            if (!point.blocked && point.fade < StarSkyEntity.FADE_TICKS)
                point.fade++;
            if (point.blocked && point.fade > 0)
                point.fade--;
        }
    }

    //terrain between the star and the render distance
    private static boolean isBlocked(Vector3f dir, float distance)
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        if (mc.player == null) return false;

        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        double end = mc.options.getEffectiveRenderDistance() * 16;

        //stop at the build height
        if (dir.y > 0)
            end = Math.min(end, (mc.level.getMaxBuildHeight() - cam.y) / dir.y);
        if (end <= distance) return false;

        Vec3 look = new Vec3(dir);
        return mc.level.clip(new ClipContext(cam.add(look.scale(distance)), cam.add(look.scale(end)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player))
                .getType() != HitResult.Type.MISS;
    }
}
