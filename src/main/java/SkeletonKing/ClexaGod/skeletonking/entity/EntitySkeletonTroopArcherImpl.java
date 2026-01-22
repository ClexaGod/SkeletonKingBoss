package SkeletonKing.ClexaGod.skeletonking.entity;

import SkeletonKing.ClexaGod.skeletonking.component.SkeletonTroopArcherAiComponent;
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

public class EntitySkeletonTroopArcherImpl extends EntityImpl implements EntityLiving, EntityPhysicsComponent {

    @Getter
    @Delegate
    private EntityLivingComponent livingComponent;
    @Getter
    @Delegate
    private EntityPhysicsComponent physicsComponent;
    @Getter
    private SkeletonTroopArcherAiComponent aiComponent;

    public EntitySkeletonTroopArcherImpl(EntityInitInfo initInfo, List<ComponentProvider<? extends Component>> componentProviders) {
        super(initInfo, componentProviders);
    }
}
