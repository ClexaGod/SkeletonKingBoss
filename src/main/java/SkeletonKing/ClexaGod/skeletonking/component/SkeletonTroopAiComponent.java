package SkeletonKing.ClexaGod.skeletonking.component;

import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.component.EntityComponent;
import org.allaymc.api.entity.component.EntityLivingComponent;
import org.allaymc.api.entity.component.EntityPhysicsComponent;
import org.allaymc.api.entity.damage.DamageContainer;
import org.allaymc.api.entity.effect.EffectInstance;
import org.allaymc.api.entity.effect.EffectTypes;
import org.allaymc.api.entity.interfaces.EntityPlayer;
import org.allaymc.api.math.location.Location3dc;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.Dimension;
import org.allaymc.server.component.annotation.ComponentObject;
import org.allaymc.server.component.annotation.Dependency;
import org.allaymc.server.entity.component.EntityBaseComponentImpl;
import org.allaymc.server.entity.component.event.CEntityTickEvent;
import org.allaymc.api.eventbus.EventHandler;
import org.joml.Vector3d;

import java.util.concurrent.ThreadLocalRandom;

public class SkeletonTroopAiComponent implements EntityComponent {

    @Identifier.Component
    public static final Identifier IDENTIFIER = new Identifier("clexagod:skeleton_troop_ai");

    private static final double TARGET_RANGE = 32.0;
    private static final double MOVE_SPEED = 0.27;
    private static final double MELEE_RANGE = 2.2;
    private static final int MELEE_COOLDOWN_TICKS = 20;

    @ComponentObject
    private Entity thisEntity;
    @Dependency
    private EntityBaseComponentImpl baseComponent;
    @Dependency
    private EntityLivingComponent livingComponent;
    @Dependency
    private EntityPhysicsComponent physicsComponent;

    private long lastAttackTick = -1000;
    private long lastTargetScanTick = -1000;
    private EntityPlayer target;
    private Vector3d wanderDirection = new Vector3d();
    private int wanderTicks;

    @EventHandler
    protected void onTick(CEntityTickEvent event) {
        long tick = event.getCurrentTick();
        updateTarget(tick);
        moveAndLook();
        tryMelee(tick);
    }

    private void updateTarget(long tick) {
        if (target != null && !isValidTarget(target)) {
            target = null;
        }
        if (tick - lastTargetScanTick < 20 && target != null) {
            return;
        }
        lastTargetScanTick = tick;
        target = findNearestPlayer(baseComponent.getDimension(), baseComponent.getLocation(), TARGET_RANGE);
    }

    private void moveAndLook() {
        if (target != null) {
            var from = baseComponent.getLocation();
            var to = target.getLocation();
            double dist2 = distanceSquared(from, to);
            if (dist2 > 1.5) {
                moveToward(from, to, MOVE_SPEED);
            } else {
                stopMotion();
            }
        } else {
            randomStroll();
        }
    }

    private void tryMelee(long tick) {
        if (target == null) {
            return;
        }
        var from = baseComponent.getLocation();
        var to = target.getLocation();
        if (distanceSquared(from, to) > MELEE_RANGE * MELEE_RANGE) {
            return;
        }
        if (tick - lastAttackTick < MELEE_COOLDOWN_TICKS) {
            return;
        }
        lastAttackTick = tick;
        if (target instanceof EntityLivingComponent livingTarget) {
            livingTarget.attack(DamageContainer.entityAttack(thisEntity, 8.0f));
            livingTarget.addEffect(new EffectInstance(EffectTypes.SLOWNESS, 0, 100, false, true));
        }
    }

    private void randomStroll() {
        if (wanderTicks <= 0) {
            double angle = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
            wanderDirection.set(Math.cos(angle), 0, Math.sin(angle));
            wanderTicks = ThreadLocalRandom.current().nextInt(40, 80);
        } else {
            wanderTicks--;
        }
        var dir = new Vector3d(wanderDirection).mul(MOVE_SPEED * 0.6);
        physicsComponent.setMotion(dir.x(), physicsComponent.getMotion().y(), dir.z());
    }

    private void moveToward(Location3dc from, Location3dc to, double speed) {
        var dir = new Vector3d(to.x() - from.x(), 0, to.z() - from.z());
        if (dir.lengthSquared() < 0.0001) {
            return;
        }
        dir.normalize().mul(speed);
        physicsComponent.setMotion(dir.x(), physicsComponent.getMotion().y(), dir.z());
    }

    private void stopMotion() {
        physicsComponent.setMotion(0, physicsComponent.getMotion().y(), 0);
    }

    private EntityPlayer findNearestPlayer(Dimension dimension, Location3dc origin, double range) {
        double bestDist2 = range * range;
        EntityPlayer best = null;
        for (Entity entity : dimension.getEntityManager().getEntities().values()) {
            if (!(entity instanceof EntityPlayer player)) {
                continue;
            }
            if (!isValidTarget(player)) {
                continue;
            }
            double dist2 = distanceSquared(origin, player.getLocation());
            if (dist2 <= bestDist2) {
                bestDist2 = dist2;
                best = player;
            }
        }
        return best;
    }

    private boolean isValidTarget(EntityPlayer player) {
        return player.isAlive() && player.getLocation().dimension() == baseComponent.getDimension();
    }

    private double distanceSquared(Location3dc a, Location3dc b) {
        double dx = a.x() - b.x();
        double dy = a.y() - b.y();
        double dz = a.z() - b.z();
        return dx * dx + dy * dy + dz * dz;
    }
}
