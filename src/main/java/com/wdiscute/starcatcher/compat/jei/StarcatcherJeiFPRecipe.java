package com.wdiscute.starcatcher.compat.jei;

import com.google.common.collect.Lists;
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
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class StarcatcherJeiFPRecipe extends AbstractRecipeCategory<StarcatcherJeiFPRecipe.Recipe>
{
    //vanilla button sprites, jei has no button preset for recipe layouts
    //1.20.1 has no gui sprites, buttons are nine sliced from the widgets texture
    private static final ResourceLocation BUTTON_TEXTURE = new ResourceLocation("textures/gui/widgets.png");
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
                .addItemStack(rodIs)
                .setStandardSlotBackground()
        ;

        if (!recipe.treasure.isEmpty())
            builder.addOutputSlot(64, 2)
                    .addIngredients(recipe.treasure)
                    .setStandardSlotBackground()
                    .addRichTooltipCallback((recipeSlotView, tooltip) ->
                    {
                        //the slot's tooltip takes priority over the category's, so the loot info goes here
                        tooltip.clear();
                        tooltip.addAll(recipe.treasureTooltips);
                    })
                    ;

        builder.addOutputSlot(44, 2)
                .addItemStack(recipe.fp.catchInfo().fish().toStack())
                .setStandardSlotBackground()
        ;
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        //book button click
        builder.addInputHandler(new IJeiInputHandler()
        {
            @Override
            public ScreenRectangle getArea()
            {
                return BOOK_BUTTON;
            }

            @Override
            public boolean handleInput(double mouseX, double mouseY, IJeiUserInput input)
            {
                if (input.isSimulate()) return true;

                //open in the guide if possible, otherwise the isolated page
                if (!FishingGuideScreen.tryOpenOnEntry(recipe.fp))
                    Minecraft.getInstance().setScreen(new IsolatedJeiFPScreen(recipe, Minecraft.getInstance().screen));
                return true;
            }
        });
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics g, double mouseX, double mouseY)
    {
        Font font = Minecraft.getInstance().font;
        ARROW.render(g, 25, 2);

        bookButton(g, mouseX, mouseY);

        //restrictions on arrow hover
        if (mouseX > 25 && mouseX < 25 + 16 && mouseY > 0 && mouseY < 16)
            ScreenUtils.Tooltip.set(recipe.components);

        //[!] + hover
        if (recipe.fp.catchInfo().alwaysSpawnEntity())
        {
            ScreenUtils.text(g, font, Component.literal("[!]").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)),
                    105, 12, 0xff000000, false);

            if (mouseX > 105 && mouseX < 105 + 9 && mouseY > 12 && mouseY < 12 + 9)
                ScreenUtils.Tooltip.set(Component.translatable("emi.starcatcher.entity_entry", recipe.fp.getDisplayName()));
        }

        ScreenUtils.Tooltip.render(g, font, (int) mouseX, (int) mouseY);
    }

    //vanilla style button with the guide on it, highlighted on hover
    public void bookButton(GuiGraphics g, double mouseX, double mouseY)
    {
        //1.20.1's ScreenRectangle has no containsPoint
        boolean hovered = mouseX >= BOOK_BUTTON.left() && mouseX < BOOK_BUTTON.right() && mouseY >= BOOK_BUTTON.top() && mouseY < BOOK_BUTTON.bottom();
        //same as vanilla's AbstractButton, v 66 is the normal button and 86 the highlighted one
        int v = hovered ? 86 : 66;
        g.blitNineSliced(BUTTON_TEXTURE, BOOK_BUTTON.left(), BOOK_BUTTON.top(), BOOK_BUTTON.width(), BOOK_BUTTON.height(), 20, 4, 200, 20, 0, v);
        ScreenUtils.item(g, stack, BOOK_BUTTON.left() + 1, BOOK_BUTTON.top() + 1);

        if (hovered)
            ScreenUtils.Tooltip.set(Component.translatable("emi.starcatcher.open_as_guide_entry"));
    }

    @Override
    public ResourceLocation getRegistryName(Recipe recipe)
    {
        return Minecraft.getInstance().level.registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).getKey(recipe.fp);
    }

    public record Recipe(FishProperties fp, List<Component> components, List<Component> treasureTooltips,
                         Ingredient treasure)
    {
        public static Recipe of(FishProperties fp)
        {
            List<Component> restrictions = new ArrayList<>();
            List<Component> treasureTooltip = new ArrayList<>();

            Holder<FishProperties> holder = Minecraft.getInstance().level.registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).wrapAsHolder(fp);
            Treasure treasure = holder.getData(SCDataMaps.TREASURE);

            if (treasure == null) treasure = Treasure.EMPTY;

            List<WeightedLootTable> lts = new ArrayList<>(treasure.lootTables());
            lts.sort(Comparator.comparingInt(WeightedLootTable::weight));
            lts = Lists.reverse(lts);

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
            stks = Lists.reverse(stks);

            List<ItemStack> stacks = new ArrayList<>();

            stacks.add(SCItems.TREASURE.toStack());

            if (!stks.isEmpty())
            {
                stacks.remove(0);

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
                    ItemStack[] items = ing.getItems();
                    for (ItemStack item : items)
                    {
                        treasureTooltip.add(item.getHoverName());
                    }
                }
            }

            Ingredient treasureIngredient;
            if ((!stacks.isEmpty() && !stacks.get(0).is(SCItems.TREASURE)) || !lts.isEmpty() || !treasure.blacklist().isEmpty())
                treasureIngredient = Ingredient.of(stacks.stream());
            else
                treasureIngredient = Ingredient.EMPTY;

            //aurora
            restrictions.add(fp.getDisplayName());

            // Dimension
            // Biome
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

        public static final RecipeType<Recipe> TYPE = new RecipeType<>(Starcatcher.rl("fishing"), Recipe.class);
    }
}
