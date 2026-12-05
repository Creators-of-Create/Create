package com.simibubi.create.content.kinetics.crusher;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.generic.largerolling.GenericLargeRollerControllerBlockEntity;

import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import com.simibubi.create.foundation.sound.SoundScapes;
import com.simibubi.create.foundation.sound.SoundScapes.AmbienceGroup;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

import java.util.Optional;

public class CrushingWheelControllerBlockEntity extends GenericLargeRollerControllerBlockEntity<StandardProcessingRecipe<RecipeWrapper>> {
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

	@OnlyIn(Dist.CLIENT)
	@Override
	public void tickAudio() {
		float pitch = Mth.clamp((processingSpeed / 256f) + .45f, .85f, 1f);
		if (entityUUID == null && inventory.getStackInSlot(0)
			.isEmpty())
			return;
		SoundScapes.play(AmbienceGroup.CRUSHING, worldPosition, pitch);
	}
}
