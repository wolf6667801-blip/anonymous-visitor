package dev.anonymousvisitor.registry;

import dev.anonymousvisitor.AnonymousVisitor;
import dev.anonymousvisitor.entity.AnonymousEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEntities {
    public static final EntityType<AnonymousEntity> ANONYMOUS = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(AnonymousVisitor.MOD_ID, "anonymous"),
        EntityType.Builder.create(AnonymousEntity::new, SpawnGroup.MONSTER)
            .dimensions(0.6F, 1.95F)
            .maxTrackingRange(10)
            .build()
    );

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(ANONYMOUS, AnonymousEntity.createAttributes());
    }

    private ModEntities() {}
}
