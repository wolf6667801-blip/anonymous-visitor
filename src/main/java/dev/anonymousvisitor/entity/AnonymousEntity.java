package dev.anonymousvisitor.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * Server-side behaviour for Anonymous.
 * This milestone adds stalking/observation flavour while retaining
 * vanilla zombie navigation and combat from the first prototype.
 */
public class AnonymousEntity extends ZombieEntity {
    private long nextWhisperAt = 0L;
    private long nextObservationAt = 0L;

    private static final String[] WHISPERS = {
        "Я всё ещё здесь...",
        "Не оборачивайся.",
        "Я видел, куда ты пошёл.",
        "Ты думал, что остался один?",
        "Этот дом больше не безопасен."
    };

    public AnonymousEntity(EntityType<? extends ZombieEntity> type, World world) {
        super(type, world);
        this.setCanBreakDoors(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return ZombieEntity.createZombieAttributes();
    }

    @Override
    public void tick() {
        super.tick();

        if (getWorld().isClient || !(getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        if (getCustomName() == null) {
            setCustomName(Text.literal("Anonymous"));
            setCustomNameVisible(true);
        }

        long now = serverWorld.getTime();
        PlayerEntity player = serverWorld.getClosestPlayer(this, 24.0);
        if (player == null || player.isSpectator()) {
            return;
        }

        // At close range, make the creature deliberately watch the player.
        if (squaredDistanceTo(player) < 12.0 * 12.0 && now >= nextObservationAt) {
            getLookControl().lookAt(player, 35.0F, 35.0F);
            nextObservationAt = now + 35L;
        }

        // Infrequent whispers; no spam and no forced client disconnects.
        if (now >= nextWhisperAt) {
            int index = getRandom().nextInt(WHISPERS.length);
            player.sendMessage(
                Text.literal("§8[§cAnonymous§8] §7" + WHISPERS[index]),
                false
            );
            nextWhisperAt = now + 900L + getRandom().nextInt(900);
        }
    }
}
