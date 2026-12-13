package data.shipsystems.scripts;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.Misc;
import java.lang.reflect.*;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;

public class CompanionSelectionCheck {
    private static Object zero(Class<?> t) {
        if (t == boolean.class) return false;
        if (t == int.class) return 0;
        if (t == float.class) return 0f;
        return null;
    }
    private static Object proxy(Class<?> t, InvocationHandler h) {
        return Proxy.newProxyInstance(t.getClassLoader(), new Class<?>[]{t}, h);
    }
    private static ShipAPI ship(ShipAPI.HullSize size, int owner, float x, float y, boolean alive, boolean claimed) {
        Vector2f loc = new Vector2f(x,y);
        StatBonus bonus = new StatBonus();
        MutableShipStatsAPI stats = (MutableShipStatsAPI) proxy(MutableShipStatsAPI.class, (p,m,a) ->
                m.getName().equals("getSystemRangeBonus") ? bonus : zero(m.getReturnType()));
        return (ShipAPI) proxy(ShipAPI.class, (p,m,a)->{
            switch (m.getName()) {
                case "getLocation": return loc;
                case "getHullSize": return size;
                case "getOwner": return owner;
                case "getMutableStats": return stats;
                case "getCustomData": return claimed ? Collections.singletonMap(JunkPiratesFalseDistress.KEY, Boolean.TRUE) : Collections.emptyMap();
                case "isAlive": return alive;
            }
            return zero(m.getReturnType());
        });
    }
    private static ShipAPI legacy(ShipAPI source, ShipAPI selected, CombatEngineAPI engine) {
        List<ShipAPI> candidates = new ArrayList<>();
        for (ShipAPI candidate:engine.getShips()) if(candidate!=selected && JunkPiratesFalseDistress.valid(source,candidate,engine))candidates.add(candidate);
        candidates.sort(Comparator.comparingDouble(candidate -> Misc.getDistance(source.getLocation(),candidate.getLocation())));
        int frigates=selected.getHullSize()==ShipAPI.HullSize.FRIGATE?1:0;
        int destroyers=selected.getHullSize()==ShipAPI.HullSize.DESTROYER?1:0;
        int cruisers=selected.getHullSize()==ShipAPI.HullSize.CRUISER?1:0;
        boolean frigateGroup=selected.getHullSize()==ShipAPI.HullSize.FRIGATE;
        for(ShipAPI c:candidates){
            if((c.getHullSize()==ShipAPI.HullSize.FRIGATE)!=frigateGroup)continue;
            switch(c.getHullSize()){
                case FRIGATE:if(frigates>=2)continue;frigates++;break;
                case DESTROYER:if(destroyers>=1)continue;destroyers++;break;
                case CRUISER:if(cruisers>=1)continue;cruisers++;break;
                default:continue;
            }
            return c;
        }
        return null;
    }
    public static void main(String[] args) {
        com.fs.starfarer.api.Global.setSettings((com.fs.starfarer.api.SettingsAPI) proxy(com.fs.starfarer.api.SettingsAPI.class, (p,m,a) -> zero(m.getReturnType())));
        Random rand=new Random(17);ShipAPI source=ship(ShipAPI.HullSize.CRUISER,0,0,0,true,false);
        ShipAPI.HullSize[] sizes={ShipAPI.HullSize.FRIGATE,ShipAPI.HullSize.DESTROYER,ShipAPI.HullSize.CRUISER};
        for(int iteration=0;iteration<3000;iteration++){
            ShipAPI selected=ship(sizes[iteration%3],1,50,0,true,false);
            List<ShipAPI> vessels=new ArrayList<>();vessels.add(selected);
            for(int i=0;i<60;i++)vessels.add(ship(sizes[rand.nextInt(3)],rand.nextInt(3),rand.nextInt(2400)-1200,rand.nextInt(2400)-1200,rand.nextInt(10)!=0,rand.nextInt(9)==0));
            if(iteration%5==0){ShipAPI.HullSize size=sizes[iteration%3==0?0:iteration%3==1?2:1];vessels.add(ship(size,1,100,0,true,false));vessels.add(ship(size,1,-100,0,true,false));}
            CombatEngineAPI engine=(CombatEngineAPI)proxy(CombatEngineAPI.class,(p,m,a)->m.getName().equals("getShips")?vessels:zero(m.getReturnType()));
            ShipAPI before=legacy(source,selected,engine),after=JunkPiratesFalseDistress.findNearestCompanion(source,selected,engine);
            if(before!=after)throw new AssertionError("Mismatch iteration " + iteration);
        }
        System.out.println("3000 randomized nearest-companion comparisons passed");
    }
}
