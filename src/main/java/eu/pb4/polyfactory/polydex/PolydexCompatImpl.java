package eu.pb4.polyfactory.polydex;

import eu.pb4.factorytools.api.block.MultiBlock;
import eu.pb4.factorytools.api.recipe.CountedIngredient;
import eu.pb4.factorytools.api.recipe.OutputStack;
import eu.pb4.polydex.api.v1.hover.HoverDisplayBuilder;
import eu.pb4.polydex.api.v1.recipe.*;
import eu.pb4.polydex.impl.PolydexImpl;
import eu.pb4.polydex.impl.book.view.crafting.ShapelessCraftingRecipePage;
import eu.pb4.polyfactory.block.mechanical.RotationUser;
import eu.pb4.polyfactory.block.mechanical.machines.TallItemMachineBlock;
import eu.pb4.polyfactory.block.network.NetworkComponent;
import eu.pb4.polyfactory.block.other.FilledStateProvider;
import eu.pb4.polyfactory.block.other.MachineInfoProvider;
import eu.pb4.polyfactory.fluid.FactoryFluids;
import eu.pb4.polyfactory.fluid.FluidInstance;
import eu.pb4.polyfactory.fluid.FluidStack;
import eu.pb4.polyfactory.item.FactoryDataComponents;
import eu.pb4.polyfactory.item.FactoryItemTags;
import eu.pb4.polyfactory.item.FactoryItems;
import eu.pb4.polyfactory.item.component.FluidComponent;
import eu.pb4.polyfactory.item.util.ColoredItem;
import eu.pb4.polyfactory.other.FactoryRegistries;
import eu.pb4.polyfactory.polydex.pages.*;
import eu.pb4.polyfactory.recipe.ColoringCraftingRecipe;
import eu.pb4.polyfactory.recipe.CraftingWithLeftoverRecipe;
import eu.pb4.polyfactory.recipe.ShapelessComponentCopyRecipe;
import eu.pb4.polyfactory.recipe.casting.SimpleCastingRecipe;
import eu.pb4.polyfactory.recipe.casting.SimpleCauldronCastingRecipe;
import eu.pb4.polyfactory.recipe.drain.SimpleDrainRecipe;
import eu.pb4.polyfactory.recipe.fermenting.SimpleFermentingRecipe;
import eu.pb4.polyfactory.recipe.grinding.SimpleGrindingRecipe;
import eu.pb4.polyfactory.recipe.input.FluidInputStack;
import eu.pb4.polyfactory.recipe.mixing.BrewingMixingRecipe;
import eu.pb4.polyfactory.recipe.mixing.GenericMixingRecipe;
import eu.pb4.polyfactory.recipe.mixing.RatedFluidMixingMixingRecipe;
import eu.pb4.polyfactory.recipe.mixing.TransformMixingRecipe;
import eu.pb4.polyfactory.recipe.press.GenericPressRecipe;
import eu.pb4.polyfactory.recipe.sawmill.SimpleSawmillRecipe;
import eu.pb4.polyfactory.recipe.smeltery.SimpleSmelteryRecipe;
import eu.pb4.polyfactory.recipe.spout.SimpleSpoutRecipe;
import eu.pb4.polyfactory.recipe.trommel.SimpleTrommelRecipe;
import eu.pb4.polyfactory.ui.GuiTextures;
import eu.pb4.polyfactory.ui.GuiUtils;
import eu.pb4.polyfactory.util.BlockStateNameProvider;
import eu.pb4.polyfactory.util.DebugTextProvider;
import eu.pb4.polyfactory.util.DyeColorExtra;
import eu.pb4.polyfactory.util.FactoryUtil;
import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.ItemStackBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.text.DecimalFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.Collectors;

import static eu.pb4.polyfactory.ModInit.id;

public class PolydexCompatImpl {
    public static final PolydexCategory MOLDMAKING_CATEGORY = PolydexCategory.of(id("moldmaking"));
    private static final HoverDisplayBuilder.ComponentType MACHINE_STATE = Util.make(() -> {
        //noinspection ResultOfMethodCallIgnored
        HoverDisplayBuilder.NAME.index();

        return HoverDisplayBuilder.ComponentType.of(id("machine_state"), true);
    });
    private static final HoverDisplayBuilder.ComponentType FILLED = HoverDisplayBuilder.ComponentType.of(id("filled_amount"), HoverDisplayBuilder.ComponentType.Visibility.ALWAYS);
    private static final HoverDisplayBuilder.ComponentType DEBUG_DATA = HoverDisplayBuilder.ComponentType.of(id("debug_data"), HoverDisplayBuilder.ComponentType.Visibility.NEVER);

