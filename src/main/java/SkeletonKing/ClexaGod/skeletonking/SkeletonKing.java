package SkeletonKing.ClexaGod.skeletonking;

import SkeletonKing.ClexaGod.skeletonking.component.SkeletonKingAiComponent;
import SkeletonKing.ClexaGod.skeletonking.component.SkeletonKingBaseComponentImpl;
import SkeletonKing.ClexaGod.skeletonking.component.SkeletonKingLivingComponentImpl;
import SkeletonKing.ClexaGod.skeletonking.component.SkeletonKingPhysicsComponentImpl;
import SkeletonKing.ClexaGod.skeletonking.component.SkeletonTroopAiComponent;
import SkeletonKing.ClexaGod.skeletonking.component.SkeletonTroopArcherAiComponent;
import SkeletonKing.ClexaGod.skeletonking.component.SkeletonTroopBaseComponentImpl;
import SkeletonKing.ClexaGod.skeletonking.component.SkeletonTroopLivingComponentImpl;
import SkeletonKing.ClexaGod.skeletonking.component.SkeletonTroopPhysicsComponentImpl;
import SkeletonKing.ClexaGod.skeletonking.entity.EntitySkeletonKingImpl;
import SkeletonKing.ClexaGod.skeletonking.entity.EntitySkeletonTroopArcherImpl;
import SkeletonKing.ClexaGod.skeletonking.entity.EntitySkeletonTroopImpl;
import SkeletonKing.ClexaGod.skeletonking.event.SkeletonKingEventListener;
import SkeletonKing.ClexaGod.skeletonking.item.SkeletonKingSpawnEggComponent;
import org.allaymc.api.entity.type.EntityType;
import org.allaymc.api.item.creative.CreativeItemCategory;
import org.allaymc.api.item.creative.CreativeItemGroup;
import org.allaymc.api.item.data.ItemData;
import org.allaymc.api.item.type.ItemType;
import org.allaymc.api.plugin.Plugin;
import org.allaymc.api.registry.Registries;
import org.allaymc.api.server.Server;
import org.allaymc.api.utils.identifier.Identifier;
import org.allaymc.server.entity.type.AllayEntityType;
import org.allaymc.server.item.impl.ItemSpawnEggStackImpl;
import org.allaymc.server.item.type.AllayItemType;
import org.allaymc.server.item.type.CustomItemDefinitionGenerator;

public class SkeletonKing extends Plugin {

    public static final Identifier KING_ID = new Identifier("rt:king_skeleton");
    public static final Identifier KING_EGG_ID = new Identifier("rt:king_skeleton_spawn_egg");
    public static final Identifier TROOP_ID = new Identifier("rt:skeleton_troop");
    public static final Identifier TROOP_ARCHER_ID = new Identifier("rt:skeleton_troop_archer");

    private EntityType<?> skeletonKingType;
    private EntityType<?> skeletonTroopType;
    private EntityType<?> skeletonTroopArcherType;
    private ItemType<?> skeletonKingEggType;

    private final SkeletonKingEventListener eventListener = new SkeletonKingEventListener();

    @Override
    public void onLoad() {
        pluginLogger.info("SkeletonKing is loading...");
        registerEntityTypes();
        registerItems();
        pluginLogger.info("SkeletonKing loaded!");
    }

    @Override
    public void onEnable() {
        pluginLogger.info("SkeletonKing is enabling...");
        Server.getInstance().getEventBus().registerListener(eventListener);
        registerCreativeItems();
        pluginLogger.info("SkeletonKing enabled!");
    }

    @Override
    public void onDisable() {
        Server.getInstance().getEventBus().unregisterListener(eventListener);
        pluginLogger.info("SkeletonKing disabled!");
    }

    private void registerEntityTypes() {
        skeletonKingType = AllayEntityType
                .builder(EntitySkeletonKingImpl.class)
                .identifier(KING_ID)
                .addComponent(SkeletonKingBaseComponentImpl::new, SkeletonKingBaseComponentImpl.class)
                .addComponent(SkeletonKingLivingComponentImpl::new, SkeletonKingLivingComponentImpl.class)
                .addComponent(SkeletonKingPhysicsComponentImpl::new, SkeletonKingPhysicsComponentImpl.class)
                .addComponent(SkeletonKingAiComponent::new, SkeletonKingAiComponent.class)
                .build(getClass().getClassLoader());

        skeletonTroopType = AllayEntityType
                .builder(EntitySkeletonTroopImpl.class)
                .identifier(TROOP_ID)
                .addComponent(SkeletonTroopBaseComponentImpl::new, SkeletonTroopBaseComponentImpl.class)
                .addComponent(SkeletonTroopLivingComponentImpl::new, SkeletonTroopLivingComponentImpl.class)
                .addComponent(SkeletonTroopPhysicsComponentImpl::new, SkeletonTroopPhysicsComponentImpl.class)
                .addComponent(SkeletonTroopAiComponent::new, SkeletonTroopAiComponent.class)
                .build(getClass().getClassLoader());

        skeletonTroopArcherType = AllayEntityType
                .builder(EntitySkeletonTroopArcherImpl.class)
                .identifier(TROOP_ARCHER_ID)
                .addComponent(SkeletonTroopBaseComponentImpl::new, SkeletonTroopBaseComponentImpl.class)
                .addComponent(SkeletonTroopLivingComponentImpl::new, SkeletonTroopLivingComponentImpl.class)
                .addComponent(SkeletonTroopPhysicsComponentImpl::new, SkeletonTroopPhysicsComponentImpl.class)
                .addComponent(SkeletonTroopArcherAiComponent::new, SkeletonTroopArcherAiComponent.class)
                .build(getClass().getClassLoader());
    }

    private void registerItems() {
        skeletonKingEggType = AllayItemType
                .builder(ItemSpawnEggStackImpl.class)
                .identifier(KING_EGG_ID)
                .itemData(ItemData.builder().maxStackSize(64).build())
                .itemDefinitionGenerator(CustomItemDefinitionGenerator.builder()
                        .texture("skeleton_king_egg")
                        .displayName("item.spawn_egg.entity.rt:king_skeleton.name")
                        .allowOffHand(true)
                        .build())
                .addComponent(initInfo -> new SkeletonKingSpawnEggComponent(initInfo, KING_ID), SkeletonKingSpawnEggComponent.class)
                .build(getClass().getClassLoader());
    }

    private void registerCreativeItems() {
        if (skeletonKingEggType == null) {
            return;
        }

        CreativeItemCategory nature = Registries.CREATIVE_ITEMS.getNatureCategory();
        CreativeItemGroup group = nature.getNamedGroup("itemGroup.name.mobEgg");
        if (group == null) {
            group = nature.registerGroup("itemGroup.name.mobEgg", skeletonKingEggType.createItemStack());
        }
        group.registerItem(skeletonKingEggType.createItemStack());
    }
}
