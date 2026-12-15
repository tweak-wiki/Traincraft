# Traincraft 5.0.0 stock inventory

Source of truth: 1.7.10 original (`EternalBlueFlame/Traincraft-5`, branch `TC4.5-1.7.10`).
Entity = one ridable stock entry. Model = `models/<Model>.java` here. Skins = `registerSkins()` textures.

## Counts: 187 stock entities, 225 model files

- AbstractWorkCart: 8
- AbstractZeppelin: 2
- DieselTrain: 20
- ElectricTrain: 13
- EntityRollingStock: 37
- Freight: 42
- LiquidTank: 9
- SteamTrain: 39
- Tender: 17

### Model coverage: 187/187 stock have geometry here

### Texture coverage: 183/187 stock fully textured (skins + bogie skins)
- EntityLocoSteam4_4_0: 1/7 missing (4-4-0-loco_purple.png)
- EntityLocoSteamAlice0_4_0: 1/1 missing (0-4-0-loco-alice.png)
- EntityLocoSteamGLYN042T: 1/1 missing (0-4-2-loco-glyn.png)
- EntityTender4_4_0: 1/7 missing (4-4-0-loco_tender_purple.png)

### Cut from stock (7, not ridable rolling stock)
- EntityAIFearHorn (EntityAIBase)
- EntityBogie (EntityMinecart)
- EntityLasersLines (Entity)
- EntityRollingStock (AbstractTrains)
- EntityRotativeDigger (Entity)
- EntityRotativeWheel (Entity)
- EntitySeat (Entity)

## Full table

