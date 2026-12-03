package eu.pb4.polyfactory.mixin.player;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import eu.pb4.polyfactory.item.util.EntityInteractOverrideItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public class PlayerMixin {
    @WrapOperation(method = "interactOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult skipInteractionMaybe(Entity instance, Player player, InteractionHand hand, Vec3 location, Operation<InteractionResult> original) {
        InteractionResult result = null;

        if (player.getItemInHand(hand).getItem() instanceof EntityInteractOverrideItem overrideItem) {
            result = overrideItem.overrideEntityInteraction(instance, player, hand, location);
        }

        return result == null ? original.call(instance, player, hand, location) : result;
    }
}
