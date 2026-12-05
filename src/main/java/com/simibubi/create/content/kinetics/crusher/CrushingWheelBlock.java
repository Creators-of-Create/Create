package com.simibubi.create.content.kinetics.crusher;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.generic.largerolling.GenericLargeRollerBlock;

import com.simibubi.create.content.kinetics.generic.largerolling.GenericLargeRollerControllerBlock;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class CrushingWheelBlock extends GenericLargeRollerBlock<CrushingWheelBlockEntity> {
	public CrushingWheelBlock(Properties properties) {
		super(properties);
	}

	@Override
	public Class<CrushingWheelBlockEntity> getBlockEntityClass() {
		return CrushingWheelBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends CrushingWheelBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.CRUSHING_WHEEL.get();
	}

	@Override
	protected <C extends GenericLargeRollerControllerBlock> BlockEntry<C> controllerEntry() {
		return (BlockEntry<C>) AllBlocks.CRUSHING_WHEEL_CONTROLLER;
	}

	@Override
	protected <C extends GenericLargeRollerBlock> BlockEntry<C> wheelEntry() {
		return (BlockEntry<C>) AllBlocks.CRUSHING_WHEEL;
	}
}
