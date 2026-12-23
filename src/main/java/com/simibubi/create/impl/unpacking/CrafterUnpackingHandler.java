package com.simibubi.create.impl.unpacking;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.kinetics.crafter.ConnectedInputHandler.ConnectedInput;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity.Inventory;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public enum CrafterUnpackingHandler implements UnpackingHandler {
	INSTANCE;

	@Override
	public boolean unpack(Level level, BlockPos pos, BlockState state, Direction side, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext, boolean simulate) {
		if (!PackageOrderWithCrafts.hasCraftingInformation(orderContext))
			return DEFAULT.unpack(level, pos, state, side, items, null, simulate);

		// Get item placement
		List<BigItemStack> craftingContext = orderContext.getCraftingInformation();

		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof MechanicalCrafterBlockEntity crafter))
			return false;

		ConnectedInput input = crafter.getInput();
		List<Inventory> inventories = input.getInventories(level, pos);
		if (inventories.isEmpty())
			return false;

		int gridWidth = input.getGridWidth(level, pos);
		if (gridWidth <= 0)
			gridWidth = inventories.size();
		int patternSize = craftingContext.size();
		int patternWidth = orderContext.orderedCrafts().get(0).width();
		if (patternWidth <= 0)
			patternWidth = 3;

		// insert in the order's defined ordering
		outer: for (int i = 0; i < patternSize; i++) {
			BigItemStack targetStack = craftingContext.get(i);
			if (targetStack.stack.isEmpty())
				continue;

			int targetIndex = i / patternWidth * gridWidth + i % patternWidth;
			if (targetIndex >= inventories.size())
				continue;

			Inventory inventory = inventories.get(targetIndex);
			// if there's already an item here, no point in trying
			if (!inventory.getStackInSlot(0).isEmpty())
				continue;

			// go through each item in the box and try insert if it matches the target
			for (ItemStack stack : items) {
				if (ItemStack.isSameItemSameComponents(stack, targetStack.stack)) {
					ItemStack toInsert = stack.copyWithCount(1);
					if (inventory.insertItem(0, toInsert, simulate).isEmpty()) {
						stack.shrink(1);
						// one item per crafter, move to next once successful
						continue outer;
					}
				}
			}
		}

		// if anything is still non-empty insertion failed
		for (ItemStack item : items) {
			if (!item.isEmpty()) {
				return false;
			}
		}

		if (!simulate) {
			boolean recipeComplete = true;
			for (int i = 0; i < patternSize; i++) {
				if (craftingContext.get(i).stack.isEmpty())
					continue;
				int targetIndex = i / patternWidth * gridWidth + i % patternWidth;
				if (targetIndex >= inventories.size() || inventories.get(targetIndex).getStackInSlot(0).isEmpty()) {
					recipeComplete = false;
					break;
				}
			}
			if (recipeComplete)
				crafter.checkCompletedRecipe(true);
		}

		return true;
	}
}
