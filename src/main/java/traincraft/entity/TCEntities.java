/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.Registries;
import traincraft.Traincraft;
import traincraft.api.AbstractRollingStock;
import traincraft.entity.rollingstock.EntityFreightCart;
import traincraft.entity.rollingstock.EntityPassenger2;
import traincraft.entity.bogie.EntityBogie;
import traincraft.entity.LocomotiveSteamSmall;
import traincraft.entity.LocomotiveDiesel44Ton;
import traincraft.entity.tank.TankWagon_DB;
import traincraft.entity.tank.TankWagonUS;
import traincraft.entity.tank.TankWagonThreeDome;
import traincraft.entity.tank.TankWagon2;
import traincraft.entity.tank.TankWagon;
import traincraft.entity.tank.TankLava;
import traincraft.entity.tank.TankEMDF7;
import traincraft.entity.tank.TankEMDF3;
import traincraft.entity.tank.TankDD35;
import traincraft.entity.freight.FreightWood2;
import traincraft.entity.freight.FreightWood;
import traincraft.entity.freight.FreightWellcar;
import traincraft.entity.freight.FreightWagenDB;
import traincraft.entity.freight.FreightTrailer;
import traincraft.entity.freight.FreightSlateWagon;
import traincraft.entity.freight.FreightShortCoveredHopper;
import traincraft.entity.freight.FreightOpenWagon;
import traincraft.entity.freight.FreightOpen2;
import traincraft.entity.freight.FreightMinetrain;
import traincraft.entity.freight.FreightLongCoveredHopper;
import traincraft.entity.freight.FreightKClassRailBox;
import traincraft.entity.freight.FreightIceWagon;
import traincraft.entity.freight.FreightHopperUS;
import traincraft.entity.freight.FreightHeavyweightBaggage;
import traincraft.entity.freight.FreightHeavyweight;
import traincraft.entity.freight.FreightGrain;
import traincraft.entity.freight.FreightGondola_DB;
import traincraft.entity.freight.FreightGermanPost;
import traincraft.entity.freight.FreightGTNG;
import traincraft.entity.freight.FreightGS4_Baggage;
import traincraft.entity.freight.FreightDepressedFlatbed;
import traincraft.entity.freight.FreightDenverRioGrande;
import traincraft.entity.freight.FreightClosed;
import traincraft.entity.freight.FreightCenterbeam_Wood_2;
import traincraft.entity.freight.FreightCenterbeam_Wood_1;
import traincraft.entity.freight.FreightCenterbeam_Empty;
import traincraft.entity.freight.FreightCartUS;
import traincraft.entity.freight.FreightCartSmall;
import traincraft.entity.freight.FreightCartL;
import traincraft.entity.freight.FreightCart2;
import traincraft.entity.freight.FreightBamboo;
import traincraft.entity.freight.FreightBaggageMILW;
import traincraft.entity.freight.FreightASTFAutorack;
import traincraft.entity.freight.Freight100TonHopper;
import traincraft.entity.freight.FreightFlatCartWoodUS;
import traincraft.entity.freight.FreightFlatCarRails_DB;
import traincraft.entity.freight.FreightFlatCarLogs_DB;
import traincraft.entity.freight.FreightBulkheadFlatCart;
import traincraft.entity.freight.FreightBoxCartUS;
import traincraft.entity.freight.FreightBoxCartPRR;
import traincraft.entity.tender.TenderSouthern1102;
import traincraft.entity.tender.TenderC41;
import traincraft.entity.tender.TenderSmall;
import traincraft.entity.tender.TenderMILW;
import traincraft.entity.tender.TenderHeavy;
import traincraft.entity.tender.TenderGS4;
import traincraft.entity.tender.TenderFowler4F;
import traincraft.entity.tender.TenderEr_Ussr;
import traincraft.entity.tender.TenderD51;
import traincraft.entity.tender.TenderCoranationClass;
import traincraft.entity.tender.TenderC62Class;
import traincraft.entity.tender.TenderBerk1225;
import traincraft.entity.tender.TenderBR01_DB;
import traincraft.entity.tender.TenderAdler;
import traincraft.entity.tender.TenderA4;
import traincraft.entity.tender.Tender4_4_0;
import traincraft.entity.tender.Tender4000;
import traincraft.entity.electric.LocomotiveElectricVL10;
import traincraft.entity.electric.LocomotiveElectricTramWood;
import traincraft.entity.electric.LocomotiveElectricTramNY;
import traincraft.entity.electric.LocomotiveElectricMinetrain;
import traincraft.entity.electric.LocomotiveElectricICE1;
import traincraft.entity.electric.LocomotiveElectricHighSpeedZeroED;
import traincraft.entity.electric.LocomotiveElectricE10_DB;
import traincraft.entity.electric.LocomotiveElectricE103;
import traincraft.entity.electric.LocomotiveElectricClass85;
import traincraft.entity.electric.LocomotiveElectricCD151;
import traincraft.entity.electric.LocomotiveElectricBR_E69;
import traincraft.entity.electric.LocomotiveElectricBR185;
import traincraft.entity.electric.LocomotiveElectricBP4;
import traincraft.entity.diesel.LocomotiveDieselWLs40;
import traincraft.entity.diesel.LocomotiveDieselV60_DB;
import traincraft.entity.diesel.LocomotiveDieselShunter;
import traincraft.entity.diesel.LocomotiveDieselSD70;
import traincraft.entity.diesel.LocomotiveDieselSD40;
import traincraft.entity.diesel.LocomotiveDieselMILW_H1044;
import traincraft.entity.diesel.LocomotiveDieselKof_DB;
import traincraft.entity.diesel.LocomotiveDieselIC4_DSB_MG;
import traincraft.entity.diesel.LocomotiveDieselGP7Red;
import traincraft.entity.diesel.LocomotiveDieselFOLM1B;
import traincraft.entity.diesel.LocomotiveDieselFOLM1;
import traincraft.entity.diesel.LocomotiveDieselEMDF7;
import traincraft.entity.diesel.LocomotiveDieselEMDF3;
import traincraft.entity.diesel.LocomotiveDieselDeltic;
import traincraft.entity.diesel.LocomotiveDieselDD35A;
import traincraft.entity.diesel.LocomotiveDieselClass66;
import traincraft.entity.diesel.LocomotiveDieselChME3;
import traincraft.entity.diesel.LocomotiveDieselCD742;
import traincraft.entity.diesel.LocomotiveDieselBamboo;
import traincraft.entity.steam.LocomotiveSteamVBShay;
import traincraft.entity.steam.LocomotiveSteamUSATCUS;
import traincraft.entity.steam.LocomotiveSteamUSATCUK;
import traincraft.entity.steam.LocomotiveSteamSouthern1102;
import traincraft.entity.steam.LocomotiveSteamSnowPlow;
import traincraft.entity.steam.LocomotiveSteamShay;
import traincraft.entity.steam.LocomotiveSteamPannier;
import traincraft.entity.steam.LocomotiveSteamMogulBlue;
import traincraft.entity.steam.LocomotiveSteamMallardA4;
import traincraft.entity.steam.LocomotiveSteamMILWClassA;
import traincraft.entity.steam.LocomotiveSteamLSSP7;
import traincraft.entity.steam.LocomotiveSteamKingClass;
import traincraft.entity.steam.LocomotiveSteamHeavy;
import traincraft.entity.steam.LocomotiveSteamHallClass;
import traincraft.entity.steam.LocomotiveSteamGS4;
import traincraft.entity.steam.LocomotiveSteamGLYN042T;
import traincraft.entity.steam.LocomotiveSteamFowler;
import traincraft.entity.steam.LocomotiveSteamForneyRed;
import traincraft.entity.steam.LocomotiveSteamEr_Ussr;
import traincraft.entity.steam.LocomotiveSteamD51Long;
import traincraft.entity.steam.LocomotiveSteamD51;
import traincraft.entity.steam.LocomotiveSteamCoranationClass;
import traincraft.entity.steam.LocomotiveSteamClimax;
import traincraft.entity.steam.LocomotiveSteamCherepanov;
import traincraft.entity.steam.LocomotiveSteamC62Class;
import traincraft.entity.steam.LocomotiveSteamC41_080;
import traincraft.entity.steam.LocomotiveSteamC41T;
import traincraft.entity.steam.LocomotiveSteamC41;
import traincraft.entity.steam.LocomotiveSteamBerk765;
import traincraft.entity.steam.LocomotiveSteamBerk1225;
import traincraft.entity.steam.LocomotiveSteamBR80_DB;
import traincraft.entity.steam.LocomotiveSteamBR01_DB;
import traincraft.entity.steam.LocomotiveSteamAlice0_4_0;
import traincraft.entity.steam.LocomotiveSteamAlcoSC4;
import traincraft.entity.steam.LocomotiveSteamAdler;
import traincraft.entity.steam.LocomotiveSteam4_4_0;
import traincraft.entity.steam.LocomotiveSteam262T;
import traincraft.entity.steam.LocomotiveSteam040VB;

