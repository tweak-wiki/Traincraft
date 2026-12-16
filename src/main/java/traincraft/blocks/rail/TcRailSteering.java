/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import traincraft.api.AbstractRollingStock;
import traincraft.tile.TileTCRail;
import traincraft.tile.TileTCRailGag;

/**
 * tcRail motion: clamps speed, then snaps the cart to its cell's straight,
 * slope, crossing, or turn arc. Mirrors upstream moveOnTC* math; runs after
 * vanilla motion each server tick.
 */
public final class TcRailSteering {

    private TcRailSteering() {
    }

    public static void steer(AbstractRollingStock<?> stock) {
        Level level = stock.level();
        if (level.isClientSide) {
            return;
        }
        BlockPos cell = stock.blockPosition();
        TileTCRail tile = tcTile(level, cell);
        BlockPos railPos = cell;
        if (tile == null) {
            railPos = cell.below();
            tile = tcTile(level, railPos);
        }
        if (tile == null) {
            return;
        }
        limitSpeed(stock);
        if (tile.isTurn()) {
            if (tile.canModify() && shouldGoStraight(stock, tile, railPos)) {
                straight(stock, tile);
            } else {
                turn(stock, tile);
            }
        } else if (tile.isStraight()) {
            straight(stock, tile);
        } else if (tile.isSlope()) {
            slope(stock, tile, railPos);
        } else if (tile.isCrossing()) {
            crossing(stock);
        }
    }

    private static TileTCRail tcTile(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BlockTCRailMaster
                && level.getBlockEntity(pos) instanceof TileTCRail tile) {
            return tile;
        }
        if (state.getBlock() instanceof BlockTCRailGag
                && level.getBlockEntity(pos) instanceof TileTCRailGag gag
                && level.getBlockEntity(gag.origin()) instanceof TileTCRail master) {
            return master;
        }
        return null;
    }

    private static void limitSpeed(AbstractRollingStock<?> stock) {
        Vec3 motion = stock.getDeltaMovement();
        double x = motion.x * 0.9;
        double z = motion.z * 0.9;
        double max = 3.0;
        x = Math.max(-max, Math.min(max, x));
        z = Math.max(-max, Math.min(max, z));
        stock.setDeltaMovement(x, motion.y, z);
    }

    /** Trailing through a thrown switch cell along the spine: go straight, unthrow. */
    private static boolean shouldGoStraight(AbstractRollingStock<?> stock, TileTCRail tile,
                                            BlockPos railPos) {
        Vec3 motion = stock.getDeltaMovement();
        boolean trailing = switch (tile.getFacing()) {
            case 2 -> motion.z > 0 && Math.abs(motion.x) < 0.01;
            case 0 -> motion.z < 0 && Math.abs(motion.x) < 0.01;
            case 1 -> motion.x > 0 && Math.abs(motion.z) < 0.01;
            case 3 -> motion.x < 0 && Math.abs(motion.z) < 0.01;
            default -> false;
        };
        if (!trailing) {
            return false;
        }
        BlockPos behind = switch (tile.getFacing()) {
            case 0 -> railPos.north();
            case 1 -> railPos.east();
            case 3 -> railPos.west();
            default -> railPos.south();
        };
        if (stock.level().getBlockEntity(behind) instanceof TileTCRail sw) {
            sw.setSwitchState(stock.level(), false, true);
        }
        return true;
    }

    private static void straight(AbstractRollingStock<?> stock, TileTCRail tile) {
        Vec3 motion = stock.getDeltaMovement();
        Vec3 pos = stock.position();
        int meta = tile.getFacing();
        BlockPos tilePos = tile.getBlockPos();
        if (meta == 2 || meta == 0) {
            double norm = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            stock.setPos(tilePos.getX() + 0.5, pos.y, pos.z);
            stock.setDeltaMovement(0, motion.y, Math.copySign(norm, motion.z));
        } else {
            double norm = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            stock.setPos(pos.x, pos.y, tilePos.getZ() + 0.5);
            stock.setDeltaMovement(Math.copySign(norm, motion.x), motion.y, 0);
        }
    }

    private static void slope(AbstractRollingStock<?> stock, TileTCRail tile, BlockPos railPos) {
        Vec3 motion = stock.getDeltaMovement();
        Vec3 pos = stock.position();
        int meta = tile.getFacing();
        BlockPos tilePos = tile.getBlockPos();
        double angle = tile.slopeAngle();
        boolean loco = stock.isMtcCapable()
                || stock instanceof traincraft.entity.cart.TracksBuilder;
        if (meta == 2 || meta == 0) {
            double cz = tilePos.getZ() + 0.5;
            if (meta == 2) {
                cz += 0.5;
            }
            double motionZ = motion.z;
            if (!loco) {
                motionZ += 0.01 * Math.signum(motionZ == 0 ? 1 : motionZ);
            }
            double y = railPos.getY()
                    + Math.tan(angle * Math.abs(cz - pos.z));
            stock.setPos(tilePos.getX() + 0.5, y, pos.z + motionZ);
            stock.setDeltaMovement(0, 0, motionZ);
        } else {
            double cx = tilePos.getX() + 0.5;
            if (meta == 1) {
                cx += 0.5;
            }
            double motionX = motion.x;
            if (!loco) {
                motionX += 0.01 * Math.signum(motionX == 0 ? 1 : motionX);
            }
            double y = railPos.getY()
                    + Math.tan(angle * Math.abs(cx - pos.x));
            stock.setPos(pos.x + motionX, y, tilePos.getZ() + 0.5);
            stock.setDeltaMovement(motionX, 0, 0);
        }
    }

    private static void turn(AbstractRollingStock<?> stock, TileTCRail tile) {
        Vec3 motion = stock.getDeltaMovement();
        Vec3 pos = stock.position();
        double r = tile.arcR();
        double cx = tile.arcCx();
        double cz = tile.arcCz();
        double cpx = pos.x - cx;
        double cpz = pos.z - cz;
        double cpNorm = Math.sqrt(cpx * cpx + cpz * cpz);
        if (cpNorm < 1e-6 || r < 1e-6) {
            return;
        }
        double norm = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        double vx = -(cpz / cpNorm) * norm;
        double vz = (cpx / cpNorm) * norm;
        double lookX = pos.x + motion.x * 2 - cx;
        double lookZ = pos.z + motion.z * 2 - cz;
        double lookNorm = Math.sqrt(lookX * lookX + lookZ * lookZ);
        if (lookNorm < 1e-6) {
            return;
        }
        vx = Math.copySign(vx, cx + lookX / lookNorm * r - pos.x);
        vz = Math.copySign(vz, cz + lookZ / lookNorm * r - pos.z);
        stock.setPos(cx + cpx / cpNorm * r, pos.y, cz + cpz / cpNorm * r);
        stock.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(vx, 0, vz));
        stock.setDeltaMovement(vx, motion.y, vz);
    }

    /**
     * Crossings preserve the travel axis. (Upstream keys off cart yaw, which
     * stalls carts under the modern yaw convention; dominant motion matches
     * the intent on every version.)
     */
    private static void crossing(AbstractRollingStock<?> stock) {
        Vec3 motion = stock.getDeltaMovement();
        if (Math.abs(motion.x) >= Math.abs(motion.z)) {
            stock.setDeltaMovement(motion.x, motion.y, 0);
        } else {
            stock.setDeltaMovement(0, motion.y, motion.z);
        }
    }
}
