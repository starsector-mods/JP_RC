# JP_RC faction identity and equipment review

Review basis: repository data and scripts, December 2026. This is a historical snapshot; later balance changes and variants may supersede numerical entries. The hull census uses campaign fleet points, not combat deployment points. This is a static review, not a simulation or live battle balance study. Fleet doctrine and priority lists indicate eligibility and preference, not measured encounter frequencies. The package contains Junk Pirates, P.A.C.K. and ASP Syndicate; its internal stations, system projectiles, alternate warheads and drones are distinguished from player-mountable equipment below. Damage values are data values, not guaranteed DPS or damage after armor, shields, hit rate and flux effects.

## Verdict

The factions are still recognisable, but their battlefield identities are at risk of converging. Junk Pirates have the strongest proprietary combat loop: scrap impacts make chaff, while exposed-hull Shock Beam and EMP Scrapjets spend it. P.A.C.K. has the clearest fleet-level identity in Mesh and Alpha Call, but its systems can bundle too many universal bonuses. ASP's carrier/logistics identity is supported by doctrine and hulls, but relies heavily on vanilla weapons and the same high-end market access as P.A.C.K.; Familia hulls risk becoming straight upgrades rather than different tools.

Faction weapon pools now have clearer preferences: Junk Pirates and P.A.C.K. no longer receive the general high-tech weapon tag, while ASP no longer receives the general low-tech tag. P.A.C.K. prioritises selected ballistic and missile weapons; ASP prioritises selected energy and support weapons. Base and explicit weapon access still create overlap, and generated fleets must be observed before judging the practical effect.

## Current findings and next checks

1. **Scrap weapons:** The rack and pod retain 48 missiles at 100 nominal damage each. The medium pod now has a six-second chargedown rather than the rack's eight seconds. Both the Shock Beam and qualifying EMP Scrapjets consume 75% of eligible nearby chaff, rounded up; the beam does so once per full-brightness pulse. Live combat must establish whether the pod's faster cycle justifies its larger slot and OP cost and whether the chaff effects are visually and tactically balanced.
2. **Faction weapon pools:** Junk Pirates retain low-tech, midline, missile, base, and faction-specific blueprint access. P.A.C.K. has the same broad categories with its own faction tags and explicit ballistic and missile priorities. ASP retains base, midline, missile, high-tech and faction access, with energy and support priorities. These describe configuration, not guaranteed generated loadouts or exclusive player access.
3. **P.A.C.K. stacking:** Mesh provides formation mobility, shield and range bonuses and increases fighter fire rate by 10%; Alpha Call provides 10% ballistic and energy damage to up to ten ships including its source, excludes fighters, and disrupts a quarry; Triforce Overdrive provides weapon fire rate, weapon handling and flux bonuses. Multiple Alpha Calls use the strongest damage bonus rather than stacking. Test their combined combat effect in live battles.
4. **Overclocked descriptions:** The text now attributes maintenance and readiness penalties to the hullmod and explains that other hull refit changes supply any performance differences. The scripts did not receive new combat bonuses.
5. **Carrier and prototype identities:** Junk Pirates' improvised wings, P.A.C.K.'s screen and strike craft, and ASP's interceptor and support wings remain unchanged. Orca, Turbot, Kraken, The Reaper, Bulldog and King Cobra variants also remain unchanged pending live comparison of their strengths, costs and counterplay.
6. **Presentation and performance:** Plug Jets emit four particles per configured engine location, which can scale sharply with decorative slots. Test large fleets and check current CSV and scripts rather than using historical changelog values.

## Mechanical observations

- The chaff copy launcher is configured for **10 energy damage and 100 EMP per particle**, before runtime modifiers. This corrects the earlier conversation's claim of 100 energy damage per particle. Chaff can decoy missiles; on expiry it selects a nearby hostile missile if eligible. Weapon chaff is chance-based, not guaranteed to spawn on every missile hit.
- The plugin uses a 20-hit shuffled cycle per weapon: 20% gives four successes per completed cycle, not independent 20% rolls. Scrapjet warhead selection cycles through five types using a shared picker; its weights alter order within a cycle, not the number of each type across a complete cycle.
- The Shock Beam requires full brightness, a living ship and an exposed hit, and spends the nearest 75% of eligible friendly tracked chaff once per pulse. A qualifying EMP Scrapjet hit also spends the nearest 75%, but its shield-piercing conditions and search range differ. Both round the count up. Test cadence and visuals in-game.
- Chaff per Plug Jets activation scales with the number of runtime engine slots; the current emitter has a four-particle fallback when there are no valid engine locations. Large slot counts increase VFX and interaction density.
- Current `ship_data.csv` values differ from historical README statements: for example The Reaper is 32 DP, and King Cobra / Familia King Cobra are 44 / 48 DP. Do not use the old changelog as a current balance reference.

## Equipment and ship census

The inventory below lists repository rows. Built-in or hidden equipment is included for completeness; copy warheads and decorative sprites are summarised rather than treated as independent weapons. The hull inventory includes fighters, drones, stations and modules as labelled. Skins and alternate loadouts are not separate base hull rows, so their existence and faction lists require separate inspection. Faction association is inferred from IDs and data, not a claim of exclusive access.

### Ship hulls and fighter bodies

