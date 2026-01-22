package SkeletonKing.ClexaGod.skeletonking.event;

import SkeletonKing.ClexaGod.skeletonking.entity.EntitySkeletonKingImpl;
import org.allaymc.api.eventbus.EventHandler;
import org.allaymc.api.eventbus.event.entity.EntityDamageEvent;
import org.allaymc.api.eventbus.event.entity.EntityHealthChangeEvent;

public class SkeletonKingEventListener {

    @EventHandler(priority = 100)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof EntitySkeletonKingImpl king)) {
            return;
        }
        var ai = king.getAiComponent();
        if (ai != null && ai.isImmune()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = 100)
    public void onHealthChange(EntityHealthChangeEvent event) {
        if (!(event.getEntity() instanceof EntitySkeletonKingImpl king)) {
            return;
        }
        var ai = king.getAiComponent();
        if (ai == null) {
            return;
        }
        if (event.getNewHealth() > 0) {
            return;
        }
        if (ai.isPhase1()) {
            event.setNewHealth(ai.getMaxHealth());
            ai.startPhaseTwoTransition();
        } else if (ai.isPhase2()) {
            ai.markDead();
        }
    }
}
