package com.simibubi.create.infrastructure.gametest.tests;

import static com.simibubi.create.infrastructure.gametest.CreateGameTestHelper.FIFTEEN_SECONDS;
import static com.simibubi.create.infrastructure.gametest.CreateGameTestHelper.TEN_SECONDS;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.schematics.SchematicExport;
import com.simibubi.create.content.schematics.SchematicItem;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity.State;
import com.simibubi.create.foundation.utility.CreatePaths;
import com.simibubi.create.infrastructure.gametest.CreateGameTestHelper;
import com.simibubi.create.infrastructure.gametest.GameTestGroup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;

@GameTestGroup(path = "misc")
public class TestMisc {
	@GameTest(template = "schematicannon", timeoutTicks = FIFTEEN_SECONDS)
	public static void schematicannon(CreateGameTestHelper helper) {
		// load the structure
		BlockPos whiteEndBottom = helper.absolutePos(new BlockPos(5, 2, 1));
		BlockPos redEndTop = helper.absolutePos(new BlockPos(5, 4, 7));
		ServerLevel level = helper.getLevel();
		SchematicExport.saveSchematic(
			CreatePaths.UPLOADED_SCHEMATICS_DIR.resolve("Deployer"), "schematicannon_gametest", true,
			level, whiteEndBottom, redEndTop
		);
		ItemStack schematic =
			SchematicItem.create(level, "schematicannon_gametest.nbt", "Deployer");
		// deploy to pos
		BlockPos anchor = helper.absolutePos(new BlockPos(1, 2, 1));
		schematic.set(AllDataComponents.SCHEMATIC_DEPLOYED, true);
		schematic.set(AllDataComponents.SCHEMATIC_ANCHOR, anchor);
		// setup cannon
		BlockPos cannonPos = new BlockPos(3, 2, 6);
		SchematicannonBlockEntity cannon = helper.getBlockEntity(AllBlockEntityTypes.SCHEMATICANNON.get(), cannonPos);
		cannon.inventory.setStackInSlot(0, schematic);
		// run
		cannon.state = State.RUNNING;
		cannon.statusMsg = "running";
		helper.succeedWhen(() -> {
			if (cannon.state != State.STOPPED) {
				helper.fail("Schematicannon not done");
			}
			BlockPos lastBlock = new BlockPos(1, 4, 7);
			helper.assertBlockPresent(Blocks.RED_WOOL, lastBlock);
		});
	}

	@GameTest(template = "shearing")
	public static void shearing(CreateGameTestHelper helper) {
		BlockPos sheepPos = new BlockPos(2, 1, 2);
		Sheep sheep = helper.getFirstEntity(EntityType.SHEEP, sheepPos);
		sheep.shear(SoundSource.NEUTRAL);
		helper.succeedWhen(() -> {
			helper.assertItemEntityPresent(Items.WHITE_WOOL, sheepPos, 2);
		});
	}

	@GameTest(template = "smart_observer_blocks")
	public static void smartObserverBlocks(CreateGameTestHelper helper) {
		BlockPos lever = new BlockPos(2, 2, 1);
		BlockPos leftLamp = new BlockPos(3, 4, 3);
		BlockPos rightLamp = new BlockPos(1, 4, 3);
		helper.pullLever(lever);
		helper.succeedWhen(() -> {
			helper.assertBlockProperty(leftLamp, RedstoneLampBlock.LIT, true);
			helper.assertBlockProperty(rightLamp, RedstoneLampBlock.LIT, false);
		});
	}

	@GameTest(template = "threshold_switch_pulley")
	public static void thresholdSwitchPulley(CreateGameTestHelper helper) {
		BlockPos lever = new BlockPos(3, 7, 1);
		BlockPos switchPos = new BlockPos(1, 6, 1);
		BlockPos finalPos = new BlockPos(2, 2, 1);
		helper.runAfterDelay(10, () -> helper.pullLever(lever));
		helper.succeedWhen(() -> {
			ThresholdSwitchBlockEntity switchBe = helper.getBlockEntity(AllBlockEntityTypes.THRESHOLD_SWITCH.get(), switchPos);
			int level = switchBe.getStockLevel();
			int expectedLevel = helper.absolutePos(finalPos).getY();
			if (level != expectedLevel)
				helper.fail("Unexpected level: " + level);
		});
	}