    public static void register() {
        PolydexPage.registerRecipeViewer(GenericPressRecipe.class, PressRecipePage::new);
        PolydexPage.registerRecipeViewer(GenericMixingRecipe.class, GenericMixerRecipePage::new);
        PolydexPage.registerRecipeViewer(RatedFluidMixingMixingRecipe.class, RatedFluidMixerRecipePage::new);
        PolydexPage.registerRecipeViewer(TransformMixingRecipe.class, TransformMixerRecipePage::new);
        PolydexPage.registerRecipeViewer(BrewingMixingRecipe.class, BrewingMixerRecipePage::new);

        PolydexPage.registerRecipeViewer(SimpleGrindingRecipe.class, SimpleGrindingRecipePage::new);

        PolydexPage.registerRecipeViewer(SimpleTrommelRecipe.class, SimpleTrommelRecipePage::new);
        PolydexPage.registerRecipeViewer(SimpleSawmillRecipe.class, SimpleSawmillRecipePage::new);

        PolydexPage.registerRecipeViewer(ColoringCraftingRecipe.class, ColoringCraftingRecipePage::new);
        //noinspection unchecked
        PolydexPage.registerRecipeViewer(ShapelessComponentCopyRecipe.class, (x) -> new ShapelessCraftingRecipePage((RecipeHolder<ShapelessRecipe>) (Object) x));
        PolydexPage.registerRecipeViewer(SimpleSpoutRecipe.class, SimpleSpoutRecipePage::new);
        PolydexPage.registerRecipeViewer(SimpleCastingRecipe.class, SimpleCastingRecipePage::new);
        PolydexPage.registerRecipeViewer(SimpleCauldronCastingRecipe.class, SimpleCauldronCastingRecipePage::new);
        PolydexPage.registerRecipeViewer(SimpleDrainRecipe.class, SimpleDrainRecipePage::new);
        PolydexPage.registerRecipeViewer(SimpleSmelteryRecipe.class, SimpleSmelteryRecipePage::new);
        PolydexPage.registerRecipeViewer(SimpleFermentingRecipe.class, SimpleFermentingRecipePage::new);
        //noinspection RedundantCast
        PolydexPage.registerRecipeViewer((Class<? extends Recipe<?>>) (Object) CraftingWithLeftoverRecipe.class,
                x -> PolydexImpl.RECIPE_VIEWS.get(((CraftingWithLeftoverRecipe) x.value()).backingRecipe().getClass()).apply(new RecipeHolder<Recipe<?>>(
                        (ResourceKey<Recipe<?>>) (Object) x.id(),
                        (Recipe<?>) (Object) ((CraftingWithLeftoverRecipe) x.value()).backingRecipe())));
        PolydexPage.register(PolydexCompatImpl::createPages);

        PolydexEntry.registerProvider(PolydexCompatImpl::createFluidEntries);
        PolydexEntry.registerEntryCreator(FactoryItems.SPRAY_CAN, PolydexCompatImpl::seperateColoredItems);
        PolydexEntry.registerEntryCreator(FactoryItems.CABLE, PolydexCompatImpl::seperateColoredItems);
        PolydexEntry.registerEntryCreator(FactoryItems.LAMP, PolydexCompatImpl::seperateColoredItems);
        PolydexEntry.registerEntryCreator(FactoryItems.INVERTED_LAMP, PolydexCompatImpl::seperateColoredItems);
        PolydexEntry.registerEntryCreator(FactoryItems.FIXTURE_LAMP, PolydexCompatImpl::seperateColoredItems);
        PolydexEntry.registerEntryCreator(FactoryItems.INVERTED_FIXTURE_LAMP, PolydexCompatImpl::seperateColoredItems);
        PolydexEntry.registerEntryCreator(FactoryItems.CAGED_LAMP, PolydexCompatImpl::seperateColoredItems);
        PolydexEntry.registerEntryCreator(FactoryItems.INVERTED_CAGED_LAMP, PolydexCompatImpl::seperateColoredItems);
        PolydexEntry.registerEntryCreator(FactoryItems.BRITTLE_POTION, PolydexImpl::seperateCustomPotion);
        PolydexEntry.registerEntryCreator(FactoryItems.PORTABLE_FLUID_TANK, PolydexCompatImpl::seperateFluidItems);
        PolydexEntry.registerEntryCreator(FactoryItems.CANISTER, PolydexCompatImpl::seperateFluidItems);
        HoverDisplayBuilder.register(PolydexCompatImpl::stateAccurateNames);
    }

