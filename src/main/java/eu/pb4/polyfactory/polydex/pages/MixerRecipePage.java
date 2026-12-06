package eu.pb4.polyfactory.polydex.pages;

import eu.pb4.factorytools.api.recipe.CountedIngredient;
import eu.pb4.polydex.api.v1.recipe.*;
import eu.pb4.polyfactory.block.mechanical.machines.crafting.MixerBlockEntity;
import eu.pb4.polyfactory.fluid.FluidStack;
import eu.pb4.polyfactory.item.FactoryItems;
import eu.pb4.polyfactory.polydex.PolydexCompatImpl;
import eu.pb4.polyfactory.polydex.PolydexTextures;
import eu.pb4.polyfactory.recipe.input.FluidInputStack;
import eu.pb4.polyfactory.recipe.mixing.MixingRecipe;
import eu.pb4.polyfactory.ui.fluid.FluidTextures;
import eu.pb4.polyfactory.ui.GuiTextures;
import eu.pb4.polyfactory.ui.UiResourceCreator;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class MixerRecipePage<T extends MixingRecipe> extends PrioritizedRecipePage<T> {
    private static final Component REQUIRED_HEAT = Component.translatable("text.polyfactory.required_heat").withStyle(x -> x.withItalic(false));
    private final ItemStack ICON = FactoryItems.MIXER.getDefaultInstance();
    private final List<PolydexIngredient<?>> ingredients;
    private final PolydexStack<?>[] outputFluids;
    private final List<PolydexIngredient<?>> ingredientsVisual;
    private final float fluidVisualMult;

    @Override
    public @Nullable Component texture(ServerPlayer player) {
        return Component.empty()
                .append(PolydexTextures.MIXER)
                .append(Component.literal("" + GuiTextures.POLYDEX_OFFSET_N + GuiTextures.MIXER_POLYDEX_FLUID_OFFSET_1).setStyle(UiResourceCreator.STYLE))
                .append(FluidTextures.MIXER_POLYDEX.render((a) -> {
                    for (var x : getFluidInput()) {
                        a.accept(x.instance(), (float) (x.required() / (double) MixerBlockEntity.FLUID_CAPACITY) * this.fluidVisualMult);
                    }
                }))
                .append(Component.literal("" + GuiTextures.MIXER_POLYDEX_FLUID_OFFSET_2).setStyle(UiResourceCreator.STYLE))
                .append(FluidTextures.MIXER_POLYDEX.render((a) -> {
                    for (var x : getFluidOutput()) {
                        a.accept(x.instance(), (float) (x.amount() / (double) MixerBlockEntity.FLUID_CAPACITY) * this.fluidVisualMult);
                    }
                }))
                .append(Component.literal("" + GuiTextures.MIXER_POLYDEX_FLUID_OFFSET_N + GuiTextures.POLYDEX_OFFSET).setStyle(UiResourceCreator.STYLE));
    }

    @Override
    public ItemStack getOutput(@Nullable PolydexEntry polydexEntry, MinecraftServer minecraftServer) {
        var out = getItemOutput();
        return out.isEmpty() ? ItemStack.EMPTY : out.getFirst().getBacking().copy();
    }

    protected abstract List<FluidInputStack> getFluidInput();

    protected abstract List<CountedIngredient> getItemInput();

    protected abstract List<FluidStack<?>> getFluidOutput();

    protected abstract List<PolydexStack<ItemStack>> getItemOutput();

    protected abstract float getMaxTemperature();

    protected abstract float getMinimumTemperature();

    protected abstract double getOptimalSpeed();

    protected abstract double getMinimumSpeed();

    public MixerRecipePage(RecipeHolder<T> recipe) {
        super(recipe);
        this.ingredients = PolydexCompatImpl.createIngredients(getItemInput(), getFluidInput());
        this.ingredientsVisual = PolydexCompatImpl.createIngredients(getItemInput());
        this.outputFluids = PolydexCompatImpl.createFluids(getFluidOutput()).toArray(new PolydexStack[0]);

        var fluidsTotalA = 0;
        var fluidsTotalB = 0;

        for (var fluid : getFluidInput()) {
            fluidsTotalB += (int) fluid.required();
        }

        for (var fluid : getFluidOutput()) {
            fluidsTotalA += (int) fluid.amount();
        }

        var fluidsTotal = Math.max(fluidsTotalA, fluidsTotalB);

        if (fluidsTotal < FluidConstants.BLOCK / 2) {
            this.fluidVisualMult = (float) (FluidConstants.BLOCK / 2) / fluidsTotal;
        } else {
            this.fluidVisualMult = 1;
        }
    }

    @Override
    public ItemStack typeIcon(ServerPlayer player) {
        return ICON;
    }

    @Override
    public ItemStack entryIcon(@Nullable PolydexEntry entry, ServerPlayer player) {
        var x = super.entryIcon(entry, player);
        if (x.isEmpty() && this.outputFluids.length != 0) {
            return this.outputFluids[0].toTypeDisplayItemStack(player);
        }

        return x;
    }

    @Override
    public List<PolydexIngredient<?>> ingredients() {
        return ingredients;
    }

    @Override
    public boolean isOwner(MinecraftServer server, PolydexEntry entry) {
        for (var x : this.outputFluids) {
            if (entry.isPartOf(x)) {
                return true;
            }
        }

        return super.isOwner(server, entry);
    }

    @Override
    public void createPage(@Nullable PolydexEntry entry, ServerPlayer player, PageBuilder layer) {
        for (int i = 0; i < 6; i++) {
            if (i < this.ingredientsVisual.size()) {
                layer.setIngredient(2 + i % 2, 1 + i / 2, this.ingredientsVisual.get(i));
            } else {
                layer.setEmpty(2 + i % 2, 1 + i / 2);
            }
        }
        if (!getFluidInput().isEmpty()) {
            var fluid = GuiTextures.EMPTY_BUILDER.get();
            fluid.setName(Component.translatable("text.polyfactory.polydex.required_fluids"));
            for (var stack : getFluidInput()) {
                fluid.addLoreLine(stack.toTextRequired().setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
            }

            layer.set(1, 1, fluid);
            layer.set(1, 2, fluid);
            layer.set(1, 3, fluid);
        }

        if (!getFluidOutput().isEmpty()) {
            var fluid = GuiTextures.EMPTY_BUILDER.get();
            fluid.setName(Component.translatable("text.polyfactory.polydex.created_fluids"));
            for (var stack : getFluidOutput()) {
                fluid.addLoreLine(stack.toTextRequired().setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false)));
            }

            layer.set(7, 1, fluid);
            layer.set(7, 2, fluid);
            layer.set(7, 3, fluid);
        }

        var out = this.getItemOutput();
        for (var i = 0; i < Math.min(out.size(), 6); i++) {
            layer.setOutput(6 + i % 2, 2 + i / 2, out.get(i));
        }

        layer.set(8, 2, PolydexCompatImpl.requiredRotation(this.getMinimumSpeed(), this.getOptimalSpeed(), MixerBlockEntity::getActiveStress));
        layer.set(5, 3, GuiElementBuilder.from(GuiTextures.EMPTY.asStack()).setName(REQUIRED_HEAT).asStack());
        layer.set(4, 3,
                GuiTextures.TEMPERATURE_OFFSET_RIGHT.getNamed(Math.clamp(getMinimumTemperature(), -1, 1), REQUIRED_HEAT),
                GuiTextures.TEMPERATURE_OFFSET_RIGHT.getNamed(Math.clamp(getMaxTemperature(), -1, 1), REQUIRED_HEAT));

    }
}
