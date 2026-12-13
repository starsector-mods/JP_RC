# JP_RC balance implementation checklist

This checklist tracks the balance review and implementation. Preserve faction identity, existing persistent IDs, and ship geometry by default. Campaign fleet points and combat deployment costs must be assessed separately. Numerical candidates remain provisional until tested in game.

## Current status

- [x] Initial audit and checklist committed in `5c1207c`; King Cobra base combat-cost fields corrected to the requested 38/40.
- [x] Preliminary inventory, structure, variant, skin and mechanics scripts executed in parallel; temporary scripts and reports are in `/tmp/jp-audit-run` and are not release artifacts.
- [x] Parse weapon specifications with the bundled `org.json` library: 64 pass directly; the remaining file parses after its `#` comments are removed for the test. Full game loader handling of that comment remains unverified.
- [ ] Verify effective DP and the current balance in Starsector. No runtime fleet, performance or existing-save migration tests have been completed for this balance pass.

## Phase 0 — Effective baseline

- [x] Record the starting commit (`03ff665`), mod version 3.6.3, and configured game version 0.98.5a-RC10.
- [x] Inventory 105 `.ship` hulls, 19 skins, 195 variants, 67 weapon-data entries, and 22 wing entries.
- [x] Check CSV row widths; strict JSON parsing passes for hulls, skins, variants, projectile files, and faction files.
- [x] Identify hulls and skins whose fleet-point and base recovery/deployment references differ.
- [ ] Reconcile 65 `.wpn` and 26 `.proj` files with the broader equipment inventory and account for internal entries.
- [ ] Resolve every hull and skin in the game, including effective deployment cost, mounted built-ins, fighter bays, and hull-size-specific modifiers.
- [ ] Establish comparable vanilla loadouts, dependency versions, and a repeatable game-performance baseline.

## Phase 1 — Correctness

- [x] Confirm chaff gameplay probability and quantity are derived from tooltip highlight text.
- [x] Replace tooltip-derived chaff parameters with explicit weapon profiles; compare all 67 existing weapon entries against their former parsed values. Unknown weapons now use the documented 100% / one-particle fallback instead of parsing custom tooltip text.
- [x] Confirm Bully Kutta Dogbox includes built-in Safety Overrides; intent and runtime behavior remain unverified.
- [x] Run a preliminary static OP audit. Raven, Reaper, Bulldog and Bulldog (BE) have at least 20 unspent OP in their listed mobile loadouts; determine whether intentional before changing them.
- [ ] Validate all variant slot compatibility, OP budgets, fighter complements, and referenced IDs with skin inheritance and Starsector's actual rules. Fighter/drone zero-OP and station module results are not ordinary over/under-budget errors.
- [ ] Validate internal equipment visibility, faction equipment pools, and references using Starsector-compatible parsers.
- [x] Verify the previous source/JAR class files match apart from the intentional chaff changes; rebuild to Java 17 in a temporary directory.
- [ ] Implement and test approved correctness fixes; preserve existing gameplay values and save identifiers where possible.
- [ ] Load, save, and reload representative existing saves; record versions and mod combinations. Save compatibility remains unverified.

## Phase 2 — Weapons and fighters

- [ ] Benchmark Scrapjet replacement damage, EMP, ammo/endurance and chaff production.
- [ ] Measure Affenpinscher interception and guidance disruption against representative missiles.
- [ ] Measure actual Grape submunition delivery, saturation and endurance.
- [ ] Account for built-in weapons when benchmarking their hulls.
- [ ] Measure fighter payload delivery, interception, replacement, uptime and carrier support by role.

## Phase 3 — Systems and fleet effects

- [ ] Test the existing Hijacking Suite at its requested 30-second duration, including ownership cleanup and counterplay. Do not shorten or replace it without an explicit decision.
- [ ] Test concurrent Mason Refractor effects and restoration of target state.
- [ ] Test Heavy Interdiction Suite reapplication and compatibility with external weapon-disable effects in game. API-mock tests confirm one-frame PD suppression does not change the persistent disable flag.
- [ ] Measure the existing centralized P.A.C.K. Mesh controller in mixed fleets before considering caps. API-mock tests cover activation, owner isolation, fighter bonus and cleanup.
- [ ] Evaluate Alpha Call, Overdrive, movement, phase and drone systems in isolation and in fleet combinations.

## Phase 4 — Hull and skin balance

- [x] Set King Cobra and King Cobra (F) base `supplies/rec` to 38 and 40, respectively, matching the previously requested combat deployment cost targets. Their FP remains 38 and 40.
- [ ] Confirm both effective deployment costs in game, including skills and other modifiers.
- [ ] Revisit earlier FP-only adjustments individually; do not synchronize all FP and DP fields automatically.
- [ ] Compare frigates and destroyers, then cruisers and capitals, using actual effective DP and equivalent fits.
- [ ] Review all specialist skins for intended trade-offs rather than strict upgrades.
- [ ] Test stations and modular bosses as complete encounters.

## Next execution order

1. Resolve effective hull and skin values and complete variant compatibility checks using the game's rules.
2. Confirm and fix correctness defects, beginning with the tooltip-dependent chaff values, while preserving existing behavior.
3. Establish repeatable vanilla comparisons and measure equipment, systems and fleet interactions before further numerical changes.
4. Revisit earlier fleet-point-only changes one hull at a time, then balance hulls and skins against effective deployment cost.

## Phase 5 — Validation and release

- [ ] Run equal-DP ship and mixed-fleet battles against vanilla; measure repeated outcomes, fighter uptime, missile interception and long-fight endurance.
- [ ] Profile large battles against the recorded baseline before adding optimization infrastructure.
- [ ] Verify no severe combat errors or lingering ownership, modifier or weapon state after effect expiration.
- [ ] Update descriptions, version metadata, changelog and built JAR when implementation warrants it.
- [ ] Document test coverage and unresolved limitations; commit and push completed changes.