- **Welding Support Drone** — Hull ID: junk_pirates_welding_drone; OP: 0; Speed: 200.
- **TNT Assault Drone** — Hull ID: junk_pirates_tnt_drone; OP: 0; Speed: 125.
- **Phase Interceptor Drone** — Hull ID: junk_pirates_phase_drone; OP: 0; Speed: 200.
- **Ion Attack Drone** — Hull ID: pack_drone_ion; OP: 0; Speed: 190.
- **Insult Defense Drone** — Hull ID: junk_pirates_insult_drone; System: flarelauncher_fighter; OP: 0; Speed: 120.
- **FELIX Escort Drone** — Hull ID: pack_felix_drone; System: flarelauncher_fighter; OP: 0; Speed: 150.
- **Shard Heavy Fighter** — Hull ID: junk_pirates_shard; OP: 0; Speed: 165.
- **Cleat Strike Bomber** — Hull ID: junk_pirates_cleat; OP: 0; Speed: 175.
- **Spike Heavy Fighter** — Hull ID: junk_pirates_spike; OP: 0; Speed: 225.
- **Splinter Interceptor** — Hull ID: junk_pirates_splinter; OP: 0; Speed: 175.
- **Coil Escort Fighter** — Hull ID: syndicate_asp_constrictor; OP: 0; Speed: 150.
- **Fang Interceptor** — Hull ID: syndicate_asp_venom; OP: 0; Speed: 245.
- **Hood Interceptor Drone** — Hull ID: syndicate_asp_bite; OP: 0; Speed: 325.
- **Rattle Support Fighter** — Hull ID: syndicate_asp_death_rattle; OP: 0; Speed: 175.
- **Oblonsky Interceptor** — Hull ID: pack_oblonsky; OP: 0; Speed: 300.
- **Ivan Gunship Fighter** — Hull ID: pack_gunship; OP: 0; Speed: 145.
- **Mitya Torpedo Bomber** — Hull ID: pack_bomber; OP: 0; Speed: 115.
- **Alyosha Heavy Fighter** — Hull ID: pack_pressure_gunship; System: flarelauncher_fighter; OP: 0; Speed: 135.
- **Levin Strike Fighter** — Hull ID: pack_levin; OP: 0; Speed: 105.
- **Orb Weaver Heavy Fighter** — Hull ID: junk_pirates_orbweaver; System: flarelauncher_fighter; OP: 0; Speed: 180.
- **Latrodectus Interceptor** — Hull ID: junk_pirates_latrodectus; OP: 0; Speed: 190.
- **Sickle** — Hull ID: junk_pirates_sickle; Designation: Frigate; System: junk_pirates_electrochafflauncher; Fleet points (snapshot): 5; OP: 40; Speed: 190.
- **Hammer** — Hull ID: junk_pirates_hammer; Designation: Frigate; System: fastmissileracks; Fleet points (snapshot): 5; OP: 45; Speed: 140.
- **Clam** — Hull ID: junk_pirates_clam; Designation: Frigate; System: junk_pirates_electrochafflauncher; Fleet points (snapshot): 5; OP: 45; Speed: 90.
- **Clementine** — Hull ID: junk_pirates_clementine; Designation: Frigate; System: junk_pirates_burst_jets; Fleet points (snapshot): 5; OP: 45; Speed: 140.
- **Mandarine** — Hull ID: junk_pirates_mandarine; Designation: Frigate; System: junk_pirates_electrochafflauncher; Fleet points (snapshot): 5; OP: 45; Speed: 130.
- **Stoat (B Variant)** — Hull ID: junk_pirates_stoatB; Designation: Light Freighter; System: burndrive; Fleet points (snapshot): 2; OP: 25; Speed: 130.
- **Stoat (A Variant)** — Hull ID: junk_pirates_stoatA; Designation: Light Freighter; System: burndrive; Fleet points (snapshot): 2; OP: 25; Speed: 130.
- **Wirefox** — Hull ID: pack_wirefox; Designation: Frigate; System: maneuveringjets; Fleet points (snapshot): 5; OP: 45; Speed: 165.
- **Wirefox (SH)** — Hull ID: pack_wirefox_sh; Designation: Shuttle; System: flarelauncher; Fleet points (snapshot): 4; OP: 40; Speed: 155.
- **Bedlington** — Hull ID: pack_bedlington; Designation: Frigate; System: canister_flak; Fleet points (snapshot): 5; OP: 30; Bays: 1; Speed: 180.
- **Samoyed** — Hull ID: pack_samoyed; Designation: Combat Freighter; System: burndrive; Fleet points (snapshot): 4; OP: 35; Speed: 140.
- **Samoyed (Base)** — Hull ID: pack_samoyed_decoupled; Designation: Combat Freighter; System: burndrive; Fleet points (snapshot): 3; OP: 35; Speed: 160.
- **Schnauzer** — Hull ID: pack_schnauzer; Designation: Frigate; System: maneuveringjets; Fleet points (snapshot): 5; OP: 50; Speed: 180.
- **Diamondback** — Hull ID: syndicate_asp_diamondback; Designation: Combat Freighter; System: flarelauncher_active; Fleet points (snapshot): 4; OP: 45; Speed: 195.
- **Diamondback (F)** — Hull ID: syndicate_asp_diamondback_p; Designation: Frigate; System: maneuveringjets; Fleet points (snapshot): 5; OP: 50; Speed: 195.
- **Tangerine** — Hull ID: junk_pirates_tangerine; Designation: Frigate; System: junk_pirates_burst_jets; Fleet points (snapshot): 10; OP: 55; Speed: 170.
- **Tangerine (Blue)** — Hull ID: junk_pirates_tangerine_blue; Designation: Frigate; System: junk_pirates_burst_jets; Fleet points (snapshot): 11; OP: 55; Speed: 180.
- **Octopus** — Hull ID: junk_pirates_octopus; Designation: Carrier; System: junk_pirates_electrochafflauncher; Fleet points (snapshot): 12; OP: 75; Bays: 2; Speed: 50.
- **Boxenstein** — Hull ID: junk_pirates_boxenstein; Designation: Destroyer; System: maneuveringjets; Fleet points (snapshot): 10; OP: 95; Speed: 50.
- **Boxer** — Hull ID: junk_pirates_boxer; Designation: Destroyer; System: maneuveringjets; Fleet points (snapshot): 9; OP: 85; Speed: 60.
- **Langoustine** — Hull ID: junk_pirates_langoustine; Designation: Destroyer; System: highenergyfocus; Fleet points (snapshot): 13; OP: 90; Bays: 1; Speed: 105.
- **Satsuma** — Hull ID: junk_pirates_satsuma; Designation: Destroyer; System: junk_pirates_burst_jets; Fleet points (snapshot): 11; OP: 85; Speed: 95.
- **Scythe** — Hull ID: junk_pirates_scythe; Designation: Destroyer; System: junk_pirates_electrochafflauncher; Fleet points (snapshot): 8; OP: 65; Speed: 115.
- **Turbot** — Hull ID: junk_pirates_turbot; Designation: Destroyer; System: junk_pirates_interdictor; Fleet points (snapshot): 12; OP: 70; Bays: 1; Speed: 85.
- **Ridgeback** — Hull ID: pack_ridgeback; Designation: Combat Freighter; System: pack_tri_overcharge; Fleet points (snapshot): 9; OP: 85; Bays: 1; Speed: 80.
- **Ridgeback X** — Hull ID: pack_ridgeback_x; Designation: Destroyer; System: pack_tri_overcharge; Fleet points (snapshot): 10; OP: 75; Bays: 1; Speed: 85.
- **Pitbull** — Hull ID: pack_pitbull; Designation: Destroyer; System: maneuveringjets; Fleet points (snapshot): 8; OP: 75; Speed: 60.
- **BRT** — Hull ID: pack_BRT; Designation: Destroyer; System: maneuveringjets; Fleet points (snapshot): 8; OP: 80; Speed: 80.
- **BRT (CB)** — Hull ID: pack_BRT_canebianco; Designation: Destroyer; System: maneuveringjets; Fleet points (snapshot): 9; OP: 90; Bays: 1; Speed: 80.
- **Komondor** — Hull ID: pack_komondor; Designation: Destroyer; System: pack_tri_overcharge; Fleet points (snapshot): 14; OP: 80; Speed: 75.
- **Labrador** — Hull ID: pack_labrador; Designation: Destroyer; System: burndrive; Fleet points (snapshot): 7; OP: 50; Bays: 1; Speed: 75.
- **GFB** — Hull ID: pack_GFB; Designation: Combat Carrier; System: pack_keflusker; Fleet points (snapshot): 12; OP: 85; Bays: 2; Speed: 70.
- **Shar Pei** — Hull ID: pack_sharpei; Designation: Destroyer; System: pack_skimmer; Fleet points (snapshot): 8; OP: 90; Speed: 75.
- **Shar Pei (CB)** — Hull ID: pack_sharpei_canebianco; Designation: Destroyer; System: flarelauncher_active; Fleet points (snapshot): 12; OP: 100; Speed: 75.
- **Copperhead** — Hull ID: syndicate_asp_copperhead; Designation: Combat Carrier; System: targetingfeed; Fleet points (snapshot): 10; OP: 105; Bays: 2; Speed: 80.
- **Copperhead (F)** — Hull ID: syndicate_asp_copperhead_p; Designation: Light Cruiser; System: plasmajets; Fleet points (snapshot): 16; OP: 140; Speed: 90.
- **Spinone** — Hull ID: pack_spinone; Designation: Carrier; System: pack_trilat_algorithms; Fleet points (snapshot): 22; OP: 95; Bays: 3; Speed: 60.
- **Hognose** — Hull ID: syndicate_asp_hognose; Designation: Light Carrier; System: reservewing; Fleet points (snapshot): 8; OP: 80; Bays: 2; Speed: 75.
- **Hognose (F)** — Hull ID: syndicate_asp_hognose_p; Designation: Light Combat Carrier; System: maneuveringjets; Fleet points (snapshot): 10; OP: 90; Bays: 2; Speed: 85.
- **Dugong** — Hull ID: junk_pirates_dugong; Designation: Cruiser; System: ammofeed; Fleet points (snapshot): 18; OP: 145; Speed: 60.
- **Orcenstein** — Hull ID: junk_pirates_orcenstein; Designation: Cruiser; System: junk_pirates_cruiser_burst_jets; Fleet points (snapshot): 24; OP: 150; Speed: 35.
- **Jackdaw** — Hull ID: junk_pirates_jackdaw; Designation: Light Cruiser; System: junk_pirates_cruiser_burst_jets; Fleet points (snapshot): 16; OP: 120; Speed: 65.
- **Goat** — Hull ID: junk_pirates_goat; Designation: Cruiser; System: highenergyfocus; Fleet points (snapshot): 20; OP: 130; Bays: 1; Speed: 60.
- **Magpie** — Hull ID: junk_pirates_magpie; Designation: Cruiser; System: junk_pirates_cruiser_burst_jets; Fleet points (snapshot): 22; OP: 155; Speed: 55.
- **Mastiff** — Hull ID: pack_mastiff; Designation: Cruiser; System: maneuveringjets; Fleet points (snapshot): 18; OP: 155; Speed: 60.
- **Bully Kutta** — Hull ID: pack_bullykutta; Designation: Missile Cruiser; System: fastmissileracks; Fleet points (snapshot): 18; OP: 150; Speed: 35.
- **Gigantophis** — Hull ID: syndicate_asp_gigantophis; Designation: Combat Carrier; System: targetingfeed; Fleet points (snapshot): 22; OP: 155; Bays: 3; Speed: 55.
- **Gigantophis (F)** — Hull ID: syndicate_asp_gigantophis_p; Designation: Combat Carrier; System: maneuveringjets; Fleet points (snapshot): 24; OP: 170; Bays: 2; Speed: 60.
- **Orca** — Hull ID: junk_pirates_orca; Designation: Heavy Carrier; System: junk_pirates_mason_refractor; Fleet points (snapshot): 34; OP: 220; Bays: 4; Speed: 35.
- **Kraken** — Hull ID: junk_pirates_kraken; Designation: Battleship; System: junk_pirates_kraken_retreat; Fleet points (snapshot): 35; OP: 300; Bays: 1; Speed: 45.
- **The Reaper** — Hull ID: junk_pirates_the_reaper; Designation: Constructor; System: junk_pirates_heavy_burst_jets; Fleet points (snapshot): 32; OP: 220; Bays: 3; Speed: 50.
- **Bulldog** — Hull ID: pack_bulldog; Designation: Battleship; System: pack_alpha_call; Fleet points (snapshot): 32; OP: 245; Bays: 2; Speed: 55.
- **Bulldog (BE)** — Hull ID: pack_bulldog_bullseye; Designation: Battleship; System: pack_alpha_call; Fleet points (snapshot): 36; OP: 265; Speed: 45.
- **King Cobra** — Hull ID: syndicate_asp_kingcobra; Designation: Explorer; System: highenergyfocus; Fleet points (snapshot): 44; OP: 300; Bays: 4; Speed: 40.
- **King Cobra (F)** — Hull ID: syndicate_asp_kingcobra_p; Designation: Battleship; System: maneuveringjets; Fleet points (snapshot): 48; OP: 320; Bays: 3; Speed: 50.
- **Orbital Station** — Hull ID: pack_anarchist_station1; Designation: Orbital Station; Fleet points (snapshot): 100; OP: 0; Speed: 30.
- **Orbital Station** — Hull ID: pack_anarchist_station2; Designation: Orbital Station; Fleet points (snapshot): 100; OP: 0; Speed: 30.
- **(station module)** — Hull ID: pack_bastion1; Designation: Support Bastion; Fleet points (snapshot): 1; OP: 1000; Speed: 0.
- **(station module)** — Hull ID: pack_minimal_supportL; Designation: Hangar Module; Fleet points (snapshot): 1; OP: 1000; Bays: 2; Speed: 0.
- **(station module)** — Hull ID: pack_minimal_supportR; Designation: Hangar Module; Fleet points (snapshot): 1; OP: 1000; Bays: 2; Speed: 0.
- **(station module)** — Hull ID: pack_partial_supportL; Designation: Light Support Module; Fleet points (snapshot): 1; OP: 1000; Bays: 2; Speed: 0.
- **(station module)** — Hull ID: pack_partial_supportR; Designation: Light Support Module; Fleet points (snapshot): 1; OP: 1000; Bays: 2; Speed: 0.
- **(station module)** — Hull ID: pack_semi_broadsideModuleL; Designation: Station Battery; Fleet points (snapshot): 1; OP: 1000; Speed: 0.
- **(station module)** — Hull ID: pack_small_missile1; Designation: Support Emplacement; Fleet points (snapshot): 1; OP: 1000; Speed: 0.
- **(station module)** — Hull ID: pack_small_ballistic1; Designation: Gun Emplacement; Fleet points (snapshot): 1; OP: 1000; Speed: 0.
- **Shield Module** — Hull ID: junk_pirates_shield_module; Designation: Shield Module; Fleet points (snapshot): 1; OP: 1; Speed: 0.
- **Spinerette** — Hull ID: junk_pirates_spinerette_base; Designation: Megastructure; Fleet points (snapshot): 100; OP: 0; Speed: 30.
- **(station module)** — Hull ID: junk_pirates_spinerette_mandible_shield_r; Designation: Spinerette Mandible; Fleet points (snapshot): 1; OP: 0; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_mandible_shield_l; Designation: Spinerette Mandible; Fleet points (snapshot): 1; OP: 0; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_arm_l; Designation: Spinerette Arm; System: junk_pirates_delay_emp; Fleet points (snapshot): 1; OP: 90; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_arm_r; Designation: Spinerette Arm; System: junk_pirates_delay_emp; Fleet points (snapshot): 1; OP: 90; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_nodule; Designation: Spinerette Nodule; Fleet points (snapshot): 1; OP: 0; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_extruder; Designation: Spinerette Extruder; Fleet points (snapshot): 1; OP: 0; Bays: 3; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_carapace; Designation: Spinerette Hat; Fleet points (snapshot): 1; OP: 0; Bays: 2; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_flank_r; Designation: Spinerette Flank; Fleet points (snapshot): 1; OP: 90; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_flank_l; Designation: Spinerette Flank; Fleet points (snapshot): 1; OP: 90; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_cheek_r; Designation: Spinerette Cheek; Fleet points (snapshot): 1; OP: 90; Bays: 1; Speed: 0.
- **(station module)** — Hull ID: junk_pirates_spinerette_cheek_l; Designation: Spinerette Cheek; Fleet points (snapshot): 1; OP: 90; Bays: 1; Speed: 0.
- **Raven** — Hull ID: junk_pirates_raven; Designation: Light Cruiser; System: junk_pirates_burst_jets; Fleet points (snapshot): 17; OP: 115; Bays: 1; Speed: 70.
- **Cerberus (ASP)** — Hull ID: syndicate_asp_cerberus; Designation: Combat Freighter; System: burndrive; Fleet points (snapshot): 6; OP: 45; Speed: 95.
- **Hammerhead (ASP)** — Hull ID: syndicate_asp_hammerhead; Designation: Destroyer; System: ammofeed; Fleet points (snapshot): 10; OP: 105; Speed: 90.
- **Mercury (ASP)** — Hull ID: syndicate_asp_mercury; Designation: Shuttle; System: flarelauncher_active; Fleet points (snapshot): 3; OP: 20; Speed: 135.
- **Vigilance (ASP)** — Hull ID: syndicate_asp_vigilance; Designation: Frigate; System: fastmissileracks; Fleet points (snapshot): 5; OP: 45; Speed: 110.
- **Shield Prison Drone** — Hull ID: junk_pirates_mason_dummy; OP: 0; Speed: 0.

