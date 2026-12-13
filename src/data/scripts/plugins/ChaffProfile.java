package data.scripts.plugins;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Gameplay parameters independent of display and localization text. */
public final class ChaffProfile {
    public final int chancePercent;
    public final int min;
    public final int max;
    private static final ChaffProfile DEFAULT = new ChaffProfile(100, 1, 1);
    private static final ChaffProfile SCRAP = new ChaffProfile(20, 6, 8);
    private static final Map<String, ChaffProfile> PROFILES;

    static {
        Map<String, ChaffProfile> profiles = new HashMap<>();
        for (String id : new String[] {
            "junk_pirates_scrapcannon", "junk_pirates_scrapnailer",
            "junk_pirates_junkjet_rack", "junk_pirates_junkjet_pod", "junk_pirates_mlrs"
        }) profiles.put(id, SCRAP);
        for (String family : new String[] {"junk_pirates_junkjet_copy_",
                "junk_pirates_junkjet_pod_copy_", "junk_pirates_micro_junkjet_copy_"}) {
            for (String type : new String[] {"frag", "explosive", "kinetic", "energy", "emp"}) {
                profiles.put(family + type, SCRAP);
            }
        }
        PROFILES = Collections.unmodifiableMap(profiles);
    }

    private ChaffProfile(int chancePercent, int min, int max) {
        this.chancePercent = chancePercent;
        this.min = min;
        this.max = max;
    }

    public static ChaffProfile forWeapon(String weaponId) {
        ChaffProfile profile = PROFILES.get(weaponId);
        return profile == null ? DEFAULT : profile;
    }
}
