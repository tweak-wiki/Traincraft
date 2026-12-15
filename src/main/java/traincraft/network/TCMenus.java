/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.network;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import traincraft.Traincraft;
import traincraft.blocks.assemblytable.ContainerAssemblyTable;
import traincraft.blocks.distillery.ContainerDistillery;
import traincraft.blocks.openhearthfurnace.ContainerOpenHearthFurnace;
import traincraft.blocks.trainworkbench.ContainerTrainWorkbench;
import traincraft.gui.ContainerGuideBook;

public class TCMenus {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Traincraft.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerDistillery>> DISTILLERY = MENUS.register("distillery",
        () -> new MenuType<>(ContainerDistillery::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerAssemblyTable>> ASSEMBLY_TABLE = MENUS.register("assembly_table",
        () -> new MenuType<>(ContainerAssemblyTable::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerTrainWorkbench>> TRAIN_WORKBENCH = MENUS.register("train_workbench",
        () -> new MenuType<>(ContainerTrainWorkbench::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerOpenHearthFurnace>> OPEN_HEARTH_FURNACE = MENUS.register("open_hearth_furnace",
        () -> new MenuType<>(ContainerOpenHearthFurnace::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerGuideBook>> GUIDE_BOOK = MENUS.register("guide_book",
        () -> new MenuType<>(ContainerGuideBook::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerRecipeBook>> RECIPE_BOOK = MENUS.register("recipe_book",
        () -> new MenuType<>(traincraft.gui.ContainerRecipeBook::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerLocoMenu>> LOCO_MENU =
            MENUS.register("loco_menu", () -> vehicle(() -> traincraft.client.ClientMenus::loco));
    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerTenderMenu>> TENDER_MENU =
            MENUS.register("tender_menu", () -> vehicle(() -> traincraft.client.ClientMenus::tender));
    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerLiquidMenu>> LIQUID_MENU =
            MENUS.register("liquid_menu", () -> vehicle(() -> traincraft.client.ClientMenus::liquid));
    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerWorkMenu>> WORK_MENU =
            MENUS.register("work_menu", () -> vehicle(() -> traincraft.client.ClientMenus::work));
    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerBuilderMenu>> BUILDER_MENU =
            MENUS.register("builder_menu", () -> vehicle(() -> traincraft.client.ClientMenus::builder));
    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerJukeboxMenu>> JUKEBOX_MENU =
            MENUS.register("jukebox_menu", () -> vehicle(() -> traincraft.client.ClientMenus::jukebox));
    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerFlyerMenu>> ZEPPELIN_MENU =
            MENUS.register("zeppelin_menu", () -> vehicle(() -> traincraft.gui.ContainerFlyerMenu::zeppelin));
    public static final DeferredHolder<MenuType<?>, MenuType<traincraft.gui.ContainerFlyerMenu>> DIGGER_MENU =
            MENUS.register("digger_menu", () -> vehicle(() -> traincraft.gui.ContainerFlyerMenu::digger));
    /**
     * The client factory method ref must only resolve on the client; resolving
     * it here would load client classes on the server. The server never calls
     * the factory (it builds menus through the open-menu providers instead).
     */
    private static <T extends net.minecraft.world.inventory.AbstractContainerMenu> MenuType<T> vehicle(
            java.util.function.Supplier<net.neoforged.neoforge.network.IContainerFactory<T>> client) {
        return net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(
                net.neoforged.fml.loading.FMLEnvironment.dist.isClient() ? client.get()
                        : (containerId, playerInventory, buf) -> {
                            throw new IllegalStateException("vehicle menus open client-side only");
                        });
    }
}
