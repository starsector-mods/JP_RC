package data.shipsystems.ai;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.IntervalUtil;
import data.shipsystems.scripts.JunkPiratesFalseDistress;
import org.lazywizard.lazylib.combat.AIUtils;
import org.lwjgl.util.vector.Vector2f;

public class JunkPiratesFalseDistressAI implements ShipSystemAIScript {
    private ShipAPI ship;
    private CombatEngineAPI engine;
    private final IntervalUtil interval = new IntervalUtil(0.3f, 0.5f);
    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship; this.engine = engine;
    }
    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        interval.advance(amount);
        if (!interval.intervalElapsed() || !AIUtils.canUseSystemThisFrame(ship)) return;
        for (ShipAPI candidate : AIUtils.getNearbyEnemies(ship, JunkPiratesFalseDistress.RANGE + 400f)) {
            if (JunkPiratesFalseDistress.valid(ship, candidate, engine)) {
                ship.setShipTarget(candidate);
                ship.useSystem();
                return;
            }
        }
    }
}
