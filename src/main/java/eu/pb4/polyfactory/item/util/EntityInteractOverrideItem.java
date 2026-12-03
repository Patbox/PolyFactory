package eu.pb4.polyfactory.item.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public interface EntityInteractOverrideItem {
    InteractionResult overrideEntityInteraction(Entity instance, Player player, InteractionHand hand, Vec3 location);
}
