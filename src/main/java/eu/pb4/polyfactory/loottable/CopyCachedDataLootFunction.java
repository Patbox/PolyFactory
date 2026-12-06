package eu.pb4.polyfactory.loottable;

import com.mojang.serialization.MapCodec;
import eu.pb4.polyfactory.block.data.util.DataCache;
import eu.pb4.polyfactory.item.FactoryDataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class CopyCachedDataLootFunction implements LootItemFunction {
    public static final CopyCachedDataLootFunction INSTANCE = new CopyCachedDataLootFunction();
    public static final MapCodec<CopyCachedDataLootFunction> TYPE = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<? extends LootItemFunction> codec() {
        return TYPE;
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext lootContext) {
        if (lootContext.hasParameter(LootContextParams.BLOCK_ENTITY)) {
            if (lootContext.getOptional(LootContextParams.BLOCK_ENTITY) instanceof DataCache provider && provider.getCachedData() != null && !provider.getCachedData().isEmpty()) {
                stack.set(FactoryDataComponents.STORED_DATA, provider.getCachedData());
            }
        }

        return stack;
    }

    @Override
    public void validate(ValidationContext context) {

    }
}