### Fighter wings and system drone wings

- **junk_pirates_shard_wing** — Role: FIGHTER; Craft: 3; OP: 8; Refit: 15; Variant weapons: irpulse_fighter, pack_mini_vulcan.
- **junk_pirates_cleat_wing** — Role: BOMBER; Craft: 2; OP: 8; Refit: 15; Variant weapons: junk_pirates_bangpod, junk_pirates_scatterpd.
- **junk_pirates_spike_wing** — Role: FIGHTER; Craft: 3; OP: 7; Refit: 15; Variant weapons: lightmortar, pack_mini_vulcan, swarmer_fighter.
- **junk_pirates_splinter_wing** — Role: INTERCEPTOR; Craft: 4; OP: 8; Refit: 15; Variant weapons: pack_mini_vulcan, pack_mini_vulcan, lightmortar.
- **syndicate_asp_constrictor_wing** — Role: FIGHTER; Craft: 2; OP: 10; Refit: 12; Variant weapons: swarmer_fighter, swarmer_fighter, pack_mini_vulcan, irpulse.
- **syndicate_asp_venom_wing** — Role: INTERCEPTOR; Craft: 3; OP: 8; Refit: 8; Variant weapons: swarmer_fighter, syndicate_asp_taclaser_f, syndicate_asp_taclaser_f.
- **syndicate_asp_bite_wing** — Role: INTERCEPTOR; Craft: 4; OP: 8; Refit: 7; Variant weapons: lrpdlaser.
- **syndicate_asp_death_rattle_wing** — Role: SUPPORT; Craft: 2; OP: 10; Refit: 12; Variant weapons: flak, pdlaser.
- **junk_pirates_phase_drone** — Role: INTERCEPTOR; Craft: 3; OP: 0; Refit: 5; Variant weapons: junk_pirates_ioncannon_fighter.
- **pack_drone_ion** — Role: FIGHTER; Craft: 1; OP: 0; Refit: 20; Variant weapons: ioncannon.
- **junk_pirates_tnt_drone** — Role: FIGHTER; Craft: 5; OP: 0; Refit: 10; Variant weapons: lightag.
- **junk_pirates_welding_drone** — Role: SUPPORT; Craft: 5; OP: 0; Refit: 5; Variant weapons: lrpdlaser.
- **junk_pirates_insult_drone** — Role: FIGHTER; Craft: 3; OP: 0; Refit: 12; Variant weapons: phasebeam.
- **pack_felix_drone** — Role: FIGHTER; Craft: 2; OP: 0; Refit: 10; Variant weapons: irpulse_fighter.
- **pack_drone_gunship_wing** — Role: INTERCEPTOR; Craft: 4; OP: 9; Refit: 12; Variant weapons: pack_mini_vulcan.
- **pack_gunship_wing** — Role: FIGHTER; Craft: 2; OP: 9; Refit: 14; Variant weapons: pack_swarmer_gunship, pack_mini_vulcan, pack_mini_vulcan.
- **pack_bomber_wing** — Role: BOMBER; Craft: 2; OP: 15; Refit: 15; Variant weapons: pack_torp, pack_torp, pdlaser.
- **pack_pressure_gunship_wing** — Role: FIGHTER; Craft: 2; OP: 9; Refit: 13; Variant weapons: pack_mini_ripsaw, pack_mini_ripsaw.
- **pack_shock_gunship_wing** — Role: FIGHTER; Craft: 2; OP: 13; Refit: 18; Variant weapons: shredder, pack_lightag.
- **junk_pirates_orbweaver_wing** — Role: FIGHTER; Craft: 1; OP: 12; Refit: 15; Variant weapons: lightmortar, lightmortar.
- **junk_pirates_latrodectus_wing** — Role: INTERCEPTOR; Craft: 2; OP: 12; Refit: 15; Variant weapons: lightdualmg, ioncannon.
- **junk_pirates_tnt_ac_drone_wing** — Role: FIGHTER; Craft: 5; OP: 0; Refit: 10; Variant weapons: lightac.

