package dev.anonymousvisitor.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/**
 * Anonymous: hostile stalker prototype.
 * This version adds safe, world-bounded stalking and brief nameplate mimicry.
 * It never disconnects the player or alters/deletes their world data.
 */
public class AnonymousEntity extends ZombieEntity {
    private long nextWhisperAt = 0L;
    private long nextObservationAt = 0L;
    private long mimicNameUntil = 0L;
    private long nextStalkTeleportAt = 0L;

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

        PlayerEntity player = serverWorld.getClosestPlayer(this, 40.0);
        if (player == null || player.isSpectator()) {
            if (mimicNameUntil != 0L && now >= mimicNameUntil) {
                restoreAnonymousName();
            }
            return;
        }

        // Briefly copies only the nearby player's visible nameplate.
        if (squaredDistanceTo(player) < 100.0 && mimicNameUntil == 0L) {
            setCustomName(Text.literal(player.getName().getString()));
            setCustomNameVisible(true);
            mimicNameUntil = now + 240L;
        }
        if (mimicNameUntil != 0L && now >= mimicNameUntil) {
            restoreAnonymousName();
        }

        // Deliberately watches the player when close.
        if (squaredDistanceTo(player) < 144.0 && now >= nextObservationAt) {
            getLookControl().lookAt(player, 35.0F, 35.0F);
            nextObservationAt = now + 35L;
        }

        // Rare, safe stalking reposition: only onto a clear spot with solid ground.
        // It does not teleport inside blocks or force a player disconnect.
        if (now >= nextStalkTeleportAt && squaredDistanceTo(player) > 18.0 * 18.0
                && squaredDistanceTo(player) < 36.0 * 36.0
                && getRandom().nextInt(100) == 0) {
            tryStalkTeleport(serverWorld, player);
            nextStalkTeleportAt = now + 2400L + getRandom().nextInt(2400);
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

    private void restoreAnonymousName() {
        setCustomName(Text.literal("Anonymous"));
        setCustomNameVisible(true);
        mimicNameUntil = 0L;
    }

    private void tryStalkTeleport(ServerWorld world, PlayerEntity player) {
        float yaw = player.getYaw() * MathHelper.RADIANS_PER_DEGREE;
        double behindX = MathHelper.sin(yaw) * 4.0;
        double behindZ = -MathHelper.cos(yaw) * 4.0;
        int x = MathHelper.floor(player.getX() + behindX);
        int z = MathHelper.floor(player.getZ() + behindZ);
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos feet = new BlockPos(x, y, z);

        if (!world.getBlockState(feet).isAir()
                || !world.getBlockState(feet.up()).isAir()
                || !world.getBlockState(feet.down()).isSolidBlock(world, feet.down())) {
            return;
        }

        requestTeleport(x + 0.5, y, z + 0.5);
        setYaw(player.getYaw());
        world.spawnParticles(ParticleTypes.PORTAL, getX(), getY() + 1.0, getZ(),
            18, 0.35, 0.7, 0.35, 0.02);
        world.playSound(null, feet, SoundEvents.ENTITY_ENDERMAN_TELEPORT,
            SoundCategory.HOSTILE, 0.7F, 0.7F);
    }
}
