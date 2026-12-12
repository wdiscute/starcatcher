package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.WeightedLootTable;
import com.wdiscute.starcatcher.fish.WeightedStack;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.fish.Treasure;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import com.wdiscute.utils.ScreenUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StarcatcherJeiFPRecipe extends AbstractRecipeCategory<StarcatcherJeiFPRecipe.Recipe>
{
    //vanilla button sprites, jei has no button preset for recipe layouts
    private static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/button"),
            Identifier.withDefaultNamespace("widget/button_disabled"),
            Identifier.withDefaultNamespace("widget/button_highlighted"));
    private static final ScreenRectangle BOOK_BUTTON = new ScreenRectangle(84, 1, 18, 18);
    public static final ScreenUtils.Image ARROW = new ScreenUtils.Image(Starcatcher.rl("textures/gui/jemi/arrow.png"), 16, 16);
    public final ItemStack stack = SCItems.GUIDE.toStack();
    public ItemStack rodIs;

    public StarcatcherJeiFPRecipe(IGuiHelper guiHelper)
    {
        super(
                Recipe.TYPE,
                Component.translatable("emi.category.starcatcher.fishing"),
                guiHelper.createDrawableItemLike(SCItems.ROD),
                98 + 16,
                20
        );
        rodIs = SCItems.ROD.get().getDefaultInstance();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        builder.addInputSlot(5, 2)
                .add(rodIs)
                .setStandardSlotBackground()
        ;

        if (!recipe.treasure.isEmpty())
            builder.addOutputSlot(64, 2)
                    .add(recipe.treasure)
                    .setStandardSlotBackground()
                    .addRichTooltipCallback((_, tooltip) ->
                    {
                        //the slot's tooltip takes priority over the category's, so the loot info goes here
                        tooltip.clear();
                        tooltip.addAll(recipe.treasureTooltips);
                    })
                    ;

        builder.addOutputSlot(44, 2)
                .add(recipe.fp.catchInfo().fish().toStack())
                .setStandardSlotBackground()
        ;
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        super.createRecipeExtras(builder, recipe, focuses);
        builder.addInputHandler(new Input(recipe));
    }

    public static class Input implements IJeiInputHandler
    {
        Recipe recipe;

        public Input(Recipe recipe)
        {
            this.recipe = recipe;
        }

        @Override
        public boolean handleInput(double mouseX, double mouseY, IJeiUserInput input)
        {
            if (input.isSimulate()) return true;

            //open in the guide if possible, otherwise the isolated page
            if (!FishingGuideScreen.tryOpenOnEntry(recipe.fp))
                Minecraft.getInstance().setScreenAndShow(new IsolatedJeiFPScreen(recipe, Minecraft.getInstance().gui.screen()));
            return true;
        }

        //book button click
        @Override
        public ScreenRectangle getArea()
        {
            return BOOK_BUTTON;
        }
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor g, double mouseX, double mouseY)
    {
        Font font = Minecraft.getInstance().font;
        ARROW.render(g, 25, 2);

        bookButton(g, mouseX, mouseY);

        //[!]
        if (recipe.fp.catchInfo().alwaysSpawnEntity())
            ScreenUtils.text(g, font, Component.literal("[!]").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)),
                    105, 12, 0xff000000, false);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, Recipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY)
    {
        //book hover
        if (BOOK_BUTTON.containsPoint((int) mouseX, (int) mouseY))
            tooltip.add(Component.translatable("emi.starcatcher.open_as_guide_entry"));

        //restrictions on arrow hover
        if (mouseX > 25 && mouseX < 25 + 16 && mouseY > 0 && mouseY < 16)
            tooltip.addAll(recipe.components);

        //[!] hover
        if (recipe.fp.catchInfo().alwaysSpawnEntity() && mouseX > 105 && mouseX < 105 + 9 && mouseY > 12 && mouseY < 12 + 9)
            tooltip.add(Component.translatable("emi.starcatcher.entity_entry", recipe.fp.getDisplayName()));
    }

    //vanilla style button with the guide on it, highlighted on hover
    public void bookButton(GuiGraphicsExtractor g, double mouseX, double mouseY)
    {
        boolean hovered = BOOK_BUTTON.containsPoint((int) mouseX, (int) mouseY);
        g.blitSprite(RenderPipelines.GUI_TEXTURED, BUTTON_SPRITES.get(true, hovered),
                BOOK_BUTTON.left(), BOOK_BUTTON.top(), BOOK_BUTTON.width(), BOOK_BUTTON.height());
        ScreenUtils.item(g, stack, BOOK_BUTTON.left() + 1, BOOK_BUTTON.top() + 1);
    }

    @Override
    public @Nullable Identifier getIdentifier(Recipe recipe)
    {
        return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Starcatcher.FISH_REGISTRY_KEY).getKey(recipe.fp);
    }

    public record Recipe(FishProperties fp, List<Component> components, List<Component> treasureTooltips,
                         Ingredient treasure)
    {
        public static Recipe of(FishProperties fp)
        {
            List<Component> restrictions = new ArrayList<>();
            List<Component> treasureTooltip = new ArrayList<>();

            Holder<FishProperties> holder = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Starcatcher.FISH_REGISTRY_KEY).wrapAsHolder(fp);
            Treasure treasure = holder.getData(SCDataMaps.TREASURE);

            if (treasure == null) treasure = Treasure.EMPTY;

            List<WeightedLootTable> lts = new ArrayList<>(treasure.lootTables());
            lts.sort(Comparator.comparingInt(WeightedLootTable::weight));
            lts = lts.reversed();

            if (!lts.isEmpty())
            {
                treasureTooltip.add(Component.translatable("emi.starcatcher.fp.loot_tables").withStyle(ChatFormatting.BOLD)
                        .append(Component.translatable("emi.starcatcher.fp.weight").withStyle(Style.EMPTY.withBold(false)).withStyle(ChatFormatting.DARK_GRAY)));
                for (WeightedLootTable lootTable : lts)
                {
                    treasureTooltip.add(Component.literal(lootTable.weight() + " - " + lootTable.resourceLocation().getNamespace() + ":" + lootTable.resourceLocation().getPath()));
                }
            }

            List<WeightedStack> stks = new ArrayList<>(treasure.stacks());
            stks.sort(Comparator.comparingInt(WeightedStack::weight));
            stks = stks.reversed();

            List<ItemStack> stacks = new ArrayList<>();

            stacks.add(SCItems.TREASURE.toStack());

            if (!stks.isEmpty())
            {
                stacks.removeFirst();

                if (!treasureTooltip.isEmpty())
                    treasureTooltip.add(Component.literal(""));

                treasureTooltip.add(Component.translatable("emi.starcatcher.fp.individual_items").withStyle(ChatFormatting.BOLD)
                        .append(Component.translatable("emi.starcatcher.fp.weight").withStyle(Style.EMPTY.withBold(false)).withStyle(ChatFormatting.DARK_GRAY)));
                for (WeightedStack weightedStack : stks)
                {
                    treasureTooltip.add(Component.literal(weightedStack.weight() + " - ").append(weightedStack.stack().toStack().getHoverName()));
                    stacks.add(weightedStack.stack().toStack());
                }
            }

            if (!treasure.blacklist().isEmpty())
            {
                if (!treasureTooltip.isEmpty())
                    treasureTooltip.add(Component.literal(""));

                treasureTooltip.add(Component.translatable("emi.starcatcher.fp.blacklisted_items").withStyle(ChatFormatting.BOLD));
                for (Ingredient ing : treasure.blacklist())
                {
                    HolderSet<Item> items = ing.getValues();
                    for (Holder<Item> item : items)
                    {
                        treasureTooltip.add(item.value().getName(item.value().getDefaultInstance()));
                    }
                }
            }

            Ingredient treasureIngredient;
            if ((!stacks.isEmpty() && !stacks.get(0).is(SCItems.TREASURE)) || !lts.isEmpty() || !treasure.blacklist().isEmpty())
                treasureIngredient = Ingredient.of(stacks.get(0).getItem());
            else
                treasureIngredient = Ingredient.of(SCItems.TREASURE);

            //aurora
            restrictions.add(fp.getDisplayName());

            //❌ Dimension
            //✅ Biome
            fp.restrictions().stream().filter(AbstractFishRestriction::isEnabled).forEach(o ->
                    restrictions.addAll(
                            o.getIndexHover(
                                    Minecraft.getInstance().level,
                                    fp,
                                    Minecraft.getInstance().player,
                                    AbstractFishRestriction.Context.JEMI)
                    )
            );

            return new Recipe(fp, restrictions, treasureTooltip, treasureIngredient);
        }

        public static final IRecipeType<Recipe> TYPE = IRecipeType.create(Starcatcher.rl("fishing"), Recipe.class);
    }
}