public class TCEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Traincraft.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamSmall>> LOCOMOTIVE_STEAM_SMALL = ENTITIES.register("locomotive_steam_small",
        () -> EntityType.Builder.of(LocomotiveSteamSmall::new, MobCategory.MISC)
            .sized(0.98f, 0.98f)
            .clientTrackingRange(10)
            .build("locomotive_steam_small"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityFreightCart>> FREIGHT_CART = ENTITIES.register("freight_cart",
        () -> EntityType.Builder.of(EntityFreightCart::new, MobCategory.MISC)
            .sized(0.98f, 0.98f)
            .clientTrackingRange(10)
            .build("freight_cart"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityBogie>> BOGIE = ENTITIES.register("bogie",
        () -> EntityType.Builder.of(EntityBogie::new, MobCategory.MISC)
            .sized(0.98f, 0.98f)
            .clientTrackingRange(10)
            .build("bogie"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityPassenger2>> PASSENGER_2 = ENTITIES.register("passenger_2",
        () -> EntityType.Builder.of(EntityPassenger2::new, MobCategory.MISC)
            .sized(0.98f, 0.98f)
            .clientTrackingRange(10)
            .build("passenger_2"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDiesel44Ton>> LOCOMOTIVE_DIESEL_44TON = ENTITIES.register("locomotive_diesel_44ton",
        () -> EntityType.Builder.of(LocomotiveDiesel44Ton::new, MobCategory.MISC)
            .sized(0.98f, 0.98f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_44ton"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteam040VB>> LOCOMOTIVE_STEAM_040_VB = ENTITIES.register("locomotive_steam_040_vb",
        () -> EntityType.Builder.of(LocomotiveSteam040VB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_040_vb"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteam262T>> LOCOMOTIVE_STEAM_262_T = ENTITIES.register("locomotive_steam_262_t",
        () -> EntityType.Builder.of(LocomotiveSteam262T::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_262_t"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteam4_4_0>> LOCOMOTIVE_STEAM_4_4_0 = ENTITIES.register("locomotive_steam_4_4_0",
        () -> EntityType.Builder.of(LocomotiveSteam4_4_0::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_4_4_0"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamAdler>> LOCOMOTIVE_STEAM_ADLER = ENTITIES.register("locomotive_steam_adler",
        () -> EntityType.Builder.of(LocomotiveSteamAdler::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_adler"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamAlcoSC4>> LOCOMOTIVE_STEAM_ALCO_SC_4 = ENTITIES.register("locomotive_steam_alco_sc_4",
        () -> EntityType.Builder.of(LocomotiveSteamAlcoSC4::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_alco_sc_4"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamAlice0_4_0>> LOCOMOTIVE_STEAM_ALICE_0_4_0 = ENTITIES.register("locomotive_steam_alice_0_4_0",
        () -> EntityType.Builder.of(LocomotiveSteamAlice0_4_0::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_alice_0_4_0"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamBR01_DB>> LOCOMOTIVE_STEAM_BR_01_DB = ENTITIES.register("locomotive_steam_br_01_db",
        () -> EntityType.Builder.of(LocomotiveSteamBR01_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_br_01_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamBR80_DB>> LOCOMOTIVE_STEAM_BR_80_DB = ENTITIES.register("locomotive_steam_br_80_db",
        () -> EntityType.Builder.of(LocomotiveSteamBR80_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_br_80_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamBerk1225>> LOCOMOTIVE_STEAM_BERK_1225 = ENTITIES.register("locomotive_steam_berk_1225",
        () -> EntityType.Builder.of(LocomotiveSteamBerk1225::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_berk_1225"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamBerk765>> LOCOMOTIVE_STEAM_BERK_765 = ENTITIES.register("locomotive_steam_berk_765",
        () -> EntityType.Builder.of(LocomotiveSteamBerk765::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_berk_765"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamC41>> LOCOMOTIVE_STEAM_C_41 = ENTITIES.register("locomotive_steam_c_41",
        () -> EntityType.Builder.of(LocomotiveSteamC41::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_c_41"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamC41T>> LOCOMOTIVE_STEAM_C_41_T = ENTITIES.register("locomotive_steam_c_41_t",
        () -> EntityType.Builder.of(LocomotiveSteamC41T::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_c_41_t"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamC41_080>> LOCOMOTIVE_STEAM_C_41_080 = ENTITIES.register("locomotive_steam_c_41_080",
        () -> EntityType.Builder.of(LocomotiveSteamC41_080::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_c_41_080"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamC62Class>> LOCOMOTIVE_STEAM_C_62_CLASS = ENTITIES.register("locomotive_steam_c_62_class",
        () -> EntityType.Builder.of(LocomotiveSteamC62Class::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_c_62_class"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamCherepanov>> LOCOMOTIVE_STEAM_CHEREPANOV = ENTITIES.register("locomotive_steam_cherepanov",
        () -> EntityType.Builder.of(LocomotiveSteamCherepanov::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_cherepanov"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamClimax>> LOCOMOTIVE_STEAM_CLIMAX = ENTITIES.register("locomotive_steam_climax",
        () -> EntityType.Builder.of(LocomotiveSteamClimax::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_climax"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamCoranationClass>> LOCOMOTIVE_STEAM_CORANATION_CLASS = ENTITIES.register("locomotive_steam_coranation_class",
        () -> EntityType.Builder.of(LocomotiveSteamCoranationClass::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_coranation_class"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamD51>> LOCOMOTIVE_STEAM_D_51 = ENTITIES.register("locomotive_steam_d_51",
        () -> EntityType.Builder.of(LocomotiveSteamD51::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_d_51"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamD51Long>> LOCOMOTIVE_STEAM_D_51_LONG = ENTITIES.register("locomotive_steam_d_51_long",
        () -> EntityType.Builder.of(LocomotiveSteamD51Long::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_d_51_long"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamEr_Ussr>> LOCOMOTIVE_STEAM_ER_USSR = ENTITIES.register("locomotive_steam_er_ussr",
        () -> EntityType.Builder.of(LocomotiveSteamEr_Ussr::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_er_ussr"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamForneyRed>> LOCOMOTIVE_STEAM_FORNEY_RED = ENTITIES.register("locomotive_steam_forney_red",
        () -> EntityType.Builder.of(LocomotiveSteamForneyRed::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_forney_red"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamFowler>> LOCOMOTIVE_STEAM_FOWLER = ENTITIES.register("locomotive_steam_fowler",
        () -> EntityType.Builder.of(LocomotiveSteamFowler::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_fowler"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamGLYN042T>> LOCOMOTIVE_STEAM_GLYN_042_T = ENTITIES.register("locomotive_steam_glyn_042_t",
        () -> EntityType.Builder.of(LocomotiveSteamGLYN042T::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_glyn_042_t"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamGS4>> LOCOMOTIVE_STEAM_GS_4 = ENTITIES.register("locomotive_steam_gs_4",
        () -> EntityType.Builder.of(LocomotiveSteamGS4::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_gs_4"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamHallClass>> LOCOMOTIVE_STEAM_HALL_CLASS = ENTITIES.register("locomotive_steam_hall_class",
        () -> EntityType.Builder.of(LocomotiveSteamHallClass::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_hall_class"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamHeavy>> LOCOMOTIVE_STEAM_HEAVY = ENTITIES.register("locomotive_steam_heavy",
        () -> EntityType.Builder.of(LocomotiveSteamHeavy::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_heavy"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamKingClass>> LOCOMOTIVE_STEAM_KING_CLASS = ENTITIES.register("locomotive_steam_king_class",
        () -> EntityType.Builder.of(LocomotiveSteamKingClass::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_king_class"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamLSSP7>> LOCOMOTIVE_STEAM_LSSP_7 = ENTITIES.register("locomotive_steam_lssp_7",
        () -> EntityType.Builder.of(LocomotiveSteamLSSP7::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_lssp_7"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamMILWClassA>> LOCOMOTIVE_STEAM_MILW_CLASS_A = ENTITIES.register("locomotive_steam_milw_class_a",
        () -> EntityType.Builder.of(LocomotiveSteamMILWClassA::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_milw_class_a"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamMallardA4>> LOCOMOTIVE_STEAM_MALLARD_A_4 = ENTITIES.register("locomotive_steam_mallard_a_4",
        () -> EntityType.Builder.of(LocomotiveSteamMallardA4::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_mallard_a_4"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamMogulBlue>> LOCOMOTIVE_STEAM_MOGUL_BLUE = ENTITIES.register("locomotive_steam_mogul_blue",
        () -> EntityType.Builder.of(LocomotiveSteamMogulBlue::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_mogul_blue"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamPannier>> LOCOMOTIVE_STEAM_PANNIER = ENTITIES.register("locomotive_steam_pannier",
        () -> EntityType.Builder.of(LocomotiveSteamPannier::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_pannier"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamShay>> LOCOMOTIVE_STEAM_SHAY = ENTITIES.register("locomotive_steam_shay",
        () -> EntityType.Builder.of(LocomotiveSteamShay::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_shay"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamSnowPlow>> LOCOMOTIVE_STEAM_SNOW_PLOW = ENTITIES.register("locomotive_steam_snow_plow",
        () -> EntityType.Builder.of(LocomotiveSteamSnowPlow::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_snow_plow"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamSouthern1102>> LOCOMOTIVE_STEAM_SOUTHERN_1102 = ENTITIES.register("locomotive_steam_southern_1102",
        () -> EntityType.Builder.of(LocomotiveSteamSouthern1102::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_southern_1102"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamUSATCUK>> LOCOMOTIVE_STEAM_USATCUK = ENTITIES.register("locomotive_steam_usatcuk",
        () -> EntityType.Builder.of(LocomotiveSteamUSATCUK::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_usatcuk"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamUSATCUS>> LOCOMOTIVE_STEAM_USATCUS = ENTITIES.register("locomotive_steam_usatcus",
        () -> EntityType.Builder.of(LocomotiveSteamUSATCUS::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_usatcus"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveSteamVBShay>> LOCOMOTIVE_STEAM_VB_SHAY = ENTITIES.register("locomotive_steam_vb_shay",
        () -> EntityType.Builder.of(LocomotiveSteamVBShay::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_steam_vb_shay"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselBamboo>> LOCOMOTIVE_DIESEL_BAMBOO = ENTITIES.register("locomotive_diesel_bamboo",
        () -> EntityType.Builder.of(LocomotiveDieselBamboo::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_bamboo"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselCD742>> LOCOMOTIVE_DIESEL_CD_742 = ENTITIES.register("locomotive_diesel_cd_742",
        () -> EntityType.Builder.of(LocomotiveDieselCD742::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_cd_742"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselChME3>> LOCOMOTIVE_DIESEL_CH_ME_3 = ENTITIES.register("locomotive_diesel_ch_me_3",
        () -> EntityType.Builder.of(LocomotiveDieselChME3::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_ch_me_3"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselClass66>> LOCOMOTIVE_DIESEL_CLASS_66 = ENTITIES.register("locomotive_diesel_class_66",
        () -> EntityType.Builder.of(LocomotiveDieselClass66::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_class_66"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselDD35A>> LOCOMOTIVE_DIESEL_DD_35_A = ENTITIES.register("locomotive_diesel_dd_35_a",
        () -> EntityType.Builder.of(LocomotiveDieselDD35A::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_dd_35_a"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselDeltic>> LOCOMOTIVE_DIESEL_DELTIC = ENTITIES.register("locomotive_diesel_deltic",
        () -> EntityType.Builder.of(LocomotiveDieselDeltic::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_deltic"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselEMDF3>> LOCOMOTIVE_DIESEL_EMDF_3 = ENTITIES.register("locomotive_diesel_emdf_3",
        () -> EntityType.Builder.of(LocomotiveDieselEMDF3::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_emdf_3"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselEMDF7>> LOCOMOTIVE_DIESEL_EMDF_7 = ENTITIES.register("locomotive_diesel_emdf_7",
        () -> EntityType.Builder.of(LocomotiveDieselEMDF7::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_emdf_7"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselFOLM1>> LOCOMOTIVE_DIESEL_FOLM_1 = ENTITIES.register("locomotive_diesel_folm_1",
        () -> EntityType.Builder.of(LocomotiveDieselFOLM1::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_folm_1"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselFOLM1B>> LOCOMOTIVE_DIESEL_FOLM_1_B = ENTITIES.register("locomotive_diesel_folm_1_b",
        () -> EntityType.Builder.of(LocomotiveDieselFOLM1B::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_folm_1_b"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselGP7Red>> LOCOMOTIVE_DIESEL_GP_7_RED = ENTITIES.register("locomotive_diesel_gp_7_red",
        () -> EntityType.Builder.of(LocomotiveDieselGP7Red::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_gp_7_red"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselIC4_DSB_MG>> LOCOMOTIVE_DIESEL_IC_4_DSB_MG = ENTITIES.register("locomotive_diesel_ic_4_dsb_mg",
        () -> EntityType.Builder.of(LocomotiveDieselIC4_DSB_MG::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_ic_4_dsb_mg"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselKof_DB>> LOCOMOTIVE_DIESEL_KOF_DB = ENTITIES.register("locomotive_diesel_kof_db",
        () -> EntityType.Builder.of(LocomotiveDieselKof_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_kof_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselMILW_H1044>> LOCOMOTIVE_DIESEL_MILW_H_1044 = ENTITIES.register("locomotive_diesel_milw_h_1044",
        () -> EntityType.Builder.of(LocomotiveDieselMILW_H1044::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_milw_h_1044"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselSD40>> LOCOMOTIVE_DIESEL_SD_40 = ENTITIES.register("locomotive_diesel_sd_40",
        () -> EntityType.Builder.of(LocomotiveDieselSD40::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_sd_40"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselSD70>> LOCOMOTIVE_DIESEL_SD_70 = ENTITIES.register("locomotive_diesel_sd_70",
        () -> EntityType.Builder.of(LocomotiveDieselSD70::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_sd_70"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselShunter>> LOCOMOTIVE_DIESEL_SHUNTER = ENTITIES.register("locomotive_diesel_shunter",
        () -> EntityType.Builder.of(LocomotiveDieselShunter::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_shunter"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselV60_DB>> LOCOMOTIVE_DIESEL_V_60_DB = ENTITIES.register("locomotive_diesel_v_60_db",
        () -> EntityType.Builder.of(LocomotiveDieselV60_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_v_60_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveDieselWLs40>> LOCOMOTIVE_DIESEL_W_LS_40 = ENTITIES.register("locomotive_diesel_w_ls_40",
        () -> EntityType.Builder.of(LocomotiveDieselWLs40::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_diesel_w_ls_40"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricBP4>> LOCOMOTIVE_ELECTRIC_BP_4 = ENTITIES.register("locomotive_electric_bp_4",
        () -> EntityType.Builder.of(LocomotiveElectricBP4::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_bp_4"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricBR185>> LOCOMOTIVE_ELECTRIC_BR_185 = ENTITIES.register("locomotive_electric_br_185",
        () -> EntityType.Builder.of(LocomotiveElectricBR185::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_br_185"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricBR_E69>> LOCOMOTIVE_ELECTRIC_BR_E_69 = ENTITIES.register("locomotive_electric_br_e_69",
        () -> EntityType.Builder.of(LocomotiveElectricBR_E69::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_br_e_69"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricCD151>> LOCOMOTIVE_ELECTRIC_CD_151 = ENTITIES.register("locomotive_electric_cd_151",
        () -> EntityType.Builder.of(LocomotiveElectricCD151::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_cd_151"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricClass85>> LOCOMOTIVE_ELECTRIC_CLASS_85 = ENTITIES.register("locomotive_electric_class_85",
        () -> EntityType.Builder.of(LocomotiveElectricClass85::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_class_85"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricE103>> LOCOMOTIVE_ELECTRIC_E_103 = ENTITIES.register("locomotive_electric_e_103",
        () -> EntityType.Builder.of(LocomotiveElectricE103::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_e_103"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricE10_DB>> LOCOMOTIVE_ELECTRIC_E_10_DB = ENTITIES.register("locomotive_electric_e_10_db",
        () -> EntityType.Builder.of(LocomotiveElectricE10_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_e_10_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricHighSpeedZeroED>> LOCOMOTIVE_ELECTRIC_HIGH_SPEED_ZERO_ED = ENTITIES.register("locomotive_electric_high_speed_zero_ed",
        () -> EntityType.Builder.of(LocomotiveElectricHighSpeedZeroED::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_high_speed_zero_ed"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricICE1>> LOCOMOTIVE_ELECTRIC_ICE_1 = ENTITIES.register("locomotive_electric_ice_1",
        () -> EntityType.Builder.of(LocomotiveElectricICE1::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_ice_1"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricMinetrain>> LOCOMOTIVE_ELECTRIC_MINETRAIN = ENTITIES.register("locomotive_electric_minetrain",
        () -> EntityType.Builder.of(LocomotiveElectricMinetrain::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_minetrain"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricTramNY>> LOCOMOTIVE_ELECTRIC_TRAM_NY = ENTITIES.register("locomotive_electric_tram_ny",
        () -> EntityType.Builder.of(LocomotiveElectricTramNY::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_tram_ny"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricTramWood>> LOCOMOTIVE_ELECTRIC_TRAM_WOOD = ENTITIES.register("locomotive_electric_tram_wood",
        () -> EntityType.Builder.of(LocomotiveElectricTramWood::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_tram_wood"));

    public static final DeferredHolder<EntityType<?>, EntityType<LocomotiveElectricVL10>> LOCOMOTIVE_ELECTRIC_VL_10 = ENTITIES.register("locomotive_electric_vl_10",
        () -> EntityType.Builder.of(LocomotiveElectricVL10::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("locomotive_electric_vl_10"));

    public static final DeferredHolder<EntityType<?>, EntityType<Tender4000>> TENDER_4000 = ENTITIES.register("tender_4000",
        () -> EntityType.Builder.of(Tender4000::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_4000"));

    public static final DeferredHolder<EntityType<?>, EntityType<Tender4_4_0>> TENDER_4_4_0 = ENTITIES.register("tender_4_4_0",
        () -> EntityType.Builder.of(Tender4_4_0::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_4_4_0"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderA4>> TENDER_A_4 = ENTITIES.register("tender_a_4",
        () -> EntityType.Builder.of(TenderA4::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_a_4"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderAdler>> TENDER_ADLER = ENTITIES.register("tender_adler",
        () -> EntityType.Builder.of(TenderAdler::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_adler"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderBR01_DB>> TENDER_BR_01_DB = ENTITIES.register("tender_br_01_db",
        () -> EntityType.Builder.of(TenderBR01_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_br_01_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderBerk1225>> TENDER_BERK_1225 = ENTITIES.register("tender_berk_1225",
        () -> EntityType.Builder.of(TenderBerk1225::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_berk_1225"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderC62Class>> TENDER_C_62_CLASS = ENTITIES.register("tender_c_62_class",
        () -> EntityType.Builder.of(TenderC62Class::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_c_62_class"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderCoranationClass>> TENDER_CORANATION_CLASS = ENTITIES.register("tender_coranation_class",
        () -> EntityType.Builder.of(TenderCoranationClass::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_coranation_class"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderD51>> TENDER_D_51 = ENTITIES.register("tender_d_51",
        () -> EntityType.Builder.of(TenderD51::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_d_51"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderEr_Ussr>> TENDER_ER_USSR = ENTITIES.register("tender_er_ussr",
        () -> EntityType.Builder.of(TenderEr_Ussr::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_er_ussr"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderFowler4F>> TENDER_FOWLER_4_F = ENTITIES.register("tender_fowler_4_f",
        () -> EntityType.Builder.of(TenderFowler4F::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_fowler_4_f"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderGS4>> TENDER_GS_4 = ENTITIES.register("tender_gs_4",
        () -> EntityType.Builder.of(TenderGS4::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_gs_4"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderHeavy>> TENDER_HEAVY = ENTITIES.register("tender_heavy",
        () -> EntityType.Builder.of(TenderHeavy::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_heavy"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderMILW>> TENDER_MILW = ENTITIES.register("tender_milw",
        () -> EntityType.Builder.of(TenderMILW::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_milw"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderSmall>> TENDER_SMALL = ENTITIES.register("tender_small",
        () -> EntityType.Builder.of(TenderSmall::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_small"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderC41>> TENDER_C_41 = ENTITIES.register("tender_c_41",
        () -> EntityType.Builder.of(TenderC41::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_c_41"));

    public static final DeferredHolder<EntityType<?>, EntityType<TenderSouthern1102>> TENDER_SOUTHERN_1102 = ENTITIES.register("tender_southern_1102",
        () -> EntityType.Builder.of(TenderSouthern1102::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tender_southern_1102"));
}
