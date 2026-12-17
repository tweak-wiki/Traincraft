/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import traincraft.blocks.rail.TrackType;

/**
 * tcRail master cell: arc/slope geometry, facing, switch state, and links.
 * Ticks redstone edges, manual-override expiry, and cart-driven auto-throw.
 */
public class TileTCRail extends MtcTile {

    private String type = TrackType.SMALL_STRAIGHT.label();
    private int facing = 2;
    private double r = 0;
    private double cx = 0;
    private double cy = 0;
    private double cz = 0;
    private double slopeHeight = 0;
    private double slopeLength = 0;
    private double slopeAngle = 0;
    private boolean switchActive = false;
    private boolean canTypeBeModifiedBySwitch = false;
    private boolean hasModel = true;
    private boolean linked = false;
    private BlockPos linkedPos = BlockPos.ZERO;
    private String dropItem = null;
    private boolean previousRedstoneState = false;
    private boolean manualOverride = false;
    private int updateTicks = 0;
    private int updateTicks2 = 0;
    private int isLeftFlag = -5;

    public TileTCRail(BlockPos pos, BlockState state) {
        super(TCTiles.TC_RAIL.get(), pos, state);
    }

    public String railType() {
        return this.type;
    }

    public void setType(String type) {
        this.type = type;
        sync();
    }

    public int getFacing() {
        return this.facing;
    }

    public void setFacing(int facing) {
        this.facing = facing;
        sync();
    }

    public double arcR() {
        return this.r;
    }

    public double arcCx() {
        return this.cx;
    }

    public double arcCz() {
        return this.cz;
    }

    public double slopeAngle() {
        return this.slopeAngle;
    }

    public void setArc(double r, double cx, double cy, double cz) {
        this.r = r;
        this.cx = cx;
        this.cy = cy;
        this.cz = cz;
    }

    public void setSlope(double height, double length, double angle) {
        this.slopeHeight = height;
        this.slopeLength = length;
        this.slopeAngle = angle;
    }

    public boolean getSwitchState() {
        return this.switchActive;
    }

    public boolean canModify() {
        return this.canTypeBeModifiedBySwitch;
    }

    public void setCanModify(boolean canModify) {
        this.canTypeBeModifiedBySwitch = canModify;
    }

    public void setHasModel(boolean hasModel) {
        this.hasModel = hasModel;
    }

    /** Turn-arc steering when a plain turn, or a thrown switch. */
    public boolean isTurn() {
        TrackType self = TrackType.byLabel(this.type);
        if (self.kind() == TrackType.Kind.TURN) {
            // Plain medium/large/very-large turns double as switch bases: they
            // curve only when fixed, or when their switch is thrown.
            boolean plainBase = self == TrackType.MEDIUM_TURN || self == TrackType.LARGE_TURN
                    || self == TrackType.VERY_LARGE_TURN;
            return !plainBase || !this.canTypeBeModifiedBySwitch || this.switchActive;
        }
        return self.isSwitch() && this.switchActive;
    }

    /** Straight steering when a straight, or an unthrown switch. */
    public boolean isStraight() {
        TrackType self = TrackType.byLabel(this.type);
        if (self.kind() == TrackType.Kind.STRAIGHT) {
            return true;
        }
        boolean plainBase = self == TrackType.MEDIUM_TURN || self == TrackType.LARGE_TURN
                || self == TrackType.VERY_LARGE_TURN;
        return !this.switchActive
                && (self.isSwitch() || (plainBase && this.canTypeBeModifiedBySwitch));
    }

    public boolean isSlope() {
        return TrackType.byLabel(this.type).kind() == TrackType.Kind.SLOPE;
    }

    public boolean isCrossing() {
        return TrackType.byLabel(this.type) == TrackType.TWO_WAYS_CROSSING;
    }
    public String dropItem() {
        return this.dropItem;
    }

    public void setDropItem(String id) {
        this.dropItem = id;
    }

    public void setLinked(BlockPos pos) {
        this.linked = true;
        this.linkedPos = pos.immutable();
    }

    public boolean isLinked() {
        return this.linked;
    }

    public BlockPos linkedPos() {
        return this.linkedPos;
    }

    public void setSwitchState(Level level, boolean state, boolean manual) {
        this.previousRedstoneState = level.hasNeighborSignal(this.worldPosition);
        this.switchActive = state;
        this.manualOverride = manual;
        if (manual) {
            this.updateTicks = 0;
        }
        sync();
    }

