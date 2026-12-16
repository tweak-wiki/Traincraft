/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import traincraft.api.AbstractRollingStock;
import traincraft.api.LocomotiveSteam;

import java.util.UUID;

/**
 * Layer 1: GameTest registration plus shared test-bed helpers.
 * All tests use the {@code traincraft:empty_pad} structure template.
 */
public class TCGameTests {

    public static void registerTests(RegisterGameTestsEvent event) {
        event.register(LocomotiveGameTests.class);
        event.register(CouplingGameTests.class);
        event.register(FreightGameTests.class);
        event.register(RailGameTests.class);
        event.register(CurveGameTests.class);
        event.register(DistilleryGameTests.class);
        event.register(WorkbenchGameTests.class);
        event.register(CanisterGameTests.class);
        event.register(EnergyGameTests.class);
        event.register(CapabilityGameTests.class);
        event.register(ChunkGameTests.class);
        event.register(AssemblyGameTests.class);
        event.register(FurnaceGameTests.class);
        event.register(SignalGameTests.class);
        event.register(SwitchGameTests.class);
        event.register(SkinGameTests.class);
        event.register(PassengerGameTests.class);
        event.register(BogieGameTests.class);
        event.register(GuideGameTests.class);
        event.register(MenuGameTests.class);
        event.register(CatalogueGameTests.class);
        event.register(ConfigGameTests.class);
        event.register(AdvancementGameTests.class);
        event.register(AudioGameTests.class);
        event.register(ElectricGameTests.class);
        event.register(RecipeBookGameTests.class);
        event.register(AdminGameTests.class);
        event.register(LanternGameTests.class);
        event.register(WirelessGameTests.class);
        event.register(KeyGameTests.class);
        event.register(MtcGameTests.class);
        event.register(PdmGameTests.class);
        event.register(WrenchGameTests.class);
        event.register(WaterTankGameTests.class);
        event.register(JukeboxGameTests.class);
        event.register(ZeppelinGameTests.class);
        event.register(DiggerGameTests.class);
        event.register(WorldgenGameTests.class);
        event.register(TrackGameTests.class);
        event.register(TcRailGameTests.class);
        event.register(HudGameTests.class);
    }

    /** Stone pad so rails and machines have support. Coordinates are structure-relative. */
    public static void layFloor(GameTestHelper helper, int y, int x0, int x1, int z0, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
            }
        }
    }

    /** Straight rail run along Z (vanilla default shape is north-south). */
    public static void layRails(GameTestHelper helper, int x, int y, int z0, int z1, Block rail) {
        for (int z = z0; z <= z1; z++) {
            helper.setBlock(new BlockPos(x, y, z), rail);
        }
    }

    public static FakePlayer fakePlayer(GameTestHelper helper, String name) {
        return FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
    }

    /** Occupy the first (controlling) seat with full forward input, facing yaw. */
    public static void seatDriver(AbstractRollingStock<?> stock, LivingEntity driver, float yaw) {
        stock.getSeats().get(0).setCurrentUser(driver);
        driver.setYRot(yaw);
        driver.zza = 1.0f;
    }

    /** Hot boiler + full water so the fuel gate is open for the whole test. */
    public static void fuelSteam(LocomotiveSteam<?> loco) {
        loco.temperature = 500.0;
        loco.burnTime = 20000;
        loco.getFluidTank(null).fill(new FluidStack(Fluids.WATER, 20000), IFluidHandler.FluidAction.EXECUTE);
    }
}