### Weapons and internal projectiles

- **Cutlass** — ID: junk_pirates_cutlass; Range: 600; Damage: 75; EMP: 25; Type: ENERGY; OP: 9.
- **Scatter PD Laser** — ID: junk_pirates_scatterpd; Range: 400; Damage: 40; Type: FRAGMENTATION; OP: 5; Hints / availability: PD.
- **Light Excimer** — ID: junk_pirates_lexcimer; Range: 500; Damage: 150 DPS; Type: ENERGY; OP: 4.
- **Grape Cannon** — ID: junk_pirates_grapeshot; Range: 800; Damage: 400; Type: FRAGMENTATION; OP: 15; Ammo: 16; Hints / availability: DO_NOT_AIM, ANTI_FTR.
- **Grape Launcher** — ID: junk_pirates_grapeshot_m; Range: 800; Damage: 400; Type: FRAGMENTATION; OP: 9; Ammo: 14; Hints / availability: DO_NOT_AIM, ANTI_FTR.
- **Grapeshot** — ID: junk_pirates_grapeshot_s; Range: 800; Damage: 400; Type: FRAGMENTATION; OP: 5; Ammo: 5; Hints / availability: DO_NOT_AIM, ANTI_FTR.
- **PICA** — ID: junk_pirates_pica; Range: 700; Damage: 260; EMP: 75; Type: ENERGY; Hints / availability: SYSTEM.
- **Scorpion** — ID: junk_pirates_scorpion; Range: 800; Damage: 210; EMP: 60; Type: ENERGY; Ammo: 8; Hints / availability: SYSTEM.
- **Haymaker** — ID: junk_pirates_haymaker; Range: 600; Damage: 500; EMP: 250; Type: ENERGY; OP: 15; Ammo: 1; Hints / availability: SYSTEM.
- **Haymaker (Blue)** — ID: junk_pirates_haymaker_blue; Range: 650; Damage: 650; EMP: 325; Type: ENERGY; Ammo: 1; Hints / availability: SYSTEM.
- **Stygian Drill** — ID: junk_pirates_welder; Range: 800; Damage: 1000 DPS; EMP: 50; Type: FRAGMENTATION; OP: 20; Hints / availability: SYSTEM.
- **Ripsaw** — ID: pack_ripsaw; Range: 700; Damage: 45; Type: KINETIC; Hints / availability: SYSTEM.
- **Ripsaw (Mini)** — ID: pack_mini_ripsaw; Range: 550; Damage: 45; Type: KINETIC; OP: 10; Hints / availability: SYSTEM.
- **Typewriter** — ID: syndicate_asp_typewriter; Range: 550; Damage: 25; Type: KINETIC; Hints / availability: SYSTEM, PD.
- **Affenpinscher** — ID: pack_affenpinscher; Range: 800; Damage: 440 DPS; Type: ENERGY; Ammo: 12; Hints / availability: SYSTEM, PD, ANTI_FTR.
- **Swarmer SRM Launcher** — ID: pack_swarmer_gunship; Range: 1000; Damage: 75; Type: HIGH_EXPLOSIVE; OP: 4; Hints / availability: ANTI_FTR, DO_NOT_AIM, DO_NOT_CONSERVE, SYSTEM.
- **Light Assault Gun** — ID: pack_lightag; Range: 600; Damage: 40; Type: HIGH_EXPLOSIVE; OP: 5; Hints / availability: PD, PD_ALSO, SYSTEM.
- **Throb** — ID: junk_pirates_engine_throb; Hints / availability: SYSTEM.
- **Blinking Bay** — ID: junk_pirates_blinking_bay; Hints / availability: SYSTEM.
- **Plan-D** — ID: junk_pirates_bangpod; Range: 1400; Damage: 1300; EMP: 250; Type: HIGH_EXPLOSIVE; OP: 2; Ammo: 1; Hints / availability: STRIKE, SYSTEM.
- **Mag Bomb** — ID: pack_torp; Range: 1100; Damage: 1100; EMP: 300; Type: HIGH_EXPLOSIVE; OP: 2; Ammo: 1; Hints / availability: STRIKE, SYSTEM.
- **Mini Vulcan Cannon** — ID: pack_mini_vulcan; Range: 250; Damage: 25; Type: FRAGMENTATION; OP: 2; Hints / availability: PD, SYSTEM.
- **Electrostatic Chaff Dispenser** — ID: junk_pirates_electrochafflauncher; Range: 400; Damage: 10; EMP: 100; Type: ENERGY; Hints / availability: SYSTEM.
- **Electrostatic Chaff Dispenser** — ID: junk_pirates_electrochafflauncher_copy; Range: 400; Damage: 10; EMP: 100; Type: ENERGY; Hints / availability: SYSTEM.
- **Electrostatic Shock Beam** — ID: junk_pirates_electrobeam; Range: 1000; Damage: 166 DPS; EMP: 78; Type: ENERGY; OP: 9; Ammo: 12; Hints / availability: FIRE_WHEN_INEFFICIENT.
- **Scrap Autocannon** — ID: junk_pirates_scrapcannon; Range: 750; Damage: 250; Type: FRAGMENTATION; OP: 8.
- **Scrap Nailer** — ID: junk_pirates_scrapnailer; Range: 700; Damage: 60; Type: FRAGMENTATION; OP: 3.
- **Scrapjet Missile Rack** — ID: junk_pirates_junkjet_rack; Range: 1200; Damage: 200; Type: ENERGY; OP: 6; Ammo: 48; Hints / availability: DO_NOT_CONSERVE.
- **Scrapjet Missile Pod** — ID: junk_pirates_junkjet_pod; Range: 1200; Damage: 200; Type: ENERGY; OP: 10; Ammo: 48; Hints / availability: DO_NOT_CONSERVE.
- **Micro Scrapjet MLRS** — ID: junk_pirates_mlrs; Range: 1150; Damage: 200; Type: ENERGY; Ammo: 24; Hints / availability: SYSTEM, STRIKE, GUIDED_POOR.
- **Viper Pulse Cannon** — ID: syndicate_asp_viper; Range: 900; Damage: 250; EMP: 100; Type: ENERGY; OP: 0; Hints / availability: SYSTEM.
- **Tactical Laser (Fighter)** — ID: syndicate_asp_taclaser_f; Range: 600; Damage: 75 DPS; Type: ENERGY; OP: 0; Hints / availability: SYSTEM.
- **Ion Cannon (Medium Delay, Fighter)** — ID: junk_pirates_ioncannon_fighter; Range: 500; Damage: 25; EMP: 400; Type: ENERGY; OP: 6; Hints / availability: SYSTEM.

