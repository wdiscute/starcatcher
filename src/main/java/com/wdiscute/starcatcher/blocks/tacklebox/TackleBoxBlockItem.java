package com.wdiscute.starcatcher.blocks.tacklebox;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.Optional;

public class TackleBoxBlockItem extends BlockItem
{
    public TackleBoxBlockItem(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isSpectator()) return InteractionResult.PASS;

        if (!level.isClientSide())
        {
            TackleBoxContainer container = new TackleBoxContainer()
            {
                @Override
                public void setChanged()
                {
                    saveToStack(stack);
                }

                @Override
                public void startOpen(ContainerUser user)
                {
                    playOpenSounds(level, user.getLivingEntity().position(), SoundSource.PLAYERS);
                }

                @Override
                public void stopOpen(ContainerUser user)
                {
                    playCloseSounds(level, user.getLivingEntity().position(), SoundSource.PLAYERS);
                }

                @Override
                public boolean stillValid(Player p)
                {
                    return p.getItemInHand(hand) == stack;
                }
            };

            container.loadFromStack(stack);

            DyeColor color = TackleBoxBlock.getColorFromItem(stack.getItem());
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new TackleBoxMenu(id, inv, container, color),
                    Component.translatable("block.starcatcher.tackle_box"))
            {
                //sends the box color to the client menu
                @Override
                public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer)
                {
                    buffer.writeNullable(color, FriendlyByteBuf::writeEnum);
                }
            });
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void onDestroyed(ItemEntity itemEntity)
    {
        super.onDestroyed(itemEntity);
        TackleBoxContainer.dropContents(itemEntity);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack)
    {
        return Optional.of(new TackleBoxTooltip(stack));
    }

    public record TackleBoxTooltip(ItemStack box) implements TooltipComponent
    {
    }
}
