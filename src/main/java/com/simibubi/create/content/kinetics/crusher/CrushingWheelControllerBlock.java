package com.simibubi.create.content.kinetics.crusher;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.generic.largerolling.GenericLargeRollerBlock;
import com.simibubi.create.content.kinetics.generic.largerolling.GenericLargeRollerControllerBlock;

import com.tterrag.registrate.util.entry.BlockEntry;

import org.jetbrains.annotations.NotNull;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllBlockEntityTypes;

import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class CrushingWheelControllerBlock extends GenericLargeRollerControllerBlock<CrushingWheelControllerBlockEntity> {

	public CrushingWheelControllerBlock(Properties p_i48440_1_) {
		super(p_i48440_1_);
	}

	public static final MapCodec<CrushingWheelControllerBlock> CODEC = simpleCodec(CrushingWheelControllerBlock::new);

	@Override
	public Class<CrushingWheelControllerBlockEntity> getBlockEntityClass() {
		return CrushingWheelControllerBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends CrushingWheelControllerBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.CRUSHING_WHEEL_CONTROLLER.get();
	}

	@Override
	protected <C extends GenericLargeRollerBlock> BlockEntry<C> wheelEntry() {
		return (BlockEntry<C>) AllBlocks.CRUSHING_WHEEL;
	}

	@Override
	protected @NotNull MapCodec<? extends DirectionalBlock> codec() {
		return CODEC;
	}
}