The ten standard and micro Scrapjet copy rows are replacement warheads, not ten separate launcher designs: `junk_pirates_junkjet_copy_frag`, `junk_pirates_junkjet_copy_explosive`, `junk_pirates_junkjet_copy_kinetic`, `junk_pirates_junkjet_copy_energy`, `junk_pirates_junkjet_copy_emp`, `junk_pirates_micro_junkjet_copy_frag`, `junk_pirates_micro_junkjet_copy_explosive`, `junk_pirates_micro_junkjet_copy_kinetic`, `junk_pirates_micro_junkjet_copy_energy`, `junk_pirates_micro_junkjet_copy_emp`. Decorative rows: 19.

### Custom ship systems

- **Phase Drones** — ID: junk_pirates_phase_drone; Uses: 15; Charge: 0; Down: 0; Cooldown: 3.
- **TNT Drones** — ID: junk_pirates_tnt_drone; Uses: 6; Regen: 0.1; Charge: 0; Down: 0; Cooldown: 3.
- **Welding Drones** — ID: junk_pirates_welding_drones; Uses: 2; Regen: 0.05; Charge: 0; Down: 0; Cooldown: 0.
- **Shield Management** — ID: pack_flux_divert; Charge: 1; Down: 1; Cooldown: 3.
- **Ion Drones** — ID: pack_drone_ion; Uses: 4; Charge: 0; Down: 0; Cooldown: 3.
- **Divert to Engines** — ID: pack_engine_divert; Charge: 2; Active: 5; Down: 1; Cooldown: 6.
- **Phase Skimmer** — ID: pack_skimmer; Charge: 0.25; Down: 0.75; Cooldown: 0.5.
- **Trilateral Augmentation** — ID: pack_trilat_algorithms; Charge: 0.5; Active: 8; Down: 0.5; Cooldown: 14.
- **Keflusker** — ID: pack_keflusker; Charge: 2; Active: 1.5; Down: 0.5; Cooldown: 4.
- **Electrostatic Chaff** — ID: junk_pirates_electrochafflauncher; Uses: 4; Regen: 0.1; Cooldown: 4.
- **Plug Jets** — ID: junk_pirates_burst_jets; Uses: 2; Regen: 0.08; Charge: 0.25; Active: 4; Down: 0.75; Cooldown: 6.
- **MERMAN** — ID: junk_pirates_kraken_retreat; Uses: 1; Regen: 0.125; Charge: 3; Active: 1.5; Down: 0.5; Cooldown: 8.
- **EMP Emitter** — ID: junk_pirates_delay_emp; Charge: 0.5; Active: 4; Down: 0.5; Cooldown: 9.
- **VIE Plug Jets** — ID: junk_pirates_cruiser_burst_jets; Uses: 2; Regen: 0.05; Charge: 0.1; Active: 1.5; Down: 0.5; Cooldown: 8.
- **Scrap Damper** — ID: junk_pirates_damper; Charge: 0.1; Active: 9; Down: 0.1; Cooldown: 21.
- **Heavy Interdiction Suite** — ID: junk_pirates_interdictor; Charge: 0.5; Down: 0.5; Cooldown: 28.
- **Heavy VIE Plug Jets** — ID: junk_pirates_heavy_burst_jets; Uses: 2; Regen: 0.04; Charge: 0.15; Active: 2; Down: 0.75; Cooldown: 10.
- **Alpha Call** — ID: pack_alpha_call; Charge: 0.5; Active: 8; Down: 1.0; Cooldown: 20.
- **Triforce Overdrive** — ID: pack_tri_overcharge; Charge: 0.3; Active: 6; Down: 0.5; Cooldown: 10.
- **Triforce Overdrive** — ID: pack_ridgeback_drive; Charge: 0.3; Active: 6; Down: 0.5; Cooldown: 10.
- **Mason Refractor** — ID: junk_pirates_mason_refractor; Charge: 0.3; Active: 3.5; Down: 0.5; Cooldown: 25.

