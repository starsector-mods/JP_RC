package data.shipsystems.scripts;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.util.Misc;
import java.awt.Color;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

/** Spoofs an emergency order to seize nearby warships. */
public class JunkPiratesFalseDistress extends BaseShipSystemScript {
    public static final float RANGE = 800f;
    public static final float DURATION = 30f;
    public static final String KEY = "junk_pirates_false_distress";
    private boolean fired;

    public static boolean valid(ShipAPI source, ShipAPI target, CombatEngineAPI engine) {
        if (source == null || target == null || engine == null || target == engine.getPlayerShip()) return false;
        if (!target.isAlive() || target.isHulk() || target.isStation() || target.isStationModule() || target.isFighter()) return false;
        if (target.getOwner() == source.getOwner() || (target.getOwner() != 0 && target.getOwner() != 1)) return false;
        if (target.getHullSize() != ShipAPI.HullSize.FRIGATE && target.getHullSize() != ShipAPI.HullSize.DESTROYER && target.getHullSize() != ShipAPI.HullSize.CRUISER) return false;
        if (target.getCustomData().containsKey(KEY)) return false;
        float range = source.getMutableStats().getSystemRangeBonus().computeEffective(RANGE);
        return Misc.getDistance(source.getLocation(), target.getLocation()) <= range + source.getCollisionRadius() + target.getCollisionRadius();
    }

    @Override
    public boolean isUsable(ShipSystemAPI system, ShipAPI ship) {
        return valid(ship, ship.getShipTarget(), Global.getCombatEngine());
    }
    @Override
    public String getInfoText(ShipSystemAPI system, ShipAPI ship) {
        if (system.isOutOfAmmo() || system.isActive() || system.isCoolingDown()) return null;
        return valid(ship, ship.getShipTarget(), Global.getCombatEngine()) ? "READY" : "TARGET FRIGATE, DESTROYER OR CRUISER";
    }
    @Override
    public void apply(MutableShipStatsAPI stats, String id, State state, float effectLevel) {
        if (!(stats.getEntity() instanceof ShipAPI)) return;
        if (state == State.IN && !fired) {
            fired = true;
            ShipAPI source = (ShipAPI) stats.getEntity();
            CombatEngineAPI engine = Global.getCombatEngine();
            ShipAPI selected = source.getShipTarget();
            if (valid(source, selected, engine)) {
                List<ShipAPI> targets = new ArrayList<>();
                targets.add(selected);
                List<ShipAPI> nearby = new ArrayList<>();
                for (ShipAPI candidate : engine.getShips()) {
                    if (candidate != selected && valid(source, candidate, engine)) nearby.add(candidate);
                }
                nearby.sort(Comparator.comparingDouble(candidate ->
                        Misc.getDistance(source.getLocation(), candidate.getLocation())));
                int frigates = selected.getHullSize() == ShipAPI.HullSize.FRIGATE ? 1 : 0;
                int destroyers = selected.getHullSize() == ShipAPI.HullSize.DESTROYER ? 1 : 0;
                int cruisers = selected.getHullSize() == ShipAPI.HullSize.CRUISER ? 1 : 0;
                boolean frigateGroup = selected.getHullSize() == ShipAPI.HullSize.FRIGATE;
                for (ShipAPI candidate : nearby) {
                    if ((candidate.getHullSize() == ShipAPI.HullSize.FRIGATE) != frigateGroup) continue;
                    switch (candidate.getHullSize()) {
                        case FRIGATE: if (frigates >= 2) continue; frigates++; break;
                        case DESTROYER: if (destroyers >= 1) continue; destroyers++; break;
                        case CRUISER: if (cruisers >= 1) continue; cruisers++; break;
                        default: continue;
                    }
                    targets.add(candidate);
                }
                if (source.getOwner() == 0 && engine.getPlayerShip() != null && Global.getSoundPlayer() != null) {
                    Global.getSoundPlayer().playUISound("ui_noise_static", 0.8f, 0.65f);
                }
                int number = 1;
                for (ShipAPI target : targets) {
                    Control control = new Control(source, target, engine, number++);
                    target.setCustomData(KEY, control);
                    control.start();
                    engine.addPlugin(control);
                }
                // Recheck guidance after every target has switched sides.
                for (ShipAPI target : targets) {
                    Control control = (Control) target.getCustomData().get(KEY);
                    if (control != null) control.updateProjectiles(control.hijackerOwner);
                }
            }
        }
    }
    @Override
    public void unapply(MutableShipStatsAPI stats, String id) { fired = false; }

