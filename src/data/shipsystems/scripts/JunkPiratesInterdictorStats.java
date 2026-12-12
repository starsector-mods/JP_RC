package data.shipsystems.scripts;

import java.awt.Color;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI.ShipEngineAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI.SystemState;
import com.fs.starfarer.api.combat.ShipwideAIFlags.AIFlags;
import com.fs.starfarer.api.combat.WeaponAPI.AIHints;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.Misc.FindShipFilter;

public class JunkPiratesInterdictorStats extends BaseShipSystemScript {
	public static final Object SHIP_KEY = new Object();
	public static final Object TARGET_KEY = new Object();
	
	public static final float RANGE = 1000f;
	public static final float DEBUFF_DURATION = 3.0f;
	public static final Color EFFECT_COLOR = new Color(100, 165, 255, 120);
	private static final String DEBUFF_KEY = "jp_interdictor_debuff_";

	/** One controller per target so overlapping pulses extend the same lockout. */
	private static class InterdictionEffect extends BaseEveryFrameCombatPlugin {
		private final ShipAPI target;
		private final String key;
		private final Set<WeaponAPI> lockedWeapons = new HashSet<>();
		private float remaining = DEBUFF_DURATION;

		private InterdictionEffect(ShipAPI target, String key) {
			this.target = target;
			this.key = key;
		}

		private void refresh() { remaining = DEBUFF_DURATION; }

		@Override
		public void advance(float amount, List<InputEventAPI> events) {
			com.fs.starfarer.api.combat.CombatEngineAPI engine = Global.getCombatEngine();
			if (engine == null || engine.isPaused()) return;
			remaining -= amount;
			if (remaining <= 0f || !target.isAlive() || !engine.isEntityInPlay(target)) {
				MutableShipStatsAPI stats = target.getMutableStats();
				if (stats != null) {
					stats.getMaxSpeed().unmodify(key);
					stats.getMaxTurnRate().unmodify(key);
					stats.getTurnAcceleration().unmodify(key);
					stats.getDeceleration().unmodify(key);
					stats.getAcceleration().unmodify(key);
				}
				for (WeaponAPI weapon : lockedWeapons) weapon.setForceDisabled(false);
				engine.getCustomData().remove(key);
				if (target.isAlive() && engine.isEntityInPlay(target)) {
					target.getFluxTracker().showOverloadFloatyIfNeeded("Ship systems restored", EFFECT_COLOR, 4f, true);
				}
				engine.removePlugin(this);
				return;
			}
			MutableShipStatsAPI stats = target.getMutableStats();
			stats.getMaxSpeed().modifyMult(key, 0.50f);
			stats.getMaxTurnRate().modifyMult(key, 0.40f);
			stats.getTurnAcceleration().modifyMult(key, 0.40f);
			stats.getDeceleration().modifyMult(key, 0.50f);
			stats.getAcceleration().modifyMult(key, 0.50f);
			ShipEngineControllerAPI engines = target.getEngineController();
			if (engines != null) {
				boolean reDisabled = false;
				for (ShipEngineAPI shipEngine : engines.getShipEngines()) {
					if (!shipEngine.isDisabled() && !shipEngine.isPermanentlyDisabled()) {
						shipEngine.disable(false);
						reDisabled = true;
					}
				}
				if (reDisabled) engines.forceFlameout(false);
			}
			if (target.getSystem() != null && target.getSystem().getCooldownRemaining() < remaining) {
				target.getSystem().setCooldownRemaining(remaining);
			}
			for (WeaponAPI weapon : target.getAllWeapons()) {
				if ((weapon.hasAIHint(AIHints.PD) || weapon.hasAIHint(AIHints.PD_ALSO)) && !weapon.isForceDisabled()) {
					weapon.setForceDisabled(true);
					lockedWeapons.add(weapon);
				}
			}
			if (target == engine.getPlayerShip()) {
				engine.maintainStatusForPlayerShip(TARGET_KEY, "graphics/icons/hullsys/interdictor_array.png",
						"Ship systems interdicted", "engines and navigation disrupted", true);
			}
		}
	}
	
	public static class TargetData {
		public ShipAPI target;
		public boolean triggered = false;
		public TargetData(ShipAPI target) {
			this.target = target;
		}
	}
	
	public static float getFluxForHullSize(HullSize size) {
		switch (size) {
			case FIGHTER:
				return 200f;
			case FRIGATE:
				return 450f;
			case DESTROYER:
				return 750f;
			case CRUISER:
				return 1300f;
			case CAPITAL_SHIP:
				return 1900f;
			default:
				return 400f;
		}
	}
	
