package com.wdiscute.starcatcher.sky;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.IrisCompat;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataEntries;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.utils.Utils;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StarSkyRenderer extends EntityRenderer<StarSkyEntity>
{
    public static final ResourceLocation WHITE = Starcatcher.rl("textures/sky/white.png");
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucent(WHITE);

    //I, wd, wrote 100% of this class.
    //I suddenly decided I actually love writing complex render math and make a bunch of single use psf variables

    //everything is drawn this far from the camera, sizes below are in blocks at this distance
    //and shrink with it when the render distance is too short (so fog doesn't eat the stars)
    public static final float DISTANCE = 96;
    public static final float STAR_RADIUS = 0.25f;
    public static final float LINE_HALF_WIDTH = 0.03f;
    public static final float LINE_GAP = 0.2f;
    public static final float TEXT_SCALE = 0.022f;

    public static final float UNCAUGHT_ALPHA = 0.25f;
    public static final float CAUGHT_NOT_SCOPING_ALPHA = 0.5f;
    public static final float UNCAUGHT_SIZE = 0.7f;
    public static final float LINE_ALPHA = 0.6f;
    public static final float LINE_FAINT_ALPHA = 0.15f;

    //shader packs dim translucent entities a lot, so stars and lines get their alpha multiplied
    public static final float SHADER_BRIGHTNESS = 4f;

    //fish of the day star, bigger and bright gold with a square ring pulsing out of it
    public static final float FISH_OF_THE_DAY_SIZE = 1.8f;
    public static final int FISH_OF_THE_DAY_COLOR = 0xFFD23F;
    public static final long RING_PERIOD_MS = 1600;
    public static final float RING_MAX_SIZE = 4f;
    public static final float RING_HALF_WIDTH = 0.04f;
    public static final float RING_ALPHA = 0.8f;

    //degrees from the crosshair a star can be to show its name
    public static final float PICK_ANGLE = 0.5f;
    //tooltips and labels hide below this visibility
    public static final float LABEL_MIN_VISIBILITY = 0.5f;

    public static class Star
    {
        public ResourceLocation fish;
        public FishProperties fp;
        public StarData data;
        public Vector3f dir;
        public Vector3f pos;
        public float visibility;
        public float radius;
        public boolean caught;
        public boolean fishOfTheDay;
    }

    public StarSkyRenderer(EntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    public boolean shouldRender(StarSkyEntity entity, Frustum frustum, double camX, double camY, double camZ)
    {
        return true;
    }

    @Override
    public void render(StarSkyEntity entity, float entityYaw, float partialTick, PoseStack ps, MultiBufferSource buffers, int packedLight)
    {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null) return;

        //skip the shadow pass of shader packs
        if (IrisCompat.isLoaded() && IrisCompat.isRenderingShadowPass()) return;

        //spyglass fade, night and rain
        float skyAlpha = entity.getFade(partialTick)
                * Math.min(1, level.getStarBrightness(partialTick) * 2)
                * (1 - level.getRainLevel(partialTick));
        if (skyAlpha < 0.01f) return;

        float distance = Math.min(DISTANCE, mc.options.getEffectiveRenderDistance() * 16 * 0.7f);
        float scale = distance / DISTANCE;
        float timeOfDay = smoothTimeOfDay(level, partialTick);
        int moonPhase = level.getMoonPhase();
        Map<ResourceLocation, FishCaughtCounter> fishesCaught = FishingGuideAttachment.getFishesCaught(player);
        Registry<FishProperties> registry = FishApi.getRegistry(level);
        Map<ResourceKey<FishProperties>, StarData> dataMap = registry.getDataMap(SCDataMaps.STAR);
        ResourceLocation fishOfTheDay = FishOfTheDay.getClientFish();

        //gather the stars of tonight
        List<Star> stars = new ArrayList<>();
        Map<ResourceLocation, Star> starsByFish = new HashMap<>();
        Set<ResourceLocation> incomplete = new HashSet<>();
        for (Map.Entry<ResourceKey<FishProperties>, StarData> entry : dataMap.entrySet())
        {
            ResourceLocation fish = entry.getKey().location();
            StarData data = entry.getValue();
            boolean caught = fishesCaught.containsKey(fish);

            //a constellation is complete when every one of its fish is caught
            if (!caught && data.constellation().isPresent())
                incomplete.add(data.constellation().get());

            if (!data.showsOnMoonPhase(moonPhase)) continue;

            Star star = new Star();
            star.fish = fish;
            star.fp = registry.get(entry.getKey());
            star.data = data;
            star.dir = StarSky.toWorld(data.angle(), data.height(), timeOfDay);
            star.pos = new Vector3f(star.dir).mul(distance);
            star.visibility = StarSky.horizonFade(star.dir) * skyAlpha;
            if (star.visibility > 0)
                star.visibility *= StarTerrain.getVisibility(fish, star.dir, distance, partialTick);
            star.fishOfTheDay = fish.equals(fishOfTheDay);
            star.radius = STAR_RADIUS * scale * data.size() * (star.fishOfTheDay ? FISH_OF_THE_DAY_SIZE : caught ? 1 : UNCAUGHT_SIZE);
            star.caught = caught;
            stars.add(star);
            starsByFish.put(fish, star);
        }

        if (stars.isEmpty()) return;

        ps.pushPose();

        //origin on the camera
        Camera camera = entityRenderDispatcher.camera;
        Vec3 cam = camera.getPosition();
        ps.translate(
                cam.x - Mth.lerp(partialTick, entity.xOld, entity.getX()),
                cam.y - Mth.lerp(partialTick, entity.yOld, entity.getY()),
                cam.z - Mth.lerp(partialTick, entity.zOld, entity.getZ()));

        PoseStack.Pose pose = ps.last();
        VertexConsumer vc = buffers.getBuffer(RENDER_TYPE);

        //brighter with shaders on
        float brightness = IrisCompat.isLoaded() && IrisCompat.isShaderPackInUse() ? SHADER_BRIGHTNESS : 1;

        //lines
        for (Utils.Duo<ResourceLocation, ResourceLocation> line : SCDataEntries.CONSTELLATION_LINES.get())
        {
            Star a = starsByFish.get(line.first());
            Star b = starsByFish.get(line.second());
            if (a == null || b == null) continue;

            //hides with its stars or with the middle of the line
            float visibility = Math.min(a.visibility, b.visibility);
            if (visibility > 0)
                visibility *= StarTerrain.getVisibility(line, new Vector3f(a.dir).add(b.dir).normalize(), distance, partialTick);

            float alpha = Math.min(1, visibility * (a.caught && b.caught ? LINE_ALPHA : LINE_FAINT_ALPHA) * brightness);
            if (alpha < 0.01f) continue;

            line(vc, pose, a, b, LINE_GAP * scale, LINE_HALF_WIDTH * scale, FastColor.ARGB32.color((int) (alpha * 255), 0xFFFFFF));
        }

        //stars, caught ones are dimmer while not scoping
        Vector3f left = camera.getLeftVector();
        Vector3f up = camera.getUpVector();
        float caughtAlpha = player.isScoping() ? 1 : CAUGHT_NOT_SCOPING_ALPHA;
        for (Star star : stars)
        {
            //fish of the day is always fully bright, caught or not
            if (star.fishOfTheDay)
            {
                if (star.visibility < 0.01f) continue;

                float starAlpha = Math.min(1, star.visibility * brightness);
                quad(vc, pose, star.pos, left, up, star.radius, FastColor.ARGB32.color((int) (starAlpha * 255), FISH_OF_THE_DAY_COLOR));

                //ring grows from the star outwards while fading
                float t = (Util.getMillis() % RING_PERIOD_MS) / (float) RING_PERIOD_MS;
                float ringAlpha = Math.min(1, star.visibility * RING_ALPHA * (1 - t) * brightness);
                float ringRadius = star.radius * (1 + t * (RING_MAX_SIZE - 1));
                if (ringAlpha >= 0.01f)
                    squareRing(vc, pose, star.pos, left, up, ringRadius, RING_HALF_WIDTH * scale,
                            FastColor.ARGB32.color((int) (ringAlpha * 255), FISH_OF_THE_DAY_COLOR));
                continue;
            }

            float alpha = Math.min(1, star.visibility * (star.caught ? caughtAlpha : UNCAUGHT_ALPHA) * brightness);
            if (alpha < 0.01f) continue;

            quad(vc, pose, star.pos, left, up, star.radius, FastColor.ARGB32.color((int) (alpha * 255), star.data.color()));
        }

        Font font = getFont();

        //fish of the star closest to the crosshair, shown by StarInfoLayer while scoping
        if (player.isScoping())
        {
            Star picked = pickStar(stars, new Vector3f(camera.getLookVector()));
            if (picked != null && picked.fp != null && !blocked(level, player, cam, picked.dir, distance))
                StarInfoLayer.show(picked.fp, picked.fish, picked.data.constellation().filter(o -> !incomplete.contains(o)));

            //names of completed constellations, in the middle of their stars
            Map<ResourceLocation, Vector3f> centers = new HashMap<>();
            for (Star star : stars)
            {
                if (star.data.constellation().isEmpty()) continue;
                if (incomplete.contains(star.data.constellation().get())) continue;
                centers.computeIfAbsent(star.data.constellation().get(), o -> new Vector3f()).add(star.dir);
            }

            for (Map.Entry<ResourceLocation, Vector3f> entry : centers.entrySet())
            {
                Vector3f dir = entry.getValue().normalize();
                float visibility = StarSky.horizonFade(dir) * skyAlpha;
                if (visibility > 0)
                    visibility *= StarTerrain.getVisibility(entry.getKey().withPrefix("constellation/"), dir, distance, partialTick);
                Component name = Component.translatable(entry.getKey().toLanguageKey("constellation"));
                text(ps, font, buffers, name, new Vector3f(dir).mul(distance), scale, visibility);
            }
        }

        ps.popPose();
    }

    //vanilla's getTimeOfDay ignores partialTick, so the sky only moves once per tick and looks jerky through the spyglass
    //this lerps between this tick's and the next tick's angle instead
    public static float smoothTimeOfDay(ClientLevel level, float partialTick)
    {
        long dayTime = level.getDayTime();

        //time is frozen, nothing to lerp
        if (!level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) return level.dimensionType().timeOfDay(dayTime);

        //day speed, negative is vanilla speed
        float speed = level.getDayTimePerTick();
        if (speed < 0)
            speed = 1;

        float ticks = level.getDayTimeFraction() + speed * partialTick;
        dayTime += (long) ticks;

        float now = level.dimensionType().timeOfDay(dayTime);
        float next = level.dimensionType().timeOfDay(dayTime + 1);

        //wraps from 1 back to 0 at noon
        if (next < now) next += 1;

        return Mth.frac(Mth.lerp(Mth.frac(ticks), now, next));
    }

    private static Star pickStar(List<Star> stars, Vector3f look)
    {
        Star picked = null;
        float best = PICK_ANGLE * Mth.DEG_TO_RAD;
        for (Star star : stars)
        {
            if (star.visibility < LABEL_MIN_VISIBILITY) continue;

            float angle = star.dir.angle(look);
            if (angle < best)
            {
                best = angle;
                picked = star;
            }
        }
        return picked;
    }

    //terrain between the camera and the star
    private static boolean blocked(ClientLevel level, LocalPlayer player, Vec3 cam, Vector3f dir, float distance)
    {
        Vec3 end = cam.add(dir.x * distance, dir.y * distance, dir.z * distance);
        return level.clip(new ClipContext(cam, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player))
                .getType() != HitResult.Type.MISS;
    }

    //camera facing text centered on pos
    private void text(PoseStack ps, Font font, MultiBufferSource buffers, Component text, Vector3f pos, float scale, float visibility)
    {
        if (visibility < LABEL_MIN_VISIBILITY) return;

        ps.pushPose();
        ps.translate(pos.x, pos.y, pos.z);
        ps.mulPose(entityRenderDispatcher.cameraOrientation());
        ps.scale(TEXT_SCALE * scale, -TEXT_SCALE * scale, TEXT_SCALE * scale);

        float textX = -font.width(text) / 2f;
        int color = FastColor.ARGB32.color((int) (visibility * 255), 0xFFFFFF);
        font.drawInBatch(text, textX, -font.lineHeight / 2f, color, false, ps.last().pose(), buffers,
                Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);

        ps.popPose();
    }

    //square facing the camera
    private static void quad(VertexConsumer vc, PoseStack.Pose pose, Vector3f pos, Vector3f left, Vector3f up, float radius, int color)
    {
        float lx = left.x * radius;
        float ly = left.y * radius;
        float lz = left.z * radius;
        float ux = up.x * radius;
        float uy = up.y * radius;
        float uz = up.z * radius;

        vertex(vc, pose, pos.x - lx - ux, pos.y - ly - uy, pos.z - lz - uz, 0, 0, color);
        vertex(vc, pose, pos.x + lx - ux, pos.y + ly - uy, pos.z + lz - uz, 1, 0, color);
        vertex(vc, pose, pos.x + lx + ux, pos.y + ly + uy, pos.z + lz + uz, 1, 1, color);
        vertex(vc, pose, pos.x - lx + ux, pos.y - ly + uy, pos.z - lz + uz, 0, 1, color);
    }

    //square outline facing the camera, radius is the middle of the outline
    private static void squareRing(VertexConsumer vc, PoseStack.Pose pose, Vector3f pos, Vector3f left, Vector3f up, float radius, float halfWidth, int color)
    {
        float in = radius - halfWidth;
        float out = radius + halfWidth;

        //top and bottom bars cover the corners, sides fit between them
        rect(vc, pose, pos, left, up, -out, in, out, out, color);
        rect(vc, pose, pos, left, up, -out, -out, out, -in, color);
        rect(vc, pose, pos, left, up, -out, -in, -in, in, color);
        rect(vc, pose, pos, left, up, in, -in, out, in, color);
    }

    //rectangle facing the camera, x along left and y along up, relative to pos
    private static void rect(VertexConsumer vc, PoseStack.Pose pose, Vector3f pos, Vector3f left, Vector3f up, float x0, float y0, float x1, float y1, int color)
    {
        vertex(vc, pose, pos.x + left.x * x0 + up.x * y0, pos.y + left.y * x0 + up.y * y0, pos.z + left.z * x0 + up.z * y0, 0, 0, color);
        vertex(vc, pose, pos.x + left.x * x1 + up.x * y0, pos.y + left.y * x1 + up.y * y0, pos.z + left.z * x1 + up.z * y0, 1, 0, color);
        vertex(vc, pose, pos.x + left.x * x1 + up.x * y1, pos.y + left.y * x1 + up.y * y1, pos.z + left.z * x1 + up.z * y1, 1, 1, color);
        vertex(vc, pose, pos.x + left.x * x0 + up.x * y1, pos.y + left.y * x0 + up.y * y1, pos.z + left.z * x0 + up.z * y1, 0, 1, color);
    }

    //thin strip facing the camera from star a to star b, stopping short of both stars
    private static void line(VertexConsumer vc, PoseStack.Pose pose, Star a, Star b, float gap, float halfWidth, int color)
    {
        Vector3f d = new Vector3f(b.pos).sub(a.pos);
        float length = d.length();
        float startCut = a.radius + gap;
        float endCut = b.radius + gap;
        if (length <= startCut + endCut) return;
        d.div(length);

        Vector3f start = new Vector3f(d).mul(startCut).add(a.pos);
        Vector3f end = new Vector3f(d).mul(-endCut).add(b.pos);

        //the camera is the origin, so the middle of the line is also the view direction
        Vector3f side = new Vector3f(d).cross(new Vector3f(start).add(end));
        if (side.lengthSquared() < 1e-8f) return;
        side.normalize().mul(halfWidth);

        vertex(vc, pose, start.x - side.x, start.y - side.y, start.z - side.z, 0, 0, color);
        vertex(vc, pose, start.x + side.x, start.y + side.y, start.z + side.z, 1, 0, color);
        vertex(vc, pose, end.x + side.x, end.y + side.y, end.z + side.z, 1, 1, color);
        vertex(vc, pose, end.x - side.x, end.y - side.y, end.z - side.z, 0, 1, color);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color)
    {
        vc.addVertex(pose, x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0, 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(StarSkyEntity entity)
    {
        return WHITE;
    }
}
