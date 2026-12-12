package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
                    saveToStack(this, stack);
                }

                @Override
                public void startOpen(ContainerUser user)
                {
                    playSounds(user.getLivingEntity(), true);
                }

                @Override
                public void stopOpen(ContainerUser user)
                {
                    playSounds(user.getLivingEntity(), false);
                }

                @Override
                public boolean stillValid(Player p)
                {
                    return p.getItemInHand(hand) == stack;
                }
            };

            //load from stack
            for (MaybeStack fish : SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_FISHES, List.<MaybeStack>of()))
                container.fishes.add(fish.toStack());

            for (Utils.Duo<Integer, MaybeStack> duo : SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_ITEMS, List.<Utils.Duo<Integer, MaybeStack>>of()))
                container.items.put(duo.first(), duo.second().toStack());

            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new TackleBoxMenu(id, inv, container),
                    Component.translatable("block.starcatcher.tackle_box")));
        }

        return InteractionResult.SUCCESS;
    }

    private static void playSounds(LivingEntity entity, boolean open)
    {
        Level level = entity.level();
        if (level.isClientSide()) return;

        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        RandomSource r = level.getRandom();

        if (open)
        {
            level.playSound(null, x, y, z, SCSounds.TACKLE_BOX_OPEN.get(), SoundSource.PLAYERS, 0.2F, r.nextFloat() * 0.1F + 0.9F);
            level.playSound(null, x, y, z, SCSounds.TACKLE_BOX_OPEN_BARREL.get(), SoundSource.PLAYERS, 0.2F, r.nextFloat() * 0.1F + 0.9F);
            level.playSound(null, x, y, z, SCSounds.TACKLE_BOX_OPEN_CHAIN.get(), SoundSource.PLAYERS, 0.2F, r.nextFloat() * 0.1F + 0.4F);
        }
        else
        {
            level.playSound(null, x, y, z, SCSounds.TACKLE_BOX_CLOSE.get(), SoundSource.PLAYERS, 0.2F, r.nextFloat() * 0.1F + 0.9F);
            level.playSound(null, x, y, z, SCSounds.TACKLE_BOX_CLOSE_CHAIN.get(), SoundSource.PLAYERS, 0.2F, r.nextFloat() * 0.1F + 0.4F);
            level.playSound(null, x, y, z, SCSounds.TACKLE_BOX_CLOSE_SNOW.get(), SoundSource.PLAYERS, 1.3F, r.nextFloat() * 0.1F + 0.4F);
        }
    }

    private static void saveToStack(TackleBoxContainer container, ItemStack stack)
    {
        SCDataComponents.set(stack, SCDataComponents.TACKLE_BOX_FISHES, container.fishes.stream().map(MaybeStack::new).toList());

        List<Utils.Duo<Integer, MaybeStack>> list = new ArrayList<>();
        for (Map.Entry<Integer, ItemStack> entry : container.items.entrySet())
            list.add(new Utils.Duo<>(entry.getKey(), new MaybeStack(entry.getValue())));
        SCDataComponents.set(stack, SCDataComponents.TACKLE_BOX_ITEMS, list);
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