	@Override
	public void apply(MutableShipStatsAPI stats, final String id, State state, float effectLevel) {
		ShipAPI ship = null;
		if (stats.getEntity() instanceof ShipAPI) {
			ship = (ShipAPI) stats.getEntity();
		} else {
			return;
		}
		
		final String targetDataKey = ship.getId() + "_interdictor_target_data";
		
		Object targetDataObj = Global.getCombatEngine().getCustomData().get(targetDataKey); 
		if (state == State.IN && targetDataObj == null) {
			ShipAPI target = findTarget(ship);
			targetDataObj = new TargetData(target);
			Global.getCombatEngine().getCustomData().put(targetDataKey, targetDataObj);
		} else if (state == State.IDLE && targetDataObj != null) {
			Global.getCombatEngine().getCustomData().remove(targetDataKey);
			targetDataObj = null;
		}
		if (targetDataObj == null || ((TargetData) targetDataObj).target == null) return;
		
		final TargetData targetData = (TargetData) targetDataObj;
		final ShipAPI mainTarget = targetData.target;
		final ShipAPI sourceShip = ship;
		
		// Ensure activation effects trigger EXACTLY ONCE per pulse
		if (effectLevel >= 1f && !targetData.triggered && mainTarget.isAlive()) {
			targetData.triggered = true;
			
			// Flux Transfer Mechanic: Siphon 40% of current flux from the source and dump it onto the target
			float currentTotalFlux = sourceShip.getFluxTracker().getCurrFlux();
			float fluxToTransfer = currentTotalFlux * 0.40f;
			sourceShip.getFluxTracker().setCurrFlux(currentTotalFlux - fluxToTransfer);
			sourceShip.getFluxTracker().setHardFlux(sourceShip.getFluxTracker().getHardFlux() * 0.60f);

			Color color = getEffectColor(mainTarget);
			color = Misc.setAlpha(color, 255);

			if (mainTarget.getFluxTracker().showFloaty() || 
					ship == Global.getCombatEngine().getPlayerShip() ||
					mainTarget == Global.getCombatEngine().getPlayerShip()) {
				mainTarget.getFluxTracker().showOverloadFloatyIfNeeded("Ship systems interdicted", color, 4f, true);
			}

			// 1. Initial complete engine flameout (triggered ONCE on hit)
			ShipEngineControllerAPI initialEc = mainTarget.getEngineController();
			if (initialEc != null) {
				for (ShipEngineAPI engine : initialEc.getShipEngines()) {
					engine.disable(false);
				}
				initialEc.forceFlameout(false);
				initialEc.computeEffectiveStats(mainTarget == Global.getCombatEngine().getPlayerShip());
			}

			// 2. Add base hull-size flux PLUS the transferred flux to the enemy
			float baseFlux = getFluxForHullSize(mainTarget.getHullSize());
			
			float softFluxToAdd = currentTotalFlux * 0.20f;
			float hardFluxToAdd = currentTotalFlux * 0.20f;
			
			// Add soft flux (base + 20% transferred)
			mainTarget.getFluxTracker().increaseFlux(baseFlux + softFluxToAdd, false);
			// Add hard flux (20% transferred)
			mainTarget.getFluxTracker().increaseFlux(hardFluxToAdd, true);

			// 3. Disable & Lock Out Target Ship System for the 3.0s duration (does not disable phase cloak or shields)
			if (mainTarget.getSystem() != null) {
				ShipSystemAPI targetSys = mainTarget.getSystem();
				float prevCooldown = targetSys.getCooldownRemaining();
				if (targetSys.isActive() || targetSys.isOn()) {
					targetSys.deactivate();
				}
				targetSys.forceState(SystemState.COOLDOWN, 0f);
				targetSys.setCooldownRemaining(Math.max(prevCooldown, DEBUFF_DURATION));
			}

			// Refresh one shared controller when several pulses strike the same ship.
			String debuffKey = DEBUFF_KEY + mainTarget.getId();
			Object existing = Global.getCombatEngine().getCustomData().get(debuffKey);
			if (existing instanceof InterdictionEffect) {
				((InterdictionEffect) existing).refresh();
			} else {
			InterdictionEffect effect = new InterdictionEffect(mainTarget, debuffKey);
				Global.getCombatEngine().getCustomData().put(debuffKey, effect);
				Global.getCombatEngine().addPlugin(effect);
			}

		}

		if (effectLevel > 0) {
			float jitterLevel = effectLevel;
			float maxRangeBonus = 20f + mainTarget.getCollisionRadius() * 0.25f;
			float jitterRangeBonus = jitterLevel * maxRangeBonus;
			if (state == State.OUT) {
				jitterRangeBonus = maxRangeBonus + (1f - jitterLevel) * maxRangeBonus;
			}
			mainTarget.setJitter(this,
					getEffectColor(mainTarget),
					jitterLevel, 6, 0f, jitterRangeBonus);

			ship.setJitter(this,
					getEffectColor(mainTarget),
					jitterLevel, 6, 0f, jitterRangeBonus);
		}

		if (state != State.IDLE && effectLevel > 0f && ship == Global.getCombatEngine().getPlayerShip() && ship.getSystem() != null) {
			Global.getCombatEngine().maintainStatusForPlayerShip(
				SHIP_KEY,
				ship.getSystem().getSpecAPI().getIconSpriteName(),
				ship.getSystem().getDisplayName(),
				"interdiction field active",
				false
			);
		}
	}