### Hullmods

- **Overclocked** — ID: pack_overclocked_ca; Script: data.hullmods.OverclockedCA; Declared role: Increases supply maintenance cost.; Hidden: TRUE.
- **Overclocked** — ID: pack_overclocked_rh; Script: data.hullmods.OverclockedRH; Declared role: Increases supply maintenance cost.; Hidden: TRUE.
- **Overclocked** — ID: pack_overclocked_cb; Script: data.hullmods.OverclockedCB; Declared role: Increases maintenance and reduces peak CR duration.; Hidden: TRUE.
- **Pre-militarized Hullform** — ID: junk_pirates_premil; Script: data.hullmods.PreMil; Declared role: Increases ship sensor profile.; Hidden: TRUE.
- **Bullseye Suite** — ID: pack_bullseye_suite; Script: data.hullmods.BullseyeSuite; Declared role: Improves flux handling and mobility.; Hidden: TRUE.
- **ASP Syndicate Sponsored** — ID: syndicate_asp_mod; Script: data.hullmods.SyndicateAspTradeMod; Declared role: Expands flux capacity and reduces shield damage taken, but reduces flux dissipation.; Hidden: TRUE.
- **Integrated Point Defense AI** — ID: pack_dummy_point_defense_ai; Script: data.hullmods.PackDummyIntegratedPointDefenseAI; Declared role: All small non-missile weapons act as point-defense.; Hidden: TRUE.
- **Metastable Drive Field** — ID: junk_pirates_tangerine; Script: data.hullmods.JunkPiratesTangerine; Declared role: Speed boost at high flux, dangerous overloads.; Hidden: TRUE.
- **Shocking Behaviour** — ID: junk_pirates_shocking_behaviour; Script: data.hullmods.JunkPiratesShockingBehaviour; Declared role: Arcs electrical discharge to parent station at high flux.; Hidden: TRUE.
- **Octopus No Shields** — ID: junk_pirates_no_shields; Script: data.hullmods.JunkPiratesOctopus; Declared role: Prohibits shield hullmods due to external shield module.; Hidden: TRUE.
- **Wibble Wobble** — ID: junk_pirates_wibble_wobble; Script: data.hullmods.JunkPiratesWibbleWobble; Declared role: Improvised gyroscopic stabilizers cause slight module sway.; Hidden: TRUE.
- **Wobble Wibble** — ID: junk_pirates_wobble_wibble; Script: data.hullmods.JunkPiratesWobbleWibble; Declared role: Severe gyroscopic misalignment causes pronounced module sway.; Hidden: TRUE.
- **Blue Zapper** — ID: junk_pirates_tangerine_blue; Script: data.hullmods.JunkPiratesTangerineBlue; Declared role: Discharges high-flux EMP arcs at nearby enemies, missiles, and chaff.; Hidden: TRUE.
- **Born with a Silver Spanner** — ID: CC_junk_pirates; Script: data.hullmods.CCJunkPirates; Declared role: Increases peak operating time and reduces CR degradation rate.; Hidden: TRUE.
- **Survival Instincts** — ID: CC_pack; Script: data.hullmods.CCPack; Declared role: Reduces ship sensor profile.; Hidden: TRUE.
- **Corporate Discipline** — ID: CC_syndicate_asp; Script: data.hullmods.CCSyndicateAsp; Declared role: Increases maximum combat readiness and flux dissipation.; Hidden: TRUE.
- **P.A.C.K. Mesh** — ID: pack_mesh; Script: data.hullmods.JunkPiratesPackMesh; Declared role: Fleet bonuses based on diverse P.A.C.K. hulls deployed.; Hidden: TRUE.
- **Spinerette Base Fix** — ID: junk_pirates_spinerette_base_fix; Script: data.hullmods.JunkPiratesSpineretteBaseFix; Declared role: Internal station module priority controller.; Hidden: TRUE.
- **Scrap Damper (Passive)** — ID: junk_pirates_damper_hullmod; Script: data.hullmods.JunkPiratesDamperHullMod; Declared role: Passively reduces damage taken; boosted while Scrap Damper is active.; Hidden: TRUE.
- **Heavy Interdiction Housing** — ID: junk_pirates_interdictor_housing; Script: data.hullmods.JunkPiratesInterdictorHousing; Declared role: Reduces max CR by 15%.; Hidden: TRUE.
- **ASP Vigilance Modification** — ID: syndicate_asp_vigilance_restrict; Script: data.hullmods.SyndicateAspVigilanceRestrictor; Hidden: TRUE.

