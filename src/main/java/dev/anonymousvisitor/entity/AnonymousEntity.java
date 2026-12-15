package dev.anonymousvisitor.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * Anonymous: hostile stalker prototype.
 * Uses the vanilla zombie rig for stability while adding stronger pursuit,
 * player-name mimicry at close range, observation and occasional whispers.
 */
public class AnonymousEntity extends ZombieEntity {
    private long nextWhisperAt = 0L;
    private long nextObservationAt = 0L;
    private long mimicNameUntil = 0L;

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
        return ZombieEntity.createZombieAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 32.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.29)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0);
    }

    @Override
    public void tick() {
        super.tick();

        if (getWorld().isClient || !(getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        long now = serverWorld.getTime();
        if (getCustomName() == null) {
            setCustomName(Text.literal("Anonymous"));
            setCustomNameVisible(true);
        }

        PlayerEntity player = serverWorld.getClosestPlayer(this, 24.0);
        if (player == null || player.isSpectator()) {
            if (mimicNameUntil != 0L && now >= mimicNameUntil) {
                setCustomName(Text.literal("Anonymous"));
                mimicNameUntil = 0L;
            }
            return;
        }

        // Briefly copies the nearby player's visible name, then reverts.
        // This is a nameplate illusion, not a real player account or skin theft.
        if (squaredDistanceTo(player) < 10.0 * 10.0 && now >= mimicNameUntil) {
            setCustomName(Text.literal(player.getName().getString()));
            setCustomNameVisible(true);
            mimicNameUntil = now + 240L;
        }
        if (mimicNameUntil != 0L && now >= mimicNameUntil) {
            setCustomName(Text.literal("Anonymous"));
            mimicNameUntil = 0L;
        }

        if (squaredDistanceTo(player) < 12.0 * 12.0 && now >= nextObservationAt) {
            getLookControl().lookAt(player, 35.0F, 35.0F);
            nextObservationAt = now + 35L;
        }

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
