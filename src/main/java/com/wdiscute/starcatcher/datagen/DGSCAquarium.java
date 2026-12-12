package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.interaction.AbstractInteraction;
import com.wdiscute.starcatcher.registry.interaction.BoatInteraction;
import com.wdiscute.starcatcher.registry.interaction.SCAquariumInteractions;
import com.wdiscute.utils.Utils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.ArrayList;
import java.util.List;

public class DGSCAquarium
{
    public static void addDecorations(DataMapProvider.Builder<Decoration, Item> decoration)
    {
        //simple
        decoration.add(Items.SMALL_AMETHYST_BUD.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.MEDIUM_AMETHYST_BUD.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.LARGE_AMETHYST_BUD.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.AMETHYST_CLUSTER.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.TORCH.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.LILY_PAD.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.LILY_PAD.get(), new Vec3(0, 1, 0), new Vec3(0.3d, 0, 0.3d)), false);

        //facing
        decoration.add(SCBlocks.CLAM.asItem().builtInRegistryHolder(), new Decoration(SCAquariumInteractions.FACING.get()), false);
        decoration.add(SCBlocks.CONCH.asItem().builtInRegistryHolder(), new Decoration(SCAquariumInteractions.FACING.get()), false);
        decoration.add(Items.SKELETON_SKULL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.FACING.get()), false);
        decoration.add(Items.WITHER_SKELETON_SKULL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.FACING.get()), false);
        decoration.add(Items.ZOMBIE_HEAD.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.FACING.get()), false);
        decoration.add(Items.CREEPER_HEAD.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.FACING.get()), false);
        decoration.add(Items.PIGLIN_HEAD.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.FACING.get()), false);
        decoration.add(Items.DRAGON_HEAD.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.FACING.get()), false);

        //non-fan coral
        decoration.add(Items.BRAIN_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.BUBBLE_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.FIRE_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.HORN_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.TUBE_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);

        //dead non-fan coral
        decoration.add(Items.DEAD_BRAIN_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.DEAD_BUBBLE_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.DEAD_FIRE_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.DEAD_HORN_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);
        decoration.add(Items.DEAD_TUBE_CORAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SIMPLE.get()), false);


        //corals
        decoration.add(Items.BRAIN_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);
        decoration.add(Items.BUBBLE_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);
        decoration.add(Items.FIRE_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);
        decoration.add(Items.HORN_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);
        decoration.add(Items.TUBE_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);

        //dead corals
        decoration.add(Items.DEAD_BRAIN_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);
        decoration.add(Items.DEAD_BUBBLE_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);
        decoration.add(Items.DEAD_FIRE_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);
        decoration.add(Items.DEAD_HORN_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);
        decoration.add(Items.DEAD_TUBE_CORAL_FAN.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.CORAL_FAN.get()), false);

        //sunken chest
        decoration.add(Items.CHEST.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SUNKEN_CHEST.get(), new Vec3(0, 0.05d, 0), 0.36f, new Vec3(0.5d, 0, 0.5d), 0f), false);

        //naval mine, 3 sizes picked at random when placed
        decoration.add(Items.TNT.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.NAVAL_MINE.get(), new Vec3(0, 0.05d, 0), 1f, new Vec3(0.4d, 0, 0.4d), 0f), false);

        //custom models
        decoration.add(Items.DRIPSTONE_BLOCK.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.PATRICKS_HOUSE.get(), new Vec3(0, 0.05d, 0), Vec3.ZERO), false);

        decoration.add(Items.SPONGE.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SPONGEBOBS_HOUSE.get(), new Vec3(0, 0.05d, 0), Vec3.ZERO), false);
        decoration.add(Items.BLUE_ICE.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SQUIDWARDS_HOUSE.get(), new Vec3(0, 0.05d, 0), Vec3.ZERO), false);

        //boats
        boat(decoration, Items.OAK_BOAT, TackleBoxBoatEntity.Type.OAK);
        boat(decoration, Items.SPRUCE_BOAT, TackleBoxBoatEntity.Type.SPRUCE);
        boat(decoration, Items.BIRCH_BOAT, TackleBoxBoatEntity.Type.BIRCH);
        boat(decoration, Items.JUNGLE_BOAT, TackleBoxBoatEntity.Type.JUNGLE);
        boat(decoration, Items.ACACIA_BOAT, TackleBoxBoatEntity.Type.ACACIA);
        boat(decoration, Items.CHERRY_BOAT, TackleBoxBoatEntity.Type.CHERRY);
        boat(decoration, Items.DARK_OAK_BOAT, TackleBoxBoatEntity.Type.DARK_OAK);
        boat(decoration, Items.MANGROVE_BOAT, TackleBoxBoatEntity.Type.MANGROVE);
        boat(decoration, Items.BAMBOO_RAFT, TackleBoxBoatEntity.Type.BAMBOO);
        boat(decoration, Items.PALE_OAK_BOAT, TackleBoxBoatEntity.Type.PALE_OAK);
        boat(decoration, Items.POPLAR_BOAT, TackleBoxBoatEntity.Type.POPLAR);

        //tackle box boats
        tackleBoxBoat(decoration, SCItems.OAK_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.OAK);
        tackleBoxBoat(decoration, SCItems.SPRUCE_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.SPRUCE);
        tackleBoxBoat(decoration, SCItems.BIRCH_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.BIRCH);
        tackleBoxBoat(decoration, SCItems.JUNGLE_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.JUNGLE);
        tackleBoxBoat(decoration, SCItems.ACACIA_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.ACACIA);
        tackleBoxBoat(decoration, SCItems.CHERRY_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.CHERRY);
        tackleBoxBoat(decoration, SCItems.DARK_OAK_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.DARK_OAK);
        tackleBoxBoat(decoration, SCItems.MANGROVE_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.MANGROVE);
        tackleBoxBoat(decoration, SCItems.BAMBOO_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.BAMBOO);
        tackleBoxBoat(decoration, SCItems.PALE_OAK_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.PALE_OAK);
        tackleBoxBoat(decoration, SCItems.POPLAR_TACKLE_BOX_BOAT.get(), TackleBoxBoatEntity.Type.POPLAR);

        //uniques
        decoration.add(Items.KELP.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.KELP.get(), Vec3.ZERO, new Vec3(0.3d, 0, 0.3d)), false);
        decoration.add(Items.SEAGRASS.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SEAGRASS.get(), Vec3.ZERO, new Vec3(0.3d, 0, 0.3d)), false);
        decoration.add(Items.SEA_PICKLE.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.SEA_PICKLE.get(), Vec3.ZERO, new Vec3(0.3d, 0, 0.3d)), false);
        decoration.add(Items.BONE_MEAL.builtInRegistryHolder(), new Decoration(SCAquariumInteractions.BONE_MEAL.get()), false);
    }

    public static void addGround(DataMapProvider.Builder<Identifier, Item> ground)
    {
        //blocks whose texture is the same name as the block
        List<Item> sameName = new ArrayList<>(List.of(
                Items.STONE, Items.ANDESITE, Items.DIORITE, Items.GRANITE, Items.TUFF, Items.CALCITE,
                Items.DEEPSLATE, Items.COBBLED_DEEPSLATE, Items.COBBLESTONE, Items.MOSSY_COBBLESTONE,
                Items.STONE_BRICKS, Items.MOSSY_STONE_BRICKS, Items.CRACKED_STONE_BRICKS, Items.CHISELED_STONE_BRICKS,
                Items.SMOOTH_STONE, Items.AMETHYST_BLOCK, Items.MOSS_BLOCK,
                Items.DIRT, Items.COARSE_DIRT, Items.ROOTED_DIRT, Items.MUD, Items.PACKED_MUD, Items.MUD_BRICKS, Items.CLAY,
                Items.GRAVEL, Items.SAND, Items.RED_SAND, Items.NETHERRACK, Items.BRICKS,
                Items.SANDSTONE, Items.CHISELED_SANDSTONE, Items.CUT_SANDSTONE,
                Items.RED_SANDSTONE, Items.CHISELED_RED_SANDSTONE, Items.CUT_RED_SANDSTONE,
                Items.SMOOTH_BASALT, Items.BLACKSTONE, Items.POLISHED_BLACKSTONE, Items.END_STONE,
                Items.PRISMARINE, Items.PRISMARINE_BRICKS, Items.DARK_PRISMARINE,
                Items.COPPER_BLOCK.weathering().unaffected(), Items.IRON_BLOCK, Items.GOLD_BLOCK,
                Items.TERRACOTTA, Items.GLASS, Items.TINTED_GLASS, Items.BAMBOO_BLOCK, Items.STRIPPED_BAMBOO_BLOCK
        ));

        //color and wood families, plus ores
        BuiltInRegistries.ITEM.entrySet().forEach(o ->
        {
            Identifier rl = o.getKey().identifier();
            String path = rl.getPath();
            if (!rl.getNamespace().equals("minecraft")) return;

            if (path.endsWith("_wool") || path.endsWith("_terracotta") || path.endsWith("_concrete")
                || path.endsWith("_concrete_powder") || path.endsWith("_stained_glass")
                || path.endsWith("_log") || path.endsWith("_stem") || path.endsWith("_leaves") || path.endsWith("_planks")
                || path.endsWith("_ore"))
                sameName.add(o.getValue());

            //wood and hyphae use the log and stem textures
            if (path.endsWith("_wood"))
                ground.add(o.getKey(), tex(path.replace("_wood", "_log")), false);

            if (path.endsWith("_hyphae"))
                ground.add(o.getKey(), tex(path.replace("_hyphae", "_stem")), false);
        });

        sameName.forEach(o -> ground.add(o.builtInRegistryHolder(), tex(BuiltInRegistries.ITEM.getKey(o).getPath()), false));

        //blocks with a different texture name
        ground.add(Items.GRASS_BLOCK.builtInRegistryHolder(), tex("grass_block_top"), false);
        ground.add(Items.PODZOL.builtInRegistryHolder(), tex("podzol_top"), false);
        ground.add(Items.BASALT.builtInRegistryHolder(), tex("basalt_side"), false);
        ground.add(Items.QUARTZ_BLOCK.builtInRegistryHolder(), tex("quartz_block_side"), false);
        ground.add(Items.SMOOTH_QUARTZ.builtInRegistryHolder(), tex("quartz_block_bottom"), false);
        ground.add(Items.SMOOTH_SANDSTONE.builtInRegistryHolder(), tex("sandstone_top"), false);
        ground.add(Items.SMOOTH_RED_SANDSTONE.builtInRegistryHolder(), tex("red_sandstone_top"), false);
        ground.add(Items.BONE_BLOCK.builtInRegistryHolder(), tex("bone_block_side"), false);
        ground.add(Items.SNOW_BLOCK.builtInRegistryHolder(), tex("snow"), false);
        ground.add(Items.ANCIENT_DEBRIS.builtInRegistryHolder(), tex("ancient_debris_side"), false);
    }

    private static void boat(DataMapProvider.Builder<Decoration, Item> builder, Item item, TackleBoxBoatEntity.Type type)
    {
        boat(builder, item, SCAquariumInteractions.BOATS.get(type).get());
    }

    private static void tackleBoxBoat(DataMapProvider.Builder<Decoration, Item> builder, Item item, TackleBoxBoatEntity.Type type)
    {
        boat(builder, item, SCAquariumInteractions.TACKLE_BOX_BOATS.get(type).get());
    }

    private static void boat(DataMapProvider.Builder<Decoration, Item> builder, Item item, AbstractInteraction interaction)
    {
        builder.add(item.builtInRegistryHolder(), new Decoration(interaction, new Vec3(0, BoatInteraction.FLOATING_Y, 0), 0.2f, new Vec3(0.5d, 0, 0.5d), 0f), false);
    }

    private static Identifier tex(String blockTexture)
    {
        return Utils.rl(blockTexture).withPrefix("textures/block/").withSuffix(".png");
    }
}
