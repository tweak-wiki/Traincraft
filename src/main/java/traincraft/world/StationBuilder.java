/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.StairsShape;

/**
 * Village train station builder, ported 1:1 from 1.7.10's
 * ComponentVillageTrainstation (fixed orientation; the old facing rotation
 * is cut). Testable core: everything below runs on a plain {@link Level}.
 */
public class StationBuilder {

    private static final UUID VILLAGER_JOE =
            UUID.nameUUIDFromBytes("VillagerJoe".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    public static void build(Level level, BlockPos origin, RandomSource random) {
        // Shell: hollow out, floor, roof bands.
        fill(level, origin, 1, 1, 1, 7, 5, 4, Blocks.AIR.defaultBlockState());
        fill(level, origin, 0, 0, 0, 8, 0, 5, Blocks.BRICKS.defaultBlockState());
        fill(level, origin, 0, 5, 0, 8, 5, 5, Blocks.BRICKS.defaultBlockState());
        fill(level, origin, 0, 6, 1, 8, 6, 4, Blocks.BRICKS.defaultBlockState());
        fill(level, origin, 0, 7, 2, 8, 7, 3, Blocks.BRICKS.defaultBlockState());
        BlockState stairNorth = stair(Direction.NORTH);
        BlockState stairSouth = stair(Direction.SOUTH);
        for (int k = -1; k <= 2; k++) {
            for (int l = 0; l <= 8; l++) {
                set(level, origin, l, 6 + k, k, stairNorth);
                set(level, origin, l, 6 + k, 5 - k, stairSouth);
            }
        }
        // Brick base ring + corner pillars.
        fill(level, origin, 0, 1, 0, 0, 1, 5, Blocks.BRICKS.defaultBlockState());
        fill(level, origin, 1, 1, 5, 8, 1, 5, Blocks.BRICKS.defaultBlockState());
        fill(level, origin, 8, 1, 0, 8, 1, 4, Blocks.BRICKS.defaultBlockState());
        fill(level, origin, 2, 1, 0, 7, 1, 0, Blocks.BRICKS.defaultBlockState());
        pillar(level, origin, 0, 0);
        pillar(level, origin, 0, 5);
        pillar(level, origin, 8, 5);
        pillar(level, origin, 8, 0);
        // Plank walls.
        fill(level, origin, 0, 2, 1, 0, 4, 4, Blocks.OAK_PLANKS.defaultBlockState());
        fill(level, origin, 1, 2, 5, 7, 4, 5, Blocks.OAK_PLANKS.defaultBlockState());
        fill(level, origin, 8, 2, 1, 8, 4, 4, Blocks.OAK_PLANKS.defaultBlockState());
        fill(level, origin, 1, 2, 0, 7, 4, 0, Blocks.OAK_PLANKS.defaultBlockState());
        // Windows.
        for (int x = 4; x <= 6; x++) {
            set(level, origin, x, 2, 0, Blocks.GLASS_PANE.defaultBlockState());
            set(level, origin, x, 3, 0, Blocks.GLASS_PANE.defaultBlockState());
        }
        for (int z = 2; z <= 3; z++) {
            set(level, origin, 0, 2, z, Blocks.GLASS_PANE.defaultBlockState());
            set(level, origin, 0, 3, z, Blocks.GLASS_PANE.defaultBlockState());
            set(level, origin, 8, 2, z, Blocks.GLASS_PANE.defaultBlockState());
            set(level, origin, 8, 3, z, Blocks.GLASS_PANE.defaultBlockState());
        }
        set(level, origin, 2, 3, 5, Blocks.GLASS_PANE.defaultBlockState());
        set(level, origin, 2, 2, 5, Blocks.GLASS_PANE.defaultBlockState());
        set(level, origin, 3, 2, 5, Blocks.GLASS_PANE.defaultBlockState());
        set(level, origin, 3, 3, 5, Blocks.GLASS_PANE.defaultBlockState());
        set(level, origin, 5, 2, 5, Blocks.GLASS_PANE.defaultBlockState());
        set(level, origin, 6, 2, 5, Blocks.GLASS_PANE.defaultBlockState());
        set(level, origin, 5, 3, 5, Blocks.GLASS_PANE.defaultBlockState());
        set(level, origin, 6, 3, 5, Blocks.GLASS_PANE.defaultBlockState());
        // Platform + rails.
        for (int z = 0; z < 9; z++) {
            set(level, origin, z, 0, 6, Blocks.BRICKS.defaultBlockState());
            set(level, origin, z, 0, 7, Blocks.BRICK_SLAB.defaultBlockState());
            set(level, origin, z, 0, 8, Blocks.RAIL.defaultBlockState());
            set(level, origin, z, -1, 8, Blocks.STONE_BRICKS.defaultBlockState());
        }
        lampPost(level, origin, 2);
        lampPost(level, origin, 6);
        fill(level, origin, 1, 4, 7, 7, 4, 7, Blocks.OAK_SLAB.defaultBlockState());
        fill(level, origin, 1, 4, 6, 7, 4, 6, Blocks.OAK_SLAB.defaultBlockState());
        fill(level, origin, 1, 4, 8, 7, 4, 8, Blocks.OAK_SLAB.defaultBlockState());
        set(level, origin, 0, 1, 6, Blocks.OAK_FENCE.defaultBlockState());
        set(level, origin, 0, 2, 6, traincraft.blocks.TCBlocks.LANTERN.get().defaultBlockState());
        set(level, origin, 8, 1, 6, Blocks.OAK_FENCE.defaultBlockState());
        set(level, origin, 8, 2, 6, traincraft.blocks.TCBlocks.LANTERN.get().defaultBlockState());
        // Ticket office.
        fill(level, origin, 1, 4, 1, 7, 4, 1, Blocks.OAK_PLANKS.defaultBlockState());
        fill(level, origin, 1, 4, 4, 7, 4, 4, Blocks.OAK_PLANKS.defaultBlockState());
        fill(level, origin, 4, 3, 4, 7, 3, 4, Blocks.BOOKSHELF.defaultBlockState());
        fill(level, origin, 4, 3, 3, 7, 3, 3, Blocks.IRON_BARS.defaultBlockState());
        set(level, origin, 7, 4, 3, traincraft.blocks.TCBlocks.LANTERN.get().defaultBlockState());
        set(level, origin, 4, 4, 3, traincraft.blocks.TCBlocks.LANTERN.get().defaultBlockState());
        fill(level, origin, 4, 1, 3, 7, 1, 3, Blocks.IRON_BARS.defaultBlockState());
        set(level, origin, 7, 1, 3, Blocks.OAK_PLANKS.defaultBlockState());
        set(level, origin, 7, 1, 4, Blocks.OAK_PLANKS.defaultBlockState());
        set(level, origin, 4, 1, 3, Blocks.OAK_PLANKS.defaultBlockState());
        set(level, origin, 4, 1, 4, Blocks.OAK_PLANKS.defaultBlockState());
        set(level, origin, 4, 2, 3, Blocks.IRON_BARS.defaultBlockState());
        set(level, origin, 4, 2, 4, Blocks.IRON_BARS.defaultBlockState());
        set(level, origin, 7, 2, 3, Blocks.IRON_BARS.defaultBlockState());
        set(level, origin, 7, 2, 4, Blocks.IRON_BARS.defaultBlockState());
        set(level, origin, 1, 1, 4, Blocks.OAK_PLANKS.defaultBlockState());
        set(level, origin, 1, 1, 3, stair(Direction.WEST));
        set(level, origin, 3, 1, 4, stair(Direction.NORTH));
        set(level, origin, 2, 1, 4, stair(Direction.NORTH));
        set(level, origin, 2, 1, 3, Blocks.OAK_FENCE.defaultBlockState());
        set(level, origin, 2, 2, 3, Blocks.OAK_PRESSURE_PLATE.defaultBlockState());
        set(level, origin, 7, 1, 1,
                traincraft.blocks.TCBlocks.TRAIN_WORKBENCH.get().defaultBlockState());
        // Door.
        set(level, origin, 1, 1, 0, Blocks.AIR.defaultBlockState());
        set(level, origin, 1, 2, 0, Blocks.AIR.defaultBlockState());
        set(level, origin, 1, 1, 0, Blocks.OAK_DOOR.defaultBlockState()
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                .setValue(DoorBlock.FACING, Direction.SOUTH));
        set(level, origin, 1, 2, 0, Blocks.OAK_DOOR.defaultBlockState()
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
                .setValue(DoorBlock.FACING, Direction.SOUTH));
        if (get(level, origin, 1, 0, -1).isAir()
                && !get(level, origin, 1, -1, -1).isAir()) {
            set(level, origin, 1, 0, -1, Blocks.BRICK_SLAB.defaultBlockState());
        }
        // Clear above, brick below.
        for (int l = 0; l < 6; l++) {
            for (int i1 = 0; i1 < 9; i1++) {
                for (int y = 9; y < 14; y++) {
                    set(level, origin, i1, y, l, Blocks.AIR.defaultBlockState());
                }
                BlockPos below = at(origin, i1, -1, l);
                if (level.getBlockState(below).isAir()) {
                    level.setBlock(below, Blocks.BRICKS.defaultBlockState(), 2);
                }
            }
        }
        // Station chief + two random carts on the rails.
        Villager chief = EntityType.VILLAGER.create(level);
        if (chief != null && level instanceof net.minecraft.world.level.ServerLevelAccessor access) {
            BlockPos seat = at(origin, 6, 1, 4);
            chief.moveTo(seat.getX() + 0.5, seat.getY(), seat.getZ() + 0.5, 0, 0);
            chief.setVillagerData(chief.getVillagerData()
                    .setProfession(TCProfession.STATION_CHIEF.get()));
            chief.finalizeSpawn(access, level.getCurrentDifficultyAt(seat),
                    MobSpawnType.STRUCTURE, null);
            level.addFreshEntity(chief);
        }
        spawnCart(level, origin, random, 6, 8);
        spawnCart(level, origin, random, 3, 8);
    }

    private static void spawnCart(Level level, BlockPos origin, RandomSource random, int x, int z) {
        EntityType<?>[] carts = {
            traincraft.entity.TCEntities.CART_CABOOSE_LOGGING.get(),
            traincraft.entity.TCEntities.CART_CABOOSE.get(),
            traincraft.entity.TCEntities.CART_CABOOSE_3.get(),
            traincraft.entity.TCEntities.FREIGHT_CART.get(),
            traincraft.entity.TCEntities.PASSENGER_2.get(),
            traincraft.entity.TCEntities.CART_STOCK.get(),
            traincraft.entity.TCEntities.FREIGHT_BOX_CART_US.get(),
            traincraft.entity.TCEntities.FREIGHT_CART_SMALL.get(),
        };
        EntityType<?> type = carts[random.nextInt(carts.length)];
        var cart = type.create(level);
        if (cart instanceof traincraft.api.AbstractRollingStock<?> stock) {
            BlockPos at = at(origin, x, 1, z);
            stock.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 90.0f, 0.0f);
            stock.setOwner(VILLAGER_JOE);
            level.addFreshEntity(stock);
        }
    }

