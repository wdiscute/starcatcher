package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.baitentity.BaitEntity;
import com.wdiscute.starcatcher.baitentity.ThrownBaitEntity;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatEntity;
import com.wdiscute.starcatcher.messageinabottle.letter.BottledLetterEntity;
import com.wdiscute.starcatcher.messageinabottle.BrokenBottleEntity;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.sky.StarSkyEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.UnaryOperator;

public interface SCEntities
{
    DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, Starcatcher.MOD_ID);

    DeferredHolder<EntityType<?>, EntityType<FishingBobEntity>> FISHING_BOB =
            register("fishing_bob", FishingBobEntity::new, MobCategory.MISC,
                    b -> b.noSummon().noSave().sized(0.3f, 0.3f)
                            .clientTrackingRange(6).updateInterval(5));

    DeferredHolder<EntityType<?>, EntityType<FishEntity>> FISH =
            register("fish", FishEntity::new, MobCategory.WATER_AMBIENT,
                    b -> b.sized(0.5f, 0.5f));

    DeferredHolder<EntityType<?>, EntityType<BrokenBottleEntity>> BROKEN_BOTTLE =
            register("broken_bottle", BrokenBottleEntity::new, MobCategory.MISC,
                    b -> b.sized(0.25f, 0.25f)
                            .clientTrackingRange(4).updateInterval(10));

    DeferredHolder<EntityType<?>, EntityType<BottledLetterEntity>> BOTTLED_LETTER =
            register("bottled_letter", BottledLetterEntity::new, MobCategory.MISC,
                    b -> b.sized(0.25f, 0.25f)
                            .clientTrackingRange(4).updateInterval(10));

    DeferredHolder<EntityType<?>, EntityType<ThrownBaitEntity>> THROWN_BAIT =
            register("thrown_bait", ThrownBaitEntity::new, MobCategory.MISC,
                    b -> b.sized(0.25f, 0.25f)
                            .clientTrackingRange(4).updateInterval(10));

    DeferredHolder<EntityType<?>, EntityType<BaitEntity>> BAIT =
            register("bait", BaitEntity::new, MobCategory.MISC,
                    b -> b.sized(0.25f, 0.25f)
                            .clientTrackingRange(4).updateInterval(20));

    DeferredHolder<EntityType<?>, EntityType<TackleBoxBoatEntity>> TACKLE_BOX_BOAT_ENTITY =
            register("tackle_box_boat", TackleBoxBoatEntity::new, MobCategory.MISC, b -> b
                    .sized(1.375F, 0.5625F)
                    .eyeHeight(0.5625F)
                    .clientTrackingRange(10));

    DeferredHolder<EntityType<?>, EntityType<StarSkyEntity>> STAR_SKY =
            register("star_sky", StarSkyEntity::new, MobCategory.MISC,
                    b -> b.noSummon().noSave().sized(0.1f, 0.1f)
                            .clientTrackingRange(0));

    static void register(IEventBus eventBus)
    {
        ENTITY_TYPES.register(eventBus);
    }

    static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.EntityFactory<T> factory, MobCategory category, UnaryOperator<EntityType.Builder<T>> provider)
    {
        return ENTITY_TYPES.register(name, () -> provider.apply(EntityType.Builder.of(factory, category)).build(ResourceKey.create(Registries.ENTITY_TYPE, Starcatcher.rl(name))));
    }

}
