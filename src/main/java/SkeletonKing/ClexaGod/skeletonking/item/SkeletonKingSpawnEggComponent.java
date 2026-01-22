package SkeletonKing.ClexaGod.skeletonking.item;

import org.allaymc.api.block.dto.PlayerInteractInfo;
import org.allaymc.api.entity.EntityInitInfo;
import org.allaymc.api.item.ItemStackInitInfo;
import org.allaymc.api.registry.Registries;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.api.world.Dimension;
import org.allaymc.server.item.component.ItemBaseComponentImpl;
import org.joml.Vector3ic;

public class SkeletonKingSpawnEggComponent extends ItemBaseComponentImpl {

    private final Identifier entityId;

    public SkeletonKingSpawnEggComponent(ItemStackInitInfo initInfo, Identifier entityId) {
        super(initInfo);
        this.entityId = entityId;
    }

    @Override
    public boolean useItemOnBlock(Dimension dimension, Vector3ic placeBlockPos, PlayerInteractInfo interactInfo) {
        if (interactInfo == null) {
            return false;
        }
        var type = Registries.ENTITIES.get(entityId);
        if (type == null) {
            return false;
        }

        var clickedPos = interactInfo.clickedPos();
        var clickedBlockPos = interactInfo.clickedBlockPos();
        var entity = type.createEntity(
                EntityInitInfo.builder()
                        .dimension(dimension)
                        .pos(
                                (double) clickedPos.x() + clickedBlockPos.x(),
                                (double) clickedPos.y() + clickedBlockPos.y(),
                                (double) clickedPos.z() + clickedBlockPos.z()
                        )
                        .build()
        );
        dimension.getEntityManager().addEntity(entity);
        return true;
    }
}
