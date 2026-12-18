package com.simibubi.create.compat.farmersdelight;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.MushroomColonyBlock;
import vectorwing.farmersdelight.common.registry.ModBlocks;

public class FarmersDelightCompat {

	public static boolean shouldHarvestMushroom(Level world, BlockPos pos, BlockState state) {
		return !world.getBlockState(pos.below()).is(ModBlocks.RICH_SOIL.get());
	}

	public static Item getColonyMushroomItem(BlockState state) {
		if (state.getBlock() instanceof MushroomColonyBlock colony)
			return colony.mushroomType.value();

		return null;
	}
}
