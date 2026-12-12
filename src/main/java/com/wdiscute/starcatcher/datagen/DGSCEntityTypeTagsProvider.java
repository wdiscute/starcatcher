package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.utils.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

import java.util.concurrent.CompletableFuture;

public class DGSCEntityTypeTagsProvider extends EntityTypeTagsProvider
{
    public DGSCEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        super(output, lookupProvider, Starcatcher.MOD_ID);
    }


    @Override
    protected void addTags(HolderLookup.Provider provider)
    {
        //streams reflowing
        this.tag(create(Utils.rl("streamsreflowing", "ignores_current")))
                .add(SCEntities.FISHING_BOB.getKey())
        ;
    }

    private static TagKey<EntityType<?>> create(Identifier rl)
    {
        return TagKey.create(Registries.ENTITY_TYPE, rl);
    }
}