## Roster identity in practice

Junk Pirates combine chaff-launcher frigates and destroyers such as Sickle, Clam, Mandarine and Scythe with Plug Jets ships such as Clementine and Satsuma. Boxer and Boxenstein are slower armored brawlers; Jackdaw provides a concentrated scrap-weapon test; Octopus and Orca supply carrier roles. Kraken and The Reaper are unusual capital centrepieces. The Tangerine variants express volatile prototype engineering, while the Stoats provide logistics.

P.A.C.K. combines Wirefox, Schnauzer and Bedlington screens with Ridgeback workship hybrids, armored Pitbull and BRT destroyers, Mastiff and Bully Kutta cruisers, and the Bulldog command ship. Mesh and Alpha Call support a formation identity, while the carrier and gunship wings supply coordinated coverage. Canebianco and Bullseye variants should be assessed as refits with different costs and equipment, not automatically as independent factions.

ASP's Diamondback combat freighters connect courier operations to combat. Copperhead, Hognose and Gigantophis offer carrier and Familia combat variants; King Cobra provides the high-end flagship. The ASP Cerberus, Hammerhead, Mercury and Vigilance reinforce the corporate-refit theme. Its Hood and Fang interceptors and Coil and Rattle escorts support an organised carrier screen.

The equipment inventory includes internal drone wings, station modules and replacement warheads. Their presence does not mean they are ordinary mountable or purchasable equipment.

## Verification limits

The review reflects the working-tree CSV rows, faction doctrine and updated known/priority pools, the main scrap and combat scripts, fighter variant weapon lists, and key hullmod scripts. The changed Java compiled; API-level tests covered chaff behavior and data checks covered CSV widths and priority weapon references. It did not simulate generated fleet frequencies, evaluate every individual skin or preset variant in battle, or measure performance, actual damage application, and AI effectiveness. The census is a starting point for that deeper balance audit, not a claim that every asset or every interaction has been dynamically verified.