    private static void createFluidEntries(MinecraftServer server, PolydexEntry.EntryConsumer consumer) {
        for (var fluid : FactoryRegistries.FLUID_TYPES) {
            if (fluid.dataCodec() == Unit.CODEC) {
                consumer.accept(PolydexEntry.of(FactoryRegistries.FLUID_TYPES.getKey(fluid), new PolydexFluidStack(fluid.defaultInstance(), 0, 1)));
            }
        }

        for (var potion : BuiltInRegistries.POTION.asHolderIdMap()) {
            consumer.accept(PolydexEntry.of(id("potion/" + potion.unwrapKey().get().identifier().toDebugFileName()),
                    new PolydexFluidStack(FactoryFluids.POTION.toInstance(PotionContents.EMPTY.withPotion(potion)), 0, 1)));
        }
    }

    private static void createPages(MinecraftServer server, Consumer<PolydexPage> polydexPageConsumer) {
        var tag = server.registryAccess().lookupOrThrow(Registries.ITEM).getTagOrEmpty(FactoryItemTags.SHAPEABLE_CLAY_MOLDS);
        var clay = new PolydexIngredientList<>(PolydexStack.of(Items.CLAY), PolydexStack.of(new ItemStack(Items.CLAY_BALL, 4)), PolydexIngredient.of(Ingredient.of(HolderSet.direct(FactoryUtil.collect(tag)))));
        for (var item : tag) {
            var id = item.unwrapKey().orElseThrow().identifier().withPrefix("moldmaking_table/");
            polydexPageConsumer.accept(new MoldMakingRecipePage(id, clay, PolydexStack.of(item.value())));
        }
    }

    private static PolydexEntry seperateColoredItems(ItemStack stack) {
        var color = ColoredItem.getColor(stack);
        var dye = DyeColorExtra.BY_COLOR.get(color);
        Identifier baseId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (dye != null) {
            baseId = baseId.withSuffix("/" + dye.getSerializedName());
        }
        return PolydexEntry.of(baseId, stack, PolydexCompatImpl::isSameColoredObject);
    }

    private static boolean isSameColoredObject(PolydexEntry polydexEntry, PolydexStack<?> polydexStack) {
        if (polydexStack.getBacking() instanceof ItemStack stack) {
            var base = (ItemStack) polydexEntry.stack().getBacking();
            if (!base.is(stack.getItem())) {
                return false;
            }

            if (ColoredItem.hasColor(base) && ColoredItem.hasColor(stack) && !ColoredItem.isDefaultColored(stack)) {
                return ColoredItem.getColor(base) == ColoredItem.getColor(stack);
            }

            return true;
        }

        return polydexEntry.stack().matches(polydexStack, true);
    }

    private static PolydexEntry seperateFluidItems(ItemStack stack) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        var fluids = stack.getOrDefault(FactoryDataComponents.FLUID, FluidComponent.DEFAULT);
        if (fluids.isEmpty()) {
            return PolydexEntry.of(id, stack, PolydexCompatImpl::isSameFluidObject);
        }

