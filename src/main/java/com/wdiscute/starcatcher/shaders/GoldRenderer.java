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
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.model.data.ModelData;

import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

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
            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    int colorOriginalRGBA = image.getPixel(x, y);
                    int colorRecoloredRGBA = GoldShader.recolorGold(colorOriginalRGBA);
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

    //loads the original texture and recolors it, everything else is the same as a normal 2d texture
    public record GoldTextureProvider(Identifier source) implements TextureProvider<TextureContents, TextureResources>
    {
        @Override
        public TextureContents prepareState(ResourceManager resourceManager, Identifier identifier) throws IOException
        {
            TextureContents contents = TextureContents.load(resourceManager, source);
            GoldTextureInstance.recolorImage(contents.image());
            return contents;
        }

        @Override
        public TextureContents missingState()
        {
            return TextureProvider2d.INSTANCE.missingState();
        }

        @Override
        public TextureResources createTexture(TextureContents state, Identifier identifier)
        {
            return TextureProvider2d.INSTANCE.createTexture(state, identifier);
        }

        @Override
        public void dumpContents(Identifier identifier, Path outputDirectory, TextureResources texture)
        {
            TextureProvider2d.INSTANCE.dumpContents(identifier, outputDirectory, texture);
        }

        @Override
        public void releaseTexture(TextureResources texture)
        {
            TextureProvider2d.INSTANCE.releaseTexture(texture);
        }
    }

}
