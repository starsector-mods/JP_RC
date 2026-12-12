package data.hullmods;

import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Applies the mesh fighter bonus only while the fighter's carrier has an active mesh. */
public class PackMeshFighterPlugin extends BaseEveryFrameCombatPlugin {
    public static final String KEY = "pack_mesh_fighter_plugin";
    public static final float FIRE_RATE_BONUS = 10f;
    private static final String MODIFIER = "pack_mesh_fighter_rate";
    private final Set<ShipAPI> boosted = new HashSet<>();
    private CombatEngineAPI engine;

    @Override
    public void init(CombatEngineAPI engine) { this.engine = engine; }

    private void clear(ShipAPI fighter) {
        fighter.getMutableStats().getBallisticRoFMult().unmodify(MODIFIER);
        fighter.getMutableStats().getEnergyRoFMult().unmodify(MODIFIER);
    }

    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        if (engine == null || engine.isPaused()) return;
        Set<ShipAPI> current = new HashSet<>();
        for (ShipAPI fighter : engine.getShips()) {
            if (fighter == null || !fighter.isFighter() || !fighter.isAlive() || fighter.isHulk()
                    || fighter.getWing() == null) continue;
            ShipAPI carrier = fighter.getWing().getSourceShip();
            if (carrier == null || !carrier.isAlive() || carrier.isHulk() || !engine.isEntityInPlay(carrier)
                    || carrier.getVariant() == null || !carrier.getVariant().hasHullMod("pack_mesh")
                    || !Boolean.TRUE.equals(engine.getCustomData().get("meshActive" + carrier.getId()))) continue;
            fighter.getMutableStats().getBallisticRoFMult().modifyPercent(MODIFIER, FIRE_RATE_BONUS);
            fighter.getMutableStats().getEnergyRoFMult().modifyPercent(MODIFIER, FIRE_RATE_BONUS);
            current.add(fighter);
        }
        for (ShipAPI fighter : boosted) if (!current.contains(fighter)) clear(fighter);
        boosted.clear();
        boosted.addAll(current);
    }
}
