package data.hullmods;

import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** One combat-scoped controller for mesh ships and their fighters. */
public class PackMeshFighterPlugin extends BaseEveryFrameCombatPlugin {
    public static final String KEY = "junk_pirates_pack_mesh_controller";
    public static final float FIRE_RATE_BONUS = 10f;
    private static final String FIGHTER_MODIFIER = "pack_mesh_fighter_rate";
    private static final float UPDATE_INTERVAL = 0.6f;
    private static final Object STATUS_KEY = new Object();
    private Set<ShipAPI> boostedFighters = new HashSet<>();
    private Set<ShipAPI> currentFighters = new HashSet<>();
    private Set<ShipAPI> boostedShips = new HashSet<>();
    private Set<ShipAPI> currentShips = new HashSet<>();
    private CombatEngineAPI engine;
    private float elapsed = UPDATE_INTERVAL;
    private String playerStatus;

    private static class FleetMesh {
        int ships;
        final Set<String> frigates = new HashSet<>();
        final Set<String> destroyers = new HashSet<>();
        final Set<String> cruisers = new HashSet<>();
    }

    @Override
    public void init(CombatEngineAPI engine) { this.engine = engine; }

    private static String modifier(ShipAPI ship) { return "pack_mesh_combat_" + ship.getId(); }
    private static void clearShip(ShipAPI ship) {
        MutableShipStatsAPI s = ship.getMutableStats();
        String id = modifier(ship);
        s.getMaxSpeed().unmodify(id); s.getMaxTurnRate().unmodify(id);
        s.getTurnAcceleration().unmodify(id); s.getAcceleration().unmodify(id);
        s.getDeceleration().unmodify(id); s.getBallisticWeaponRangeBonus().unmodify(id);
        s.getEnergyWeaponRangeBonus().unmodify(id); s.getShieldDamageTakenMult().unmodify(id);
    }
    private static void clearFighter(ShipAPI fighter) {
        fighter.getMutableStats().getBallisticRoFMult().unmodify(FIGHTER_MODIFIER);
        fighter.getMutableStats().getEnergyRoFMult().unmodify(FIGHTER_MODIFIER);
    }

    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        if (engine == null || engine.isPaused()) return;
        if (playerStatus != null) engine.maintainStatusForPlayerShip(STATUS_KEY,
                "graphics/icons/tactical/packMesh.png", "PACK Mesh", playerStatus, false);
        elapsed += amount;
        if (elapsed < UPDATE_INTERVAL) return;
        elapsed = 0f;
        Map<Integer, FleetMesh> fleets = new HashMap<>();
        List<ShipAPI> meshShips = new ArrayList<>();
        List<ShipAPI> fighters = new ArrayList<>();
        for (ShipAPI ship : engine.getShips()) {
            if (ship == null || !ship.isAlive() || ship.isHulk() || !engine.isEntityInPlay(ship)) continue;
            if (ship.isFighter()) { fighters.add(ship); continue; }
            ShipHullSpecAPI hullSpec = ship.getHullSpec();
            ShipVariantAPI variant = ship.getVariant();
            if (hullSpec == null || variant == null || !variant.hasHullMod("pack_mesh")) continue;
            meshShips.add(ship);
            FleetMesh fleet = fleets.computeIfAbsent(ship.getOwner(), ignored -> new FleetMesh());
            fleet.ships++;
            String hull = hullSpec.getBaseHullId();
            if (hull == null || hull.isEmpty()) hull = hullSpec.getHullId();
            if (ship.isFrigate()) fleet.frigates.add(hull);
            else if (ship.isDestroyer()) fleet.destroyers.add(hull);
            else if (ship.isCruiser()) fleet.cruisers.add(hull);
        }
        currentShips.clear();
        playerStatus = null;
        for (ShipAPI ship : meshShips) {
            FleetMesh fleet = fleets.get(ship.getOwner());
            if (fleet.ships < 2) continue;
            int range = 3 * fleet.frigates.size();
            int shield = 4 * fleet.destroyers.size();
            int speed = 5 * fleet.cruisers.size();
            String id = modifier(ship);
            MutableShipStatsAPI stats = ship.getMutableStats();
            float speedMult = 1f + speed / 100f;
            stats.getMaxSpeed().modifyMult(id, speedMult); stats.getMaxTurnRate().modifyMult(id, speedMult);
            stats.getTurnAcceleration().modifyMult(id, speedMult); stats.getAcceleration().modifyMult(id, speedMult);
            stats.getDeceleration().modifyMult(id, speedMult);
            stats.getBallisticWeaponRangeBonus().modifyPercent(id, range);
            stats.getEnergyWeaponRangeBonus().modifyPercent(id, range);
            stats.getShieldDamageTakenMult().modifyMult(id, 1f - shield / 100f);
            currentShips.add(ship);
            if (ship == engine.getPlayerShip()) playerStatus =
                    "Speed +" + speed + "%, Range +" + range + "%, Shield Dmg -" + shield + "%";
        }
        for (ShipAPI ship : boostedShips) if (!currentShips.contains(ship)) clearShip(ship);
        Set<ShipAPI> previousShips = boostedShips;
        boostedShips = currentShips;
        currentShips = previousShips;
        currentFighters.clear();
        for (ShipAPI fighter : fighters) {
            if (fighter.getWing() == null || !boostedShips.contains(fighter.getWing().getSourceShip())) continue;
            fighter.getMutableStats().getBallisticRoFMult().modifyPercent(FIGHTER_MODIFIER, FIRE_RATE_BONUS);
            fighter.getMutableStats().getEnergyRoFMult().modifyPercent(FIGHTER_MODIFIER, FIRE_RATE_BONUS);
            currentFighters.add(fighter);
        }
        for (ShipAPI fighter : boostedFighters) if (!currentFighters.contains(fighter)) clearFighter(fighter);
        Set<ShipAPI> previousFighters = boostedFighters;
        boostedFighters = currentFighters;
        currentFighters = previousFighters;
    }
}
