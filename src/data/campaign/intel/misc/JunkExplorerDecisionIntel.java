package data.campaign.intel.misc;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.SectorMapAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import static com.fs.starfarer.api.util.Misc.ucFirst;
import data.scripts.campaign.fleets.JunkPiratesExplorerFleetAssignmentAI.JunkPiratesExplorerData;
import java.awt.Color;
import java.util.Set;

public final class JunkExplorerDecisionIntel extends BaseIntelPlugin {

    protected SectorEntityToken fromEntity;
    protected String fromName;
    protected String toName;
    protected String toSystemName;
    protected String fromFactionId;
    protected String toFactionId;
    protected int fleetPoints;
    protected String commanderName;
    protected String commanderRank;
    protected boolean commanderIsMale;
    protected String decision;
    protected CampaignFleetAPI fleet;

    transient protected FactionAPI junkFaction;
    transient protected FactionAPI origFaction;
    transient protected String fleetSizeDescriptor;
    transient protected String fleetType;

    public JunkExplorerDecisionIntel(JunkPiratesExplorerData data, String decision) {
        this.decision = decision;
        if (data != null) this.fleet = data.fleet;
        if (data == null || data.from == null || data.to == null || data.fleet == null || data.fleet.getFaction() == null) return;
        
        this.fromEntity = data.from.getPrimaryEntity();
        this.fromName = data.from.getName();
        this.toName = data.to.getName();
        this.toSystemName = data.to.getStarSystem() != null ? data.to.getStarSystem().getName() : 
                            (data.to.getContainingLocation() != null ? data.to.getContainingLocation().getName() : "Deep Space");
        this.fromFactionId = data.from.getFactionId();
        this.toFactionId = data.to.getFactionId();
        this.fleetPoints = data.fleet.getFleetPoints();
        
        if (data.fleet.getCommander() != null) {
            this.commanderName = data.fleet.getCommander().getNameString();
            this.commanderRank = data.fleet.getCommander().getRank();
            this.commanderIsMale = data.fleet.getCommander().isMale();
        } else {
            this.commanderName = "Unknown";
            this.commanderRank = "Captain";
            this.commanderIsMale = false;
        }

        initTransientData();
        
        boolean sameLoc = fromEntity != null && fromEntity.getContainingLocation() != null &&
                          Global.getSector().getPlayerFleet() != null &&
                          fromEntity.getContainingLocation() == 
                              Global.getSector().getPlayerFleet().getContainingLocation() &&
                          !fromEntity.getContainingLocation().isHyperspace();
        
        boolean friends = data.fleet.getFaction().isAtWorst(Global.getSector().getPlayerFaction(), RepLevel.WELCOMING);
        if (!friends) return;
        
        float prob = 1.0f;
        if (!sameLoc) {
            prob -= 0.6f; // 40% chance if not in system
        }
        
        if (Math.random() > prob) {
            return;
        }
        
        float postingRange = 0f;
        setPostingRangeLY(postingRange, true);
        setPostingLocation(fromEntity);
        
        Global.getSector().getIntelManager().queueIntel(this, 15);
        Global.getSector().addScript(this);
    }
    
    protected final void initTransientData() {
        junkFaction = Global.getSector().getFaction("junk_pirates");
        origFaction = Global.getSector().getFaction(fromFactionId);
        
        if ("party".equals(decision)) {
            fleetType = "Explorers";
        } else if ("troll".equals(decision)) {
            fleetType = "Trouble Makers";
        } else if ("scavenge".equals(decision)) {
            fleetType = "Scavengers";
        }
        
        if (fleetPoints > 300) {
            fleetSizeDescriptor = "huge";
        } else if (fleetPoints > 200) {
            fleetSizeDescriptor = "very large";
        } else if (fleetPoints > 100) {
            fleetSizeDescriptor = "large";
        } else if (fleetPoints > 50) {
            fleetSizeDescriptor = "moderate";
        } else if (fleetPoints > 10) {
            fleetSizeDescriptor = "small";
        } else {
            fleetSizeDescriptor = "tiny";
        }
    }
    
    protected void addBulletPoints(TooltipMakerAPI info, IntelInfoPlugin.ListInfoMode mode) {
        float initPad = (mode == IntelInfoPlugin.ListInfoMode.IN_DESC) ? 10f : 3f;
        Color tc = getBulletColorForMode(mode);
        
        bullet(info);
        
        if (mode != IntelInfoPlugin.ListInfoMode.IN_DESC) {
            info.addPara("Fleet size: %s", initPad, tc, Misc.getHighlightColor(), ucFirst(fleetSizeDescriptor));
            info.addPara("Target: %s", 0f, tc, origFaction != null ? origFaction.getBaseUIColor() : Misc.getHighlightColor(), toName);
            info.addPara("Destination system: %s", 0f, tc, Misc.getHighlightColor(), toSystemName);
            initPad = 0f;
        }
        
        unindent(info);
    }
    
    protected String getWhat() {
        return commanderName;
    }
    
    @Override
    public void createIntelInfo(TooltipMakerAPI info, ListInfoMode mode) {
        Color c = getTitleColor(mode);
        initTransientData();
        info.addPara(getName(), c, 0f);
        addBulletPoints(info, mode);
    }
    
