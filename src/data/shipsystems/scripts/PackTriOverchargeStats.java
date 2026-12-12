package data.shipsystems.scripts;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI.WeaponType;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import java.awt.Color;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.lazywizard.lazylib.combat.CombatUtils;

/** Boosts the ship’s weapon feeds, handling, and flux performance. */
public class PackTriOverchargeStats extends BaseShipSystemScript {

    public static final Object KEY_JITTER = new Object();

    // 1. Tripartite Firepower
    public static final float ROF_BONUS_PERCENT = 10f;
    public static final float MISSILE_ROF_PERCENT = 10f;
    public static final float WEAPON_FLUX_REDUCTION = 10f;
    public static final float DISSIPATION_BONUS_PERCENT = 10f;

    // 4. Weapon Handling
    public static final float WEAPON_TURN_BONUS = 10f;
    public static final float RECOIL_REDUCTION = 10f;

    // 5. Escort Drone Overdrive

    // Amber-orange weapon glow
    public static final Color WEAPON_GLOW = new Color(255, 185, 40, 255);

    @Override
    public void apply(MutableShipStatsAPI stats, String id, State state, float effectLevel) {
        ShipAPI ship = null;
        if (stats.getEntity() instanceof ShipAPI) {
            ship = (ShipAPI) stats.getEntity();
        } else {
            return;
        }

        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) {
            return;
        }

        // 1. Tripartite Weapon Acceleration across Ballistic, Energy, and Missile
        stats.getBallisticRoFMult().modifyPercent(id, ROF_BONUS_PERCENT * effectLevel);
        stats.getEnergyRoFMult().modifyPercent(id, ROF_BONUS_PERCENT * effectLevel);
        stats.getMissileRoFMult().modifyPercent(id, MISSILE_ROF_PERCENT * effectLevel);
        stats.getBallisticWeaponFluxCostMod().modifyMult(id, 1f - WEAPON_FLUX_REDUCTION * 0.01f * effectLevel);
        stats.getEnergyWeaponFluxCostMod().modifyMult(id, 1f - WEAPON_FLUX_REDUCTION * 0.01f * effectLevel);
        stats.getFluxDissipation().modifyPercent(id, DISSIPATION_BONUS_PERCENT * effectLevel);


        // 2. Weapon Handling & Recoil
        stats.getWeaponTurnRateBonus().modifyPercent(id, WEAPON_TURN_BONUS * effectLevel);
        stats.getMaxRecoilMult().modifyMult(id, 1f - (RECOIL_REDUCTION * 0.01f * effectLevel));
        stats.getRecoilPerShotMult().modifyMult(id, 1f - (RECOIL_REDUCTION * 0.01f * effectLevel));
        stats.getRecoilDecayMult().modifyPercent(id, RECOIL_REDUCTION * effectLevel);

        // 6. Visual FX: Weapon mount glow across all three mount types and engine flare
        if (effectLevel > 0) {
            ship.setWeaponGlow(
                    effectLevel,
                    WEAPON_GLOW,
                    EnumSet.of(WeaponType.BALLISTIC, WeaponType.ENERGY, WeaponType.MISSILE)
            );
            if (ship.getEngineController() != null) {
                ship.getEngineController().extendFlame(KEY_JITTER, 1.2f * effectLevel, 1.2f * effectLevel, 1.2f * effectLevel);
            }
        }
    }

    @Override
    public void unapply(MutableShipStatsAPI stats, String id) {
        stats.getBallisticRoFMult().unmodify(id);
        stats.getEnergyRoFMult().unmodify(id);
        stats.getMissileRoFMult().unmodify(id);
        stats.getBallisticWeaponFluxCostMod().unmodify(id);
        stats.getEnergyWeaponFluxCostMod().unmodify(id);
        stats.getFluxDissipation().unmodify(id);

        stats.getWeaponTurnRateBonus().unmodify(id);
        stats.getMaxRecoilMult().unmodify(id);
        stats.getRecoilPerShotMult().unmodify(id);
        stats.getRecoilDecayMult().unmodify(id);


    }

    @Override
    public StatusData getStatusData(int index, State state, float effectLevel) {
        if (state == State.IDLE || effectLevel <= 0f) return null;
        if (index == 0) {
            return new StatusData("triforce overdrive: +" + (int) ROF_BONUS_PERCENT + "% weapon fire rate", false);
        } else if (index == 1) {
            return new StatusData("-" + (int) WEAPON_FLUX_REDUCTION + "% weapon flux, +" + (int) DISSIPATION_BONUS_PERCENT + "% dissipation", false);
        } else if (index == 2) {
            return new StatusData("improved weapon tracking & recoil dampening", false);
        }
        return null;
    }
}
