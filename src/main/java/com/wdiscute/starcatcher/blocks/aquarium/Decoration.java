package com.wdiscute.starcatcher.blocks.aquarium;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.interaction.AbstractInteraction;
import com.wdiscute.starcatcher.registry.interaction.EmptyInteraction;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public record Decoration(AbstractInteraction type, Vec3 offset, float scale, Vec3 randomOffset, float randomScale)
{
    public static final Decoration EMPTY = new com.wdiscute.starcatcher.blocks.aquarium.Decoration(new EmptyInteraction());

    public Decoration(AbstractInteraction type)
    {
        this(type, Vec3.ZERO, 1, Vec3.ZERO, 0);
    }

    public Decoration(AbstractInteraction type, Vec3 offset, Vec3 randomOffset)
    {
        this(type, offset, 1, randomOffset, 0);
    }

    public boolean place(AquariumBlockEntity be, ItemStack is, Player player)
    {
        return type.interact(this, be, is, player);
    }

    public record Placed(BlockState bs, AbstractInteraction type, Vec3 offset, float scale, Direction facing, MaybeStack item, float seed, float yawOffset)
    {
        public Placed(BlockState bs, AbstractInteraction type, Vec3 offset, float scale)
        {
            this(bs, type, offset, scale, Direction.NORTH, MaybeStack.EMPTY, 0f, 0f);
        }

        public Placed(BlockState bs, AbstractInteraction type, Vec3 offset, float scale, Direction facing)
        {
            this(bs, type, offset, scale, facing, MaybeStack.EMPTY, 0f, 0f);
        }

        public Placed withBS(BlockState bs)
        {
            return new Placed(bs, type, offset, scale, facing, item, seed, yawOffset);
        }

        public Placed withOffset(Vec3 offset)
        {
            return new Placed(bs, type, offset, scale, facing, item, seed, yawOffset);
        }

        public Placed withFacing(Direction facing)
        {
            return new Placed(bs, type, offset, scale, facing, item, seed, yawOffset);
        }

        //sets the exact direction in degrees (like Entity.getYRot), facing becomes the closest cardinal
        public Placed withYaw(float yaw)
        {
            Direction closest = Direction.fromYRot(yaw);
            return new Placed(bs, type, offset, scale, closest, item, seed, Mth.wrapDegrees(yaw - closest.toYRot()));
        }

        public Placed withSeed(float seed)
        {
            return new Placed(bs, type, offset, scale, facing, item, seed, yawOffset);
        }

        public Placed withItem(MaybeStack item)
        {
            return new Placed(bs, type, offset, scale, facing, item, seed, yawOffset);
        }

        //rotation in degrees around the y axis to apply when rendering
        public float getYRotation()
        {
            return 180f - (facing.toYRot() + yawOffset);
        }

        public static final Codec<Placed> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        BlockState.CODEC.fieldOf("blockstate").forGetter(Placed::bs),
                        ExtraCodecs.lazyInitializedCodec(() -> Starcatcher.AQUARIUM_INTERACTION.getCodec()).fieldOf("interaction").forGetter(Placed::type),
                        Vec3.CODEC.optionalFieldOf("offset", Vec3.ZERO).forGetter(Placed::offset),
                        Codec.FLOAT.optionalFieldOf("scale", 0f).forGetter(Placed::scale),
                        Direction.CODEC.optionalFieldOf("facing", Direction.NORTH).forGetter(Placed::facing),
                        MaybeStack.CODEC.optionalFieldOf("item", MaybeStack.EMPTY).forGetter(Placed::item),
                        Codec.FLOAT.optionalFieldOf("seed", 0f).forGetter(Placed::seed),
                        Codec.FLOAT.optionalFieldOf("yaw_offset", 0f).forGetter(Placed::yawOffset)
                ).apply(instance, Placed::new)
        );
    }

    public static final Codec<com.wdiscute.starcatcher.blocks.aquarium.Decoration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ExtraCodecs.lazyInitializedCodec(() -> Starcatcher.AQUARIUM_INTERACTION.getCodec()).fieldOf("interaction").forGetter(com.wdiscute.starcatcher.blocks.aquarium.Decoration::type),
                    Vec3.CODEC.optionalFieldOf("offset", Vec3.ZERO).forGetter(com.wdiscute.starcatcher.blocks.aquarium.Decoration::offset),
                    Codec.FLOAT.optionalFieldOf("scale", 0f).forGetter(com.wdiscute.starcatcher.blocks.aquarium.Decoration::scale),
                    Vec3.CODEC.optionalFieldOf("random_offset", Vec3.ZERO).forGetter(com.wdiscute.starcatcher.blocks.aquarium.Decoration::randomOffset),
                    Codec.FLOAT.optionalFieldOf("random_scale", 0f).forGetter(com.wdiscute.starcatcher.blocks.aquarium.Decoration::randomScale)
            ).apply(instance, com.wdiscute.starcatcher.blocks.aquarium.Decoration::new)
    );
}
