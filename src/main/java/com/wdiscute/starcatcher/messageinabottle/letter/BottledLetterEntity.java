package com.wdiscute.starcatcher.messageinabottle.letter;

import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.starcatcher.data.MessagesSavedData;
import com.wdiscute.starcatcher.messageinabottle.message.Message;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import com.wdiscute.utils.ValueHelper;
import net.minecraft.util.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.UUID;

public class BottledLetterEntity extends ThrowableItemProjectile
{
    //player that threw it, nil when thrown by a dispenser
    UUID sender = Util.NIL_UUID;

    public BottledLetterEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level)
    {
        super(entityType, level);
    }

    public BottledLetterEntity(Level level, LivingEntity shooter)
    {
        super(SCEntities.BOTTLED_LETTER.get(), shooter, level, SCItems.BOTTLED_LETTER.toStack());
        sender = shooter.getUUID();
    }

    public BottledLetterEntity(Level level, double x, double y, double z)
    {
        super(SCEntities.BOTTLED_LETTER.get(), x, y, z, level, SCItems.BOTTLED_LETTER.toStack());
    }

    @Override
    protected void onHitBlock(BlockHitResult result)
    {
        if (level().getFluidState(result.getBlockPos().above()).isEmpty())
        {
            //spawn item if hit block
            ItemEntity itemEntity = new ItemEntity(level(), position().x, position().y, position().z, getItem());
            level().addFreshEntity(itemEntity);
        }
        else
            sendLetter();
        super.onHitBlock(result);
    }

    //thrown into the void
    @Override
    protected void onBelowWorld()
    {
        sendLetter();
        super.onBelowWorld();
    }

    //add to messages pool
    private void sendLetter()
    {
        if (!(level() instanceof ServerLevel sl)) return;

        EditableMessage editableMessage = SCDataComponents.get(getItem(), SCDataComponents.EDITABLE_MESSAGE);

        if (editableMessage == null)
        {
            if (getOwner() instanceof ServerPlayer sp)
                sp.sendSystemMessage(Component.translatable("item.starcatcher.bottled_letter.thrown.fail"));
            return;
        }

        if (getOwner() instanceof ServerPlayer sp)
            sp.sendOverlayMessage(Component.translatable("item.starcatcher.bottled_letter.thrown"));

        Identifier data = sl.dimensionTypeRegistration().getData(SCDataMaps.MESSAGE_BACKGROUND);

        if (data == null)
            data = Message.BACKGROUND_OVERWORLD;

        Message message = new Message(sender, editableMessage.sender(), editableMessage.text(), sl.dimension().identifier(), data);
        MessagesSavedData.get(sl).addMessage(message);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output)
    {
        super.addAdditionalSaveData(output);
        ValueHelper.store("sender", UUIDUtil.CODEC, sender, output);
    }

    @Override
    public void readAdditionalSaveData(ValueInput input)
    {
        super.readAdditionalSaveData(input);
        sender = ValueHelper.read("sender", UUIDUtil.CODEC, input).orElse(Util.NIL_UUID);
    }

    @Override
    protected Item getDefaultItem()
    {
        return SCItems.BOTTLED_LETTER.get();
    }

    private ParticleOptions getParticle()
    {
        ItemStack itemstack = this.getItem();
        return new ItemParticleOption(ParticleTypes.ITEM, itemstack.getItem());
    }

    @Override
    public void handleEntityEvent(byte id)
    {
        if (id == 3)
        {
            ParticleOptions particleoptions = this.getParticle();
            for (int i = 0; i < 8; ++i)
            {
                this.level().addParticle(particleoptions, this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F, 0.0F);
            }
        }

    }

    protected void onHitEntity(EntityHitResult result)
    {
        super.onHitEntity(result);
        //spawn item
        ItemEntity itemEntity = new ItemEntity(level(), position().x, position().y, position().z, getItem());
        level().addFreshEntity(itemEntity);

        Entity entity = result.getEntity();
        entity.hurt(this.damageSources().thrown(this, this.getOwner()), (float) 4);
    }

    protected void onHit(HitResult result)
    {
        super.onHit(result);
        if (!this.level().isClientSide())
        {
            level().playSound(
                    null,
                    getX(),
                    getY(),
                    getZ(),
                    SCSounds.BOTTLE_SHATTER.get(),
                    SoundSource.NEUTRAL,
                    0.5F,
                    ((float) (1 + level().getRandom().nextFloat() * 0.3 + 0.15))
            );
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
