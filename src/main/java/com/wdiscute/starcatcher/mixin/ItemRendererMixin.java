package com.wdiscute.starcatcher.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCRenderTypes;
import com.wdiscute.starcatcher.shaders.BakedModelRemapper;
import com.wdiscute.starcatcher.shaders.GoldRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin
{
    //swap golden items to the recolored models
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/BakedModel;getRenderPasses(Lnet/minecraft/world/item/ItemStack;Z)Ljava/util/List;", remap = false))
    public List<BakedModel> getRenderPasses(BakedModel instance, ItemStack stack, boolean fabulous, Operation<List<BakedModel>> original)
    {
        List<BakedModel> passes = original.call(instance, stack, fabulous);
        if (!Rarity.isGolden(stack)) return passes;

        List<BakedModel> goldenPasses = new ArrayList<>();
        for (BakedModel model : passes)
            goldenPasses.add(GoldRenderer.INSTANCE.canRecolor(model) ? BakedModelRemapper.getOrCreate(model) : model);
        return goldenPasses;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderModelLists(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemStack;IILcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"))
    public void render(ItemRenderer instance, BakedModel model, ItemStack stack, int combinedLight, int combinedOverlay, PoseStack poseStack, VertexConsumer vertexConsumer, Operation<Void> original,
                       @Local(argsOnly = true) MultiBufferSource bufferSource)
    {
        original.call(
                instance,
                model,
                stack,
                combinedLight,
                combinedOverlay,
                poseStack,
                vertexConsumer
        );

        //gold shine
        if (Rarity.isGolden(stack) && model.getParticleIcon(ModelData.EMPTY) != null)
            original.call(
                    instance,
                    BakedModelRemapper.getOrCreate(model),
                    stack,
                    combinedLight,
                    combinedOverlay,
                    poseStack,
                    bufferSource.getBuffer(SCRenderTypes.RENDERTYPE_GOLD_FISH_GLINT_ITEM)
            );

    }
}
