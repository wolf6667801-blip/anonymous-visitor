package dev.anonymousvisitor.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class AnonymousEntity extends ZombieEntity {
    private long nextWhisperAt = 0L;

    public AnonymousEntity(EntityType<? extends ZombieEntity> type, World world) {
        super(type, world);
        this.setCanBreakDoors(true);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return ZombieEntity.createZombieAttributes();
    }

    @Override
    public void tick() {
        super.tick();

        if (!getWorld().isClient && getWorld() instanceof ServerWorld serverWorld) {
            if (getCustomName() == null) {
                setCustomName(Text.literal("Anonymous"));
                setCustomNameVisible(true);
            }

            long now = serverWorld.getTime();
            if (now >= nextWhisperAt) {
                PlayerEntity player = serverWorld.getClosestPlayer(this, 24.0);
                if (player != null && !player.isSpectator()) {
                    player.sendMessage(Text.literal("§8[§cAnonymous§8] §7Я всё ещё здесь..."), false);
                    nextWhisperAt = now + 900L;
                }
            }
        }
    }
}
