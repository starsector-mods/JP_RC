import com.fs.starfarer.api.combat.*;
import data.scripts.plugins.JunkPiratesElectroChaffAndJunkjetPlugin;
import java.lang.reflect.*;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;
public class ChaffPerfCheck {
 static Object zero(Class<?> c) { if(c==boolean.class)return false; if(c==int.class)return 0; if(c==float.class)return 0f;return null; }
 static <T> T proxy(Class<T> c,InvocationHandler h){return c.cast(Proxy.newProxyInstance(c.getClassLoader(),new Class[]{c},h));}
 static DamagingProjectileAPI projectile(String id) {
  return proxy(DamagingProjectileAPI.class,(p,m,a)->{
   if(m.getName().equals("getProjectileSpecId"))return id;
   if(m.getName().equals("getLocation"))return new Vector2f();
   if(m.getName().equals("getFacing"))return 0f;
   if(m.getName().equals("hashCode"))return System.identityHashCode(p);
   if(m.getName().equals("equals"))return p==a[0];
   return zero(m.getReturnType());
  });
 }
 public static void main(String[] args)throws Exception {
  List<DamagingProjectileAPI> list=new ArrayList<>();for(int i=0;i<100;i++)list.add(projectile("ordinary"));
  list.add(projectile("junk_pirates_electrochaff"));list.add(projectile("junk_pirates_junkjet_missile"));list.add(projectile("junk_pirates_micro_junkjet_missile"));
  Map<String,Object> data=new HashMap<>();List<String> spawned=new ArrayList<>();int[] checks={0};
  CombatEngineAPI engine=proxy(CombatEngineAPI.class,(p,m,a)->{
   switch(m.getName()) {
    case "getCustomData":return data;
    case "getProjectiles":return list;
    case "isEntityInPlay":checks[0]++;return list.contains(a[0]);
    case "removeEntity":list.remove(a[0]);return null;
    case "spawnProjectile":spawned.add((String)a[2]);list.add(projectile("spawned"));return null;
   } return zero(m.getReturnType());
  });
  JunkPiratesElectroChaffAndJunkjetPlugin plugin=new JunkPiratesElectroChaffAndJunkjetPlugin();plugin.init(engine);plugin.advance(.016f,Collections.emptyList());
  if(spawned.size()!=3 || !spawned.get(0).equals("junk_pirates_electrochafflauncher_copy") || !spawned.get(1).startsWith("junk_pirates_junkjet_copy_") || !spawned.get(2).startsWith("junk_pirates_micro_junkjet_copy_"))throw new AssertionError(spawned);
  if(checks[0]!=3)throw new AssertionError("Unrelated entities queried: "+checks[0]);
  if(list.size()!=103)throw new AssertionError("Concurrent modification or wrong counts: "+list.size());
  Set<MissileAPI> view=JunkPiratesElectroChaffAndJunkjetPlugin.getChaff();
  if(view!=JunkPiratesElectroChaffAndJunkjetPlugin.getChaff())throw new AssertionError("view not reused");
  try {view.clear();throw new AssertionError("view is mutable");}catch(UnsupportedOperationException expected){}
  System.out.println("PASS: live projectile list mutation, replacement order/count, 3/103 in-play checks, immutable cached view");
 }
}