    /**
     * Throw this switch: flip state and retype the neighbor cell(s) ahead
     * (straight when opening, turn when closing).
     */
    public void changeSwitchState(Level level) {
        TrackType self = TrackType.byLabel(this.type);
        if (!self.isSwitch()) {
            return;
        }
        BlockPos pos = this.worldPosition;
        int step = self == TrackType.MEDIUM_LEFT_SWITCH
                || self == TrackType.MEDIUM_RIGHT_SWITCH ? 1 : 2;
        BlockPos[] cells = new BlockPos[step];
        for (int i = 0; i < step; i++) {
            cells[i] = switchAhead(pos, this.facing, i + 1);
        }
        if (this.switchActive) {
            setSwitchState(level, false, false);
            for (BlockPos cell : cells) {
                if (level.getBlockEntity(cell) instanceof TileTCRail tile) {
                    tile.setType(TrackType.SMALL_STRAIGHT.label());
                }
            }
        } else {
            setSwitchState(level, true, false);
            String turn = turnFor(self);
            for (BlockPos cell : cells) {
                if (level.getBlockEntity(cell) instanceof TileTCRail tile) {
                    tile.setType(turn);
                }
            }
        }
    }

    private static BlockPos switchAhead(BlockPos pos, int facing, int dist) {
        return switch (facing) {
            case 0 -> pos.south(dist);
            case 1 -> pos.west(dist);
            case 3 -> pos.east(dist);
            default -> pos.north(dist);
        };
    }

