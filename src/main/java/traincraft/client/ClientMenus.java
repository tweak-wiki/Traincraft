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

    private static AbstractRollingStock<?> stock(RegistryFriendlyByteBuf buf) {
        int id = buf.readInt();
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(id) instanceof AbstractRollingStock<?> stock) {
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
        AbstractRollingStock<?> stock = stock(buf);
        return new ContainerLocoMenu(containerId, inv, stock,
                stock instanceof traincraft.entity.steam.LocomotiveSteamForneyRed);
    }

    public static ContainerTenderMenu tender(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerTenderMenu(containerId, inv, stock(buf));
    }

    public static ContainerLiquidMenu liquid(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerLiquidMenu(containerId, inv, stock(buf));
    }

    public static ContainerWorkMenu work(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerWorkMenu(containerId, inv, stock(buf));
    }

    public static ContainerBuilderMenu builder(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerBuilderMenu(containerId, inv, stock(buf));
    }

    public static ContainerJukeboxMenu jukebox(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ContainerJukeboxMenu(containerId, inv, stock(buf));
    }
}
