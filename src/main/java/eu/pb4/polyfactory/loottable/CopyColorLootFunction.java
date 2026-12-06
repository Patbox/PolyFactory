package eu.pb4.polyfactory.loottable;

import com.mojang.serialization.MapCodec;
import eu.pb4.polyfactory.item.util.ColoredItem;
import eu.pb4.polyfactory.util.ColorProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class CopyColorLootFunction implements LootItemFunction {
    public static final CopyColorLootFunction INSTANCE = new CopyColorLootFunction();
    public static final MapCodec<CopyColorLootFunction> TYPE = MapCodec.unit(INSTANCE);


    @Override
    public MapCodec<? extends LootItemFunction> codec() {
        return TYPE;
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext lootContext) {
        if (stack.getItem() instanceof ColoredItem && lootContext.hasParameter(LootContextParams.BLOCK_ENTITY)) {
            if (lootContext.getOptional(LootContextParams.BLOCK_ENTITY) instanceof ColorProvider provider && !provider.isDefaultColor()) {
                ColoredItem.setColor(stack, provider.getColor());
            }
        }

        return stack;
    }

    @Override
    public void validate(ValidationContext context) {

    }
}
