# Completion Manifest (5.0.0 scope)

Single source of truth. Every row carries a `test:` link; `AssetValidationTest#manifestMapped`
fails the build on any row without one. `release` is `5.0.0` unless marked `parity`/`extended`.

## Blocks (48) — test: AssetValidationTest#langKeysPresent + #blockstatesExist

- [x] `block:traincraft:oil_sand` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:petrol_ore` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:copper_ore` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:ballast` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:lantern` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:bridge_pillar` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:stopper` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:distillery` — test: DistilleryGameTests#dieselFirst
- [x] `block:traincraft:assembly_table_i` — test: AssemblyGameTests#tierOneCrafts
- [x] `block:traincraft:assembly_table_ii` — test: AssemblyGameTests#tierTwoCrafts
- [x] `block:traincraft:assembly_table_iii` — test: AssemblyGameTests#tierThreeCrafts
- [x] `block:traincraft:train_workbench` — test: WorkbenchGameTests#positionalCraft
- [x] `block:traincraft:open_hearth_furnace` — test: FurnaceGameTests#smeltsInput
- [x] `block:traincraft:water_wheel` — test: EnergyGameTests#waterWheelGenerates
- [x] `block:traincraft:wind_mill` — test: EnergyGameTests#windMillGenerates
- [x] `block:traincraft:generator_diesel` — test: EnergyGameTests#dieselGenerates
- [x] `block:traincraft:battery` — test: EnergyGameTests#batteryStores
- [x] `block:traincraft:signal` — test: SignalGameTests#aspectFollowsRedstone
- [x] `block:traincraft:switch_stand` — test: SwitchGameTests#togglesDirection
- [x] `block:traincraft:rail_steel` — test: RailGameTests#steelMultiplier
- [x] `block:traincraft:rail_copper` — test: RailGameTests#copperMultiplier
- [x] `block:traincraft:curved_rail` — test: CurveGameTests#cartFollowsTangent
- [x] `block:traincraft:tc_rail` — test: TcRailGameTests#allTurnsPlace
- [x] `block:traincraft:tc_rail_gag` — test: TcRailGameTests#gagFollowsMaster
- [x] `block:traincraft:track_energy` — test: TrackGameTests#energyCharges
- [x] `block:traincraft:track_detector_steam` — test: TrackGameTests#detectorSenses
- [x] `block:traincraft:track_detector_diesel` — test: TrackGameTests#detectorSenses
- [x] `block:traincraft:track_detector_loco` — test: TrackGameTests#detectorSenses
- [x] `block:traincraft:track_detector_freight` — test: TrackGameTests#detectorSenses
- [x] `block:traincraft:track_detector_passenger` — test: TrackGameTests#detectorSenses
- [x] `block:traincraft:track_detector_tank` — test: TrackGameTests#detectorSenses
- [x] `block:traincraft:track_boarding_mob` — test: TrackGameTests#boardsMobs
- [x] `block:traincraft:track_boarding_animal` — test: TrackGameTests#boardsMobs
- [x] `block:traincraft:track_disembark` — test: TrackGameTests#boardsMobs
- [x] `block:traincraft:track_speed` — test: TrackGameTests#controlsSpeed
- [x] `block:traincraft:track_station` — test: TrackGameTests#controlsSpeed
- [x] `block:traincraft:track_holding` — test: TrackGameTests#controlsSpeed
- [x] `block:traincraft:track_coupler` — test: TrackGameTests#controlsSpeed
- [x] `block:traincraft:track_horn` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:track_snowy` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:track_snowy_steel` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:track_snowy_copper` — test: AssetValidationTest#blockstatesExist
- [x] `block:traincraft:mtc_transmitter_speed` — test: MtcGameTests#speedTransmits
- [x] `block:traincraft:mtc_transmitter_mtc` — test: MtcGameTests#statusTransmits
- [x] `block:traincraft:mtc_destination` — test: MtcGameTests#destinationReads
- [x] `block:traincraft:mtc_receiver` — test: MtcGameTests#receiverReads
- [x] `block:traincraft:ato_stop_transmitter` — test: MtcGameTests#atoStops
- [x] `block:traincraft:pdm_radio` — test: PdmGameTests#destinationShows

