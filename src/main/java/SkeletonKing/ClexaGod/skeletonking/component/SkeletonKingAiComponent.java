package SkeletonKing.ClexaGod.skeletonking.component;

import org.allaymc.api.bossbar.BossBar;
import org.allaymc.api.bossbar.BossBarColor;
import org.allaymc.api.bossbar.BossBarStyle;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.EntityInitInfo;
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
import org.allaymc.api.world.particle.CustomParticle;
import org.allaymc.api.world.sound.CustomSound;
import org.allaymc.server.component.ComponentManager;
import org.allaymc.server.component.annotation.ComponentObject;
import org.allaymc.server.component.annotation.Dependency;
import org.allaymc.server.component.annotation.Manager;
import org.allaymc.server.component.annotation.OnInitFinish;
import org.allaymc.server.entity.component.EntityBaseComponentImpl;
import org.allaymc.server.entity.component.event.CEntityDieEvent;
import org.allaymc.server.entity.component.event.CEntityTickEvent;
import org.allaymc.server.entity.data.EntityId;
import org.allaymc.api.eventbus.EventHandler;
import org.allaymc.api.registry.Registries;
import org.joml.Vector3d;

import java.util.concurrent.ThreadLocalRandom;

public class SkeletonKingAiComponent implements EntityComponent {

    @Identifier.Component
    public static final Identifier IDENTIFIER = new Identifier("clexagod:skeleton_king_ai");

    private static final int SPAWN_DURATION_TICKS = 90;
    private static final int PHASE2_TRANSITION_TICKS = 40;
    private static final double TARGET_RANGE = 200.0;
    private static final double BOSSBAR_RANGE = 55.0;
    private static final double MOVE_SPEED = 0.22;
    private static final double MELEE_RANGE = 3.5;
    private static final int MELEE_COOLDOWN_TICKS = 35;
    private static final double RANGED_RANGE = 25.0;
    private static final int RANGED_COOLDOWN_TICKS = 40;
    private static final int RANGED_CHARGE_TICKS = 12;
    private static final int RANGED_BURST_SHOTS = 3;
    private static final int RANGED_BURST_INTERVAL = 2;
    private static final int ROAR_COOLDOWN_TICKS = 200;
    private static final double ROAR_RANGE = 6.0;
    private static final int AREA_TICK_INTERVAL = 10;
    private static final double AREA_RANGE = 5.0;
    private static final float AREA_DAMAGE = 6.0f;
    private static final int SUMMON_COOLDOWN_TICKS = 340;

    @Manager
    private ComponentManager manager;
    @ComponentObject
    private Entity thisEntity;
    @Dependency
    private EntityBaseComponentImpl baseComponent;
    @Dependency
    private EntityLivingComponent livingComponent;
    @Dependency
    private EntityPhysicsComponent physicsComponent;

    private BossBar bossBar;
    private Phase phase = Phase.SPAWN;
    private int phaseTicks = SPAWN_DURATION_TICKS;
    private boolean immune = true;

    private long lastMeleeTick = -1000;
    private long lastRangedTick = -1000;
    private long lastRoarTick = -1000;
    private long lastSummonTick = -1000;
    private long lastAreaTick = -1000;
    private long lastTargetScanTick = -1000;
    private long lastBossBarSyncTick = -1000;

    private int rangedChargeTicks;
    private int burstShotsLeft;
    private int burstIntervalTicks;

    private EntityPlayer target;
    private Vector3d wanderDirection = new Vector3d();
    private int wanderTicks;

    @OnInitFinish
    public void onInitFinish(EntityInitInfo initInfo) {
        bossBar = BossBar.create();
        bossBar.setTitle("Skeleton King");
        bossBar.setColor(BossBarColor.RED);
        bossBar.setStyle(BossBarStyle.SOLID);
        bossBar.setDarkenSky(true);

        baseComponent.setImmobile(true);
        physicsComponent.setKnockbackResistance(1.0f);
        playAnimation("animation.king.skeleton.spawn");
        playSound("sonidos.king_skeleton.digging", 0.6f, 1.0f);
    }

