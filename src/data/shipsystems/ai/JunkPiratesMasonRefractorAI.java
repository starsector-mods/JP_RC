package data.shipsystems.ai;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAIScript;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.combat.ShipwideAIFlags;
import com.fs.starfarer.api.combat.ShipwideAIFlags.AIFlags;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;
import data.shipsystems.scripts.JunkPiratesMasonRefractorStats;
import org.lazywizard.lazylib.combat.AIUtils;
import org.lwjgl.util.vector.Vector2f;

public class JunkPiratesMasonRefractorAI implements ShipSystemAIScript {

    private ShipAPI ship;
    private ShipSystemAPI system;
    private ShipwideAIFlags flags;
    private CombatEngineAPI engine;
    private final IntervalUtil tracker = new IntervalUtil(0.25f, 0.40f);

    public static final float RANGE = JunkPiratesMasonRefractorStats.RANGE;

    @Override
    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
        this.flags = flags;
        this.engine = engine;
    }

    @Override
    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        if (engine == null || engine.isPaused() || ship == null || !ship.isAlive() || ship.isHulk() || system == null) {
            return;
        }
        tracker.advance(amount);
        if (!tracker.intervalElapsed()) {
            return;
        }

        if (!AIUtils.canUseSystemThisFrame(ship)) {
            return;
        }

        if (system.isOutOfAmmo() || system.isActive() || system.isCoolingDown()) {
            return;
        }

        // Keep some flux headroom after paying the actual activation cost.
        if (ship.getFluxTracker().getMaxFlux() <= 0f
                || (ship.getFluxTracker().getCurrFlux() + system.getFluxPerUse())
                        / ship.getFluxTracker().getMaxFlux() > 0.9f) {
            return;
        }

        // Find the most dangerous active enemy within range
        ShipAPI bestTarget = null;
        float highestThreatScore = 0f;
        Vector2f shipLoc = ship.getLocation();

        float maxRange = ship.getMutableStats() != null
                ? ship.getMutableStats().getSystemRangeBonus().computeEffective(RANGE)
                : RANGE;

        for (ShipAPI enemy : engine.getShips()) {
            if (enemy == null || !enemy.isAlive() || enemy.isHulk() || enemy.isShuttlePod()
                    || enemy.isFighter() || enemy.isDrone()
                    || enemy.getOwner() == ship.getOwner() || enemy.getOwner() == 100) {
                continue;
            }

            float dist = Misc.getDistance(shipLoc, enemy.getLocation());
            if (dist > maxRange + ship.getCollisionRadius() + enemy.getCollisionRadius()) {
                continue;
            }

            // Prioritize high-DP cruiser and destroyer brawlers
            float threat = enemy.getHullSpec().getFleetPoints();
            if (enemy.isCruiser()) threat *= 2.0f;
            else if (enemy.isDestroyer()) threat *= 1.4f;

            // Flux pressure makes a target more likely to overload during containment.
            if (enemy.getFluxTracker().isOverloaded()) {
                threat *= 0.5f;
            } else {
                threat *= 1f + enemy.getFluxTracker().getFluxLevel();
            }

            if (threat > highestThreatScore) {
                highestThreatScore = threat;
                bestTarget = enemy;
            }
        }

        if (bestTarget != null) {
            if (flags != null) flags.setFlag(AIFlags.TARGET_FOR_SHIP_SYSTEM, 1f, bestTarget);
            else ship.setShipTarget(bestTarget);
            ship.useSystem();
        }
    }
}
