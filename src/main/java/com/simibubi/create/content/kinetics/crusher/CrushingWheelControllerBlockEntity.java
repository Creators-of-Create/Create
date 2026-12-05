package com.simibubi.create.content.kinetics.crusher;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.generic.largerolling.GenericLargeRollerControllerBlockEntity;

import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

import java.util.Optional;

public class CrushingWheelControllerBlockEntity extends GenericLargeRollerControllerBlockEntity {
	private RecipeWrapper wrapper;

	public CrushingWheelControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		wrapper = new RecipeWrapper(inventory);
	}

	@Override
	public Optional<RecipeHolder<StandardProcessingRecipe<RecipeWrapper>>> findRecipe() {
		Optional<RecipeHolder<StandardProcessingRecipe<RecipeWrapper>>> recipe = AllRecipeTypes.CRUSHING.find(wrapper, level);
		if (!recipe.isPresent())
			recipe = AllRecipeTypes.MILLING.find(wrapper, level);
		return recipe;
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(
			Capabilities.ItemHandler.BLOCK,
			AllBlockEntityTypes.CRUSHING_WHEEL_CONTROLLER.get(),
			(be, context) -> be.inventory
		);
	}
}