    public boolean isImmune() {
        return immune;
    }

    public boolean isPhase1() {
        return phase == Phase.PHASE1;
    }

    public boolean isPhase2() {
        return phase == Phase.PHASE2;
    }

    public float getMaxHealth() {
        return livingComponent.getMaxHealth();
    }

    public void startPhaseTwoTransition() {
        if (phase != Phase.PHASE1) {
            return;
        }
        phase = Phase.TRANSITION;
        phaseTicks = PHASE2_TRANSITION_TICKS;
        immune = true;
        baseComponent.setImmobile(true);
        playAnimation("animation.king.skeleton.phase_two");
        playSound("sonidos.skeleton.phase_two_fx", 0.7f, 1.0f);
        playSound("sonidos.skeleton.phase_two_fx2", 0.7f, 1.0f);
    }

    public void markDead() {
        if (phase == Phase.DEAD) {
            return;
        }
        phase = Phase.DEAD;
        immune = false;
        clearBossBar();
        playAnimation("animation.king2.skeleton.death");
    }

    @EventHandler
    protected void onTick(CEntityTickEvent event) {
        if (phase == Phase.DEAD) {
            return;
        }

        long tick = event.getCurrentTick();
        updateBossBar(tick);

        switch (phase) {
            case SPAWN -> tickSpawn();
            case TRANSITION -> tickTransition();
            case PHASE1 -> tickPhase1(tick);
            case PHASE2 -> tickPhase2(tick);
            default -> {
            }
        }
    }

    @EventHandler
    protected void onDie(CEntityDieEvent event) {
        markDead();
    }

    private void tickSpawn() {
        if (phaseTicks <= 0) {
            enterPhase1();
            return;
        }
        phaseTicks--;
    }

    private void tickTransition() {
        if (phaseTicks <= 0) {
            enterPhase2();
            return;
        }
        phaseTicks--;
    }

    private void enterPhase1() {
        phase = Phase.PHASE1;
        immune = false;
        baseComponent.setImmobile(false);
        playAnimation("animation.king.skeleton.phase_one");
        playSound("sonidos.king_skeleton.phase_one", 0.5f, 1.0f);
    }

    private void enterPhase2() {
        phase = Phase.PHASE2;
        immune = false;
        baseComponent.setImmobile(false);
        rangedChargeTicks = 0;
        burstShotsLeft = 0;
        burstIntervalTicks = 0;
        playAnimation("animation.king.skeleton.phase_two");
        playSound("sonidos.king_skeleton.phase_two", 0.6f, 1.0f);
    }

    private void tickPhase1(long tick) {
        updateTarget(tick);
        moveAndLook();
        tryMelee(tick);
    }

