package net.fantik.lostdreams.client.renderer;

import net.fantik.lostdreams.LostDreams;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.Skeleton;

public final class DustyRenderers {
    private DustyRenderers() {}

    private static ResourceLocation skin(String name) {
        return ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "textures/entity/dusty_" + name + ".png");
    }

    public static final class DustySpider extends SpiderRenderer<Spider> {
        private static final ResourceLocation SKIN = skin("spider");

        public DustySpider(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(Spider entity) {
            return SKIN;
        }
    }

    public static final class DustyZombie extends ZombieRenderer {
        private static final ResourceLocation SKIN = skin("zombie");

        public DustyZombie(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(Zombie entity) {
            return SKIN;
        }
    }

    public static final class DustySkeleton extends SkeletonRenderer<Skeleton> {
        private static final ResourceLocation SKIN = skin("skeleton");

        public DustySkeleton(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(Skeleton entity) {
            return SKIN;
        }
    }
}