| Entity | Type | Model | Skins | Textures here |
|:---|:---|:---|:---:|:---:|
| EntityBUnitDD35 | LiquidTank | ModelDD35B | 2 | 2/2 |
| EntityBUnitEMDF3 | LiquidTank | ModelEMDF3B | 7 | 7/7 |
| EntityBUnitEMDF7 | LiquidTank | ModelEMDF7B | 7 | 7/7 |
| EntityBoxCartPRR | Freight | ModelPRRX31Wagon | 1 | 1/1 |
| EntityBoxCartUS | Freight | ModelBoxCartUS | 16 | 16/16 |
| EntityBulkheadFlatCart | Freight | ModelBulkheadFlat | 3 | 3/3 |
| EntityCaboose | EntityRollingStock | ModelCaboose | 1 | 1/1 |
| EntityCaboose3 | EntityRollingStock | ModelCaboose3 | 1 | 1/1 |
| EntityCabooseLogging | AbstractWorkCart | ModelCabooseLogging | 3 | 3/3 |
| EntityCabooseLoggingPRR | AbstractWorkCart | ModelPRRCaboose | 3 | 3/3 |
| EntityCabooseWorkCart | AbstractWorkCart | ModelWorkCaboose | 1 | 1/1 |
| EntityFlatCarLogs_DB | Freight | ModelFlatCarLogs_DB | 2 | 2/2 |
| EntityFlatCarRails_DB | Freight | ModelFlatCarRails_DB | 2 | 2/2 |
| EntityFlatCar_DB | EntityRollingStock | ModelFlatCar_DB | 2 | 2/2 |
| EntityFlatCart | EntityRollingStock | ModelFlatCar | 1 | 1/1 |
| EntityFlatCartSU | EntityRollingStock | ModelFlatCarSU | 1 | 1/1 |
| EntityFlatCartUS | EntityRollingStock | ModelFlatCarUS | 1 | 1/1 |
| EntityFlatCartWoodUS | Freight | ModelFlatCarWoodUS | 1 | 1/1 |
| EntityFreight100TonHopper | Freight | Model100TonHopper | 4 | 4/4 |
| EntityFreightASTFAutorack | Freight | ModelASTFAutorack | 1 | 1/1 |
| EntityFreightBaggageMILW | Freight | ModelMILWBaggage | 1 | 1/1 |
| EntityFreightBamboo | Freight | ModelBambooTrainCargo | 16 | 16/16 |
| EntityFreightCart | Freight | ModelFreightCart2 | 1 | 1/1 |
| EntityFreightCart2 | Freight | ModelFreightCart2 | 1 | 1/1 |
| EntityFreightCartL | Freight | ModelFreightCarL | 2 | 2/2 |
| EntityFreightCartSmall | Freight | ModelSmallFreightCart | 1 | 1/1 |
| EntityFreightCartUS | Freight | ModelFreightCartUS | 16 | 16/16 |
| EntityFreightCenterbeam_Empty | Freight | ModelFreightCenterBeam_Empty | 2 | 2/2 |
| EntityFreightCenterbeam_Wood_1 | Freight | ModelFreightCenterBeam_Wood_1 | 3 | 3/3 |
| EntityFreightCenterbeam_Wood_2 | Freight | ModelFreightCenterBeam_Wood_2 | 3 | 3/3 |
| EntityFreightClosed | Freight | ModelFreightClosed | 1 | 1/1 |
| EntityFreightDenverRioGrande | Freight | ModelDRGBaggage | 3 | 3/3 |
| EntityFreightDepressedFlatbed | Freight | ModelDepressedFlatbed | 4 | 4/4 |
| EntityFreightGS4_Baggage | Freight | ModelGS4Baggage | 11 | 11/11 |
| EntityFreightGTNG | Freight | ModelGTNG | 1 | 1/1 |
| EntityFreightGermanPost | Freight | ModelGermanPost | 3 | 3/3 |
| EntityFreightGondola_DB | Freight | ModelFreightGondola_DB | 2 | 2/2 |
| EntityFreightGrain | Freight | ModelGrain | 1 | 1/1 |
| EntityFreightHeavyweight | Freight | ModelHeavyweight | 1 | 1/1 |
| EntityFreightHeavyweightBaggage | Freight | ModelHeavyweightBaggage | 2 | 2/2 |
| EntityFreightHopperUS | Freight | ModelFreightHopper | 13 | 13/13 |
| EntityFreightIceWagon | Freight | ModelIceWagon | 1 | 1/1 |
| EntityFreightKClassRailBox | Freight | ModelKClassRailBox | 2 | 2/2 |
| EntityFreightLongCoveredHopper | Freight | ModelLongCoveredHopper | 7 | 7/7 |
| EntityFreightMinetrain | Freight | ModelMinetrain | 1 | 1/1 |
| EntityFreightOpen2 | Freight | ModelFreightOpen2 | 1 | 1/1 |
| EntityFreightOpenWagon | Freight | ModelOpenWagon | 1 | 1/1 |
| EntityFreightShortCoveredHopper | Freight | ModelShortCoveredHopper | 6 | 6/6 |
| EntityFreightSlateWagon | Freight | ModelSlateWagon | 1 | 1/1 |
| EntityFreightTrailer | Freight | ModelFreightTrailer | 12 | 12/12 |
| EntityFreightWagenDB | Freight | ModelFreightWagenDB | 4 | 4/4 |
| EntityFreightWellcar | Freight | ModelWellcar | 16 | 16/16 |
| EntityFreightWood | Freight | ModelWood | 1 | 1/1 |
| EntityFreightWood2 | Freight | ModelFreightWood | 1 | 1/1 |
| EntityGWRBrakeVan | AbstractWorkCart | ModelGWRBrakeVan | 1 | 1/1 |
| EntityJukeBoxCart | EntityRollingStock | ModelJukeBox | 1 | 1/1 |
| EntityLocoDiesel44TonSwitcher | DieselTrain | ModelLoco44TonSwitcher | 2 | 2/2 |
| EntityLocoDieselBamboo | DieselTrain | ModelBambooTrainEngine | 16 | 16/16 |
| EntityLocoDieselCD742 | DieselTrain | ModelGP40 | 5 | 5/5 |
| EntityLocoDieselChME3 | DieselTrain | ModelChME3 | 1 | 1/1 |
| EntityLocoDieselClass66 | DieselTrain | ModelEWSClass66 | 3 | 3/3 |
| EntityLocoDieselDD35A | DieselTrain | ModelDD35A | 2 | 2/2 |
| EntityLocoDieselDeltic | DieselTrain | ModelDeltic | 1 | 1/1 |
| EntityLocoDieselEMDF3 | DieselTrain | ModelEMDF3 | 7 | 7/7 |
| EntityLocoDieselEMDF7 | DieselTrain | ModelEMDF7 | 7 | 7/7 |
| EntityLocoDieselFOLM1 | DieselTrain | ModelFOL_M1 | 2 | 2/2 |
| EntityLocoDieselFOLM1B | DieselTrain | ModelFOLM1B | 2 | 2/2 |
| EntityLocoDieselGP7Red | DieselTrain | ModelGP7 | 17 | 17/17 |
| EntityLocoDieselIC4_DSB_MG | DieselTrain | ModelLocoDieselIC4_DSB_MG | 2 | 2/2 |
| EntityLocoDieselKof_DB | DieselTrain | ModelKof | 5 | 5/5 |
| EntityLocoDieselMILW_H1044 | DieselTrain | ModelMILW_H1044 | 8 | 8/8 |
| EntityLocoDieselSD40 | DieselTrain | ModelSD40 | 8 | 8/8 |
| EntityLocoDieselSD70 | DieselTrain | ModelSD70 | 7 | 7/7 |
| EntityLocoDieselShunter | DieselTrain | ModelShunter | 4 | 4/4 |
| EntityLocoDieselV60_DB | DieselTrain | ModelV60 | 4 | 4/4 |
| EntityLocoDieselWLs40 | DieselTrain | ModelWLs40 | 1 | 1/1 |
| EntityLocoElectricBP4 | ElectricTrain | ModelBP4 | 2 | 2/2 |
| EntityLocoElectricBR185 | ElectricTrain | BR185_EngineModel (1.12 branch) | 13 | 13/13 |
| EntityLocoElectricBR_E69 | ElectricTrain | ModelBR_E69 | 4 | 4/4 |
| EntityLocoElectricCD151 | ElectricTrain | ModelLocoCD151 | 9 | 9/9 |
| EntityLocoElectricClass85 | ElectricTrain | ModelClass85 | 2 | 2/2 |
| EntityLocoElectricE103 | ElectricTrain | ModelE103 | 2 | 2/2 |
| EntityLocoElectricE10_DB | ElectricTrain | ModelE10DB | 5 | 5/5 |
| EntityLocoElectricHighSpeedZeroED | ElectricTrain | ModelLocoHighSpeedZeroED | 1 | 1/1 |
| EntityLocoElectricICE1 | ElectricTrain | ModelICE1 | 2 | 2/2 |
| EntityLocoElectricMinetrain | ElectricTrain | ModelLocoMinetrain | 1 | 1/1 |
| EntityLocoElectricTramNY | ElectricTrain | ModelTramNY | 1 | 1/1 |
| EntityLocoElectricTramWood | ElectricTrain | ModelTram | 1 | 1/1 |
| EntityLocoElectricVL10 | ElectricTrain | ModelVL10 | 1 | 1/1 |
| EntityLocoSteam040VB | SteamTrain | ModelVB040 | 1 | 1/1 |
| EntityLocoSteam262T | SteamTrain | ModelT262 | 1 | 1/1 |
| EntityLocoSteam4_4_0 | SteamTrain | ModelLoco | 7 | 6/7 |
| EntityLocoSteamAdler | SteamTrain | ModelLocoSteamAdler | 1 | 1/1 |
| EntityLocoSteamAlcoSC4 | SteamTrain | ModelAlcoSC4 | 1 | 1/1 |
| EntityLocoSteamAlice0_4_0 | SteamTrain | ModelLocoAlice040 | 1 | 0/1 |
| EntityLocoSteamBR01_DB | SteamTrain | ModelLocoBR01_DB | 3 | 3/3 |
| EntityLocoSteamBR80_DB | SteamTrain | ModelLocoBR80_DB | 2 | 2/2 |
| EntityLocoSteamBerk1225 | SteamTrain | Model1225 | 1 | 1/1 |
| EntityLocoSteamBerk765 | SteamTrain | Model765 | 1 | 1/1 |
| EntityLocoSteamC41 | SteamTrain | ModelLocoC41 | 1 | 1/1 |
| EntityLocoSteamC41T | SteamTrain | ModelLocoC41T | 1 | 1/1 |
| EntityLocoSteamC41_080 | SteamTrain | ModelC41_080 | 1 | 1/1 |
| EntityLocoSteamC62Class | SteamTrain | ModelC62Locomotive | 2 | 2/2 |
| EntityLocoSteamCherepanov | SteamTrain | ModelLocoCherepanov | 1 | 1/1 |
| EntityLocoSteamClimax | SteamTrain | ModelLocoClimax | 1 | 1/1 |
| EntityLocoSteamCoranationClass | SteamTrain | ModelCoranationClass | 1 | 1/1 |
| EntityLocoSteamD51 | SteamTrain | ModelD51ShortStreamlining | 2 | 2/2 |
| EntityLocoSteamD51Long | SteamTrain | ModelD51LongStreamlining | 2 | 2/2 |
| EntityLocoSteamEr_Ussr | SteamTrain | ModelLocoEr_Ussr | 1 | 1/1 |
| EntityLocoSteamForneyRed | SteamTrain | ModelLocoForney | 6 | 6/6 |
| EntityLocoSteamFowler | SteamTrain | ModelFowler | 1 | 1/1 |
| EntityLocoSteamGLYN042T | SteamTrain | Model042TGLYN | 1 | 0/1 |
| EntityLocoSteamGS4 | SteamTrain | ModelGS4Loco | 2 | 2/2 |
| EntityLocoSteamHallClass | SteamTrain | ModelHallClass | 3 | 3/3 |
| EntityLocoSteamHeavy | SteamTrain | ModelHeavySteamLoco | 2 | 2/2 |
| EntityLocoSteamKingClass | SteamTrain | ModelKingClass | 3 | 3/3 |
| EntityLocoSteamLSSP7 | SteamTrain | ModelLSSP7 | 1 | 1/1 |
| EntityLocoSteamMILWClassA | SteamTrain | ModelMILWClassA | 1 | 1/1 |
| EntityLocoSteamMallardA4 | SteamTrain | ModelA4Locomotive | 5 | 5/5 |
| EntityLocoSteamMogulBlue | SteamTrain | ModelLocoMogul | 6 | 6/6 |
| EntityLocoSteamPannier | SteamTrain | ModelLocoPannier | 1 | 1/1 |
| EntityLocoSteamShay | SteamTrain | ModelLocoSteamShay | 1 | 1/1 |
| EntityLocoSteamSmall | SteamTrain | ModelLoco3 | 5 | 5/5 |
| EntityLocoSteamSnowPlow | SteamTrain | ModelSnowPlow | 1 | 1/1 |
| EntityLocoSteamSouthern1102 | SteamTrain | ModelSouthern1102 | 1 | 1/1 |
| EntityLocoSteamUSATCUK | SteamTrain | ModelUSATCUK | 1 | 1/1 |
| EntityLocoSteamUSATCUS | SteamTrain | ModelUSATCUS | 1 | 1/1 |
| EntityLocoSteamVBShay | SteamTrain | ModelVBShay | 1 | 1/1 |
| EntityMailWagen_DB | AbstractWorkCart | ModelMailWagen | 1 | 1/1 |
| EntityPassenger2 | EntityRollingStock | ModelPassenger2 | 1 | 1/1 |
| EntityPassenger5 | EntityRollingStock | ModelPassenger5 | 2 | 2/2 |
| EntityPassenger7 | EntityRollingStock | ModelPassenger7 | 1 | 1/1 |
| EntityPassengerAdler | EntityRollingStock | ModelPassengerAdler | 1 | 1/1 |
| EntityPassengerBamboo | EntityRollingStock | ModelBambooTrainPassenger | 16 | 16/16 |
| EntityPassengerCar1 | EntityRollingStock | ModelPassenger6 | 18 | 18/18 |
| EntityPassengerDBOriental | EntityRollingStock | ModelPassenger_DB_oriental | 6 | 6/6 |
| EntityPassengerDenverRioGrande | EntityRollingStock | ModelDRGPassenger | 3 | 3/3 |
| EntityPassengerDenverRioGrandeCombo | EntityRollingStock | ModelDRGCombo | 3 | 3/3 |
| EntityPassengerGS4 | EntityRollingStock | ModelGS4Passenger | 13 | 13/13 |
| EntityPassengerGS4_Observatory | EntityRollingStock | ModelGS4Tavern | 11 | 11/11 |
| EntityPassengerGS4_Tail | EntityRollingStock | ModelGS4Tail | 11 | 11/11 |
| EntityPassengerHighSpeedCarZeroED | EntityRollingStock | ModelPassengerHighSpeedCarZeroED | 1 | 1/1 |
| EntityPassengerICE_1class | EntityRollingStock | ModelICE1Passenger | 2 | 2/2 |
| EntityPassengerICE_2class | EntityRollingStock | ModelICE1Passenger | 2 | 2/2 |
| EntityPassengerICE_Restaurant | EntityRollingStock | ModelICE1Restaurant | 2 | 2/2 |
| EntityPassengerMILW | EntityRollingStock | ModelMILWPassenger | 1 | 1/1 |
| EntityPassengerMILWTail | EntityRollingStock | ModelMILWTail | 1 | 1/1 |
| EntityPassengerRheingold | EntityRollingStock | ModelRheingoldPassenger | 7 | 7/7 |
| EntityPassengerRheingoldDining1 | AbstractWorkCart | ModelRheingoldPassenger_Dining1 | 6 | 6/6 |
| EntityPassengerRheingoldDining2 | AbstractWorkCart | ModelRheingoldPassenger_Dining2 | 6 | 6/6 |
| EntityPassengerRheingoldPanorama | EntityRollingStock | ModelRheingoldPassenger_Panorama | 2 | 2/2 |
| EntityPassengerTramNY | EntityRollingStock | ModelTramNY | 1 | 1/1 |
| EntityPassenger_1class_DB | EntityRollingStock | ModelPassenger_1class_DB | 1 | 1/1 |
| EntityPassenger_2class_DB | EntityRollingStock | ModelPassenger_2class_DB | 2 | 2/2 |
| EntityPropagandaBritain | EntityRollingStock | ModelPropagandaCar | 3 | 3/3 |
| EntityPropagandaJapan | EntityRollingStock | ModelPropagandaCar | 3 | 3/3 |
| EntityPropagandaUS | EntityRollingStock | ModelPropagandaCar | 3 | 3/3 |
| EntityPropagandaUSSR | EntityRollingStock | ModelPropagandaCar | 3 | 3/3 |
| EntityStockCar | EntityRollingStock | ModelStockCar | 4 | 4/4 |
| EntityStockCarDRWG | EntityRollingStock | ModelDRWGStockCar | 1 | 1/1 |
| EntityTankLava | LiquidTank | ModelWatertransp | 2 | 2/2 |
| EntityTankWagon | LiquidTank | ModelTankWagon | 1 | 1/1 |
| EntityTankWagon2 | LiquidTank | ModelTankWagon2 | 1 | 1/1 |
| EntityTankWagonThreeDome | LiquidTank | ModelTankWagonThreeDome | 2 | 2/2 |
| EntityTankWagonUS | LiquidTank | ModelTankWagonUS | 10 | 10/10 |
| EntityTankWagon_DB | LiquidTank | ModelTankWagon_DB | 2 | 2/2 |
| EntityTender4000 | Tender | Model4000GallonTender | 4 | 4/4 |
| EntityTender4_4_0 | Tender | ModelNormalSteamTender | 7 | 6/7 |
| EntityTenderA4 | Tender | ModelTenderA4 | 5 | 5/5 |
| EntityTenderAdler | Tender | ModelTenderAdler | 1 | 1/1 |
| EntityTenderBR01_DB | Tender | ModelTenderBR01_DB | 1 | 1/1 |
| EntityTenderBerk1225 | Tender | Model1225Tender | 2 | 2/2 |
| EntityTenderC62Class | Tender | ModelC62Tender | 2 | 2/2 |
| EntityTenderCoranationClass | Tender | ModelCoranationClassTender | 1 | 1/1 |
| EntityTenderD51 | Tender | ModelD51Tender | 1 | 1/1 |
| EntityTenderEr_Ussr | Tender | ModelTenderEr_Ussr | 1 | 1/1 |
| EntityTenderFowler4F | Tender | ModelFowler4FTender | 1 | 1/1 |
| EntityTenderGS4 | Tender | ModelGS4Tender | 2 | 2/2 |
| EntityTenderHeavy | Tender | ModelTenderHeavy | 2 | 2/2 |
| EntityTenderMILW | Tender | ModelMILWTender | 1 | 1/1 |
| EntityTenderSmall | Tender | ModelTender | 5 | 5/5 |
| EntityTender_C41 | Tender | ModelTenderC41 | 1 | 1/1 |
| EntityTender_Southern1102 | Tender | ModelSouthern1102Tender | 1 | 1/1 |
| EntityTracksBuilder | EntityRollingStock | ModelBuilder | 1 | 1/1 |
| EntityWorkCart | AbstractWorkCart | ModelWorkCart | 1 | 1/1 |
| EntityZeppelinOneBalloon | AbstractZeppelin | ModelZeppelinOneBalloon (via RenderZeppelins) | 0 | 0/0 |
| EntityZeppelinTwoBalloons | AbstractZeppelin | ModelZeppelinTwoBalloons (via RenderZeppelins) | 0 | 0/0 |
