package com.simibubi.create.impl.unpacking;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts.CraftingEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public enum VanillaCrafterUnpackingHandler implements UnpackingHandler {
	INSTANCE;

	@Override
	public boolean unpack(Level level, BlockPos pos, BlockState state, Direction side, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext, boolean simulate) {
		if (!PackageOrderWithCrafts.hasCraftingInformation(orderContext))
			return DEFAULT.unpack(level, pos, state, side, items, orderContext, simulate);

		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof CrafterBlockEntity crafter))
			return false;

		CraftingEntry entry = orderContext.orderedCrafts().get(0);
		List<BigItemStack> craftingContext = orderContext.getCraftingInformation();
		int patternWidth = entry.width() > 0 ? entry.width() : 3;
		int patternHeight = entry.height() > 0 ? entry.height() : 3;
		if (patternWidth > 3 || patternHeight > 3 || craftingContext.size() > 9)
			return false;

		for (int i = 0; i < craftingContext.size(); i++) {
			BigItemStack targetStack = craftingContext.get(i);
			if (targetStack.stack.isEmpty())
				continue;

			int slot = i / patternWidth * 3 + i % patternWidth;
			if (slot >= 9 || crafter.isSlotDisabled(slot) || !crafter.getItem(slot).isEmpty())
				continue;
			if (!crafter.canPlaceItem(slot, targetStack.stack))
				return false;

			boolean inserted = false;
			for (ItemStack stack : items) {
				if (stack.isEmpty() || !ItemStack.isSameItemSameComponents(stack, targetStack.stack))
					continue;
				if (!simulate)
					crafter.setItem(slot, stack.copyWithCount(1));
				stack.shrink(1);
				inserted = true;
				break;
			}
			if (!inserted)
				return false;
		}

		for (ItemStack item : items) {
			if (!item.isEmpty())
				return false;
		}

		if (!simulate)
			crafter.setChanged();
		return true;
	}
}
