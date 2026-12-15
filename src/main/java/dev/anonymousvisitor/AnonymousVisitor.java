package dev.anonymousvisitor;

import dev.anonymousvisitor.entity.AnonymousEntity;
import dev.anonymousvisitor.registry.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import static net.minecraft.server.command.CommandManager.literal;

public class AnonymousVisitor implements ModInitializer {
    public static final String MOD_ID = "anonymous_visitor";

    @Override
    public void onInitialize() {
        ModEntities.initialize();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(literal("anonymous")
                .then(literal("summon").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    ServerWorld world = context.getSource().getWorld();
                    AnonymousEntity entity = ModEntities.ANONYMOUS.create(world);
                    if (entity == null) return 0;

                    BlockPos pos = player.getBlockPos().add(2, 0, 2);
                    entity.refreshPositionAndAngles(pos, player.getYaw(), 0.0F);
                    entity.setCustomName(Text.literal("Anonymous"));
                    entity.setCustomNameVisible(true);
                    world.spawnEntity(entity);
                    context.getSource().sendFeedback(
                        () -> Text.literal("Anonymous уже в этом мире..."), false
                    );
                    return 1;
                }))
            )
        );
    }
}
