package com.wdiscute.starcatcher.blocks.aquarium;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.registry.SCBlockEntities;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.blocks.TickableBlockEntity;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class AquariumBlockEntity extends BlockEntity implements TickableBlockEntity
{
    //server synced to client
    public Decoration.Placed decoration = null;
    public Identifier ground = null;
    public MaybeStack groundStack = MaybeStack.EMPTY;

    ItemStack fish = ItemStack.EMPTY;
    public Vec3 fishTarget = new Vec3(0, 0, 0);
    private int cooldown = 0;

    //client only
    public double partialHelper = 0;

    public double x = 0;
    public double y = 0;
    public double z = 0;
    public double fishRotation = 0;
    //radians per second, eased so the fish starts and stops turning smoothly
    public double fishTurnSpeed = 0;
    //eased angle the turning spring follows, so turns start softly
    public double fishTurnInput = 0;
    //blocks per second, eased so the fish doesnt snap to full speed on a new target
    public double fishForwardSpeed = 0;
    //blocks per second, eased so the fish starts and stops going up or down smoothly
    public double fishVerticalSpeed = 0;

    public AquariumBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.AQUARIUM.get(), pos, blockState);
    }

    public void setFish(ItemStack fish)
    {
        this.fish = fish.copy();
        if (this.fish.isEmpty()) resetFishTarget();
        sync();
    }

    private void resetFishTarget()
    {
        fishTarget = Vec3.ZERO;
        cooldown = 0;

        //client only
        fishTurnSpeed = 0;
        fishTurnInput = 0;
        fishForwardSpeed = 0;
        fishVerticalSpeed = 0;
        x = 0;
        y = 0;
        z = 0;
    }

    //saves and sends the changes to the clients
    public void sync()
    {
        setChanged();
        if (level != null && !level.isClientSide())
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
    }

    public ItemStack getFish()
    {
        return fish;
    }

    //block the fish is swimming in
    public BlockPos getFishBlockPos()
    {
        return BlockPos.containing(Vec3.atCenterOf(getBlockPos()).add(fishTarget));
    }

    public void clientTick()
    {
        if (decoration != null)
            decoration.type().onClientTick(this);
    }

    public boolean hasGround()
    {
        return ground != null;
    }

    @Override
    public void tick()
    {
        if (decoration != null)
            decoration.type().onServerTick(this);

        if (getFish().isEmpty()) return;
        //server only
        cooldown--;
        if (!(cooldown < 0)) return;

        cooldown = SCConfig.AQUARIUM_FISH_MOVEMENT_COOLDOWN.get() + Utils.r.nextInt(100);
        Direction dir = Direction.getRandom(level.getRandom());
        BlockPos bp = getBlockPos();

        BlockPos fishBP = getFishBlockPos();
        if (!level.isLoaded(fishBP)) return;

        //goes back home if the block it was in is gone
        if (!level.getBlockState(fishBP).is(SCBlocks.AQUARIUM))
            fishBP = bp;

        //swims up to 5 blocks from where it is
        BlockPos bpToMoveTo = fishBP;
        for (int i = 0; i < 5; i++)
        {
            BlockPos next = bpToMoveTo.relative(dir);
            if (level.isLoaded(next) && level.getBlockState(next).is(SCBlocks.AQUARIUM) && level.getRandom().nextFloat() > 0.5f)
                bpToMoveTo = next;
        }

        //wait for the fish to turn around and get there, it swims half a block per second
        int distance = fishBP.distManhattan(bpToMoveTo);
        if (distance > 0)
            cooldown += 60 + distance * 40;

        //calculate fish target for client
        fishTarget = new Vec3(
                bpToMoveTo.getX() - bp.getX(),
                bpToMoveTo.getY() - bp.getY(),
                bpToMoveTo.getZ() - bp.getZ()
        );

        //add some randomness to fish target for random fish rotation and positioning
        fishTarget = fishTarget.add(new Vec3(
                Utils.r.nextFloat() / 3 - 0.17f,
                Utils.r.nextFloat() / 2 - 0.4f,
                Utils.r.nextFloat() / 3 - 0.17f
        ));

        sync();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        if (this.level != null && level.getBlockEntity(pos) instanceof AquariumBlockEntity abe)
        {
            if (!level.isClientSide())
            {
                //fish of connected aquariums swimming in this block pop out
                AquariumBlockEntity swimmingHere = AquariumBlock.findAquarium(level, pos, o -> !o.getFish().isEmpty() && o.getFishBlockPos().equals(pos));
                while (swimmingHere != null)
                {
                    popItem(swimmingHere);
                    swimmingHere.setFish(ItemStack.EMPTY);
                    swimmingHere.sync();
                    swimmingHere = AquariumBlock.findAquarium(level, pos, o -> !o.getFish().isEmpty() && o.getFishBlockPos().equals(pos));
                }

                //fish swimming in another block moves to an empty connected aquarium
                if (!abe.getFish().isEmpty())
                {
                    AquariumBlockEntity empty = AquariumBlock.findAquarium(level, pos, o -> o.getFish().isEmpty());
                    if (empty != null)
                    {
                        empty.setFish(abe.getFish());
                        empty.sync();
                        abe.setFish(ItemStack.EMPTY);
                    }
                    else
                        popItem(abe);
                }

                popGround(abe);
            }

            if (abe.decoration != null)
                abe.decoration.type().onDestroyed(abe.decoration, abe, null);
        }
    }

    //drops the item used as ground when the aquarium is broken
    private void popGround(AquariumBlockEntity abe)
    {
        if (abe.groundStack.isEmpty()) return;

        BlockPos pos = abe.getBlockPos();
        ItemEntity itementity = new ItemEntity(level, (double) pos.getX() + 0.5D, pos.getY() + 1, (double) pos.getZ() + 0.5D, abe.groundStack.toStack());
        itementity.setDefaultPickUpDelay();
        level.addFreshEntity(itementity);

        abe.groundStack = MaybeStack.EMPTY;
    }

    private void popItem(AquariumBlockEntity abe)
    {
        BlockPos pos = abe.getBlockPos();
        if (abe.getFish().is(SCTags.BUCKETABLE_FISHES))
        {
            ItemStack itemstack = abe.getFish().copy();
            FishEntity entity = SCEntities.FISH.get().create(level, EntitySpawnReason.TRIGGERED);

            entity.setFish(itemstack);

            entity.setPos(
                    abe.getBlockPos().getX() + abe.fishTarget.x + 0.5F,
                    abe.getBlockPos().getY() + abe.fishTarget.y + 0.5F,
                    abe.getBlockPos().getZ() + abe.fishTarget.z + 0.5F
            );

            level.addFreshEntity(entity);
        }
        else
        {
            ItemStack itemstack = abe.getFish().copy();
            ItemEntity itementity = new ItemEntity(level, (double) pos.getX() + (double) 0.5F, (pos.getY() + 1), (double) pos.getZ() + (double) 0.5F, itemstack);
            itementity.setDefaultPickUpDelay();
            level.addFreshEntity(itementity);
            abe.setFish(ItemStack.EMPTY);
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries)
    {
        return saveCustomOnly(registries);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);

        ValueHelper.store("fish", MaybeStack.CODEC, new MaybeStack(getFish().copy()), output);

        if (decoration != null)
            ValueHelper.store("decoration", Decoration.Placed.CODEC, decoration, output);

        if (ground != null)
            ValueHelper.store("ground", Identifier.CODEC, ground, output);

        if (!groundStack.isEmpty())
            ValueHelper.store("ground_stack", MaybeStack.CODEC, groundStack, output);

        output.putDouble("fish_target_x", fishTarget.x);
        output.putDouble("fish_target_y", fishTarget.y);
        output.putDouble("fish_target_z", fishTarget.z);
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);

        decoration = ValueHelper.read("decoration", Decoration.Placed.CODEC, input).orElse(null);
        ground = ValueHelper.read("ground", Identifier.CODEC, input).orElse(null);

        groundStack = ValueHelper.read("ground_stack", MaybeStack.CODEC, input).orElse(MaybeStack.EMPTY);

        double x = input.getDoubleOr("fish_target_x", 0);
        double y = input.getDoubleOr("fish_target_y", 0);
        double z = input.getDoubleOr("fish_target_z", 0);

        fishTarget = new Vec3(x, y, z);

        ItemStack newFish = ValueHelper.read("fish", MaybeStack.CODEC, input).orElse(MaybeStack.EMPTY).toStack();

        //fish that just loaded starts at its target
        if (fish.isEmpty())
        {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        //resets the fish target too so the client also resets when the fish is removed
        fish = newFish;
        if (fish.isEmpty()) resetFishTarget();
    }
}