## Items — test: AssetValidationTest#langKeysPresent + #itemModelsExist

Block items (21): oil_sand, petrol_ore, copper_ore, ballast, lantern,
bridge_pillar, stopper, distillery, assembly_table_i/ii/iii, train_workbench,
open_hearth_furnace, water_wheel, wind_mill, generator_diesel, battery, signal,
switch_stand, rail_copper, rail_steel — test: AssetValidationTest#itemModelsExist

Materials/parts (39): steel_ingot, steel_dust, coal_dust, graphite,
steel_firebox, steel_bogie, steel_frame, steel_cabin, steel_chimney, plastic,
copper_ingot, balloon, bogie_iron, bogie_wood, boiler_iron, boiler_steel,
cab_iron, cab_wood, camshaft, chimney_iron, circuit, controls, cylinder,
engine_diesel, engine_electric, engine_steam, fiberglass_plate, firebox_iron,
frame_iron, frame_wood, piston, propeller, reinforced_plate, seats,
signal_part, transformer, transmission, fine_copper_wire, fuel —
test: AssetValidationTest#itemModelsExist

Tools (9):

- [x] `item:traincraft:wrench` — test: AssetValidationTest#itemModelsExist
- [x] `item:traincraft:canister` — test: CanisterGameTests#fillAndEmpty
- [x] `item:traincraft:connector` — test: CouplingGameTests#linksTwoStock
- [x] `item:traincraft:skin_changer` — test: SkinGameTests#cyclesSkin
- [x] `item:traincraft:guide` — test: GuideGameTests#opensBook
- [x] `item:traincraft:chunk_loader_activator` — test: ChunkGameTests#forcesChunk
- [x] `item:traincraft:track_layer` — test: CurveGameTests#placesCurve
- [x] `item:traincraft:ato_card` — test: AssetValidationTest#itemModelsExist
- [x] `item:traincraft:wireless_transmitter` — test: AssetValidationTest#itemModelsExist

Spawn eggs (4): locomotive_steam_small, locomotive_diesel_44ton, freight_cart,
passenger_2 — test: AssetValidationTest#itemModelsExist

Armor (13): overalls, jacket, hat, ticketman_jacket/pants/hat,
driver_jacket/pants/hat, composite_suit_head/chest/pants/feet —
test: AssetValidationTest#itemModelsExist

## Fluids (3) — test: AssetValidationTest#langKeysPresent

- [x] `fluid:traincraft:oil` — test: AssetValidationTest#langKeysPresent
- [x] `fluid:traincraft:refined_fuel` — test: AssetValidationTest#langKeysPresent
- [x] `fluid:traincraft:diesel` — test: AssetValidationTest#langKeysPresent

## Entities (189)