        return PolydexEntry.of(id.withSuffix("/" + fluids.fluids().stream().sorted(Comparator.comparing(x -> x.getName().getString())).map((instance) -> {
            var base = Objects.requireNonNull(FactoryRegistries.FLUID_TYPES.getKey(instance.type())).toDebugFileName();
            if (instance.type().defaultData() == Unit.INSTANCE) {
                return base;
            } else if (instance.data() instanceof PotionContents potion) {
                if (potion.potion().isPresent() && potion.potion().get().unwrapKey().isPresent()) {
                    return base + "_" + potion.potion().get().unwrapKey().get().identifier().toDebugFileName();
                }

                return base + "_" + potion.hashCode();
            }
            return base + "_" + instance.hashCode();
        }).collect(Collectors.joining("/"))), stack, PolydexCompatImpl::isSameFluidObject);
    }

    private static boolean isSameFluidObject(PolydexEntry polydexEntry, PolydexStack<?> polydexStack) {
        if (polydexStack.getBacking() instanceof ItemStack stack) {
            var base = (ItemStack) polydexEntry.stack().getBacking();
            if (!base.is(stack.getItem())) {
                return false;
            }

            return Objects.equals(stack.getOrDefault(FactoryDataComponents.FLUID, FluidComponent.DEFAULT).fluids(),
                    base.getOrDefault(FactoryDataComponents.FLUID, FluidComponent.DEFAULT).fluids());
        }

        return polydexEntry.stack().matches(polydexStack, true);
    }

    private static void stateAccurateNames(HoverDisplayBuilder hoverDisplayBuilder) {
        var target = hoverDisplayBuilder.getTarget();
        if (target.hasTarget() && target.entity() == null
                && target.blockState().getBlock() instanceof BlockStateNameProvider provider) {
            hoverDisplayBuilder.setComponent(HoverDisplayBuilder.NAME, provider.getName(target.player().level(), target.pos(), target.blockState(), target.blockEntity()));
        }

        if (target.blockState().getBlock() instanceof NetworkComponent.Rotational) {
            var rot = RotationUser.getRotation(target.player().level(), target.pos()).getStateText();
            if (rot != null) {
                hoverDisplayBuilder.setComponent(MACHINE_STATE, rot);
            }
        }

        BlockEntity entity = target.blockEntity();
        if (entity == null) {
            if (target.blockState().getBlock() instanceof MultiBlock multiBlock) {
                entity = target.player().level().getBlockEntity(multiBlock.getCenter(target.blockState(), target.pos()));
            } else if (target.blockState().getBlock() instanceof TallItemMachineBlock
                    && target.blockState().getValue(TallItemMachineBlock.PART) == TallItemMachineBlock.Part.TOP) {
                entity = target.player().level().getBlockEntity(target.pos().below());
            }
        }

        if (entity instanceof MachineInfoProvider provider) {
            var text = provider.getCurrentState();
            if (text != null) {
                hoverDisplayBuilder.setComponent(MACHINE_STATE, text);
            }
        }

        if (entity instanceof DebugTextProvider provider) {
            var text = provider.getDebugText();
            if (text != null) {
                hoverDisplayBuilder.setComponent(DEBUG_DATA, text);
            }
        }

        if (entity instanceof FilledStateProvider provider) {
            var text = provider.getFilledStateText();
            if (text != null) {
                hoverDisplayBuilder.setComponent(FILLED, Component.empty().append(text).withColor(0xd6d6d6));
            }
        } else if (target.blockState().getBlock() instanceof FilledStateProvider.Remote remote
                && remote.getFilledStateProvider(target.player().level(), target.pos(), target.blockState(), target.blockEntity()) instanceof FilledStateProvider provider) {
            var text = provider.getFilledStateText();
            if (text != null) {
                hoverDisplayBuilder.setComponent(FILLED, Component.empty().append(text).withColor(0xd6d6d6));
            }
        }

    }

    public static GuiElement getButton(RecipeType<?> type) {
        var category = PolydexCategory.of(type);
        return GuiTextures.POLYDEX_BUTTON.get()
                .setName(Component.translatable("text.polyfactory.recipes"))
                .setCallback((index, type1, action, gui) -> {
                    PolydexPageUtils.openCategoryUi(gui.getPlayer(), category, gui::open);
                    GuiUtils.playClickSound(gui.getPlayer());
                }).build();
    }

    public static List<PolydexIngredient<?>> createIngredients(CountedIngredient... input) {
        return createIngredients(List.of(input));
    }

    public static List<PolydexIngredient<?>> createIngredients(List<CountedIngredient> input) {
        var list = new ArrayList<PolydexIngredient<?>>(input.size());
        for (var x : input) {
            list.add(PolydexIngredient.of(x.ingredient().orElse(null), Math.max(x.count(), 1), 1));
        }
        return list;
    }

    public static List<PolydexIngredient<?>> createIngredients(List<CountedIngredient> input, List<FluidInputStack> fluids) {
        var list = new ArrayList<PolydexIngredient<?>>(input.size());
        for (var x : input) {
            list.add(PolydexIngredient.of(x.ingredient().orElse(null), Math.max(x.count(), 1), 1));
        }
        for (var x : fluids) {
            list.add(new PolydexFluidStack(x.instance(), x.required(), 1));
        }
        return list;
    }

    public static List<PolydexIngredient<?>> createIngredientsReg(List<CountedIngredient> input, List<FluidStack<?>> fluids) {
        var list = new ArrayList<PolydexIngredient<?>>(input.size());
        for (var x : input) {
            list.add(PolydexIngredient.of(x.ingredient().orElse(null), Math.max(x.count(), 1), 1));
        }
        for (var x : fluids) {
            list.add(new PolydexFluidStack(x.instance(), x.amount(), 1));
        }
        return list;
    }

    public static List<PolydexStack<FluidInstance<?>>> createFluids(List<FluidStack<?>> fluids) {
        var list = new ArrayList<PolydexStack<FluidInstance<?>>>(fluids.size());
        for (var x : fluids) {
            list.add(new PolydexFluidStack(x.instance(), x.amount(), 1));
        }
        return list;
    }

    public static PolydexStack<ItemStack>[] createOutput(List<OutputStack> output) {
        var list = new ArrayList<PolydexStack<?>>(output.size());
        for (var x : output) {
            list.add(PolydexStack.of(x.stack().create().copyWithCount(x.stack().count() * x.roll()), x.chance()));
        }
        return list.toArray(new PolydexStack[0]);
    }

    public static PolydexStack<?>[] createOutput(List<OutputStack> output, List<FluidStack<?>> fluids) {
        var list = new ArrayList<PolydexStack<?>>(output.size());
        for (var x : output) {
            list.add(PolydexStack.of(x.stack().create().copyWithCount(x.stack().count() * x.roll()), x.chance()));
        }
        for (var x : fluids) {
            list.add(new PolydexFluidStack(x.instance(), x.amount(), 1));
        }
        return list.toArray(new PolydexStack[0]);
    }

    public static void openUsagePage(ServerPlayer player, Identifier entry, Runnable runnable) {
        var val = PolydexPageUtils.getEntry(entry);
        if (val != null) {
            PolydexPageUtils.openUsagesListUi(player, val, runnable);
        }
    }

    public static void openResultPage(ServerPlayer player, Identifier entry, Runnable runnable) {
        var val = PolydexPageUtils.getEntry(entry);
        if (val != null) {
            PolydexPageUtils.openRecipeListUi(player, val, runnable);
        }
    }

    public static void openCategoryPage(ServerPlayer player, Identifier category, Runnable runnable) {
        var val = PolydexImpl.CATEGORY_BY_ID.get(category);
        if (val != null) {
            PolydexPageUtils.openCategoryUi(player, val, runnable);
        }
    }

    public static ItemStack requiredRotation(double minSpeed, double optSpeed, double stress) {
        var format = DecimalFormat.getInstance(Locale.ROOT);
        format.setMaximumFractionDigits(2);

        return new ItemStackBuilder(FactoryItems.STEEL_GEAR.builtInRegistryHolder().key().identifier())
                .hideDefaultTooltip()
                .setItemName(Component.translatable("text.polyfactory.polydex.required_stress", format.format(stress)))
                .addLoreLine(Component.translatable("text.polyfactory.polydex.minimal_speed", format.format(minSpeed / 360 * 60 * 20)))
                .addLoreLine(Component.translatable("text.polyfactory.polydex.optimal_speed", format.format(optSpeed / 360 * 60 * 20)))
                .asStack();
    }

    public static ItemStack requiredRotation(double minSpeed, double optSpeed, DoubleTrinaryOperator stressOperation) {
        var format = DecimalFormat.getInstance(Locale.ROOT);
        format.setMaximumFractionDigits(2);

        return new ItemStackBuilder(FactoryItems.STEEL_GEAR.builtInRegistryHolder().key().identifier())
                .hideDefaultTooltip()
                .setName(Component.translatable("text.polyfactory.polydex.minimal_speed_with_stress",
                        format.format(minSpeed / 360 * 60 * 20), format.format(stressOperation.apply(minSpeed, optSpeed, 0))))
                .addLoreLine(Component.translatable("text.polyfactory.polydex.optimal_speed_with_stress",
                        format.format(optSpeed / 360 * 60 * 20), format.format(stressOperation.apply(minSpeed, optSpeed, 1))))
                .asStack();
    }

    public static ItemStack requiredRotation(double minSpeed, DoubleUnaryOperator stressOperation) {
        var format = DecimalFormat.getInstance(Locale.ROOT);
        format.setMaximumFractionDigits(2);

        return new ItemStackBuilder(FactoryItems.STEEL_GEAR.builtInRegistryHolder().key().identifier())
                .hideDefaultTooltip()
                .setName(Component.translatable("text.polyfactory.polydex.minimal_speed_with_stress",
                        format.format(minSpeed / 360 * 60 * 20), format.format(stressOperation.applyAsDouble(minSpeed))))
                .asStack();
    }


    public static ItemStack requiredRotationStress(double stress) {
        var format = DecimalFormat.getInstance(Locale.ROOT);
        format.setMaximumFractionDigits(2);

        return new ItemStackBuilder(FactoryItems.STEEL_GEAR.builtInRegistryHolder().key().identifier())
                .hideDefaultTooltip()
                .setName(Component.translatable("text.polyfactory.polydex.required_stress", format.format(1)))
                .asStack();
    }

    public interface DoubleTrinaryOperator {
        double apply(double minSpeed, double optSpeed, double range);
    }
}
