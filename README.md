# Junk Pirates / ASP / P.A.C.K.

Junk Pirates brings three factions to Starsector: the scavenger fleets of the Junk Pirates, the P.A.C.K. and its networked industrial ships, and the ASP Syndicate with its Familia enforcement arm.

## Compatibility and installation

- The current mod metadata targets **Starsector 0.98.5a-RC10** and version **3.6.3**.
- Install the mod in Starsector's `mods` directory and enable it in the launcher. GraphicsLib and LazyLib are required.
- Optional integrations require the corresponding mods. The Breh'Inni hand-placed wreck follows Survival Mode recovery restrictions.
- Existing-save migration has not been verified against an old campaign save. Back up saves before updating.

## Current gameplay

- The Orcenstein carries the Hijacking Suite: it can temporarily capture up to two frigates, or one destroyer and one cruiser, for up to 30 seconds. Its cooldown is 90 seconds. The Turbot keeps its Heavy Interdiction Suite.
- Scrapjets use varied warheads and electrostatic chaff. The Cutlass fires eight-shot energy bursts.
- P.A.C.K. Mesh rewards mixed fleets with shared bonuses; not every P.A.C.K. ship or specialist refit has Mesh.
- Campaign fleet points and combat deployment points are separate. King Cobra and King Cobra (F) have configured base deployment costs of 38 and 40; modifiers can change their effective costs.

## Testing and development

The mod builds for Java 17. API-mock checks have covered Mesh activation and cleanup, Interdictor weapon-disable ownership and chaff profiles. Live fleet balance, full performance and old-save migration remain unverified. See the [balance checklist](analysis/balance_implementation_checklist.md) for outstanding work and [changelog](CHANGELOG.md) for release history.

## Credits

- **mendonca:** The original creator and visionary behind the mod. Built the vast majority of the original ships, code, and content.
- **MesoTronik:** Custom Sounds, Quality Control, and original Flare code.
- **HELMUT, Dark.Revenant, & Avanitia:** Major historical balance feedback and testing.
- **Xenoargh:** Significant contributions to the Pitbull Sprite.
- **Versus The Ghost:** Provided the custom musical accompaniments.
- **NetworkPesci:** Valued community support and presence.
- **Histidine:** Critical insights that solved early procedural generation issues.
- **King Alfonzo:** Contributions to the Ridgeback sprite.
- **Vayra:** The mastermind behind the zany electrochaff mechanics and scrapjet missiles. For Kadur!
- **MShadowy:** Provided the complex vector mathematics that made the custom weapon code work.
