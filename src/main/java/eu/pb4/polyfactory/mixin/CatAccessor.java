package eu.pb4.polyfactory.mixin;

import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.gen.Invoker;

@org.spongepowered.asm.mixin.Mixin(net.minecraft.world.entity.animal.feline.Cat.class)
public interface CatAccessor {
    @Invoker
    void callSetCollarColor(final DyeColor color);
}
