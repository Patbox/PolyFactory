package eu.pb4.polyfactory.mixin.util;

import eu.pb4.polyfactory.util.WoodTypeValues;
import eu.pb4.polyfactory.util.WoodUtil;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.BuiltinRegistryBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuiltinRegistryBuilder.class)
public class BuiltinRegistriesMixin {
    @Shadow
    @Final
    private WritableRegistry<WritableRegistry<?>> registry;

    @Inject(method = "freeze", at = @At("HEAD"))
    private void searchForModdedWood(CallbackInfo ci) {
        if (this.registry.containsKey(Registries.BLOCK.identifier())) {
            WoodTypeValues.VALUES.forEach(WoodUtil::addModded);
        }
    }
}
