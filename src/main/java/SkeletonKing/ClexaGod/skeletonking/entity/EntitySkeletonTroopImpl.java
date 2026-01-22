package SkeletonKing.ClexaGod.skeletonking.entity;

import SkeletonKing.ClexaGod.skeletonking.component.SkeletonTroopAiComponent;
import lombok.Getter;
import lombok.experimental.Delegate;
import org.allaymc.api.component.Component;
import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.api.entity.component.EntityLivingComponent;
import org.allaymc.api.entity.component.EntityPhysicsComponent;
import org.allaymc.api.entity.interfaces.EntityLiving;
import org.allaymc.server.component.ComponentProvider;
import org.allaymc.server.entity.impl.EntityImpl;

import java.util.List;

public class EntitySkeletonTroopImpl extends EntityImpl implements EntityLiving, EntityPhysicsComponent {

    @Getter
    @Delegate
    private EntityLivingComponent livingComponent;
    @Getter
    @Delegate
    private EntityPhysicsComponent physicsComponent;
    @Getter
    private SkeletonTroopAiComponent aiComponent;

    public EntitySkeletonTroopImpl(EntityInitInfo initInfo, List<ComponentProvider<? extends Component>> componentProviders) {
        super(initInfo, componentProviders);
    }
}
