package SkeletonKing.ClexaGod.skeletonking.component;

import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.server.entity.component.EntityBaseComponentImpl;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public class SkeletonTroopBaseComponentImpl extends EntityBaseComponentImpl {

    public SkeletonTroopBaseComponentImpl(EntityInitInfo info) {
        super(info);
    }

    @Override
    public AABBdc getBaseAABB() {
        return new AABBd(-0.25, 0.0, -0.25, 0.25, 1.2, 0.25);
    }
}
