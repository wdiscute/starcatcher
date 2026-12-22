package com.wdiscute.starcatcher.tournament;

import com.wdiscute.starcatcher.registry.SCMenuTypes;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.blocks.stand.StandBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StandMenu extends AbstractContainerMenu
{
    public final StandBlockEntity sbe;
    public final Level level;

    public StandMenu(int containerId, Inventory inv, BlockEntity blockEntity)
    {
        super(SCMenuTypes.STAND_MENU.get(), containerId);
        sbe = ((StandBlockEntity) blockEntity);
        level = inv.player.level();
    }

    public StandMenu(int containerId, Inventory inv, FriendlyByteBuf extraData)
    {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    //owner is signed up when the tournament is made, so they pay when starting it
    private static boolean payOwnerEntry(Player player, Tournament t)
    {
        if (!(player instanceof ServerPlayer sp)) return false;

        for (Tournament.PlayerScore playerScore : t.playerScores)
            if (playerScore.uuid.equals(player.getUUID()) && playerScore.paidEntry.isEmpty())
                return TournamentHandler.tryPayEntry(sp, t, playerScore);

        return true;
    }

    //complex score settings, 0 is +0.1, 1 is -0.1, 2 is +1, 3 is -1
    private static float changeSetting(float value, int change, float min)
    {
        if (change == 0)
            value += 0.1f;
        if (change == 1)
            value -= 0.1f;
        if (change == 2)
            value += 1;
        if (change == 3)
            value -= 1;

        //round to one decimal so float steps don't drift
        value = Math.round(value * 10) / 10f;
        return Math.clamp(value, min, 9.9f);
    }

    @Override
    public boolean clickMenuButton(Player player, int id)
    {
        if (level.isClientSide) return false;

        //six seven
        //¯\_(ツ)¯\_
        //
        //_/¯(ツ)_/¯

        Tournament currentTournament = sbe.makeOrGetTournament(player);

        //add random player
//        System.out.println("size: " + currentTournament.playerScores.size());
//        currentTournament.playerScores = new ArrayList<>(currentTournament.playerScores)
//        {{
//            add(new Tournament.PlayerScore(UUID.randomUUID(), "player" + currentTournament.playerScores.size(), 0));
//        }};


        if (currentTournament.status == Tournament.Status.PREPARING && currentTournament.owner.equals(player.getUUID()))
        {
            //duration -
            if (id == 101)
            {
                if (currentTournament.durationInTicks > 1200)
                {
                    currentTournament.durationInTicks -= 1200;
                }
            }

            //duration --
            if (id == 102)
            {
                if (currentTournament.durationInTicks > 12000)
                {
                    currentTournament.durationInTicks -= 12000;
                }
            }

            //duration +
            if (id == 103)
            {
                currentTournament.durationInTicks += 1200;
            }

            //duration ++
            if (id == 104)
            {
                currentTournament.durationInTicks += 12000;
            }

            //end condition
            if (id == 100)
                currentTournament.endCondition = currentTournament.endCondition.next();

            //target score -
            if (id == 105)
                currentTournament.targetScore = Math.clamp(currentTournament.targetScore - 1, 1, 9999);

            //target score --
            if (id == 106)
                currentTournament.targetScore = Math.clamp(currentTournament.targetScore - 10, 1, 9999);

            //target score +
            if (id == 107)
                currentTournament.targetScore = Math.clamp(currentTournament.targetScore + 1, 1, 9999);

            //target score ++
            if (id == 108)
                currentTournament.targetScore = Math.clamp(currentTournament.targetScore + 10, 1, 9999);

            //trash
            if (id >= 200 && id <= 203)
                currentTournament.scoreSettings.trashScore = changeSetting(currentTournament.scoreSettings.trashScore, id - 200, 0);

            //common
            if (id >= 210 && id <= 213)
                currentTournament.scoreSettings.commonScore = changeSetting(currentTournament.scoreSettings.commonScore, id - 210, 0);

            //uncommon
            if (id >= 220 && id <= 223)
                currentTournament.scoreSettings.uncommonScore = changeSetting(currentTournament.scoreSettings.uncommonScore, id - 220, 0);

            //rare
            if (id >= 230 && id <= 233)
                currentTournament.scoreSettings.rareScore = changeSetting(currentTournament.scoreSettings.rareScore, id - 230, 0);

            //epic
            if (id >= 240 && id <= 243)
                currentTournament.scoreSettings.epicScore = changeSetting(currentTournament.scoreSettings.epicScore, id - 240, 0);

            //legendary
            if (id >= 250 && id <= 253)
                currentTournament.scoreSettings.legendaryScore = changeSetting(currentTournament.scoreSettings.legendaryScore, id - 250, 0);

            //percentile
            if (id >= 260 && id <= 263)
                currentTournament.scoreSettings.percentileMultiplier = changeSetting(currentTournament.scoreSettings.percentileMultiplier, id - 260, 0);

            //perfect catch, below 1 would make perfect catches worth less
            if (id >= 270 && id <= 273)
                currentTournament.scoreSettings.perfectCatchMultiplier = changeSetting(currentTournament.scoreSettings.perfectCatchMultiplier, id - 270, 1);

            //scoring mode
            if (id == 280)
                currentTournament.scoreSettings.mode = currentTournament.scoreSettings.mode.next();

            if (id == 281)
                currentTournament.scoreSettings.mode = currentTournament.scoreSettings.mode.previous();

            //entry cost, 300 sets it to the held item when it's empty, 301 clears it
            if (id == 300 && currentTournament.entryCost.isEmpty() && !player.getMainHandItem().isEmpty())
            {
                //plain item so it can be paid with any stack of it
                currentTournament.entryCost = new ItemStack(player.getMainHandItem().getItem(), 1);
            }

            if (id == 301)
                currentTournament.entryCost = ItemStack.EMPTY;

            //entry cost amount, 302 is +1, 303 is -1, 304 is +10, 305 is -10
            if (id >= 302 && id <= 305 && !currentTournament.entryCost.isEmpty())
            {
                int change = switch (id)
                {
                    case 302 -> 1;
                    case 303 -> -1;
                    case 304 -> 10;
                    default -> -10;
                };

                ItemStack cost = currentTournament.entryCost;
                cost.setCount(Math.clamp(cost.getCount() + change, 1, cost.getMaxStackSize()));
            }

            //perfect catches count double
            if (id == 290)
                currentTournament.scoreSettings.perfectCatchDoubles = !currentTournament.scoreSettings.perfectCatchDoubles;

            //gold button owner + preparing status, the owner pays the entry cost when starting
            if (id == 67)
                if (currentTournament.status.equals(Tournament.Status.PREPARING) && payOwnerEntry(player, currentTournament))
                    TournamentHandler.startTournament(player, currentTournament);


            sbe.sync();
            return true;
        }

        //gold button owner and active
        if (currentTournament.status.equals(Tournament.Status.ACTIVE) && id == 67 && currentTournament.owner.equals(player.getUUID()))
        {
            TournamentHandler.cancelTournament(player.level(), currentTournament);
            sbe.setUuid(UUID.randomUUID());
            sbe.tournament = null;
            sbe.makeOrGetTournament(player);
            sbe.sync();
            return true;
        }


        //gold button non owner, can sign up while preparing and also after it started
        if (id == 67 && !currentTournament.status.isDone())
        {
            List<Tournament.PlayerScore> list = currentTournament.playerScores.stream().filter(o -> o.uuid.equals(player.getUUID())).toList();

            //if player is not registered and not already signed up in another tournament, add it
            if (list.isEmpty())
            {
                Tournament.PlayerScore newScore = new Tournament.PlayerScore(player.getUUID(), player.getName().getString(), 0);

                if (TournamentHandler.getTournamentForPlayer(player) == null
                        && player instanceof ServerPlayer sp && TournamentHandler.tryPayEntry(sp, currentTournament, newScore))
                {
                    currentTournament.playerScores = new ArrayList<>(currentTournament.playerScores)
                    {{
                        add(newScore);
                    }};

                    //joined after it started
                    if (currentTournament.status.equals(Tournament.Status.ACTIVE))
                        TournamentHandler.playerJoinedActiveTournament(player, currentTournament);
                }
            }
            //else remove it, only before it starts
            else if (currentTournament.status.equals(Tournament.Status.PREPARING))
            {
                TournamentHandler.refundEntry(player.level().getServer(), currentTournament, list.getFirst());

                currentTournament.playerScores = currentTournament.playerScores.stream()
                        .filter(o -> !o.equals(list.getFirst())).toList();
            }

            sbe.sync();
            return true;
        }

        //wipe a finished/canceled tournament
        if (id == 53 && currentTournament.status.isDone())
        {
            sbe.setUuid(UUID.randomUUID());
            sbe.tournament = null;
            sbe.tournament = sbe.makeOrGetTournament(player);
        }

        sbe.sync();
        return super.clickMenuButton(player, id);
    }


    //kaupenjoe code that he stole from someone else
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int VANILLA_FIRST_SLOT_INDEX = 0;
    private static final int TE_INVENTORY_FIRST_SLOT_INDEX = VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT;

    // THIS YOU HAVE TO DEFINE!
    private static final int TE_INVENTORY_SLOT_COUNT = 0;  // must be the number of slots you have!


    public ItemStack quickMoveStack(Player playerIn, int pIndex)
    {
        Slot sourceSlot = slots.get(pIndex);
        if (!sourceSlot.hasItem()) return ItemStack.EMPTY;  //EMPTY_ITEM
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        // Check if the slot clicked is one of the vanilla container slots
        if (pIndex < VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT)
        {
            // This is a vanilla container slot so merge the resourceLocation into the tile inventory
            if (!moveItemStackTo(
                    sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX, TE_INVENTORY_FIRST_SLOT_INDEX
                            + TE_INVENTORY_SLOT_COUNT, false))
            {
                return ItemStack.EMPTY;  // EMPTY_ITEM
            }
        }
        else if (pIndex < TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT)
        {
            // This is a TE slot so merge the resourceLocation into the playerScores inventory
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT, false))
            {
                return ItemStack.EMPTY;
            }
        }
        else
        {
            return ItemStack.EMPTY;
        }
        // If resourceLocation size == 0 (the entire resourceLocation was moved) set slot contents to null
        if (sourceStack.getCount() == 0)
        {
            sourceSlot.set(ItemStack.EMPTY);
        }
        else
        {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player)
    {
        return stillValid(
                ContainerLevelAccess.create(level, sbe.getBlockPos()),
                player, SCBlocks.STAND.get());
    }
}
