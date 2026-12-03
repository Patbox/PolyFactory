package eu.pb4.polyfactory.mixin;

import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.gen.Invoker;

@org.spongepowered.asm.mixin.Mixin(net.minecraft.world.entity.animal.wolf.Wolf.class)
public interface WolfAccessor {
    @Invoker
    void callSetCollarColor(final DyeColor color);
}
