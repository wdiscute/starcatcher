package com.wdiscute.starcatcher.shaders;

import com.mojang.blaze3d.platform.NativeImage;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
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
        public final DynamicTexture texture;
        public final ResourceLocation registeredLoc;
        public final RenderType renderType;

        public GoldTextureInstance(ResourceLocation loc, Function<ResourceLocation, RenderType> renderTypeGetter)
        {
            this.texture = recolorTexture(getNativeImage(getTextureLoc(loc)));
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


        public static NativeImage getNativeImage(ResourceLocation loc)
        {
            try (InputStream stream = Minecraft.getInstance().getResourceManager().getResource(loc).orElseThrow().open())
            {
                return NativeImage.read(stream);

            } catch (Exception e)
            {
                throw new RuntimeException(e);
            }
        }

        public static DynamicTexture recolorTexture(NativeImage image)
        {

            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    int colorOriginalRGBA = image.getPixelRGBA(x, y);
                    int colorRecoloredRGBA = GoldShader.recolorGold(colorOriginalRGBA);
                    image.setPixelRGBA(x, y, colorRecoloredRGBA);
                }
            }


            return new DynamicTexture(image);
        }

        @Override
        public void close()
        {
            Minecraft.getInstance().getTextureManager().release(registeredLoc);
        }
    }

}