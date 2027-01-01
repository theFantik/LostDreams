package net.fantik.lostdreams.util;

import net.fantik.lostdreams.item.ModItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/**
 * Описание одного типа портала.
 * Регистрируй новые порталы через PortalRegistry.register(...)
 *
 * Пример:
 * PortalRegistry.register(PortalDefinition.builder(PortalDefinition.Tier.ZERO)
 *     .frame(ModBlocks.NULL_STONE)
 *     .portalBlock(ModBlocks.NULL_ZONE_PORTAL)
 *     .destination(NullZoneDimension.NULL_ZONE_KEY)
 *     .minWidth(2).minHeight(3)
 *     .build());
 */
public class PortalDefinition {

    public enum Tier {
        ZERO(ModItems.ACTIVATED_COAL),
        ONE(ModItems.STRANGE_STAFF),
        TWO(ModItems.KINGS_HEART);

        private final DeferredItem<?> activator;

        Tier(DeferredItem<?> activator) {
            this.activator = activator;
        }
    }

    private final Tier tier;
    private final List<Block> frameBlocks;
    private final Block portalBlock;
    private final ResourceKey<Level> destination;
    private final int minWidth;
    private final int minHeight;
    private final int maxWidth;
    private final int maxHeight;

    private PortalDefinition(Builder builder) {
        this.tier = builder.tier;
        this.frameBlocks   = builder.frameBlocks;
        this.portalBlock   = builder.portalBlock;
        this.destination   = builder.destination;
        this.minWidth      = builder.minWidth;
        this.minHeight     = builder.minHeight;
        this.maxWidth      = builder.maxWidth;
        this.maxHeight     = builder.maxHeight;
    }

    /** First material is used for generated exits. Every listed material is valid in a built frame. */
    public Block getFrameBlock() { return frameBlocks.getFirst(); }
    public List<Block> getFrameBlocks() { return frameBlocks; }
    public boolean isFrame(Block block) { return frameBlocks.contains(block); }
    public Block getPortalBlock()         { return portalBlock; }
    public ResourceKey<Level> getDestination() { return destination; }
    public int getMinWidth()              { return minWidth; }
    public int getMinHeight()             { return minHeight; }
    public int getMaxWidth()              { return maxWidth; }
    public int getMaxHeight()             { return maxHeight; }

    public Item getActivator() { return tier.activator.get(); }
    public static Builder builder(Tier tier) { return new Builder(tier); }

    public static class Builder {
        private final Tier tier;

        private Builder(Tier tier) {
            this.tier = tier;
        }

        private List<Block> frameBlocks = List.of();
        private Block portalBlock;
        private ResourceKey<Level> destination;
        private int minWidth  = 2;
        private int minHeight = 3;
        private int maxWidth  = 21;
        private int maxHeight = 21;

        public Builder frame(Block... blocks) {
            this.frameBlocks = List.of(blocks);
            return this;
        }
        public Builder frame(DeferredBlock<? extends Block> b)   { return frame(b.get()); }
        public Builder portalBlock(Block block)                   { this.portalBlock = block; return this; }
        public Builder portalBlock(DeferredBlock<? extends Block> b) { return portalBlock(b.get()); }
        public Builder destination(ResourceKey<Level> key)        { this.destination = key; return this; }
        public Builder minWidth(int w)                            { this.minWidth  = w; return this; }
        public Builder minHeight(int h)                           { this.minHeight = h; return this; }
        public Builder maxWidth(int w)                            { this.maxWidth  = w; return this; }
        public Builder maxHeight(int h)                           { this.maxHeight = h; return this; }

        public PortalDefinition build() {
            if (frameBlocks.isEmpty()) throw new IllegalStateException("Portal frame block not set");
            if (portalBlock == null) throw new IllegalStateException("Portal block not set");
            if (destination == null) throw new IllegalStateException("Portal destination not set");
            return new PortalDefinition(this);
        }
    }
}