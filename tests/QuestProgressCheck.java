import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.util.Misc;
import data.campaign.intel.misc.HypercubeDiscoveryIntel;
import data.campaign.intel.misc.YorkDiscoveryIntel;
import data.scripts.campaign.rulecmd.JP_YorkBar_Cmd;
import java.lang.reflect.*;
import java.util.*;

public class QuestProgressCheck {
 static Object proxy(Class<?> cls, InvocationHandler handler) { return Proxy.newProxyInstance(cls.getClassLoader(), new Class<?>[]{cls}, handler); }
 static Object zero(Class<?> t) { if(t==boolean.class)return false; if(t==int.class)return 0; if(t==float.class)return 0f; return null; }
 static MemoryAPI memory(Map<String,Object> data) { return (MemoryAPI) proxy(MemoryAPI.class,(p,m,a)->{
  switch(m.getName()) { case "set": data.put((String)a[0],a[1]); return null; case "get":return data.get(a[0]); case "getBoolean":return Boolean.TRUE.equals(data.get(a[0])); case "contains":return data.containsKey(a[0]); } return zero(m.getReturnType()); }); }
 static void check(boolean value,String message) {if(!value)throw new AssertionError(message);}
 static boolean action(String name) {return new JP_YorkBar_Cmd().execute("test",null,Collections.singletonList(new Misc.Token(name,Misc.TokenType.LITERAL)),Collections.emptyMap());}
 public static void main(String[] args) {
  Map<String,Object> globalData=new HashMap<>(),cubeData=new HashMap<>(),stationData=new HashMap<>();
  MemoryAPI global=memory(globalData), cubeMemory=memory(cubeData), stationMemory=memory(stationData);
  SectorEntityToken cube=(SectorEntityToken)proxy(SectorEntityToken.class,(p,m,a)->m.getName().equals("getMemoryWithoutUpdate")?cubeMemory:zero(m.getReturnType()));
  SectorEntityToken station=(SectorEntityToken)proxy(SectorEntityToken.class,(p,m,a)->m.getName().equals("getMemoryWithoutUpdate")?stationMemory:zero(m.getReturnType()));
  StarSystemAPI breh=(StarSystemAPI)proxy(StarSystemAPI.class,(p,m,a)->m.getName().equals("getEntityById")?cube:zero(m.getReturnType()));
  StarSystemAPI york=(StarSystemAPI)proxy(StarSystemAPI.class,(p,m,a)->m.getName().equals("getEntityById")?station:zero(m.getReturnType()));
  com.fs.starfarer.api.campaign.comm.IntelManagerAPI intel=(com.fs.starfarer.api.campaign.comm.IntelManagerAPI)proxy(com.fs.starfarer.api.campaign.comm.IntelManagerAPI.class,(p,m,a)->zero(m.getReturnType()));
  SectorAPI sector=(SectorAPI)proxy(SectorAPI.class,(p,m,a)->{switch(m.getName()){case "getMemoryWithoutUpdate":return global;case "getIntelManager":return intel;case "getStarSystem":return "York".equals(a[0])?york:breh;}return zero(m.getReturnType());});
  Global.setSector(sector);
  check(!action("isHypercubeSolved"),"initial cube");cubeData.put("$hypercube_completed",true);check(action("isHypercubeSolved"),"cube entity recovery");cubeData.clear();globalData.put("$global.jp_hypercube_solved_global",true);check(action("isHypercubeSolved"),"legacy cube flag");
  check(!action("isQuestComplete"),"initial cathedral");stationData.put("$alphaCoreSlotted",true);check(action("isQuestComplete"),"cathedral entity recovery");stationData.clear();globalData.put("$global.jp_york_quest_complete_global",true);check(action("isQuestComplete"),"legacy cathedral flag");
  globalData.put("$jp_hypercube_coordinates_known",true);globalData.put("$jp_york_coordinates_known",true);check(HypercubeDiscoveryIntel.hasIntel(),"permanent cube discovery");check(YorkDiscoveryIntel.hasIntel(),"permanent york discovery");
  globalData.put("$global.jp_quest_fully_complete",true);check(!action("completeQuest"),"reward cannot repeat");
  System.out.println("Quest discovery persistence, legacy progress, and repeat reward guard passed");
 }
}