	protected Color getEffectColor(ShipAPI ship) {
		if (ship.getEngineController() == null || ship.getEngineController().getShipEngines().isEmpty()) {
			return EFFECT_COLOR;
		}
		return Misc.setAlpha(ship.getEngineController().getShipEngines().get(0).getEngineColor(), EFFECT_COLOR.getAlpha());
	}
	
	@Override
	public void unapply(MutableShipStatsAPI stats, String id) {
	}

	protected boolean isValidEnemyTarget(ShipAPI ship, ShipAPI targetShip) {
		return targetShip != null
				&& targetShip != ship
				&& targetShip.isAlive()
				&& !targetShip.isHulk()
				&& !targetShip.isShuttlePod()
				&& targetShip.getOwner() != ship.getOwner()
				&& targetShip.getOwner() != 100;
	}
	
	protected ShipAPI findTarget(final ShipAPI ship) {
		FindShipFilter filter = new FindShipFilter() {
			public boolean matches(ShipAPI targetShip) {
				return isValidEnemyTarget(ship, targetShip);
			}
		};
		
		float range = getMaxRange(ship);
		boolean player = ship == Global.getCombatEngine().getPlayerShip();
		ShipAPI target = ship.getShipTarget();

		if (ship.getShipAI() != null && ship.getAIFlags() != null && ship.getAIFlags().hasFlag(AIFlags.TARGET_FOR_SHIP_SYSTEM)) {
			Object customTarget = ship.getAIFlags().getCustom(AIFlags.TARGET_FOR_SHIP_SYSTEM);
			if (customTarget instanceof ShipAPI) {
				target = (ShipAPI) customTarget;
			}
		}

		if (target != null && filter.matches(target)) {
			float dist = Misc.getDistance(ship.getLocation(), target.getLocation());
			float radSum = ship.getCollisionRadius() + target.getCollisionRadius();
			if (dist <= range + radSum) {
				return target;
			}
			if (player) {
				return null;
			}
		}

		target = null;
		if (player) {
			target = Misc.findClosestShipEnemyOf(ship, ship.getMouseTarget(), HullSize.FRIGATE, range, true, filter);
		} else {
			Object test = ship.getAIFlags() != null ? ship.getAIFlags().getCustom(AIFlags.MANEUVER_TARGET) : null;
			if (test instanceof ShipAPI) {
				ShipAPI candidate = (ShipAPI) test;
				float dist = Misc.getDistance(ship.getLocation(), candidate.getLocation());
				float radSum = ship.getCollisionRadius() + candidate.getCollisionRadius();
				if (dist <= range + radSum && filter.matches(candidate)) {
					target = candidate;
				}
			}
		}
		if (target == null) {
			target = Misc.findClosestShipEnemyOf(ship, ship.getLocation(), HullSize.FRIGATE, range, true, filter);
		}
		
		return target;
	}
	
	public static float getMaxRange(ShipAPI ship) {
		if (ship == null || ship.getMutableStats() == null) {
			return RANGE;
		}
		return ship.getMutableStats().getSystemRangeBonus().computeEffective(RANGE);
	}

	@Override
	public StatusData getStatusData(int index, State state, float effectLevel) {
		if (state == State.IDLE || effectLevel <= 0f) return null;
		if (index == 0) {
			return new StatusData("interdiction field active: flux siphoned", false);
		}
		return null;
	}

	@Override
	public String getInfoText(ShipSystemAPI system, ShipAPI ship) {
		if (system.isOutOfAmmo()) return null;
		if (system.getState() != SystemState.IDLE) return null;
		
		ShipAPI target = findTarget(ship);
		if (target != null && target != ship) {
			return "READY";
		}
		if (target == null && isValidEnemyTarget(ship, ship.getShipTarget())) {
			return "OUT OF RANGE";
		}
		return "NO TARGET";
	}

	@Override
	public boolean isUsable(ShipSystemAPI system, ShipAPI ship) {
		if (system.isActive()) return true;
		ShipAPI target = findTarget(ship);
		return target != null && target != ship;
	}
}
