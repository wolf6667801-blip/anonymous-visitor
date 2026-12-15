package dev.anonymousvisitor;

import dev.anonymousvisitor.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.ZombieEntityRenderer;

public class AnonymousVisitorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Temporary vanilla renderer for the first playable prototype.
        // Custom head/body model and facial emotion animation are planned next.
        EntityRendererRegistry.register(ModEntities.ANONYMOUS, ZombieEntityRenderer::new);
    }
}
