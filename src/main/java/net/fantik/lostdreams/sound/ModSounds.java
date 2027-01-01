package net.fantik.lostdreams.sound;

import net.fantik.lostdreams.LostDreams;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, LostDreams.MOD_ID);

    public record ParalysisSounds(DeferredHolder<SoundEvent, SoundEvent> appear,
                                  DeferredHolder<SoundEvent, SoundEvent> ambient,
                                  DeferredHolder<SoundEvent, SoundEvent> attack,
                                  DeferredHolder<SoundEvent, SoundEvent> hurt,
                                  DeferredHolder<SoundEvent, SoundEvent> death,
                                  DeferredHolder<SoundEvent, SoundEvent> step) {
        private ParalysisSounds(String id) {
            this(sound(id, "appear"), sound(id, "ambient"), sound(id, "attack"),
                    sound(id, "hurt"), sound(id, "death"), sound(id, "step"));
        }

        private static DeferredHolder<SoundEvent, SoundEvent> sound(String id, String action) {
            return SOUND_EVENTS.register("entity." + id + "." + action, SoundEvent::createVariableRangeEvent);
        }
    }

    public static final ParalysisSounds PARALYSIS = new ParalysisSounds("sleep_paralysis");
    public static final ParalysisSounds NULL_PARALYSIS = new ParalysisSounds("null_sleep_paralysis");
    public static final ParalysisSounds STRANGE_PARALYSIS = new ParalysisSounds("strange_sleep_paralysis");

    private static DeferredHolder<SoundEvent, SoundEvent> stalker(String name) {
        return SOUND_EVENTS.register("entity.lucid_stalker." + name, SoundEvent::createVariableRangeEvent);
    }

    public static final DeferredHolder<SoundEvent, SoundEvent> STALKER_HURT = stalker("hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> STALKER_SPIKES = stalker("spikes");
    public static final DeferredHolder<SoundEvent, SoundEvent> STALKER_WAVE = stalker("wave");
    public static final DeferredHolder<SoundEvent, SoundEvent> STALKER_IMPACT = stalker("impact");
    public static final DeferredHolder<SoundEvent, SoundEvent> STALKER_DEATH = stalker("death");

    // ===== Звуки моба =====
    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_BUG_AMBIENT =
            SOUND_EVENTS.register("entity.null_bug.ambient",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:entity.null_bug.ambient")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LUCID_WASTE_AMBIENT =
            SOUND_EVENTS.register("entity.lucid_waste.ambient",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:entity.lucid_waste.ambient")));

    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_BUG_HURT =
            SOUND_EVENTS.register("entity.null_bug.hurt",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:entity.null_bug.hurt")));

    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_BUG_DEATH =
            SOUND_EVENTS.register("entity.null_bug.death",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:entity.null_bug.death")));

    // ===== Звуки блока null_ground =====
    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_GROUND_BREAK =
            SOUND_EVENTS.register("block.null_ground.break",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:block.null_ground.break")));

    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_GROUND_STEP =
            SOUND_EVENTS.register("block.null_ground.step",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:block.null_ground.step")));

    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_GROUND_PLACE =
            SOUND_EVENTS.register("block.null_ground.place",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:block.null_ground.place")));

    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_GROUND_HIT =
            SOUND_EVENTS.register("block.null_ground.hit",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:block.null_ground.hit")));

    public static final DeferredHolder<SoundEvent, SoundEvent> NULL_GROUND_FALL =
            SOUND_EVENTS.register("block.null_ground.fall",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:block.null_ground.fall")));

    // Ленивая инициализация — SoundType создаётся только при первом обращении,
    // когда SoundEvent уже точно зарегистрированы
    private static SoundType nullGroundSoundType = null;

    public static SoundType getNullGroundSoundType() {
        if (nullGroundSoundType == null) {
            nullGroundSoundType = new SoundType(
                    1.0F, 1.0F,
                    NULL_GROUND_BREAK.get(),
                    NULL_GROUND_STEP.get(),
                    NULL_GROUND_PLACE.get(),
                    NULL_GROUND_HIT.get(),
                    NULL_GROUND_FALL.get()
            );
        }
        return nullGroundSoundType;
    }
    public static final DeferredHolder<SoundEvent, SoundEvent> SURREAL_GLOWCRYSTAL_BREAK =
            SOUND_EVENTS.register("block.surreal_glowcrystal.break",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:block.surreal_glowcrystal.break")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SURREAL_GLOWCRYSTAL_STEP =
            SOUND_EVENTS.register("block.surreal_glowcrystal.step",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:block.surreal_glowcrystal.step")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SURREAL_GLOWCRYSTAL_PLACE =
            SOUND_EVENTS.register("block.surreal_glowcrystal.place",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.parse("lostdreams:block.surreal_glowcrystal.place")));

    private static SoundType glowcSoundType = null;

    public static SoundType getglowcSoundType() {
        if (glowcSoundType == null) {
            glowcSoundType = new SoundType(
                    1.0F, 1.0F,
                    SURREAL_GLOWCRYSTAL_BREAK.get(),
                    SURREAL_GLOWCRYSTAL_STEP.get(),
                    SURREAL_GLOWCRYSTAL_PLACE.get(),
                    SURREAL_GLOWCRYSTAL_BREAK.get(),
                    SURREAL_GLOWCRYSTAL_BREAK.get()

            );
        }
        return glowcSoundType;
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
