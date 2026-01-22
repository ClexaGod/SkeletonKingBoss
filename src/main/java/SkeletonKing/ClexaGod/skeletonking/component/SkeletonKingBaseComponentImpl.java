package SkeletonKing.ClexaGod.skeletonking.component;

import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.server.entity.component.EntityBaseComponentImpl;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public class SkeletonKingBaseComponentImpl extends EntityBaseComponentImpl {

    public SkeletonKingBaseComponentImpl(EntityInitInfo info) {
        super(info);
    }

    @Override
    public AABBdc getBaseAABB() {
        return new AABBd(-0.7, 0.0, -0.7, 0.7, 4.0, 0.7);
    }
}
