package net.fantik.lostdreams.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class MeteorWatcherEntity extends MeteorEntity {
    public MeteorWatcherEntity(EntityType<? extends MeteorWatcherEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MeteorEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 2)
                .add(Attributes.FLYING_SPEED, 0.30)
                .add(Attributes.FOLLOW_RANGE, 48);
    }
}
