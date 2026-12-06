package eu.pb4.polyfactory.mixin.util;

import eu.pb4.polyfactory.util.WoodTypeValues;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WoodType.class)
public class WoodTypeMixin {
    @Inject(method = "<init>(Ljava/lang/String;Lnet/minecraft/world/level/block/state/properties/BlockSetType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundEvent;)V", at = @At("TAIL"))
    private void storeWoodTypes(String name, BlockSetType setType, ResourceKey blockSoundSet, ResourceKey hangingSignSoundSet, SoundEvent fenceGateClose, SoundEvent fenceGateOpen, CallbackInfo ci) {
        WoodTypeValues.VALUES.add((WoodType) (Object) this);
    }
}
