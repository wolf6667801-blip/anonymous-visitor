package dev.anonymousvisitor.client;

import dev.anonymousvisitor.AnonymousVisitorClient;

import dev.anonymousvisitor.entity.AnonymousEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/** Renders Anonymous using its own custom texture and model. */
public class AnonymousRenderer extends MobEntityRenderer<AnonymousEntity, AnonymousModel> {
    private static final Identifier TEXTURE =
        Identifier.of("anonymous_visitor", "textures/entity/anonymous.png");

    public AnonymousRenderer(EntityRendererFactory.Context context) {
        super(context, new AnonymousModel(context.getPart(AnonymousVisitorClient.MODEL_LAYER)), 0.45F);
    }

    @Override
    public Identifier getTexture(AnonymousEntity entity) {
        return TEXTURE;
    }
}
