/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft;

import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import traincraft.blocks.TCBlocks;
import traincraft.blocks.assemblytable.ScreenAssemblyTable;
import traincraft.blocks.distillery.ScreenDistillery;
import traincraft.blocks.openhearthfurnace.ScreenOpenHearthFurnace;
import traincraft.blocks.trainworkbench.ScreenTrainWorkbench;
import traincraft.gui.GuideBookScreen;
import traincraft.entity.TCEntities;
import traincraft.items.TCItems;
import traincraft.items.armor.TCArmor;
import traincraft.liquids.TCLiquids;
import traincraft.network.TCMenus;
import traincraft.recipe.TCRecipes;
import traincraft.renderer.TCStockRenderer;
import traincraft.tile.TCTiles;
import traincraft.gametest.TCGameTests;
import traincraft.capabilities.TCapabilities;
import traincraft.data.TCDataComponents;
import net.neoforged.neoforge.common.NeoForge;

@Mod(Traincraft.MOD_ID)
public class Traincraft {

    public static final String MOD_ID = "traincraft";
    public static final String MOD_NAME = "Traincraft";
    public static final String MOD_VERSION = net.neoforged.fml.ModList.get().getModContainerById(MOD_ID)
            .map(c -> c.getModInfo().getVersion().toString())
            .orElse("unknown");
    public static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    public Traincraft(IEventBus modEventBus) {
        TCBlocks.BLOCKS.register(modEventBus);
        TCItems.ITEMS.register(modEventBus);
        TCArmor.ARMOR_ITEMS.register(modEventBus);
        TCLiquids.FLUID_TYPES.register(modEventBus);
        TCLiquids.FLUIDS.register(modEventBus);
        TCTiles.TILES.register(modEventBus);
        TCEntities.ENTITIES.register(modEventBus);
        TCMenus.MENUS.register(modEventBus);
        TCRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        TCRecipes.RECIPE_TYPES.register(modEventBus);
        traincraft.recipe.TCConditions.CONDITIONS.register(modEventBus);
        traincraft.world.TCWorldGen.STRUCTURE_TYPES.register(modEventBus);
        traincraft.world.TCWorldGen.PIECE_TYPES.register(modEventBus);
        traincraft.world.TCProfession.POIS.register(modEventBus);
        traincraft.world.TCProfession.PROFESSIONS.register(modEventBus);
        TCDataComponents.TYPES.register(modEventBus);
        traincraft.sound.TCSounds.register(modEventBus);
        traincraft.network.TCPackets.register(modEventBus);
        net.neoforged.fml.ModLoadingContext.get().getActiveContainer().registerConfig(
            net.neoforged.fml.config.ModConfig.Type.COMMON, traincraft.config.TCConfig.SPEC);
        modEventBus.addListener(TCGameTests::registerTests);
        modEventBus.addListener(TCapabilities::register);
        modEventBus.addListener((net.neoforged.neoforge.registries.RegisterEvent event) -> {
            if (event.getRegistryKey().equals(net.minecraft.core.registries.Registries.TRIGGER_TYPE)) {
                event.register(net.minecraft.core.registries.Registries.TRIGGER_TYPE,
                    traincraft.advancement.ObtainTrigger.ID, () -> traincraft.advancement.ObtainTrigger.INSTANCE);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                traincraft.items.ItemChunkLoaderActivator.releasePlayerChunks(serverPlayer);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) -> {
            if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel level
                    && level.getGameTime() % 128 == 0) {
                traincraft.world.TCWorldWind.get(level).tick(level.random);
            }
        });

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addCreativeTabContents);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(this::registerScreens);
            modEventBus.addListener(this::registerColors);
            modEventBus.addListener(this::registerItemColors);
            modEventBus.addListener(this::registerFluidExtensions);
            modEventBus.addListener(traincraft.client.TCClient::registerKeys);
            NeoForge.EVENT_BUS.addListener(traincraft.client.TCClient::clientTick);
            modEventBus.addListener(this::registerEntityRenderers);
            modEventBus.addListener(this::registerRecipeBookCategories);
        }

        LOGGER.info("Traincraft {} loaded!", MOD_VERSION);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Common setup complete");
    }

    private void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (CreativeModeTabs.INGREDIENTS.equals(event.getTabKey())) {
            TCItems.ITEMS.getEntries().forEach(holder -> event.accept(holder.get()));
            TCArmor.ARMOR_ITEMS.getEntries().forEach(holder -> event.accept(holder.get()));
        }
    }

    private void registerRecipeBookCategories(net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent event) {
        event.registerRecipeCategoryFinder(traincraft.recipe.TCRecipes.DISTILLERY_TYPE.get(), h -> net.minecraft.client.RecipeBookCategories.UNKNOWN);
        event.registerRecipeCategoryFinder(traincraft.recipe.TCRecipes.ASSEMBLY_TABLE_TYPE.get(), h -> net.minecraft.client.RecipeBookCategories.UNKNOWN);
        event.registerRecipeCategoryFinder(traincraft.recipe.TCRecipes.TRAIN_WORKBENCH_TYPE.get(), h -> net.minecraft.client.RecipeBookCategories.UNKNOWN);
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(TCMenus.DISTILLERY.get(), ScreenDistillery::new);
        event.register(TCMenus.ASSEMBLY_TABLE.get(), ScreenAssemblyTable::new);
        event.register(TCMenus.TRAIN_WORKBENCH.get(), ScreenTrainWorkbench::new);
        event.register(TCMenus.OPEN_HEARTH_FURNACE.get(), ScreenOpenHearthFurnace::new);
        event.register(TCMenus.GUIDE_BOOK.get(), GuideBookScreen::new);
        event.register(TCMenus.RECIPE_BOOK.get(), traincraft.gui.RecipeBookScreen::new);
        event.register(TCMenus.LOCO_MENU.get(), traincraft.gui.LocoScreen::new);
        event.register(TCMenus.TENDER_MENU.get(), traincraft.gui.TenderScreen::new);
        event.register(TCMenus.LIQUID_MENU.get(), traincraft.gui.LiquidScreen::new);
        event.register(TCMenus.WORK_MENU.get(), traincraft.gui.WorkScreen::new);
        event.register(TCMenus.BUILDER_MENU.get(), traincraft.gui.BuilderScreen::new);
        event.register(TCMenus.JUKEBOX_MENU.get(), traincraft.gui.JukeboxScreen::new);
        event.register(TCMenus.ZEPPELIN_MENU.get(), traincraft.gui.FlyerScreen::new);
        event.register(TCMenus.DIGGER_MENU.get(), traincraft.gui.FlyerScreen::new);
    }

    private void registerColors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> {
            if (level != null && pos != null
                    && level.getBlockEntity(pos) instanceof traincraft.tile.TileLantern lantern) {
                return lantern.getColor();
            }
            return 0xFFFFFF;
        }, TCBlocks.LANTERN.get());
    }

    private void registerItemColors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0
            ? net.minecraft.world.item.component.DyedItemColor.getOrDefault(stack, -6265536) : -1,
            traincraft.items.armor.TCArmor.TICKETMAN_JACKET.get(),
            traincraft.items.armor.TCArmor.TICKETMAN_PANTS.get(),
            traincraft.items.armor.TCArmor.TICKETMAN_HAT.get(),
            traincraft.items.armor.TCArmor.DRIVER_JACKET.get(),
            traincraft.items.armor.TCArmor.DRIVER_PANTS.get(),
            traincraft.items.armor.TCArmor.DRIVER_HAT.get());
    }

    private void registerFluidExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        // Textures carry their own color (oil near-black, refined olive, diesel brown),
        // so tint stays white; without this the fluids render with vanilla water textures.
        registerFluidExtension(event, traincraft.liquids.TCLiquids.OIL_TYPE.get(), "oil");
        registerFluidExtension(event, traincraft.liquids.TCLiquids.REFINED_FUEL_TYPE.get(), "refined_fuel");
        registerFluidExtension(event, traincraft.liquids.TCLiquids.DIESEL_TYPE.get(), "diesel");
    }

    private static void registerFluidExtension(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event,
                                                 net.neoforged.neoforge.fluids.FluidType type, String name) {
        var still = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/fluid/" + name + "_still.png");
        var flowing = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/fluid/" + name + "_flowing.png");
        event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
            @Override public int getTintColor() { return 0xFFFFFFFF; }
            @Override public net.minecraft.resources.ResourceLocation getStillTexture() { return still; }
            @Override public net.minecraft.resources.ResourceLocation getFlowingTexture() { return flowing; }
        }, type);
    }

    private void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_44TON.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CART.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.ZEPPELIN_ONE_BALLOON.get(),
                traincraft.client.ClientRenderers::zeppelinOne);
        event.registerEntityRenderer(TCEntities.ZEPPELIN_TWO_BALLOONS.get(),
                traincraft.client.ClientRenderers::zeppelinTwo);
        event.registerEntityRenderer(TCEntities.ROTATIVE_DIGGER.get(),
                traincraft.client.ClientRenderers::digger);
        event.registerEntityRenderer(TCEntities.PASSENGER_2.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_040_VB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_262_T.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_4_4_0.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_ADLER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_ALCO_SC_4.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_ALICE_0_4_0.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_BR_01_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_BR_80_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_BERK_1225.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_BERK_765.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_C_41.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_C_41_T.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_C_41_080.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_C_62_CLASS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_CHEREPANOV.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_CLIMAX.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_CORANATION_CLASS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_D_51.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_D_51_LONG.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_ER_USSR.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_FORNEY_RED.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_FOWLER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_GLYN_042_T.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_GS_4.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_HALL_CLASS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_HEAVY.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_KING_CLASS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_LSSP_7.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_MILW_CLASS_A.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_MALLARD_A_4.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_MOGUL_BLUE.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_PANNIER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_SHAY.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_SNOW_PLOW.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_SOUTHERN_1102.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_USATCUK.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_USATCUS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_STEAM_VB_SHAY.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_BAMBOO.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_CD_742.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_CH_ME_3.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_CLASS_66.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_DD_35_A.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_DELTIC.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_EMDF_3.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_EMDF_7.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_FOLM_1.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_FOLM_1_B.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_GP_7_RED.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_IC_4_DSB_MG.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_KOF_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_MILW_H_1044.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_SD_40.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_SD_70.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_SHUNTER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_V_60_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_DIESEL_W_LS_40.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_BP_4.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_BR_185.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_BR_E_69.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_CD_151.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_CLASS_85.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_E_103.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_E_10_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_HIGH_SPEED_ZERO_ED.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_ICE_1.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_MINETRAIN.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_TRAM_NY.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_TRAM_WOOD.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.LOCOMOTIVE_ELECTRIC_VL_10.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_4000.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_4_4_0.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_A_4.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_ADLER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_BR_01_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_BERK_1225.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_C_62_CLASS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_CORANATION_CLASS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_D_51.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_ER_USSR.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_FOWLER_4_F.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_GS_4.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_HEAVY.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_MILW.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_SMALL.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_C_41.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TENDER_SOUTHERN_1102.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_BOX_CART_PRR.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_BOX_CART_US.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_BULKHEAD_FLAT_CART.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_FLAT_CAR_LOGS_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_FLAT_CAR_RAILS_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_FLAT_CART_WOOD_US.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_100_TON_HOPPER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_ASTF_AUTORACK.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_BAGGAGE_MILW.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_BAMBOO.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CART_2.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CART_L.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CART_SMALL.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CART_US.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CENTERBEAM_EMPTY.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CENTERBEAM_WOOD_1.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CENTERBEAM_WOOD_2.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_CLOSED.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_DENVER_RIO_GRANDE.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_DEPRESSED_FLATBED.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_GS_4_BAGGAGE.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_GTNG.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_GERMAN_POST.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_GONDOLA_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_GRAIN.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_HEAVYWEIGHT.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_HEAVYWEIGHT_BAGGAGE.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_HOPPER_US.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_ICE_WAGON.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_K_CLASS_RAIL_BOX.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_LONG_COVERED_HOPPER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_MINETRAIN.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_OPEN_2.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_OPEN_WAGON.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_SHORT_COVERED_HOPPER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_SLATE_WAGON.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_TRAILER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_WAGEN_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_WELLCAR.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_WOOD.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.FREIGHT_WOOD_2.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_DD_35.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_EMDF_3.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_EMDF_7.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_LAVA.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_WAGON.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_WAGON_2.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_WAGON_THREE_DOME.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_WAGON_US.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.TANK_WAGON_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_CABOOSE.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_CABOOSE_3.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_CABOOSE_LOGGING.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_CABOOSE_LOGGING_PRR.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_CABOOSE_WORK.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_FLAT.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_FLAT_CAR_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_FLAT_CART_SU.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_FLAT_CART_US.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_GWR_BRAKE.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_JUKE_BOX.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_MAIL_WAGEN_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_PROPAGANDA_BRITAIN.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_PROPAGANDA_JAPAN.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_PROPAGANDA_US.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_PROPAGANDA_USSR.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_STOCK.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_STOCK_CAR_DRWG.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_TRACKS_BUILDER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.CART_WORK.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_5.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_7.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_ADLER.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_BAMBOO.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_CAR_1.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_DB_ORIENTAL.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_DENVER_RIO_GRANDE.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_DENVER_RIO_GRANDE_COMBO.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_GS_4.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_GS_4_OBSERVATORY.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_GS_4_TAIL.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_HIGH_SPEED_CAR_ZERO_ED.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_ICE_1_CLASS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_ICE_2_CLASS.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_ICE_RESTAURANT.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_MILW.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_MILW_TAIL.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_RHEINGOLD.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_RHEINGOLD_DINING_1.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_RHEINGOLD_DINING_2.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_RHEINGOLD_PANORAMA.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_TRAM_NY.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_1_CLASS_DB.get(), TCStockRenderer::new);
        event.registerEntityRenderer(TCEntities.PASSENGER_2_CLASS_DB.get(), TCStockRenderer::new);
        event.registerBlockEntityRenderer(traincraft.tile.TCTiles.CURVED_RAIL.get(),
            traincraft.renderer.TileTCCurvedRailRenderer::new);
        event.registerBlockEntityRenderer(traincraft.tile.TCTiles.TC_RAIL.get(),
            traincraft.renderer.TileTCRailSlopeRenderer::new);
        event.registerBlockEntityRenderer(traincraft.tile.TCTiles.TC_RAIL_GAG.get(),
            traincraft.renderer.TileTCRailGagSlopeRenderer::new);
    }
}