    @Override
    public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
        initTransientData();
        Color tc = Misc.getTextColor();
        float opad = 10f;
        
        info.addImage(junkFaction.getLogo(), width, 128, opad);        
        
        String heOrShe = "She";
        String hisOrHer = "her";
        String whatWillSheDo = " has decided to stir up as much trouble as possible across the ";
        
        if (commanderIsMale) {
            heOrShe = "He";
            hisOrHer = "his";
        }
        
        String fleetDescriptor = "fleet";
        
        if ("party".equals(decision)) {
            whatWillSheDo = " has launched an eccentric voyage of discovery; traveling to the ";
            fleetDescriptor = "group of merrymakers";
        } else if ("scavenge".equals(decision)) {
            whatWillSheDo = " has organized a salvage expedition; traveling to the ";
            fleetDescriptor = "scavenger fleet";
        }

        LabelAPI label = info.addPara("Your contacts at " + fromName + 
                 " are delighted to pass along word that, after lengthy contemplation, " + getWhat() +
                 ", the " + 
                 junkFaction.getPersonNamePrefix() + " " + commanderRank +
                 ", has departed orbit having settled on " +
                 hisOrHer + " course of action.", opad, tc);
        
        label.setHighlight(fromName, getWhat(), junkFaction.getPersonNamePrefix());
        label.setHighlightColors(origFaction != null ? origFaction.getBaseUIColor() : junkFaction.getBaseUIColor(), Misc.getHighlightColor(), junkFaction.getBaseUIColor());
        
        String fleetSizeDescriptorModified = fleetSizeDescriptor;
        if (fleetSizeDescriptorModified.equals("moderate")) {
            fleetSizeDescriptorModified = "moderately sized";
        }
        LabelAPI label2 = info.addPara(heOrShe + whatWillSheDo + toSystemName + " system with a " +
                fleetSizeDescriptorModified + " " + fleetDescriptor + ".", opad, tc);
        label2.setHighlight(toSystemName, fleetSizeDescriptorModified + " " + fleetDescriptor);
        label2.setHighlightColors(Misc.getHighlightColor(), Misc.getHighlightColor());
        
        if (fleetSizeDescriptor.equals("tiny")) {
            info.addPara(heOrShe + " should probably know better, given the threadbare state of the detachment.", opad, Misc.getGrayColor());
        } else if (fleetSizeDescriptor.equals("huge")) {
            info.addPara(heOrShe + " has a reputation for excess, commanding enough jury-rigged firepower to level an orbital station.", opad, Misc.getHighlightColor());
        }
        
        info.beginIconGroup();
        info.setIconSpacingMedium();
        info.addIconGroup(32, 1, opad);
    }
    
    @Override
    public String getIcon() {
        initTransientData();
        if ("party".equals(decision)) {
            return Global.getSettings().getSpriteName("intel", "junk_pirates_party");
        } else if ("scavenge".equals(decision)) {
            return Global.getSettings().getSpriteName("intel", "tradeFleet_other");
        }
        return Global.getSettings().getSpriteName("intel", "hostilities");
    }
    
    @Override
    public Set<String> getIntelTags(SectorMapAPI map) {
        Set<String> tags = super.getIntelTags(map);
        if ("party".equals(decision)) {
            tags.add(Tags.INTEL_STORY);
        } else if ("scavenge".equals(decision)) {
            tags.add(Tags.INTEL_EXPLORATION);
        } else {
            tags.add(Tags.INTEL_HOSTILITIES);
        }
        tags.add("junk_pirates");
        return tags;
    }
    
    public String getSortString() {
        return "Explorer Fleet";
    }
    
    public String getFleetTypeName() {
        String type = "Junk Pirates Explorers";
        if ("troll".equals(decision)) {
            type = "Junk Pirates Troublemakers";
        } else if ("scavenge".equals(decision)) {
            type = "Junk Pirates Scavengers";
        }
        return type;
    }
    
    public String getName() {
        return getFleetTypeName();
    }
    
    @Override
    public FactionAPI getFactionForUIColors() {
        initTransientData();
        if (toFactionId != null && Global.getSector().getFaction(toFactionId) != null) {
            return Global.getSector().getFaction(toFactionId);
        }
        return Global.getSector().getFaction("junk_pirates");
    }

    public String getSmallDescriptionTitle() {
        return getName();
    }

    @Override
    public SectorEntityToken getMapLocation(SectorMapAPI map) {
        return fromEntity;
    }

    protected float elapsedDays = 0f;

    @Override
    public void advance(float amount) {
        super.advance(amount);
        if (isEnding() || isEnded()) return;
        
        float days = Global.getSector().getClock().convertToDays(amount);
        elapsedDays += days;
        
        if (fleet == null || !fleet.isAlive() || elapsedDays > 60f) {
            endAfterDelay();
        }
    }

    protected Object readResolve() {
        initTransientData();
        if (!isDone() && Global.getSector() != null && !Global.getSector().getScripts().contains(this)) {
            Global.getSector().addScript(this);
        }
        return this;
    }
}