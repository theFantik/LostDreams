package net.fantik.lostdreams.client;

import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.block.custom.LucidAltarBlock;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.util.PortalRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** In-world processes shared by the handbook and JEI. The station isn't consumed. */
public record DreamRitual(List<ItemStack> stations, List<ItemStack> inputs, ItemStack result, Component instruction) {
    public static List<DreamRitual> all() {
        List<DreamRitual> rituals = new ArrayList<>();
        rituals.add(activatedCoal());
        rituals.add(new DreamRitual(List.of(new ItemStack(Items.WATER_BUCKET)),
                List.of(new ItemStack(Items.BLAZE_ROD), new ItemStack(ModItems.METEOR_CORE.get()),
                        new ItemStack(ModItems.STRANGE_ESSENCE.get())), new ItemStack(ModItems.STRANGE_STAFF.get()),
                Component.translatable("guide.lostdreams.water")));
        rituals.addAll(portals());
        rituals.add(altar());
        return List.copyOf(rituals);
    }

    public static DreamRitual activatedCoal() {
        return new DreamRitual(List.of(new ItemStack(ModBlocks.ZIRCON_CAMPFIRE)),
                List.of(new ItemStack(Items.COAL)), new ItemStack(ModItems.ACTIVATED_COAL.get()),
                Component.translatable("guide.lostdreams.cooking"));
    }

    public static List<DreamRitual> portals() {
        return PortalRegistry.getAll().stream().map(portal -> new DreamRitual(
                portal.getFrameBlocks().stream().map(ItemStack::new).toList(),
                List.of(new ItemStack(portal.getActivator())), new ItemStack(portal.getPortalBlock()),
                Component.translatable("guide.lostdreams.frame", portal.getMinWidth(), portal.getMinHeight()))).toList();
    }

    public static DreamRitual altar() {
        return new DreamRitual(List.of(new ItemStack(ModBlocks.LUCID_ALTAR)),
                List.of(new ItemStack(ModItems.LUCID_ESSENCE.get(), LucidAltarBlock.COST)),
                new ItemStack(ModItems.FIRE_VORTEX.get()), Component.translatable("guide.lostdreams.summon"));
    }
}