    static void switchProjectiles(CombatEngineAPI engine, ShipAPI target, int owner) {
        for (DamagingProjectileAPI projectile : engine.getProjectiles()) {
            if (projectile.getSource() == target) projectile.setOwner(owner);
        }
        for (MissileAPI missile : engine.getMissiles()) {
            if (missile.getSource() != target) continue;
            missile.setOwner(owner);
            MissileAIPlugin ai = missile.getUnwrappedMissileAI();
            if (ai instanceof GuidedMissileAI) {
                GuidedMissileAI guided = (GuidedMissileAI) ai;
                CombatEntityAPI current = guided.getTarget();
                if (current != null && current.getOwner() == owner) {
                    guided.setTarget(Misc.findClosestShipEnemyOf(target, missile.getLocation(),
                            ShipAPI.HullSize.FRIGATE, 5000f, true));
                }
            }
        }
    }

    static final class Control extends BaseEveryFrameCombatPlugin {
        final ShipAPI source, target;
        final CombatEngineAPI engine;
        final int originalOwner, hijackerOwner, number;
        final boolean originalAlly;
        float elapsed;
        Control(ShipAPI source, ShipAPI target, CombatEngineAPI engine, int number) {
            this.source = source; this.target = target; this.engine = engine; this.number = number;
            originalOwner = target.getOwner(); hijackerOwner = source.getOwner(); originalAlly = target.isAlly();
        }
        void start() {
            target.setAlly(hijackerOwner == 0);
            target.setOwner(hijackerOwner);
            target.setShipTarget(null);
            updateProjectiles(hijackerOwner);
            if (target.getShipAI() != null) target.getShipAI().forceCircumstanceEvaluation();
            if (Global.getSoundPlayer() != null) {
                Global.getSoundPlayer().playSound("system_emp_emitter_impact", 0.7f, 0.7f,
                        target.getLocation(), target.getVelocity());
            }
            engine.addFloatingText(target.getLocation(), "HIJACKING SUITE", 32f, Color.ORANGE, target, 0f, 1f);
        }
        private void updateProjectiles(int owner) {
            switchProjectiles(engine, target, owner);
        }
        @Override
        public void advance(float amount, List<InputEventAPI> events) {
            if (engine.isPaused()) return;
            elapsed += amount;
            if (elapsed < DURATION && source.isAlive() && source.getOwner() == hijackerOwner && target.isAlive() && target != engine.getPlayerShip() && target.getOwner() == hijackerOwner) {
                target.setJitterUnder(KEY, Color.ORANGE, 0.7f, 4, 0f, 8f);
                if (hijackerOwner == 0 && engine.getPlayerShip() != null) {
                    int seconds = (int) Math.ceil(DURATION - elapsed);
                    engine.maintainStatusForPlayerShip(this, "graphics/icons/hullsys/interdictor_array.png",
                            "HiJaCk " + number + ": " + seconds + "s", "sIgNaL hOlDiNg", false);
                }
                return;
            }
            if (target.getCustomData().get(KEY) == this) target.removeCustomData(KEY);
            if (target.getOwner() == hijackerOwner) {
                target.setOwner(originalOwner);
                target.setAlly(originalAlly);
                target.setShipTarget(null);
                updateProjectiles(originalOwner);
                if (target.getShipAI() != null) target.getShipAI().forceCircumstanceEvaluation();
                if (target.isAlive() && target.getEngineController() != null) {
                    target.getEngineController().forceFlameout(true);
                    if (Global.getSoundPlayer() != null) {
                        Global.getSoundPlayer().playSound("system_temporalshell_off", 0.8f, 0.45f,
                                target.getLocation(), target.getVelocity());
                    }
                }
            }
            engine.removePlugin(this);
        }
    }
}
