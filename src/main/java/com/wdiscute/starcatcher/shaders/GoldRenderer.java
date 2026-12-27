package com.wdiscute.starcatcher.shaders;

import com.mojang.blaze3d.platform.NativeImage;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TickableTexture;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.model.data.ModelData;
import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.IntStream;

public class GoldRenderer implements AutoCloseable
{
    public final Map<Identifier, GoldTextureInstance> cache = new HashMap<>();
    public final Map<Identifier, Boolean> textureExists = new HashMap<>();
    public static final GoldRenderer INSTANCE = new GoldRenderer();

    public static Identifier getTextureLoc(Identifier resourceLoc)
    {
        return Utils.rl(resourceLoc.getNamespace(), "textures/" + resourceLoc.getPath() + ".png");
    }

    //if there is a png to recolor
    public boolean hasTexture(Identifier loc)
    {
        return textureExists.computeIfAbsent(loc, o -> Minecraft.getInstance().getResourceManager().getResource(getTextureLoc(o)).isPresent());
    }

    public GoldTextureInstance getOrCreateItem(BakedQuad quad)
    {
        TextureAtlasSprite sprite = quad.materialInfo().sprite();
        Identifier loc = sprite.contents().name();
        return cache.computeIfAbsent(loc, l -> GoldTextureInstance.fromItemStack(l, quad));
    }

    public GoldTextureInstance getOrCreateEntity(Identifier loc, Function<Identifier, RenderType> renderTypeGetter)
    {
        return cache.computeIfAbsent(loc, l -> GoldTextureInstance.fromEntity(l, renderTypeGetter));
    }

    @Override
    public void close()
    {
        cache.values().forEach(GoldTextureInstance::close);
        cache.clear();
        textureExists.clear();
    }

    public static class GoldTextureInstance implements AutoCloseable
    {
        public final GoldTexture texture;
        public final RenderType renderType;
        public final Identifier id;

        public GoldTextureInstance(Identifier loc, Function<Identifier, RenderType> renderTypeGetter)
        {
            Identifier rl = Starcatcher.rl("starcatcher_gold/" + loc.getPath());
            this.id = rl;
            this.texture = getTexture(loc);
            Minecraft.getInstance().getTextureManager().register(rl, this.texture);
            this.renderType = renderTypeGetter.apply(rl);
        }



        public static GoldTextureInstance fromItemStack(Identifier loc, BakedQuad quad)
        {
            boolean translucent = quad.materialInfo().layer() == ChunkSectionLayer.TRANSLUCENT;
            return new GoldTextureInstance(loc, translucent ? RenderTypes::entityTranslucent : RenderTypes::entityCutoutCull);
        }

        public static GoldTextureInstance fromEntity(Identifier loc, Function<Identifier, RenderType> renderTypeGetter)
        {
            return new GoldTextureInstance(loc, renderTypeGetter);
        }


        //recolored texture with its .mcmeta animation
        public static GoldTexture getTexture(Identifier loc)
        {
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(getTextureLoc(loc)).orElseThrow();
            try (InputStream stream = resource.open())
            {
                NativeImage image = recolorImage(NativeImage.read(stream));
                return new GoldTexture(loc.getPath(), image, resource.metadata().getSection(AnimationMetadataSection.TYPE).orElse(null));

            } catch (Exception e)
            {
                throw new RuntimeException(e);
            }
        }

        public static NativeImage recolorImage(NativeImage image)
        {
            //brightness range of the visible pixels
            float darkest = 1;
            float brightest = 0;
            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    int color = image.getPixel(x, y);
                    if (ARGB.alpha(color) == 0) continue;
                    darkest = Math.min(darkest, GoldShader.getBrightness(color));
                    brightest = Math.max(brightest, GoldShader.getBrightness(color));
                }
            }

            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    int colorOriginalRGBA = image.getPixel(x, y);
                    int colorRecoloredRGBA = GoldShader.recolorGold(colorOriginalRGBA, darkest, brightest);
                    image.setPixel(x, y, colorRecoloredRGBA);
                }
            }


            return image;
        }

        @Override
        public void close()
        {
            Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    public static class GoldTexture extends DynamicTexture implements TickableTexture
    {
        //every frame, recolored
        public NativeImage image;
        public List<AnimationFrame> frames = List.of(new AnimationFrame(0));
        public int defaultFrameTime = 1;
        public boolean interpolated = false;
        public int frame = 0;
        public int frameTicks = 0;

        public GoldTexture(String label, NativeImage image, @Nullable AnimationMetadataSection animation)
        {
            FrameSize size = new FrameSize(image.getWidth(), image.getHeight());
            if (animation != null)
                size = animation.calculateFrameSize(image.getWidth(), image.getHeight());

            super(label, size.width(), size.height(), true);
            this.image = image;

            if (animation != null)
            {
                int frameCount = image.getWidth() / size.width() * (image.getHeight() / size.height());
                List<AnimationFrame> allFrames = IntStream.range(0, frameCount).mapToObj(AnimationFrame::new).toList();
                this.frames = animation.frames().orElse(allFrames).stream().filter(o -> o.index() < frameCount).toList();
                this.defaultFrameTime = animation.defaultFrameTime();
                this.interpolated = animation.interpolatedFrames();
            }

            uploadFrame();
        }

        @Override
        public void tick()
        {
            //not animated
            if (frames.size() < 2) return;

            frameTicks++;
            boolean nextFrame = frameTicks >= frames.get(frame).timeOr(defaultFrameTime);
            if (nextFrame)
            {
                frameTicks = 0;
                frame = (frame + 1) % frames.size();
            }

            if (nextFrame || interpolated)
                uploadFrame();
        }

        public void uploadFrame()
        {
            if (frames.isEmpty()) return;

            AnimationFrame current = frames.get(frame);
            AnimationFrame next = frames.get((frame + 1) % frames.size());

            //blend with the next frame
            float progress = 0;
            if (interpolated)
                progress = frameTicks / (float) current.timeOr(defaultFrameTime);

            for (int y = 0; y < getPixels().getHeight(); y++)
                for (int x = 0; x < getPixels().getWidth(); x++)
                    getPixels().setPixel(x, y, ARGB.srgbLerp(progress, getFramePixel(current, x, y), getFramePixel(next, x, y)));

            upload();
        }

        public int getFramePixel(AnimationFrame frame, int x, int y)
        {
            int columns = image.getWidth() / getPixels().getWidth();
            int frameX = frame.index() % columns * getPixels().getWidth();
            int frameY = frame.index() / columns * getPixels().getHeight();
            return image.getPixel(frameX + x, frameY + y);
        }

        @Override
        public void close()
        {
            super.close();
            image.close();
        }
    }

}