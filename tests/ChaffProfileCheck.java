import data.scripts.plugins.ChaffProfile;

/** Checks the preserved gameplay profiles without reading weapon tooltip text. */
public class ChaffProfileCheck {
    private static void check(String id, int chance, int min, int max) {
        ChaffProfile profile = ChaffProfile.forWeapon(id);
        if (profile.chancePercent != chance || profile.min != min || profile.max != max) {
            throw new AssertionError("Unexpected chaff profile for " + id);
        }
    }

    public static void main(String[] args) {
        for (String id : new String[]{"junk_pirates_scrapcannon", "junk_pirates_scrapnailer",
                "junk_pirates_junkjet_rack", "junk_pirates_junkjet_pod", "junk_pirates_mlrs"}) {
            check(id, 20, 6, 8);
        }
        for (String family : new String[]{"junk_pirates_junkjet_copy_", "junk_pirates_junkjet_pod_copy_",
                "junk_pirates_micro_junkjet_copy_"}) {
            for (String type : new String[]{"frag", "explosive", "kinetic", "energy", "emp"}) {
                check(family + type, 20, 6, 8);
            }
        }
        check("junk_pirates_electrobeam", 100, 1, 1);
        check("unknown_weapon", 100, 1, 1);
        System.out.println("Chaff profiles passed");
    }
}
