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
import traincraft.entity.passenger.Passenger2class_DB;
import traincraft.entity.passenger.Passenger1class_DB;
import traincraft.entity.passenger.TramNY;
import traincraft.entity.passenger.RheingoldPanorama;
import traincraft.entity.passenger.RheingoldDining2;
import traincraft.entity.passenger.RheingoldDining1;
import traincraft.entity.passenger.Rheingold;
import traincraft.entity.passenger.MILWTail;
import traincraft.entity.passenger.MILW;
import traincraft.entity.passenger.ICE_Restaurant;
import traincraft.entity.passenger.ICE_2class;
import traincraft.entity.passenger.ICE_1class;
import traincraft.entity.passenger.HighSpeedCarZeroED;
import traincraft.entity.passenger.GS4_Tail;
import traincraft.entity.passenger.GS4_Observatory;
import traincraft.entity.passenger.GS4;
import traincraft.entity.passenger.DenverRioGrandeCombo;
import traincraft.entity.passenger.DenverRioGrande;
import traincraft.entity.passenger.DBOriental;
import traincraft.entity.passenger.Car1;
import traincraft.entity.passenger.Bamboo;
import traincraft.entity.passenger.Adler;
import traincraft.entity.passenger.Passenger7;
import traincraft.entity.passenger.Passenger5;
import traincraft.entity.cart.Work;
import traincraft.entity.cart.TracksBuilder;
import traincraft.entity.cart.StockCarDRWG;
import traincraft.entity.cart.Stock;
import traincraft.entity.cart.PropagandaUSSR;
import traincraft.entity.cart.PropagandaUS;
import traincraft.entity.cart.PropagandaJapan;
import traincraft.entity.cart.PropagandaBritain;
import traincraft.entity.cart.MailWagen_DB;
import traincraft.entity.cart.JukeBox;
import traincraft.entity.cart.GWRBrake;
import traincraft.entity.cart.FlatCartUS;
import traincraft.entity.cart.FlatCartSU;
import traincraft.entity.cart.Flat;
import traincraft.entity.cart.FlatCar_DB;
import traincraft.entity.cart.CabooseWork;
import traincraft.entity.cart.CabooseLoggingPRR;
import traincraft.entity.cart.CabooseLogging;
import traincraft.entity.cart.Caboose3;
import traincraft.entity.cart.Caboose;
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

    public static final DeferredHolder<EntityType<?>, EntityType<FreightBoxCartPRR>> FREIGHT_BOX_CART_PRR = ENTITIES.register("freight_box_cart_prr",
        () -> EntityType.Builder.of(FreightBoxCartPRR::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_box_cart_prr"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightBoxCartUS>> FREIGHT_BOX_CART_US = ENTITIES.register("freight_box_cart_us",
        () -> EntityType.Builder.of(FreightBoxCartUS::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_box_cart_us"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightBulkheadFlatCart>> FREIGHT_BULKHEAD_FLAT_CART = ENTITIES.register("freight_bulkhead_flat_cart",
        () -> EntityType.Builder.of(FreightBulkheadFlatCart::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_bulkhead_flat_cart"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightFlatCarLogs_DB>> FREIGHT_FLAT_CAR_LOGS_DB = ENTITIES.register("freight_flat_car_logs_db",
        () -> EntityType.Builder.of(FreightFlatCarLogs_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_flat_car_logs_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightFlatCarRails_DB>> FREIGHT_FLAT_CAR_RAILS_DB = ENTITIES.register("freight_flat_car_rails_db",
        () -> EntityType.Builder.of(FreightFlatCarRails_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_flat_car_rails_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightFlatCartWoodUS>> FREIGHT_FLAT_CART_WOOD_US = ENTITIES.register("freight_flat_cart_wood_us",
        () -> EntityType.Builder.of(FreightFlatCartWoodUS::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_flat_cart_wood_us"));

    public static final DeferredHolder<EntityType<?>, EntityType<Freight100TonHopper>> FREIGHT_100_TON_HOPPER = ENTITIES.register("freight_100_ton_hopper",
        () -> EntityType.Builder.of(Freight100TonHopper::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_100_ton_hopper"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightASTFAutorack>> FREIGHT_ASTF_AUTORACK = ENTITIES.register("freight_astf_autorack",
        () -> EntityType.Builder.of(FreightASTFAutorack::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_astf_autorack"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightBaggageMILW>> FREIGHT_BAGGAGE_MILW = ENTITIES.register("freight_baggage_milw",
        () -> EntityType.Builder.of(FreightBaggageMILW::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_baggage_milw"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightBamboo>> FREIGHT_BAMBOO = ENTITIES.register("freight_bamboo",
        () -> EntityType.Builder.of(FreightBamboo::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_bamboo"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightCart2>> FREIGHT_CART_2 = ENTITIES.register("freight_cart_2",
        () -> EntityType.Builder.of(FreightCart2::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_cart_2"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightCartL>> FREIGHT_CART_L = ENTITIES.register("freight_cart_l",
        () -> EntityType.Builder.of(FreightCartL::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_cart_l"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightCartSmall>> FREIGHT_CART_SMALL = ENTITIES.register("freight_cart_small",
        () -> EntityType.Builder.of(FreightCartSmall::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_cart_small"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightCartUS>> FREIGHT_CART_US = ENTITIES.register("freight_cart_us",
        () -> EntityType.Builder.of(FreightCartUS::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_cart_us"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightCenterbeam_Empty>> FREIGHT_CENTERBEAM_EMPTY = ENTITIES.register("freight_centerbeam_empty",
        () -> EntityType.Builder.of(FreightCenterbeam_Empty::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_centerbeam_empty"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightCenterbeam_Wood_1>> FREIGHT_CENTERBEAM_WOOD_1 = ENTITIES.register("freight_centerbeam_wood_1",
        () -> EntityType.Builder.of(FreightCenterbeam_Wood_1::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_centerbeam_wood_1"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightCenterbeam_Wood_2>> FREIGHT_CENTERBEAM_WOOD_2 = ENTITIES.register("freight_centerbeam_wood_2",
        () -> EntityType.Builder.of(FreightCenterbeam_Wood_2::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_centerbeam_wood_2"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightClosed>> FREIGHT_CLOSED = ENTITIES.register("freight_closed",
        () -> EntityType.Builder.of(FreightClosed::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_closed"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightDenverRioGrande>> FREIGHT_DENVER_RIO_GRANDE = ENTITIES.register("freight_denver_rio_grande",
        () -> EntityType.Builder.of(FreightDenverRioGrande::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_denver_rio_grande"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightDepressedFlatbed>> FREIGHT_DEPRESSED_FLATBED = ENTITIES.register("freight_depressed_flatbed",
        () -> EntityType.Builder.of(FreightDepressedFlatbed::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_depressed_flatbed"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightGS4_Baggage>> FREIGHT_GS_4_BAGGAGE = ENTITIES.register("freight_gs_4_baggage",
        () -> EntityType.Builder.of(FreightGS4_Baggage::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_gs_4_baggage"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightGTNG>> FREIGHT_GTNG = ENTITIES.register("freight_gtng",
        () -> EntityType.Builder.of(FreightGTNG::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_gtng"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightGermanPost>> FREIGHT_GERMAN_POST = ENTITIES.register("freight_german_post",
        () -> EntityType.Builder.of(FreightGermanPost::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_german_post"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightGondola_DB>> FREIGHT_GONDOLA_DB = ENTITIES.register("freight_gondola_db",
        () -> EntityType.Builder.of(FreightGondola_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_gondola_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightGrain>> FREIGHT_GRAIN = ENTITIES.register("freight_grain",
        () -> EntityType.Builder.of(FreightGrain::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_grain"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightHeavyweight>> FREIGHT_HEAVYWEIGHT = ENTITIES.register("freight_heavyweight",
        () -> EntityType.Builder.of(FreightHeavyweight::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_heavyweight"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightHeavyweightBaggage>> FREIGHT_HEAVYWEIGHT_BAGGAGE = ENTITIES.register("freight_heavyweight_baggage",
        () -> EntityType.Builder.of(FreightHeavyweightBaggage::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_heavyweight_baggage"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightHopperUS>> FREIGHT_HOPPER_US = ENTITIES.register("freight_hopper_us",
        () -> EntityType.Builder.of(FreightHopperUS::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_hopper_us"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightIceWagon>> FREIGHT_ICE_WAGON = ENTITIES.register("freight_ice_wagon",
        () -> EntityType.Builder.of(FreightIceWagon::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_ice_wagon"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightKClassRailBox>> FREIGHT_K_CLASS_RAIL_BOX = ENTITIES.register("freight_k_class_rail_box",
        () -> EntityType.Builder.of(FreightKClassRailBox::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_k_class_rail_box"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightLongCoveredHopper>> FREIGHT_LONG_COVERED_HOPPER = ENTITIES.register("freight_long_covered_hopper",
        () -> EntityType.Builder.of(FreightLongCoveredHopper::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_long_covered_hopper"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightMinetrain>> FREIGHT_MINETRAIN = ENTITIES.register("freight_minetrain",
        () -> EntityType.Builder.of(FreightMinetrain::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_minetrain"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightOpen2>> FREIGHT_OPEN_2 = ENTITIES.register("freight_open_2",
        () -> EntityType.Builder.of(FreightOpen2::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_open_2"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightOpenWagon>> FREIGHT_OPEN_WAGON = ENTITIES.register("freight_open_wagon",
        () -> EntityType.Builder.of(FreightOpenWagon::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_open_wagon"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightShortCoveredHopper>> FREIGHT_SHORT_COVERED_HOPPER = ENTITIES.register("freight_short_covered_hopper",
        () -> EntityType.Builder.of(FreightShortCoveredHopper::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_short_covered_hopper"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightSlateWagon>> FREIGHT_SLATE_WAGON = ENTITIES.register("freight_slate_wagon",
        () -> EntityType.Builder.of(FreightSlateWagon::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_slate_wagon"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightTrailer>> FREIGHT_TRAILER = ENTITIES.register("freight_trailer",
        () -> EntityType.Builder.of(FreightTrailer::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_trailer"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightWagenDB>> FREIGHT_WAGEN_DB = ENTITIES.register("freight_wagen_db",
        () -> EntityType.Builder.of(FreightWagenDB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_wagen_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightWellcar>> FREIGHT_WELLCAR = ENTITIES.register("freight_wellcar",
        () -> EntityType.Builder.of(FreightWellcar::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_wellcar"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightWood>> FREIGHT_WOOD = ENTITIES.register("freight_wood",
        () -> EntityType.Builder.of(FreightWood::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_wood"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreightWood2>> FREIGHT_WOOD_2 = ENTITIES.register("freight_wood_2",
        () -> EntityType.Builder.of(FreightWood2::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("freight_wood_2"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankDD35>> TANK_DD_35 = ENTITIES.register("tank_dd_35",
        () -> EntityType.Builder.of(TankDD35::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_dd_35"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankEMDF3>> TANK_EMDF_3 = ENTITIES.register("tank_emdf_3",
        () -> EntityType.Builder.of(TankEMDF3::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_emdf_3"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankEMDF7>> TANK_EMDF_7 = ENTITIES.register("tank_emdf_7",
        () -> EntityType.Builder.of(TankEMDF7::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_emdf_7"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankLava>> TANK_LAVA = ENTITIES.register("tank_lava",
        () -> EntityType.Builder.of(TankLava::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_lava"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankWagon>> TANK_WAGON = ENTITIES.register("tank_wagon",
        () -> EntityType.Builder.of(TankWagon::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_wagon"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankWagon2>> TANK_WAGON_2 = ENTITIES.register("tank_wagon_2",
        () -> EntityType.Builder.of(TankWagon2::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_wagon_2"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankWagonThreeDome>> TANK_WAGON_THREE_DOME = ENTITIES.register("tank_wagon_three_dome",
        () -> EntityType.Builder.of(TankWagonThreeDome::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_wagon_three_dome"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankWagonUS>> TANK_WAGON_US = ENTITIES.register("tank_wagon_us",
        () -> EntityType.Builder.of(TankWagonUS::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_wagon_us"));

    public static final DeferredHolder<EntityType<?>, EntityType<TankWagon_DB>> TANK_WAGON_DB = ENTITIES.register("tank_wagon_db",
        () -> EntityType.Builder.of(TankWagon_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("tank_wagon_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<Caboose>> CART_CABOOSE = ENTITIES.register("cart_caboose",
        () -> EntityType.Builder.of(Caboose::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_caboose"));

    public static final DeferredHolder<EntityType<?>, EntityType<Caboose3>> CART_CABOOSE_3 = ENTITIES.register("cart_caboose_3",
        () -> EntityType.Builder.of(Caboose3::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_caboose_3"));

    public static final DeferredHolder<EntityType<?>, EntityType<CabooseLogging>> CART_CABOOSE_LOGGING = ENTITIES.register("cart_caboose_logging",
        () -> EntityType.Builder.of(CabooseLogging::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_caboose_logging"));

    public static final DeferredHolder<EntityType<?>, EntityType<CabooseLoggingPRR>> CART_CABOOSE_LOGGING_PRR = ENTITIES.register("cart_caboose_logging_prr",
        () -> EntityType.Builder.of(CabooseLoggingPRR::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_caboose_logging_prr"));

    public static final DeferredHolder<EntityType<?>, EntityType<CabooseWork>> CART_CABOOSE_WORK = ENTITIES.register("cart_caboose_work",
        () -> EntityType.Builder.of(CabooseWork::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_caboose_work"));

    public static final DeferredHolder<EntityType<?>, EntityType<FlatCar_DB>> CART_FLAT_CAR_DB = ENTITIES.register("cart_flat_car_db",
        () -> EntityType.Builder.of(FlatCar_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_flat_car_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<Flat>> CART_FLAT = ENTITIES.register("cart_flat",
        () -> EntityType.Builder.of(Flat::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_flat"));

    public static final DeferredHolder<EntityType<?>, EntityType<FlatCartSU>> CART_FLAT_CART_SU = ENTITIES.register("cart_flat_cart_su",
        () -> EntityType.Builder.of(FlatCartSU::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_flat_cart_su"));

    public static final DeferredHolder<EntityType<?>, EntityType<FlatCartUS>> CART_FLAT_CART_US = ENTITIES.register("cart_flat_cart_us",
        () -> EntityType.Builder.of(FlatCartUS::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_flat_cart_us"));

    public static final DeferredHolder<EntityType<?>, EntityType<GWRBrake>> CART_GWR_BRAKE = ENTITIES.register("cart_gwr_brake",
        () -> EntityType.Builder.of(GWRBrake::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_gwr_brake"));

    public static final DeferredHolder<EntityType<?>, EntityType<JukeBox>> CART_JUKE_BOX = ENTITIES.register("cart_juke_box",
        () -> EntityType.Builder.of(JukeBox::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_juke_box"));

    public static final DeferredHolder<EntityType<?>, EntityType<MailWagen_DB>> CART_MAIL_WAGEN_DB = ENTITIES.register("cart_mail_wagen_db",
        () -> EntityType.Builder.of(MailWagen_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_mail_wagen_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<PropagandaBritain>> CART_PROPAGANDA_BRITAIN = ENTITIES.register("cart_propaganda_britain",
        () -> EntityType.Builder.of(PropagandaBritain::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_propaganda_britain"));

    public static final DeferredHolder<EntityType<?>, EntityType<PropagandaJapan>> CART_PROPAGANDA_JAPAN = ENTITIES.register("cart_propaganda_japan",
        () -> EntityType.Builder.of(PropagandaJapan::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_propaganda_japan"));

    public static final DeferredHolder<EntityType<?>, EntityType<PropagandaUS>> CART_PROPAGANDA_US = ENTITIES.register("cart_propaganda_us",
        () -> EntityType.Builder.of(PropagandaUS::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_propaganda_us"));

    public static final DeferredHolder<EntityType<?>, EntityType<PropagandaUSSR>> CART_PROPAGANDA_USSR = ENTITIES.register("cart_propaganda_ussr",
        () -> EntityType.Builder.of(PropagandaUSSR::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_propaganda_ussr"));

    public static final DeferredHolder<EntityType<?>, EntityType<Stock>> CART_STOCK = ENTITIES.register("cart_stock",
        () -> EntityType.Builder.of(Stock::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_stock"));

    public static final DeferredHolder<EntityType<?>, EntityType<StockCarDRWG>> CART_STOCK_CAR_DRWG = ENTITIES.register("cart_stock_car_drwg",
        () -> EntityType.Builder.of(StockCarDRWG::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_stock_car_drwg"));

    public static final DeferredHolder<EntityType<?>, EntityType<TracksBuilder>> CART_TRACKS_BUILDER = ENTITIES.register("cart_tracks_builder",
        () -> EntityType.Builder.of(TracksBuilder::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_tracks_builder"));

    public static final DeferredHolder<EntityType<?>, EntityType<Work>> CART_WORK = ENTITIES.register("cart_work",
        () -> EntityType.Builder.of(Work::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("cart_work"));

    public static final DeferredHolder<EntityType<?>, EntityType<Passenger5>> PASSENGER_5 = ENTITIES.register("passenger_5",
        () -> EntityType.Builder.of(Passenger5::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_5"));

    public static final DeferredHolder<EntityType<?>, EntityType<Passenger7>> PASSENGER_7 = ENTITIES.register("passenger_7",
        () -> EntityType.Builder.of(Passenger7::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_7"));

    public static final DeferredHolder<EntityType<?>, EntityType<Adler>> PASSENGER_ADLER = ENTITIES.register("passenger_adler",
        () -> EntityType.Builder.of(Adler::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_adler"));

    public static final DeferredHolder<EntityType<?>, EntityType<Bamboo>> PASSENGER_BAMBOO = ENTITIES.register("passenger_bamboo",
        () -> EntityType.Builder.of(Bamboo::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_bamboo"));

    public static final DeferredHolder<EntityType<?>, EntityType<Car1>> PASSENGER_CAR_1 = ENTITIES.register("passenger_car_1",
        () -> EntityType.Builder.of(Car1::new, MobCategory.MISC)
            .sized(0.98f, 0.98f)
            .clientTrackingRange(10)
            .build("passenger_car_1"));

    public static final DeferredHolder<EntityType<?>, EntityType<DBOriental>> PASSENGER_DB_ORIENTAL = ENTITIES.register("passenger_db_oriental",
        () -> EntityType.Builder.of(DBOriental::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_db_oriental"));

    public static final DeferredHolder<EntityType<?>, EntityType<DenverRioGrande>> PASSENGER_DENVER_RIO_GRANDE = ENTITIES.register("passenger_denver_rio_grande",
        () -> EntityType.Builder.of(DenverRioGrande::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_denver_rio_grande"));

    public static final DeferredHolder<EntityType<?>, EntityType<DenverRioGrandeCombo>> PASSENGER_DENVER_RIO_GRANDE_COMBO = ENTITIES.register("passenger_denver_rio_grande_combo",
        () -> EntityType.Builder.of(DenverRioGrandeCombo::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_denver_rio_grande_combo"));

    public static final DeferredHolder<EntityType<?>, EntityType<GS4>> PASSENGER_GS_4 = ENTITIES.register("passenger_gs_4",
        () -> EntityType.Builder.of(GS4::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_gs_4"));

    public static final DeferredHolder<EntityType<?>, EntityType<GS4_Observatory>> PASSENGER_GS_4_OBSERVATORY = ENTITIES.register("passenger_gs_4_observatory",
        () -> EntityType.Builder.of(GS4_Observatory::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_gs_4_observatory"));

    public static final DeferredHolder<EntityType<?>, EntityType<GS4_Tail>> PASSENGER_GS_4_TAIL = ENTITIES.register("passenger_gs_4_tail",
        () -> EntityType.Builder.of(GS4_Tail::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_gs_4_tail"));

    public static final DeferredHolder<EntityType<?>, EntityType<HighSpeedCarZeroED>> PASSENGER_HIGH_SPEED_CAR_ZERO_ED = ENTITIES.register("passenger_high_speed_car_zero_ed",
        () -> EntityType.Builder.of(HighSpeedCarZeroED::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_high_speed_car_zero_ed"));

    public static final DeferredHolder<EntityType<?>, EntityType<ICE_1class>> PASSENGER_ICE_1_CLASS = ENTITIES.register("passenger_ice_1_class",
        () -> EntityType.Builder.of(ICE_1class::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_ice_1_class"));

    public static final DeferredHolder<EntityType<?>, EntityType<ICE_2class>> PASSENGER_ICE_2_CLASS = ENTITIES.register("passenger_ice_2_class",
        () -> EntityType.Builder.of(ICE_2class::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_ice_2_class"));

    public static final DeferredHolder<EntityType<?>, EntityType<ICE_Restaurant>> PASSENGER_ICE_RESTAURANT = ENTITIES.register("passenger_ice_restaurant",
        () -> EntityType.Builder.of(ICE_Restaurant::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_ice_restaurant"));

    public static final DeferredHolder<EntityType<?>, EntityType<MILW>> PASSENGER_MILW = ENTITIES.register("passenger_milw",
        () -> EntityType.Builder.of(MILW::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_milw"));

    public static final DeferredHolder<EntityType<?>, EntityType<MILWTail>> PASSENGER_MILW_TAIL = ENTITIES.register("passenger_milw_tail",
        () -> EntityType.Builder.of(MILWTail::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_milw_tail"));

    public static final DeferredHolder<EntityType<?>, EntityType<Rheingold>> PASSENGER_RHEINGOLD = ENTITIES.register("passenger_rheingold",
        () -> EntityType.Builder.of(Rheingold::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_rheingold"));

    public static final DeferredHolder<EntityType<?>, EntityType<RheingoldDining1>> PASSENGER_RHEINGOLD_DINING_1 = ENTITIES.register("passenger_rheingold_dining_1",
        () -> EntityType.Builder.of(RheingoldDining1::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_rheingold_dining_1"));

    public static final DeferredHolder<EntityType<?>, EntityType<RheingoldDining2>> PASSENGER_RHEINGOLD_DINING_2 = ENTITIES.register("passenger_rheingold_dining_2",
        () -> EntityType.Builder.of(RheingoldDining2::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_rheingold_dining_2"));

    public static final DeferredHolder<EntityType<?>, EntityType<RheingoldPanorama>> PASSENGER_RHEINGOLD_PANORAMA = ENTITIES.register("passenger_rheingold_panorama",
        () -> EntityType.Builder.of(RheingoldPanorama::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_rheingold_panorama"));

    public static final DeferredHolder<EntityType<?>, EntityType<TramNY>> PASSENGER_TRAM_NY = ENTITIES.register("passenger_tram_ny",
        () -> EntityType.Builder.of(TramNY::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_tram_ny"));

    public static final DeferredHolder<EntityType<?>, EntityType<Passenger1class_DB>> PASSENGER_1_CLASS_DB = ENTITIES.register("passenger_1_class_db",
        () -> EntityType.Builder.of(Passenger1class_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_1_class_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<Passenger2class_DB>> PASSENGER_2_CLASS_DB = ENTITIES.register("passenger_2_class_db",
        () -> EntityType.Builder.of(Passenger2class_DB::new, MobCategory.MISC)
            .sized(1.1f, 2.1f)
            .clientTrackingRange(10)
            .build("passenger_2_class_db"));

    public static final DeferredHolder<EntityType<?>, EntityType<traincraft.entity.zeppelin.EntityZeppelinOneBalloon>> ZEPPELIN_ONE_BALLOON = ENTITIES.register("zeppelin_one_balloon",
        () -> EntityType.Builder.of(traincraft.entity.zeppelin.EntityZeppelinOneBalloon::new, MobCategory.MISC)
            .sized(3.4f, 0.8f)
            .clientTrackingRange(10)
            .build("zeppelin_one_balloon"));

    public static final DeferredHolder<EntityType<?>, EntityType<traincraft.entity.zeppelin.EntityZeppelinTwoBalloons>> ZEPPELIN_TWO_BALLOONS = ENTITIES.register("zeppelin_two_balloons",
        () -> EntityType.Builder.of(traincraft.entity.zeppelin.EntityZeppelinTwoBalloons::new, MobCategory.MISC)
            .sized(2.0f, 0.8f)
            .clientTrackingRange(10)
            .build("zeppelin_two_balloons"));

    public static final DeferredHolder<EntityType<?>, EntityType<traincraft.entity.digger.EntityRotativeDigger>> ROTATIVE_DIGGER = ENTITIES.register("rotative_digger",
        () -> EntityType.Builder.of(traincraft.entity.digger.EntityRotativeDigger::new, MobCategory.MISC)
            .sized(2.0f, 2.0f)
            .clientTrackingRange(10)
            .build("rotative_digger"));
}
