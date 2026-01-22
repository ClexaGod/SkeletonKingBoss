package SkeletonKing.ClexaGod.skeletonking.component;

import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.server.component.annotation.OnInitFinish;
import org.allaymc.server.entity.component.EntityLivingComponentImpl;

public class SkeletonTroopLivingComponentImpl extends EntityLivingComponentImpl {

    private static final float MAX_HEALTH = 10.0f;

    @Override
    public boolean hasDrowningDamage() {
        return false;
    }

    @OnInitFinish
    public void onInitFinish(EntityInitInfo initInfo) {
        setMaxHealth(MAX_HEALTH);
        setHealth(MAX_HEALTH);
    }
}