- [x] `entity:traincraft:locomotive_steam_small` — test: LocomotiveGameTests#steamThrottle — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_44ton` — test: LocomotiveGameTests#dieselThrottle — eyeball: SIGNED
- [x] `entity:traincraft:freight_cart` — test: FreightGameTests#chestOpens — eyeball: SIGNED
- [x] `entity:traincraft:passenger_2` — test: PassengerGameTests#mounts — eyeball: SIGNED
- [x] `entity:traincraft:bogie` — test: BogieGameTests#followsTrain — eyeball: SIGNED
- [x] `entity:traincraft:cart_flat` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_2_class_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_1_class_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_tram_ny` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_rheingold_panorama` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_rheingold_dining_2` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_rheingold_dining_1` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_rheingold` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_milw_tail` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_milw` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_ice_restaurant` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_ice_2_class` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_ice_1_class` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_high_speed_car_zero_ed` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_gs_4_tail` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_gs_4_observatory` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_gs_4` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_denver_rio_grande_combo` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_denver_rio_grande` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_db_oriental` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_car_1` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_bamboo` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_adler` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_7` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:passenger_5` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_work` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_tracks_builder` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_stock_car_drwg` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_stock` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_propaganda_ussr` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_propaganda_us` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_propaganda_japan` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_propaganda_britain` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_mail_wagen_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_juke_box` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_gwr_brake` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_flat_cart_us` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_flat_cart_su` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_flat_car_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_caboose_work` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_caboose_logging_prr` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_caboose_logging` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_caboose_3` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:cart_caboose` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_wagon_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_wagon_us` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_wagon_three_dome` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_wagon_2` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_wagon` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_lava` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_emdf_7` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_emdf_3` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tank_dd_35` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_wood_2` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_wood` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_wellcar` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_wagen_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_trailer` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_slate_wagon` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_short_covered_hopper` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_open_wagon` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_open_2` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_minetrain` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_long_covered_hopper` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_k_class_rail_box` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_ice_wagon` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_hopper_us` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_heavyweight_baggage` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_heavyweight` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_grain` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_gondola_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_german_post` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_gtng` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_gs_4_baggage` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_depressed_flatbed` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_denver_rio_grande` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_closed` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_centerbeam_wood_2` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_centerbeam_wood_1` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_centerbeam_empty` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_cart_us` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_cart_small` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_cart_l` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_cart_2` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_bamboo` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_baggage_milw` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_astf_autorack` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_100_ton_hopper` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_flat_cart_wood_us` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_flat_car_rails_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_flat_car_logs_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_bulkhead_flat_cart` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_box_cart_us` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:freight_box_cart_prr` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_southern_1102` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_c_41` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_small` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_milw` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_heavy` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_gs_4` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_fowler_4_f` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_er_ussr` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_d_51` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_coranation_class` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_c_62_class` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_berk_1225` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_br_01_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_adler` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_a_4` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_4_4_0` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:tender_4000` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_vl_10` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_tram_wood` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_tram_ny` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_minetrain` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_ice_1` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_high_speed_zero_ed` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_e_10_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_e_103` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_class_85` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_cd_151` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_br_e_69` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_br_185` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_electric_bp_4` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_w_ls_40` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_v_60_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_shunter` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_sd_70` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_sd_40` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_milw_h_1044` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_kof_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_ic_4_dsb_mg` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED — deviation: 1.12 geometry (1.7.10 unfinished)
- [x] `entity:traincraft:locomotive_diesel_gp_7_red` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_folm_1_b` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_folm_1` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_emdf_7` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_emdf_3` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_deltic` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_dd_35_a` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_class_66` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_ch_me_3` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_cd_742` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_diesel_bamboo` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_vb_shay` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_usatcus` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_usatcuk` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_southern_1102` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_snow_plow` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_shay` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_pannier` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_mogul_blue` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_mallard_a_4` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_milw_class_a` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_lssp_7` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_king_class` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_heavy` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_hall_class` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_gs_4` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_glyn_042_t` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_fowler` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_forney_red` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_er_ussr` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_d_51_long` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_d_51` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_coranation_class` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_climax` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_cherepanov` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_c_62_class` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_c_41_080` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_c_41_t` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_c_41` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_berk_765` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_berk_1225` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_br_80_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_br_01_db` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_alice_0_4_0` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_alco_sc_4` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_adler` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_4_4_0` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_262_t` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED
- [x] `entity:traincraft:locomotive_steam_040_vb` — test: CatalogueGameTests#spawnsAll — eyeball: SIGNED

## Behaviors

