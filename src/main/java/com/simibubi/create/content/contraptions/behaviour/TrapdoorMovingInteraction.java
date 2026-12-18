package com.simibubi.create.content.contraptions.behaviour;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.decoration.TrainTrapdoorBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

public class TrapdoorMovingInteraction extends SimpleBlockMovingInteraction {

	@Override
	protected BlockState handle(Player player, Contraption contraption, BlockPos pos, BlockState currentState) {
		boolean trainTrapdoor = currentState.getBlock() instanceof TrainTrapdoorBlock;
		SoundEvent sound = currentState.getValue(TrapDoorBlock.OPEN)
							   ? trainTrapdoor ? SoundEvents.IRON_TRAPDOOR_CLOSE : SoundEvents.WOODEN_DOOR_CLOSE
							   : trainTrapdoor ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.WOODEN_DOOR_OPEN;
		float pitch = player.level().random.nextFloat() * 0.1F + 0.9F;
		playSound(player, sound, pitch);
		return currentState.cycle(TrapDoorBlock.OPEN);
	}

	@Override
	protected boolean updateColliders() {
		return true;
	}
}
