package com.wdiscute.starcatcher.shaders;

import com.mojang.blaze3d.platform.NativeImage;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteTicker;
import net.minecraft.client.renderer.texture.Tickable;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class GoldRenderer implements AutoCloseable
{
    public final Map<ResourceLocation, GoldTextureInstance> cache = new HashMap<>();
    public final Map<ResourceLocation, Boolean> textureExists = new HashMap<>();
    public static final GoldRenderer INSTANCE = new GoldRenderer();

    public static ResourceLocation getSpriteLoc(BakedModel model)
    {
        return model.getParticleIcon(ModelData.EMPTY).contents().name();
    }

    public static ResourceLocation getTextureLoc(ResourceLocation resourceLoc)
    {
        return Utils.rl(resourceLoc.getNamespace(), "textures/" + resourceLoc.getPath() + ".png");
    }

    //if there is a png to recolor
    public boolean hasTexture(ResourceLocation loc)
    {
        return textureExists.computeIfAbsent(loc, o -> Minecraft.getInstance().getResourceManager().getResource(getTextureLoc(o)).isPresent());
    }

    public boolean canRecolor(BakedModel model)
    {
        if (model.getParticleIcon(ModelData.EMPTY) == null) return false;
        return hasTexture(getSpriteLoc(model));
    }

    public GoldTextureInstance getOrCreateItem(ResourceLocation loc, boolean cull)
    {
        return cache.computeIfAbsent(loc, l -> GoldTextureInstance.fromItemStack(l, cull));
    }

    public GoldTextureInstance getOrCreateEntity(ResourceLocation loc, Function<ResourceLocation, RenderType> renderTypeGetter)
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
        public final ResourceLocation registeredLoc;
        public final RenderType renderType;

        public GoldTextureInstance(ResourceLocation loc, Function<ResourceLocation, RenderType> renderTypeGetter)
        {
            this.texture = new GoldTexture(getContents(loc));
            this.registeredLoc = Minecraft.getInstance().getTextureManager().register("starcatcher_gold/" + loc.getPath(), this.texture);
            this.renderType = renderTypeGetter.apply(registeredLoc);
        }


        public static GoldTextureInstance fromItemStack(ResourceLocation loc, boolean cull)
        {
            return new GoldTextureInstance(loc, cull ? RenderType::entityTranslucentCull : RenderType::itemEntityTranslucentCull);
        }

        public static GoldTextureInstance fromEntity(ResourceLocation loc, Function<ResourceLocation, RenderType> renderTypeGetter)
        {
            return new GoldTextureInstance(loc, renderTypeGetter);
        }


        //recolored sprite with its .mcmeta animation
        public static SpriteContents getContents(ResourceLocation loc)
        {
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(getTextureLoc(loc)).orElseThrow();
            try (InputStream stream = resource.open())
            {
                ResourceMetadata metadata = resource.metadata();
                AnimationMetadataSection animation = metadata.getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
                NativeImage image = recolorImage(NativeImage.read(stream));
                return new SpriteContents(loc, animation.calculateFrameSize(image.getWidth(), image.getHeight()), image, metadata);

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
                    int color = image.getPixelRGBA(x, y);
                    if (FastColor.ABGR32.alpha(color) == 0) continue;
                    darkest = Math.min(darkest, GoldShader.getBrightness(color));
                    brightest = Math.max(brightest, GoldShader.getBrightness(color));
                }
            }

            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    int colorOriginalRGBA = image.getPixelRGBA(x, y);
                    int colorRecoloredRGBA = GoldShader.recolorGold(colorOriginalRGBA, darkest, brightest);
                    image.setPixelRGBA(x, y, colorRecoloredRGBA);
                }
            }


            return image;
        }

        @Override
        public void close()
        {
            Minecraft.getInstance().getTextureManager().release(registeredLoc);
        }
    }

    public static class GoldTexture extends DynamicTexture implements Tickable
    {
        public SpriteContents contents;
        public SpriteTicker ticker;

        public GoldTexture(SpriteContents contents)
        {
            super(contents.width(), contents.height(), true);
            this.contents = contents;
            this.ticker = contents.createTicker();
            bind();
            contents.uploadFirstFrame(0, 0);
        }

        @Override
        public void tick()
        {
            //not animated
            if (ticker == null) return;
            bind();
            ticker.tickAndUpload(0, 0);
        }

        @Override
        public void close()
        {
            super.close();
            contents.close();
            if (ticker != null)
                ticker.close();
        }
    }

}