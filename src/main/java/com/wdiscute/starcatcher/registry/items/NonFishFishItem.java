package com.wdiscute.starcatcher.registry.items;

import com.wdiscute.starcatcher.StarcatcherClient;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

//crabs, eels, shrimps, squids and jellies, held above head like fishes
public class NonFishFishItem extends Item
{
    public NonFishFishItem(Properties properties)
    {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer)
    {
        consumer.accept(StarcatcherClient.HOLD_ABOVE_HEAD);
    }
}