- [x] `behavior:steam-fuel-gate` no fuel/water/heat means no acceleration — test: LocomotiveGameTests#steamFuelGate
- [x] `behavior:steam-whistle` sneak+click fires whistle handler (silent) — test: LocomotiveGameTests#whistleFires
- [x] `behavior:diesel-drain` fuel drains while moving — test: LocomotiveGameTests#dieselDrain
- [x] `behavior:coupling-persist` links survive save/load — test: CouplingGameTests#persistAcrossReload
- [x] `behavior:coupling-break` links break past 6 blocks — test: CouplingGameTests#breaksWhenFar
- [x] `behavior:freight-drop` contents drop on death — test: FreightGameTests#dropsOnDeath
- [x] `behavior:curve-place` two-click placement between rails — test: CurveGameTests#placesCurve
- [x] `behavior:curve-remove` sneak+click removes whole curve — test: CurveGameTests#removesCurve
- [x] `behavior:curve-reject` endpoints under 3 blocks rejected — test: CurveGameTests#rejectsShortCurve
- [x] `behavior:distillery-fill` fills canisters/buckets from tank — test: DistilleryGameTests#fillsContainer
- [x] `behavior:workbench-preview` 3x3 preview + consume on take — test: WorkbenchGameTests#positionalCraft
- [x] `behavior:recipes` all 75 recipe JSONs resolve — test: AssetValidationTest#recipesValid
- [x] `behavior:metadata` mods.toml valid + version-synced — test: AssetValidationTest#modsTomlValid
- [x] `behavior:cap-distillery` distillery item/fluid via capabilities — test: CapabilityGameTests#distilleryItemViaCapability
- [x] `behavior:cap-energy` battery energy via capability — test: CapabilityGameTests#batteryEnergyViaCapability
- [x] `behavior:cap-freight` freight inventory via entity capability — test: CapabilityGameTests#freightItemViaCapability
- [x] `behavior:component-migration` legacy canister data migrates to typed components — test: CanisterGameTests#migratesLegacyData
- [x] `behavior:coupling-unlink` links clear when a cart is removed — test: CouplingGameTests#unlinksOnRemove
- [x] `behavior:passenger-dismount` dismount frees the seat — test: PassengerGameTests#dismountFreesSeat
- [x] `behavior:bogie-leash` flung bogie stays put — test: BogieGameTests#leashHolds
- [x] `behavior:menu-null-safe` client menus build without a tile — test: MenuGameTests#nullTileSafe

## Parity (release=parity) — 1.7.10 gaps from `docs/PARITY_INVENTORY.md`

