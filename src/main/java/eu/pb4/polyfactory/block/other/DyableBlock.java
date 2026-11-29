package eu.pb4.polyfactory.block.other;

import eu.pb4.polyfactory.item.FactoryItems;
import eu.pb4.polyfactory.util.ColorProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface DyableBlock {
    boolean setColor(Level world, BlockPos pos, BlockState state, int color);
}
