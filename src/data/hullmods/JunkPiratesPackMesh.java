package data.hullmods;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

public class JunkPiratesPackMesh extends BaseHullMod {
    public static final float SMOD_SPEED_BONUS = 5f;

    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        if (isSMod(stats)) stats.getMaxSpeed().modifyPercent(id, SMOD_SPEED_BONUS);
    }

    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) return "3%";
        if (index == 1) return "4%";
        if (index == 2) return "5%";
        if (index == 3) return (int) PackMeshFighterPlugin.FIRE_RATE_BONUS + "%";
        return null;
    }

    @Override
    public String getSModDescriptionParam(int index, HullSize hullSize) {
        return index == 0 ? (int) SMOD_SPEED_BONUS + "%" : null;
    }

    @Override
    public boolean hasSModEffect() { return true; }

    @Override
    public void advanceInCombat(ShipAPI ship, float amount) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.getCustomData().containsKey(PackMeshFighterPlugin.KEY)) return;
        PackMeshFighterPlugin controller = new PackMeshFighterPlugin();
        engine.getCustomData().put(PackMeshFighterPlugin.KEY, controller);
        engine.addPlugin(controller);
    }
}
