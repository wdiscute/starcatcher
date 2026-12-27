package com.wdiscute.starcatcher.shaders;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.model.data.ModelData;

import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;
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

    //plays the animated textures
    public void tick()
    {
        for (GoldTextureInstance instance : cache.values())
            if (Minecraft.getInstance().getTextureManager().getTexture(instance.id) instanceof GoldTexture texture)
                texture.tick();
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
        public final RenderType renderType;
        public final Identifier id;

        public GoldTextureInstance(Identifier loc, Function<Identifier, RenderType> renderTypeGetter)
        {
            Identifier rl = Starcatcher.rl("starcatcher_gold/" + loc.getPath());
            this.id = rl;
            Minecraft.getInstance().getTextureManager().registerProvider(rl, new GoldTextureProvider(getTextureLoc(loc)));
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

        public static void recolorImage(NativeImage image)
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
        }

        @Override
        public void close()
        {
            Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    //loads the original texture and recolors it, with its .mcmeta animation
    public record GoldTextureProvider(Identifier source) implements TextureProvider<GoldTextureContents, GoldTexture>
    {
        @Override
        public GoldTextureContents prepareState(ResourceManager resourceManager, Identifier identifier) throws IOException
        {
            Resource resource = resourceManager.getResourceOrThrow(source);
            TextureContents contents = TextureContents.load(resourceManager, source);
            GoldTextureInstance.recolorImage(contents.image());
            return new GoldTextureContents(contents, resource.metadata().getSection(AnimationMetadataSection.TYPE).orElse(null));
        }

        @Override
        public GoldTextureContents missingState()
        {
            return new GoldTextureContents(TextureProvider2d.INSTANCE.missingState(), null);
        }

        @Override
        public GoldTexture createTexture(GoldTextureContents state, Identifier identifier)
        {
            return new GoldTexture(state, identifier);
        }

        @Override
        public void dumpContents(Identifier identifier, Path outputDirectory, GoldTexture texture)
        {
            TextureProvider2d.INSTANCE.dumpContents(identifier, outputDirectory, texture.resources);
        }

        @Override
        public void releaseTexture(GoldTexture texture)
        {
            texture.close();
        }
    }

    public record GoldTextureContents(TextureContents contents, @Nullable AnimationMetadataSection animation) implements TextureProvider.IntermediaryResources
    {
        @Override
        public void close()
        {
            contents.close();
        }
    }

    public static class GoldTexture implements TextureHandle, AutoCloseable
    {
        //every frame, recolored
        public NativeImage image;
        //current frame
        public NativeImage pixels;
        public TextureResources resources;
        public List<AnimationFrame> frames = List.of(new AnimationFrame(0));
        public int defaultFrameTime = 1;
        public boolean interpolated = false;
        public int frame = 0;
        public int frameTicks = 0;

        public GoldTexture(GoldTextureContents state, Identifier identifier)
        {
            NativeImage original = state.contents().image();
            this.image = new NativeImage(original.getWidth(), original.getHeight(), false);
            this.image.copyFrom(original);

            AnimationMetadataSection animation = state.animation();
            FrameSize size = new FrameSize(image.getWidth(), image.getHeight());
            if (animation != null)
            {
                size = animation.calculateFrameSize(image.getWidth(), image.getHeight());
                int frameCount = image.getWidth() / size.width() * (image.getHeight() / size.height());
                List<AnimationFrame> allFrames = IntStream.range(0, frameCount).mapToObj(AnimationFrame::new).toList();
                this.frames = animation.frames().orElse(allFrames).stream().filter(o -> o.index() < frameCount).toList();
                this.defaultFrameTime = animation.defaultFrameTime();
                this.interpolated = animation.interpolatedFrames();
            }

            this.pixels = new NativeImage(size.width(), size.height(), true);
            drawFrame();
            this.resources = TextureProvider2d.INSTANCE.createTexture(new TextureContents(pixels, state.contents().metadata()), identifier);
        }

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
            {
                drawFrame();
                pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), resources.texture());
            }
        }

        public void drawFrame()
        {
            if (frames.isEmpty()) return;

            AnimationFrame current = frames.get(frame);
            AnimationFrame next = frames.get((frame + 1) % frames.size());

            //blend with the next frame
            float progress = 0;
            if (interpolated)
                progress = frameTicks / (float) current.timeOr(defaultFrameTime);

            for (int y = 0; y < pixels.getHeight(); y++)
                for (int x = 0; x < pixels.getWidth(); x++)
                    pixels.setPixel(x, y, ARGB.srgbLerp(progress, getFramePixel(current, x, y), getFramePixel(next, x, y)));
        }

        public int getFramePixel(AnimationFrame frame, int x, int y)
        {
            int columns = image.getWidth() / pixels.getWidth();
            int frameX = frame.index() % columns * pixels.getWidth();
            int frameY = frame.index() / columns * pixels.getHeight();
            return image.getPixel(frameX + x, frameY + y);
        }

        @Override
        public GpuTextureView textureView()
        {
            return resources.textureView();
        }

        @Override
        public GpuSampler sampler()
        {
            return resources.sampler();
        }

        @Override
        public void close()
        {
            resources.close();
            pixels.close();
            image.close();
        }
    }

}