    private static String turnFor(TrackType self) {
        return switch (self) {
            case MEDIUM_LEFT_SWITCH -> TrackType.MEDIUM_LEFT_TURN.label();
            case LARGE_LEFT_SWITCH -> TrackType.LARGE_LEFT_TURN.label();
            case LARGE_RIGHT_SWITCH -> TrackType.LARGE_RIGHT_TURN.label();
            case MEDIUM_LEFT_PARALLEL_SWITCH -> TrackType.MEDIUM_LEFT_TURN.label();
            case MEDIUM_RIGHT_PARALLEL_SWITCH -> TrackType.MEDIUM_RIGHT_TURN.label();
            default -> TrackType.MEDIUM_RIGHT_TURN.label();
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  TileTCRail tile) {
        if (level.isClientSide || !tile.canTypeBeModifiedBySwitch) {
            return;
        }
        tile.updateTicks2++;
        tickRedstoneThrow(level, tile);
        tickManualOverride(level, tile);
        tickAutoThrow(level, tile);
    }

    private static void tickRedstoneThrow(Level level, TileTCRail tile) {
        BlockPos pos = tile.worldPosition;
        BlockPos behind = switch (tile.facing) {
            case 0 -> pos.north();
            case 1 -> pos.east();
            case 3 -> pos.west();
            default -> pos.south();
        };
        if (!(level.getBlockEntity(behind) instanceof TileTCRail sw)
                || !TrackType.byLabel(sw.type).isSwitch()) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        if (sw.previousRedstoneState != powered
                && !level.hasNeighborSignal(sw.worldPosition)) {
            sw.changeSwitchState(level);
            sw.previousRedstoneState = powered;
        }
    }

    private static void tickManualOverride(Level level, TileTCRail tile) {
        if (!tile.manualOverride) {
            return;
        }
        tile.updateTicks++;
        if (tile.updateTicks <= 60) {
            return;
        }
        double f = 0.3;
        BlockPos pos = tile.worldPosition;
        var box = new AABB(pos.getX() + f, pos.getY(), pos.getZ() + f,
                pos.getX() + 1 - f, pos.getY() + 1 - f, pos.getZ() + 1 - f);
        if (level.getEntitiesOfClass(AbstractMinecart.class, box).isEmpty()) {
            tile.manualOverride = false;
            tile.changeSwitchState(level);
            tile.setSwitchState(level, tile.previousRedstoneState, false);
            tile.updateTicks = 0;
        } else {
            tile.updateTicks -= 20;
        }
    }

    private static void tickAutoThrow(Level level, TileTCRail tile) {
        if (tile.switchActive || tile.updateTicks2 % 10 != 0) {
            return;
        }
        if (tile.isLeftFlag == -5) {
            TrackType self = TrackType.byLabel(tile.type);
            tile.isLeftFlag = switch (self) {
                case MEDIUM_RIGHT_SWITCH, LARGE_RIGHT_SWITCH,
                     MEDIUM_RIGHT_PARALLEL_SWITCH -> 1;
                case MEDIUM_LEFT_SWITCH, LARGE_LEFT_SWITCH,
                     MEDIUM_LEFT_PARALLEL_SWITCH -> -1;
                default -> 0;
            };
        }
        if (tile.isLeftFlag == 0) {
            return;
        }
        double f = 0.3;
        BlockPos pos = tile.worldPosition;
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();
        boolean right = tile.isLeftFlag == 1;
        AABB box = switch (tile.facing) {
            case 0 -> right
                    ? new AABB(x - 2, y, z + 2, x - f, y + 1 - f, z + 2 - f)
                    : new AABB(x + 1, y, z + 1, x + 2 - f, y + 1 - f, z + 2 - f);
            case 1 -> right
                    ? new AABB(x - 1, y, z - 1, x - f, y + 1 - f, z - f)
                    : new AABB(x - 1, y, z + 1, x - f, y + 1 - f, z + 2 - f);
            case 3 -> right
                    ? new AABB(x + 1, y, z + 1, x + 3 - f, y + 1 - f, z + 2 - f)
                    : new AABB(x + 1, y, z - 1, x + 3 - f, y + 1 - f, z - f);
            default -> right
                    ? new AABB(x + 1, y, z - 1, x + 2 - f, y + 1 - f, z - f)
                    : new AABB(x - 1, y, z - 1, x - f, y + 1 - f, z - f);
        };
        if (!level.getEntitiesOfClass(AbstractMinecart.class, box).isEmpty()) {
            tile.changeSwitchState(level);
            tile.setSwitchState(level, true, true);
        }
    }

    /** Record a redstone edge; true when the level flipped. */
    public boolean redstoneEdge(boolean powered) {
        if (this.previousRedstoneState == powered) {
            return false;
        }
        this.previousRedstoneState = powered;
        setChanged();
        return true;
    }

    public ItemStack dropStack() {
        if (this.dropItem == null) {
            return ItemStack.EMPTY;
        }
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM
                .get(net.minecraft.resources.ResourceLocation.parse(this.dropItem));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Override
    public boolean applyConfig(CompoundTag tag) {
        return false;
    }
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("tcType", this.type);
        tag.putInt("tcFacing", this.facing);
        tag.putDouble("r", this.r);
        tag.putDouble("cx", this.cx);
        tag.putDouble("cy", this.cy);
        tag.putDouble("cz", this.cz);
        tag.putDouble("slopeHeight", this.slopeHeight);
        tag.putDouble("slopeLength", this.slopeLength);
        tag.putDouble("slopeAngle", this.slopeAngle);
        tag.putBoolean("switchActive", this.switchActive);
        tag.putBoolean("canModify", this.canTypeBeModifiedBySwitch);
        tag.putBoolean("hasModel", this.hasModel);
        tag.putBoolean("linked", this.linked);
        tag.putLong("linkedPos", this.linkedPos.asLong());
        if (this.dropItem != null) {
            tag.putString("dropItem", this.dropItem);
        }
        tag.putBoolean("prevRedstone", this.previousRedstoneState);
        tag.putBoolean("manualOverride", this.manualOverride);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.type = tag.getString("tcType");
        this.facing = tag.getInt("tcFacing");
        this.r = tag.getDouble("r");
        this.cx = tag.getDouble("cx");
        this.cy = tag.getDouble("cy");
        this.cz = tag.getDouble("cz");
        this.slopeHeight = tag.getDouble("slopeHeight");
        this.slopeLength = tag.getDouble("slopeLength");
        this.slopeAngle = tag.getDouble("slopeAngle");
        this.switchActive = tag.getBoolean("switchActive");
        this.canTypeBeModifiedBySwitch = tag.getBoolean("canModify");
        this.hasModel = tag.getBoolean("hasModel");
        this.linked = tag.getBoolean("linked");
        this.linkedPos = BlockPos.of(tag.getLong("linkedPos"));
        this.dropItem = tag.contains("dropItem") ? tag.getString("dropItem") : null;
        this.previousRedstoneState = tag.getBoolean("prevRedstone");
        this.manualOverride = tag.getBoolean("manualOverride");
    }
}
