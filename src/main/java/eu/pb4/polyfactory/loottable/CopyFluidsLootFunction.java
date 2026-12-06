package eu.pb4.polyfactory.loottable;

import com.mojang.serialization.MapCodec;
import eu.pb4.polyfactory.block.fluids.FluidContainerOwner;
import eu.pb4.polyfactory.item.FactoryDataComponents;
import eu.pb4.polyfactory.item.component.FluidComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class CopyFluidsLootFunction implements LootItemFunction {
    public static final CopyFluidsLootFunction INSTANCE = new CopyFluidsLootFunction();
    public static final MapCodec<CopyFluidsLootFunction> TYPE = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<? extends LootItemFunction> codec() {
        return TYPE;
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext lootContext) {
        if (lootContext.hasParameter(LootContextParams.BLOCK_ENTITY)) {
            if (lootContext.getOptional(LootContextParams.BLOCK_ENTITY) instanceof FluidContainerOwner container) {
                var main = container.getMainFluidContainer();
                if (main != null){
                    stack.set(FactoryDataComponents.FLUID, FluidComponent.copyFrom(main));
                }
            }
        }

        return stack;
    }

    @Override
    public void validate(ValidationContext context) {

    }
}
