/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import traincraft.api.AbstractRollingStock;
import traincraft.gui.ContainerBuilderMenu;
import traincraft.gui.ContainerJukeboxMenu;
import traincraft.gui.ContainerLiquidMenu;
import traincraft.gui.ContainerLocoMenu;
import traincraft.gui.ContainerTenderMenu;
import traincraft.gui.ContainerWorkMenu;

/** Client-side vehicle menu factories: resolve the stock by entity id. */
@OnlyIn(Dist.CLIENT)
public class ClientMenus {

    private static AbstractRollingStock<?> stock(RegistryFriendlyByteBuf buf,
            java.util.function.Predicate<AbstractRollingStock<?>> expected) {
        int id = buf.readInt();
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(id) instanceof AbstractRollingStock<?> stock
                && expected.test(stock)) {
            return stock;
        }
        return null;
    }

    /** Untyped resolver for non-stock entity menus (zeppelin, digger). */
    public static net.minecraft.world.entity.Entity entity(RegistryFriendlyByteBuf buf) {
        int id = buf.readInt();
        var level = Minecraft.getInstance().level;
        return level == null ? null : level.getEntity(id);
    }

    public static ContainerLocoMenu loco(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        AbstractRollingStock<?> stock = stock(buf, s ->
                s instanceof traincraft.api.LocomotiveSteam
                        || s instanceof traincraft.api.LocomotiveDiesel
                        || s instanceof traincraft.api.LocomotiveElectric);
        return new ContainerLocoMenu(containerId, inv, stock, stock != null && stock.isForney());
    }

    public static ContainerTenderMenu tender(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerTenderMenu(containerId, inv,
                stock(buf, s -> s instanceof traincraft.entity.stock.TenderBase));
    }

    public static ContainerLiquidMenu liquid(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerLiquidMenu(containerId, inv,
                stock(buf, s -> s instanceof traincraft.entity.stock.LiquidTankBase));
    }

    public static ContainerWorkMenu work(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerWorkMenu(containerId, inv,
                stock(buf, s -> s instanceof traincraft.entity.stock.WorkCartBase));
    }

    public static ContainerBuilderMenu builder(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerBuilderMenu(containerId, inv,
                stock(buf, s -> s instanceof traincraft.entity.stock.BuilderBase));
    }

    public static ContainerJukeboxMenu jukebox(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerJukeboxMenu(containerId, inv,
                stock(buf, s -> s instanceof traincraft.entity.stock.JukeBoxBase));
    }
}
