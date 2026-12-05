package com.simibubi.create.content.kinetics.crusher;

import com.simibubi.create.content.kinetics.generic.largerolling.GenericLargeRollerBlockEntity;

import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.fml.common.EventBusSubscriber;

import java.util.List;

// this is pretty much ONLY here for backwards compat i think
public class CrushingWheelBlockEntity extends GenericLargeRollerBlockEntity {
	public CrushingWheelBlockEntity(BlockEntityType typeIn, BlockPos pos, BlockState state) {
		super(typeIn, pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		super.addBehaviours(behaviours);
		registerAwardables(behaviours, AllAdvancements.CRUSHING_WHEEL, AllAdvancements.CRUSHER_MAXED);
	}
}
