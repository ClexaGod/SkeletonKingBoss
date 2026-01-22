package SkeletonKing.ClexaGod.skeletonking.component;

import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.api.entity.component.EntityComponent;
import org.allaymc.api.entity.component.EntityLivingComponent;
import org.allaymc.api.entity.component.EntityPhysicsComponent;
import org.allaymc.api.entity.interfaces.EntityPlayer;
import org.allaymc.api.math.location.Location3dc;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.Dimension;
import org.allaymc.server.component.annotation.ComponentObject;
import org.allaymc.server.component.annotation.Dependency;
import org.allaymc.server.entity.component.EntityBaseComponentImpl;
import org.allaymc.server.entity.component.event.CEntityTickEvent;
import org.allaymc.server.entity.data.EntityId;
import org.allaymc.api.eventbus.EventHandler;
import org.joml.Vector3d;

import java.util.concurrent.ThreadLocalRandom;

public class SkeletonTroopArcherAiComponent implements EntityComponent {

    @Identifier.Component
    public static final Identifier IDENTIFIER = new Identifier("clexagod:skeleton_troop_archer_ai");

    private static final double TARGET_RANGE = 48.0;
    private static final double ATTACK_RANGE = 15.0;
    private static final double MOVE_SPEED = 0.27;

    @ComponentObject
    private Entity thisEntity;
    @Dependency
    private EntityBaseComponentImpl baseComponent;
    @Dependency
    private EntityLivingComponent livingComponent;
    @Dependency
    private EntityPhysicsComponent physicsComponent;

    private long nextShotTick;
    private long lastTargetScanTick = -1000;
    private EntityPlayer target;
    private Vector3d wanderDirection = new Vector3d();
    private int wanderTicks;

    @EventHandler
    protected void onTick(CEntityTickEvent event) {
        long tick = event.getCurrentTick();
        updateTarget(tick);
        moveAndLook();
        tryShoot(tick);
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
            if (dist2 > 16) {
                moveToward(from, to, MOVE_SPEED);
            } else {
                stopMotion();
            }
        } else {
            randomStroll();
        }
    }

    private void tryShoot(long tick) {
        if (target == null) {
            return;
        }
        var from = baseComponent.getLocation();
        var to = target.getLocation();
        if (distanceSquared(from, to) > ATTACK_RANGE * ATTACK_RANGE) {
            return;
        }
        if (tick < nextShotTick) {
            return;
        }
        shootArrow(target);
        nextShotTick = tick + ThreadLocalRandom.current().nextInt(20, 60);
    }

    private void shootArrow(EntityPlayer targetPlayer) {
        var dimension = baseComponent.getDimension();
        var origin = baseComponent.getLocation();
        var arrowType = EntityId.ARROW.getEntityType();
        var arrow = arrowType.createEntity(EntityInitInfo.builder()
                .dimension(dimension)
                .pos(origin.x(), origin.y() + 1.2, origin.z())
                .build());
        if (arrow instanceof org.allaymc.api.entity.interfaces.EntityArrow arrowEntity) {
            arrowEntity.setBaseDamage(8.0f);
            arrowEntity.setShooter(thisEntity);
        }
        var targetLoc = targetPlayer.getLocation();
        var dir = new Vector3d(
                targetLoc.x() - origin.x(),
                (targetLoc.y() + 1.2) - (origin.y() + 1.2),
                targetLoc.z() - origin.z()
        );
        if (dir.lengthSquared() > 0.001) {
            dir.normalize().mul(1.4);
        }
        if (arrow instanceof EntityPhysicsComponent physics) {
            physics.setMotion(dir);
        }
        dimension.getEntityManager().addEntity(arrow);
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
