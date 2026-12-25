package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.utils.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class DGSCEntityTypeTagsProvider extends EntityTypeTagsProvider
{
    public DGSCEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper)
    {
        super(output, lookupProvider, Starcatcher.MOD_ID, existingFileHelper);
    }


    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        //streams reflowing
        this.tag(create(Utils.rl("streamsreflowing", "ignores_current")))
                .add(SCEntities.FISHING_BOB.get())
        ;

        //bobber and star sky
        this.tag(create(Utils.rl("forge", "capturing_not_supported")))
                .add(SCEntities.FISHING_BOB.get())
                .add(SCEntities.STAR_SKY.get());
        this.tag(create(Utils.rl("forge", "teleporting_not_supported")))
                .add(SCEntities.FISHING_BOB.get())
                .add(SCEntities.STAR_SKY.get());
    }

    private static TagKey<EntityType<?>> create(ResourceLocation rl)
    {
        return TagKey.create(Registries.ENTITY_TYPE, rl);
    }
}