    private void tickPhase2(long tick) {
        updateTarget(tick);
        moveAndLook();
        tryMelee(tick);
        tickRanged(tick);
        tickRoar(tick);
        tickAreaAttack(tick);
        tickSummon(tick);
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
        if (baseComponent.isImmobile()) {
            stopMotion();
            return;
        }
        if (target != null) {
            var from = baseComponent.getLocation();
            var to = target.getLocation();
            double dist2 = distanceSquared(from, to);
            if (dist2 > 2.0) {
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
        if (tick - lastMeleeTick < MELEE_COOLDOWN_TICKS) {
            return;
        }
        lastMeleeTick = tick;
        if (target instanceof EntityLivingComponent livingTarget) {
            livingTarget.attack(DamageContainer.entityAttack(thisEntity, 20.0f));
        }
        playAnimation("animation.king.skeleton.ataque");
        playSound("sonidos.skeleton.atack", 1.5f, 1.0f);
    }

    private void tickRanged(long tick) {
        if (target == null) {
            return;
        }
        var from = baseComponent.getLocation();
        var to = target.getLocation();
        if (distanceSquared(from, to) > RANGED_RANGE * RANGED_RANGE) {
            return;
        }

        if (burstShotsLeft > 0) {
            if (burstIntervalTicks <= 0) {
                shootArrow(target);
                burstShotsLeft--;
                burstIntervalTicks = RANGED_BURST_INTERVAL;
            } else {
                burstIntervalTicks--;
            }
            return;
        }

        if (rangedChargeTicks > 0) {
            rangedChargeTicks--;
            if (rangedChargeTicks == 0) {
                burstShotsLeft = RANGED_BURST_SHOTS;
                burstIntervalTicks = 0;
            }
            return;
        }

        if (tick - lastRangedTick < RANGED_COOLDOWN_TICKS) {
            return;
        }
        lastRangedTick = tick;
        rangedChargeTicks = RANGED_CHARGE_TICKS;
        playAnimation("animation.king.skeleton.ataque2");
        playSound("sonidos.skeleton.loadshot", 1.0f, 1.0f);
    }

    private void tickRoar(long tick) {
        if (tick - lastRoarTick < ROAR_COOLDOWN_TICKS) {
            return;
        }
        var dimension = baseComponent.getDimension();
        var origin = baseComponent.getLocation();
        boolean didRoar = false;
        for (Entity entity : dimension.getEntityManager().getEntities().values()) {
            if (!(entity instanceof EntityPlayer player)) {
                continue;
            }
            if (!isValidTarget(player)) {
                continue;
            }
            if (distanceSquared(origin, player.getLocation()) > ROAR_RANGE * ROAR_RANGE) {
                continue;
            }
            didRoar = true;
            player.attack(DamageContainer.entityAttack(thisEntity, 10.0f));
            player.knockback(origin, 6.0, 0.6);
        }
        if (didRoar) {
            lastRoarTick = tick;
            playSound("mob.ravager.celebrate", 1.0f, 0.9f);
        }
    }

    private void tickAreaAttack(long tick) {
        if (tick - lastAreaTick < AREA_TICK_INTERVAL) {
            return;
        }
        lastAreaTick = tick;
        var dimension = baseComponent.getDimension();
        var origin = baseComponent.getLocation();
        for (Entity entity : dimension.getEntityManager().getEntities().values()) {
            if (!(entity instanceof EntityPlayer player)) {
                continue;
            }
            if (!isValidTarget(player)) {
                continue;
            }
            if (distanceSquared(origin, player.getLocation()) > AREA_RANGE * AREA_RANGE) {
                continue;
            }
            player.attack(DamageContainer.entityAttack(thisEntity, AREA_DAMAGE));
        }
    }

    private void tickSummon(long tick) {
        if (tick - lastSummonTick < SUMMON_COOLDOWN_TICKS) {
            return;
        }
        lastSummonTick = tick;
        int choice = ThreadLocalRandom.current().nextInt(4);
        switch (choice) {
            case 0 -> summonTroops("rt:skeleton_troop", 6, 4.0);
            case 1 -> summonTroops("rt:skeleton_troop_archer", 6, 4.0);
            case 2 -> summonLightning();
            case 3 -> summonFireJail();
            default -> {
            }
        }
    }

    private void summonTroops(String identifier, int amount, double radius) {
        var type = Registries.ENTITIES.get(new Identifier(identifier));
        if (type == null) {
            type = EntityId.SKELETON.getEntityType();
        }
        var dimension = baseComponent.getDimension();
        var origin = baseComponent.getLocation();
        playSound("sonidos.king_skeleton.necro_book_summon", 1.0f, 1.0f);
        for (int i = 0; i < amount; i++) {
            double angle = (Math.PI * 2 * i) / amount;
            double x = origin.x() + Math.cos(angle) * radius;
            double z = origin.z() + Math.sin(angle) * radius;
            var entity = type.createEntity(EntityInitInfo.builder()
                    .dimension(dimension)
                    .pos(x, origin.y(), z)
                    .build());
            dimension.getEntityManager().addEntity(entity);
        }
    }

    private void summonLightning() {
        var dimension = baseComponent.getDimension();
        var origin = baseComponent.getLocation();
        for (int i = 0; i < 3; i++) {
            double angle = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
            double radius = ThreadLocalRandom.current().nextDouble(3.0, 8.0);
            double x = origin.x() + Math.cos(angle) * radius;
            double z = origin.z() + Math.sin(angle) * radius;
            var lightning = EntityId.LIGHTNING_BOLT.getEntityType().createEntity(
                    EntityInitInfo.builder().dimension(dimension).pos(x, origin.y(), z).build()
            );
            dimension.getEntityManager().addEntity(lightning);
        }
    }

    private void summonFireJail() {
        var dimension = baseComponent.getDimension();
        var origin = baseComponent.getLocation();
        for (int i = 0; i < 12; i++) {
            double angle = (Math.PI * 2 * i) / 12;
            double x = origin.x() + Math.cos(angle) * 4.0;
            double z = origin.z() + Math.sin(angle) * 4.0;
            dimension.addParticle(x, origin.y(), z, new CustomParticle("rt:flame"));
        }
        for (Entity entity : dimension.getEntityManager().getEntities().values()) {
            if (!(entity instanceof EntityPlayer player)) {
                continue;
            }
            if (!isValidTarget(player)) {
                continue;
            }
            if (distanceSquared(origin, player.getLocation()) > AREA_RANGE * AREA_RANGE) {
                continue;
            }
            player.addEffect(new EffectInstance(EffectTypes.SLOWNESS, 0, 60, false, true));
        }
    }

    private void shootArrow(EntityPlayer targetPlayer) {
        var dimension = baseComponent.getDimension();
        var origin = baseComponent.getLocation();
        var arrowType = EntityId.ARROW.getEntityType();
        var arrow = arrowType.createEntity(EntityInitInfo.builder()
                .dimension(dimension)
                .pos(origin.x(), origin.y() + 2.6, origin.z())
                .build());
        if (arrow instanceof org.allaymc.api.entity.interfaces.EntityArrow arrowEntity) {
            arrowEntity.setBaseDamage(20.0f);
            arrowEntity.setPowerLevel(2);
            arrowEntity.setShooter(thisEntity);
        }

        var targetLoc = targetPlayer.getLocation();
        var dir = new Vector3d(
                targetLoc.x() - origin.x(),
                (targetLoc.y() + 1.4) - (origin.y() + 2.6),
                targetLoc.z() - origin.z()
        );
        if (dir.lengthSquared() > 0.001) {
            dir.normalize().mul(1.6);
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

    private void updateBossBar(long tick) {
        if (bossBar == null) {
            return;
        }
        float max = livingComponent.getMaxHealth();
        float progress = max > 0 ? livingComponent.getHealth() / max : 0;
        if (progress < 0) progress = 0;
        if (progress > 1) progress = 1;
        bossBar.setProgress(progress);

        if (tick - lastBossBarSyncTick < 20) {
            return;
        }
        lastBossBarSyncTick = tick;
        var dimension = baseComponent.getDimension();
        var origin = baseComponent.getLocation();
        for (Entity entity : dimension.getEntityManager().getEntities().values()) {
            if (!(entity instanceof EntityPlayer player)) {
                continue;
            }
            var viewer = player.getController();
            if (viewer == null) {
                continue;
            }
            double dist2 = distanceSquared(origin, player.getLocation());
            if (dist2 <= BOSSBAR_RANGE * BOSSBAR_RANGE) {
                bossBar.addViewer(viewer);
            } else {
                bossBar.removeViewer(viewer);
            }
        }
    }

    private void clearBossBar() {
        if (bossBar != null) {
            bossBar.removeAllViewers();
        }
    }

    private void playSound(String soundName, float volume, float pitch) {
        baseComponent.getDimension().addSound(baseComponent.getLocation(), new CustomSound(soundName, volume, pitch));
    }

    private void playAnimation(String name) {
        thisEntity.applyAnimation(new org.allaymc.api.entity.data.EntityAnimation(name, "", "", ""));
    }

    private enum Phase {
        SPAWN,
        PHASE1,
        TRANSITION,
        PHASE2,
        DEAD
    }
}