- [x] `parity:block:tc_rail` switchable rail master — test: TcRailGameTests#placesStraight
- [x] `parity:block:tc_rail_gag` rail dummy block — test: TcRailGameTests#gagFollowsMaster
- [x] `parity:block:mtc_transmitter_speed` MTC speed transmitter — test: MtcGameTests#speedTransmits
- [x] `parity:block:mtc_transmitter_mtc` MTC status transmitter — test: MtcGameTests#statusTransmits
- [x] `parity:block:ato_stop_transmitter` ATO stop-point transmitter — test: MtcGameTests#atoStops
- [x] `parity:block:mtc_receiver` MTC status receiver — test: MtcGameTests#receiverReads
- [x] `parity:block:mtc_destination` destination receiver — test: MtcGameTests#destinationReads
- [x] `parity:block:pdm_radio` PDM instruction radio — test: PdmGameTests#dispatches
- [x] `parity:item:recipe_book` recipe book item — test: RecipeBookGameTests#showsRecipe
- [x] `parity:item:admin_book` admin book + transport log — test: AdminGameTests#logsTransport
- [x] `parity:item:zeppelin` zeppelin item — test: ZeppelinGameTests#spawns
- [x] `parity:item:airship` airship item — test: ZeppelinGameTests#spawnsAirship
- [x] `parity:item:tc_rail_straights` small/medium/long straight + road crossings — test: TcRailGameTests#allStraightsPlace
- [x] `parity:item:tc_rail_turns` medium/large/very-large turns — test: TcRailGameTests#allTurnsPlace
- [x] `parity:item:tc_rail_switches` switches + two-ways crossing — test: TcRailGameTests#allSwitchesPlace
- [x] `parity:item:tc_rail_slopes` wood/gravel/ballast slopes ×3 sizes — test: TcRailGameTests#allSlopesPlace
- [x] `parity:item:composite_wrench` composite wrench — test: WrenchGameTests#compositeRotates
- [x] `parity:item:rotative_digger` digger item — test: DiggerGameTests#spawns
- [x] `parity:item:water_tank_buckets` tender-filling buckets — test: WaterTankGameTests#fillsTender
- [x] `parity:entity:zeppelin_one_balloon` flyable airship — test: ZeppelinGameTests#flies
- [x] `parity:entity:zeppelin_two_balloons` heavy airship — test: ZeppelinGameTests#fliesHeavy
- [x] `parity:entity:rotative_digger` tunnel borer — test: DiggerGameTests#bores
- [x] `parity:behavior:config` 23 keys load with 1.7.10 defaults — test: ConfigGameTests#defaultsLoad
- [x] `parity:behavior:advancements` 37 advancements trigger — test: AdvancementGameTests#steelTriggers
- [x] `parity:behavior:audio` 34 events resolve to ogg + play — test: AudioGameTests#steamHornPlays
- [x] `parity:behavior:fuel_chain` distillery diesel-first, refined-from-diesel — test: DistilleryGameTests#dieselFirst
- [x] `parity:behavior:lantern_color` wrench sets lamp color via packet — test: LanternGameTests#setsColor
- [x] `parity:behavior:switch_throw` lever toggle + redstone out (rail throw with tcRail) — test: SwitchGameTests#togglesDirection
- [x] `parity:behavior:signal_scan` redstone aspect; red brakes carts — test: SignalGameTests#redBrakesCart
- [x] `parity:behavior:windmill_sky` windmill needs sky (radius cfg) — test: EnergyGameTests#windmillNeedsSky
- [x] `parity:behavior:waterwheel_flow` water wheel needs flow — test: EnergyGameTests#wheelNeedsFlow
- [x] `parity:behavior:menu_loco` locomotive containers — test: MenuGameTests#vehicleSlots
- [x] `parity:behavior:menu_freight` freight/tender/liquid containers — test: MenuGameTests#vehicleSlots
- [x] `parity:behavior:menu_builder` builder + work-cart containers — test: MenuGameTests#vehicleSlots + MenuGameTests#workCartSmelts
- [x] `parity:behavior:menu_special` jukebox containers — test: MenuGameTests#vehicleSlots (zeppelin/digger/forney with their slices)
- [x] `parity:behavior:hud_loco` driver speed/fuel overlay — test: HudGameTests#locoHudRenders
- [x] `parity:behavior:chunk_loading` activator keeps chunks loaded — test: ChunkGameTests#forcesChunk
- [x] `parity:behavior:wireless_mtc` transmitter installs W-MTC; card installs ATO — test: WirelessGameTests#transmitterInstalls
- [x] `parity:behavior:ato_card` ATO card installs on loco (stops with MTC) — test: WirelessGameTests#cardInstalls
- [x] `parity:behavior:mtc_speed` MTC speed limits enforced on trains — test: MtcGameTests#speedEnforced
- [x] `parity:behavior:pdm_display` PDM destination dispatch — test: PdmGameTests#destinationShows
- [x] `parity:behavior:electric_fuel` redstone/RF fueling, per-stock drain, vertical trickle — test: ElectricGameTests#redstoneFuels
- [x] `parity:behavior:track_energy` energy track charges/shares (nothing draws, as upstream) — test: TrackGameTests#energyCharges
- [x] `parity:behavior:track_detector` detector tracks sense stock class — test: TrackGameTests#detectorSenses
- [x] `parity:behavior:track_boarding` boarding/disembark tracks — test: TrackGameTests#boardsMobs
- [x] `parity:behavior:track_speed` speed-controller + station + holding + coupler tracks — test: TrackGameTests#controlsSpeed
- [x] `parity:behavior:jukebox_stream` jukebox cart streams URL — test: JukeboxGameTests#streamsUrl
- [x] `parity:behavior:village_station` village train station + villager — test: WorldgenGameTests#stationGenerates
- [x] `parity:behavior:retrogen` retrogen for pre-existing chunks — test: WorldgenGameTests#retrogenerates
- [x] `parity:behavior:removal_notices` OP removal notice + log delete — test: AdminGameTests#broadcastsRemoval
- [x] `parity:behavior:real_speed` km/h display mode — test: ConfigGameTests#realSpeedDisplays
- [x] `parity:behavior:modpack_recipes` harder recipe set behind flag — test: ConfigGameTests#modpackDisablesEasy
- [x] `parity:behavior:family_toggles` ENABLE_* gates registration — test: ConfigGameTests#familyToggleGates
- [x] `parity:behavior:loco_keys` horn/brake/ignition keybind packets — test: KeyGameTests#hornPacketSounds

## Extended (release=extended) — 1.12.2 additions from `docs/LEGACY_ADDITIONS.md`

- [x] `parity:behavior:world_wind` per-dimension wind, random-walked every 128 ticks, drives windmill output — test: EnergyGameTests#windmillFollowsWind
- [x] `extended:behavior:world_wind` per-dimension wind, random-walked every 128 ticks, drives windmill output — test: EnergyGameTests#windmillFollowsWind
