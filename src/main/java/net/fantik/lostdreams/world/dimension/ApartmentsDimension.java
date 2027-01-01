package net.fantik.lostdreams.world.dimension;

import net.fantik.lostdreams.util.DreamLanding;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.world.ApartmentDistrict;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import java.util.Optional;

public class ApartmentsDimension {

    public static final ResourceKey<Level> APARTMENTS_KEY = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "gigachrushchevka")
    );

    public static boolean isApartments(LevelAccessor level) {
        return level instanceof Level l && l.dimension().equals(APARTMENTS_KEY);
    }

    public static Optional<BlockPos> findLanding(ServerLevel level, BlockPos near) {
        // Prefer a street or entrance hall. Old chunks contain only the fields.
        for (int floor : new int[]{ApartmentDistrict.STREET, 0}) {
            for (var ground : BlockPos.spiralAround(near.atY(floor), 16, Direction.EAST, Direction.SOUTH)) {
                // Every entrance hall runs east-west on the same two rows as the street.
                int row = ground.getZ() & 15;
                if (floor == ApartmentDistrict.STREET && row != 7 && row != 8) continue;
                if (!level.getWorldBorder().isWithinBounds(ground)) continue;
                BlockPos feet = ground.above();
                if (DreamLanding.safe(level, feet)) return Optional.of(feet);
            }
        }
        return DreamLanding.find(level, near);
    }
}
