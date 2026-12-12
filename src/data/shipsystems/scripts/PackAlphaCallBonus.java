package data.shipsystems.scripts;

import com.fs.starfarer.api.combat.MutableStat;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Keeps overlapping Alpha Call damage buffs from stacking. */
final class PackAlphaCallBonus {
    private static final String MODIFIER = "pack_alpha_call_damage";
    private static final Map<MutableStat, Map<String, Float>> SOURCES = new WeakHashMap<>();

    private PackAlphaCallBonus() { }

    static void set(MutableStat stat, String source, float bonus) {
        Map<String, Float> sources = SOURCES.get(stat);
        if (bonus > 0f) {
            if (sources == null) {
                sources = new HashMap<>();
                SOURCES.put(stat, sources);
            }
            sources.put(source, bonus);
        } else if (sources != null) {
            sources.remove(source);
        }
        if (sources == null || sources.isEmpty()) {
            SOURCES.remove(stat);
            stat.unmodifyPercent(MODIFIER);
            return;
        }
        float strongest = 0f;
        for (float value : sources.values()) strongest = Math.max(strongest, value);
        stat.modifyPercent(MODIFIER, strongest);
    }
}
