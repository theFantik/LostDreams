package net.fantik.lostdreams.world;

import com.mojang.serialization.MapCodec;
import net.fantik.lostdreams.LostDreams;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class SanctumWaterProcessor extends StructureProcessor {
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
            DeferredRegister.create(BuiltInRegistries.STRUCTURE_PROCESSOR, LostDreams.MOD_ID);
    private static final MapCodec<SanctumWaterProcessor> CODEC = MapCodec.unit(new SanctumWaterProcessor());
    private static final Supplier<StructureProcessorType<SanctumWaterProcessor>> TYPE =
            PROCESSORS.register("sanctum_water", () -> () -> CODEC);

    @Override
    protected StructureProcessorType<?> getType() {
        return TYPE.get();
    }

    @Override
    public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos origin, BlockPos pivot,
            StructureTemplate.StructureBlockInfo original, StructureTemplate.StructureBlockInfo placed,
            StructurePlaceSettings settings, StructureTemplate template) {
        // Jigsaw placement skips neighbour updates. Queue fluid ticks only for this chunk's outlets.
        if (placed.state().is(Blocks.WATER) && level instanceof ServerLevelAccessor server) {
            var bounds = settings.getBoundingBox();
            if (bounds == null || bounds.isInside(placed.pos())) {
                server.scheduleTick(placed.pos(), placed.state().getFluidState().getType(), 1);
            }
        }
        return placed;
    }
}