    private static void pillar(Level level, BlockPos origin, int x, int z) {
        fill(level, origin, x, 2, z, x, 4, z, Blocks.BRICKS.defaultBlockState());
    }

    private static void lampPost(Level level, BlockPos origin, int x) {
        set(level, origin, x, 0, 7, Blocks.BRICKS.defaultBlockState());
        set(level, origin, x, 1, 7, Blocks.OAK_FENCE.defaultBlockState());
        set(level, origin, x, 2, 7, Blocks.OAK_FENCE.defaultBlockState());
        set(level, origin, x, 3, 7, Blocks.OAK_FENCE.defaultBlockState());
    }

    private static BlockState stair(Direction facing) {
        return Blocks.OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing).setValue(StairBlock.SHAPE, StairsShape.STRAIGHT);
    }

    private static BlockPos at(BlockPos origin, int x, int y, int z) {
        return origin.offset(x, y, z);
    }

    private static BlockState get(Level level, BlockPos origin, int x, int y, int z) {
        return level.getBlockState(at(origin, x, y, z));
    }

    private static void set(Level level, BlockPos origin, int x, int y, int z, BlockState state) {
        level.setBlock(at(origin, x, y, z), state, 2);
    }

    private static void fill(Level level, BlockPos origin,
                             int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                    set(level, origin, x, y, z, state);
                }
            }
        }
    }

}