	@GameTest(template = "netherite_backtank", timeoutTicks = CreateGameTestHelper.TEN_SECONDS)
	public static void netheriteBacktank(CreateGameTestHelper helper) {
		BlockPos lava = new BlockPos(2, 2, 3);
		BlockPos zombieSpawn = lava.above(2);
		BlockPos armorStandPos = new BlockPos(2, 2, 1);
		helper.runAtTickTime(5, () -> {
			Zombie zombie = helper.spawn(EntityType.ZOMBIE, zombieSpawn);
			ArmorStand armorStand = helper.getFirstEntity(EntityType.ARMOR_STAND, armorStandPos);
			for (EquipmentSlot slot : EquipmentSlot.values()) {
				zombie.setItemSlot(slot, armorStand.getItemBySlot(slot).copy());
			}
		});
		helper.succeedWhen(() -> {
			helper.assertSecondsPassed(9);
			helper.assertEntityPresent(EntityType.ZOMBIE, lava);
		});
	}

	@GameTest(template = "nixie_tube_power", timeoutTicks = TEN_SECONDS)
	public static void nixieTubePower(CreateGameTestHelper helper) {
		BlockPos nixieTube1 = new BlockPos(1, 2, 2);
		BlockPos nixieTube2 = new BlockPos(2, 3, 2);
		BlockPos nixieTube3 = new BlockPos(3, 3, 2);

		BlockPos lever1 = new BlockPos(1, 2, 1);
		BlockPos lever2 = new BlockPos(2, 4, 1);
		BlockPos lever3 = new BlockPos(3, 2, 1);

		helper.startSequence()

			// Make sure signal strength is correct
			.thenExecute(() -> helper.powerLever(lever3))
			.thenExecuteAfter(10, () -> helper.assertNixiePower(nixieTube1, 12))

			// Make sure it displays the best signal strength
			.thenExecute(() -> helper.powerLever(lever1))
			.thenExecuteAfter(10, () -> helper.assertNixiePower(nixieTube1, 15))

			// Make sure other nixie tubes don't get powered by redstone that isn't directly targeting them
			// Regression test for: https://github.com/Creators-of-Create/Create/issues/8734
			.thenExecute(() -> {
				helper.assertNixiePower(nixieTube2, 0);
				helper.assertNixiePower(nixieTube3, 0);
			})

			// Reset the other levers
			.thenExecute(() -> {
				helper.unpowerLever(lever1);
				helper.unpowerLever(lever3);
			})

			// Make sure nixie tubes don't send power between themselves
			.thenExecute(() -> helper.powerLever(lever2))
			.thenExecuteAfter(10, () -> {
				helper.assertNixiePower(nixieTube2, 15);
				helper.assertNixiePower(nixieTube3, 0);
			})

			// :)
			.thenSucceed();
	}

	@GameTest(template = "fan_air_current_passthrough")
	public static void fanAirCurrentPassthrough(CreateGameTestHelper helper) {
		BlockPos fan = new BlockPos(1, 2, 1);

		helper.succeedWhen(() -> {
			EncasedFanBlockEntity fanEntity = helper.getBlockEntity(
				AllBlockEntityTypes.ENCASED_FAN.get(), fan);

			AirCurrent airCurrent = fanEntity.getAirCurrent();

			if (airCurrent.maxDistance <= 2) {
				helper.fail("Air current stopped at the 1st drill block (facing up Y+)");
			}

			if (airCurrent.maxDistance <= 4) {
				helper.fail("Air current stopped at the 2nd drill block (facing east X+)");
			}

			if (airCurrent.maxDistance <= 6) {
				helper.fail("Air current stopped at the 3rd drill block (facing west X-)");
			}

			if (airCurrent.maxDistance <= 8) {
				helper.fail("Air current stopped at the 4th drill block (facing down Y-)");
			}

			if (airCurrent.maxDistance >= 10) {
				helper.fail("Air current should be blocked by drill facing towards it (Z-), but it wasn't, maxDistance: " + airCurrent.maxDistance);
			}
		});
	}
}
