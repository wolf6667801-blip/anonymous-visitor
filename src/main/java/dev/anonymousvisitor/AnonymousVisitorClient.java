package dev.anonymousvisitor;

import dev.anonymousvisitor.client.AnonymousModel;
import dev.anonymousvisitor.client.AnonymousRenderer;
import dev.anonymousvisitor.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class AnonymousVisitorClient implements ClientModInitializer {
    public static final EntityModelLayer MODEL_LAYER =
        new EntityModelLayer(Identifier.of("anonymous_visitor", "anonymous"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(MODEL_LAYER, AnonymousModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.ANONYMOUS, AnonymousRenderer::new);
    }
}
