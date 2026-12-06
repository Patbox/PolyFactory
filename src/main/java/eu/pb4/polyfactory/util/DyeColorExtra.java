package eu.pb4.polyfactory.util;

import eu.pb4.polyfactory.item.util.ColoredItem;
import eu.pb4.polyfactory.item.FactoryItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

public interface DyeColorExtra {
    Int2ObjectMap<DyeColor> BY_COLOR = Util.make(new Int2ObjectOpenHashMap<>(), map -> {
        for (var color : DyeColor.VALUES) {
            map.put(CommonColors.TEXTURE_TINT_COLORS.pick(color), color);
            map.put(CommonColors.TEXTURE_TINT_COLORS.pick(color) & 0xFFFFFF, color);
        }
    });

    static boolean hasLang(int color) {
        return FactoryColors.YTTR_TEAL == color || BY_COLOR.get(color) != null;
    }

    int polyfactory$getColor();

    static int getColor(DyeColor color) {
        return CommonColors.TEXTURE_TINT_COLORS.pick(color);
    }

    static int getColor(ItemStack stack) {
        if (stack.is(FactoryItems.ARTIFICIAL_DYE)) {
            return ColoredItem.getColor(stack);
        }

        return stack.has(DataComponents.DYE) ? getColor(stack.get(DataComponents.DYE)) : -1;
    }
}
