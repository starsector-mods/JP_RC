package data.scripts.weapons;

import com.fs.starfarer.api.combat.BeamAPI;
import com.fs.starfarer.api.combat.BeamEffectPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.util.IntervalUtil;
import static data.scripts.plugins.JunkPiratesElectroChaffAndJunkjetPlugin.JP_DEBUG;
import data.scripts.plugins.JunkPiratesElectroChaffAndJunkjetPlugin;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import static data.scripts.plugins.JunkPiratesElectroChaffAndJunkjetPlugin.log;
import org.lwjgl.util.vector.Vector2f;

public class JunkPiratesElectrostaticBeamOnHitEffect implements BeamEffectPlugin {

    // amount to reduce burst length by for calculating crit interval, and increase it by for calculating crit chance
    private static final float TIME_MOD = 0.05f;
    private static final float CHAFF_SEARCH_RANGE = 600f;

    private IntervalUtil fireInterval = null;
    private boolean chaffConsumedThisPulse = false;

    public void advance(float amount, CombatEngineAPI engine, BeamAPI beam) {
        CombatEntityAPI target = beam.getDamageTarget();
        if (beam.getBrightness() < 1f) {
            chaffConsumedThisPulse = false;
        }

        // initialize crit stuff
        float burstLength = beam.getWeapon().getSpec().getDerivedStats().getBurstFireDuration();
        float intervalLength = burstLength - TIME_MOD;
        float critChance = burstLength + TIME_MOD;

        // initialize fire interval for THIS SPECIFIC BEAM/WEAPON
        if (fireInterval == null) {
            fireInterval = new IntervalUtil(intervalLength, intervalLength);
            if (JP_DEBUG) {
                log.info(String.format("initialized fireInterval of [%s] seconds with [%s] critChance for [%s]", intervalLength, critChance, beam.getWeapon()));
            }
        }

        // don't trigger on hits to things that aren't ships, or hits to shield
        if (target instanceof ShipAPI && beam.getBrightness() >= 1f) {
            ShipAPI targetShip = (ShipAPI) target;
            boolean shieldHit = targetShip.getShield() != null && targetShip.getShield().isOn()
                    && targetShip.getShield().isWithinArc(beam.getTo());

            if (!shieldHit && !targetShip.isHulk()) {
                // Chaff reacts to an exposed hit independently of the beam's random arc.
                List<MissileAPI> nearbyChaff = new ArrayList<>();
                if (!chaffConsumedThisPulse) {
                    for (MissileAPI missile : JunkPiratesElectroChaffAndJunkjetPlugin.getChaff()) {
                        if (beam.getSource() != null && missile.getOwner() == beam.getSource().getOwner()
                                && engine.isEntityInPlay(missile)
                                && MathUtils.isWithinRange(missile.getLocation(), target.getLocation(), target.getCollisionRadius() + CHAFF_SEARCH_RANGE)
                                && !JunkPiratesElectroChaffAndJunkjetPlugin.getChaffSpent().contains(missile)) {
                            nearbyChaff.add(missile);
                        }
                    }
                    nearbyChaff.sort(Comparator.comparingDouble(missile ->
                            MathUtils.getDistanceSquared(missile.getLocation(), target.getLocation())));
                    int consumeCount = (int) Math.ceil(nearbyChaff.size() * 0.75);
                    for (int i = 0; i < consumeCount; i++) {
                        JunkPiratesElectroChaffAndJunkjetPlugin.expendChaff(nearbyChaff.get(i), target, false);
                    }
                    chaffConsumedThisPulse = consumeCount > 0;
                }
                // Advance in combat time while the beam is actually hitting exposed armor or hull.
                fireInterval.advance(amount);

                // trigger every <interval> seconds
                // don't trigger if we're hitting a hulk (don't wanna waste chaff)
                if (fireInterval.intervalElapsed() && Math.random() < critChance) {
                    // spawn own pathetic arc
                    Vector2f dir = Vector2f.sub(beam.getTo(), beam.getFrom(), new Vector2f());
                    if (dir.lengthSquared() > 0) {
                        dir.normalise();
                    }
                    dir.scale(50f);
                    Vector2f point = Vector2f.sub(beam.getTo(), dir, new Vector2f());
                    float emp = beam.getDamage().getFluxComponent() * 2f;
                    float dam = beam.getDamage().getDamage() * 0.5f;
                    engine.spawnEmpArc(
                            beam.getSource(), point, beam.getDamageTarget(), beam.getDamageTarget(),
                            DamageType.ENERGY,
                            dam, // damage
                            emp, // emp 
                            69420f, // max range 
                            "tachyon_lance_emp_impact",
                            beam.getWidth() * 2f,
                            beam.getFringeColor(),
                            beam.getCoreColor());

                }
            }
        }
    }
}
