package net.fantik.lostdreams.item;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.block.entity.ZirconCampfireBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class PortalActivatorTests {
    private static final BlockPos CENTER = new BlockPos(2, 1, 2);

    @GameTest(template = "empty")
    public static void eatPortalKeys(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setHealth(2);
        player.getFoodData().setFoodLevel(9);
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 400));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400));
        var coal = new ItemStack(ModItems.ACTIVATED_COAL.get(), 2);
        coal.finishUsingItem(level, player);
        helper.assertTrue(coal.getCount() == 1 && player.getHealth() == 17 && player.getFoodData().getFoodLevel() == 9,
                "Coal must restore 75% of max HP without feeding the player");
        helper.assertTrue(!player.hasEffect(MobEffects.POISON) && !player.hasEffect(MobEffects.WEAKNESS)
                && player.hasEffect(MobEffects.MOVEMENT_SPEED), "Coal should cleanse only harmful effects");

        player.getFoodData().setFoodLevel(20);
        var heart = new ItemStack(ModItems.KINGS_HEART.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, heart);
        helper.assertTrue(heart.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(),
                "Heart should be edible at full hunger");
        heart.finishUsingItem(level, player);
        helper.assertTrue(heart.isEmpty(), "Heart not consumed");
        var effects = java.util.Map.of(MobEffects.REGENERATION, 1, MobEffects.ABSORPTION, 3,
                MobEffects.FIRE_RESISTANCE, 0, MobEffects.DAMAGE_RESISTANCE, 0, MobEffects.DAMAGE_BOOST, 3);
        effects.forEach((effect, amplifier) -> {
            var applied = player.getEffect(effect);
            helper.assertTrue(applied != null && applied.getDuration() == 3600 && applied.getAmplifier() == amplifier,
                    "Wrong duration or level for " + effect);
        });
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void zirconCoal(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        helper.setBlock(CENTER.below(), Blocks.STONE);
        helper.setBlock(CENTER, ModBlocks.ZIRCON_CAMPFIRE.get());
        var campfire = (ZirconCampfireBlockEntity) level.getBlockEntity(pos);
        var coal = new ItemStack(Items.COAL, 2);
        helper.assertTrue(level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING,
                new SingleRecipeInput(coal), level).isEmpty(), "Vanilla campfires must not activate coal");
        helper.assertTrue(campfire.getCookingTime(new ItemStack(Items.BEEF)) > 0, "Regular campfire recipe missing");
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.getAbilities().instabuild = false;
            player.setItemInHand(InteractionHand.MAIN_HAND, coal);
            player.gameMode.useItemOn(player, level, coal, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            helper.assertTrue(coal.getCount() == 1 && campfire.getItems().getFirst().is(Items.COAL),
                    "Should place exactly one coal");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        var state = level.getBlockState(pos);
        helper.assertTrue(state.getValue(CampfireBlock.LIT), "Test fire is not lit");
        for (int i = 0; i < 400; ++i) ZirconCampfireBlockEntity.cookTick(level, pos, state, campfire);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1),
                e -> e.getItem().is(ModItems.ACTIVATED_COAL.get()));
        helper.assertTrue(drops.size() == 1 && drops.getFirst().getItem().getCount() == 1
                && campfire.getItems().getFirst().isEmpty(), "Incorrect activated coal output");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "staff")
    public static void staffInWater(GameTestHelper helper) {
        for (var pos : BlockPos.betweenClosed(1, 0, 1, 3, 1, 3)) helper.setBlock(pos, Blocks.STONE);
        helper.setBlock(CENTER, Blocks.AIR);
        var at = Vec3.atCenterOf(CENTER);
        var rod = helper.spawnItem(Items.BLAZE_ROD, at);
        var core = helper.spawnItem(ModItems.METEOR_CORE.get(), at);
        var essence = helper.spawnItem(ModItems.STRANGE_ESSENCE.get(), at);
        rod.getItem().setCount(2);
        essence.getItem().setCount(2);
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(core.isAlive() && essence.getItem().getCount() == 2, "Crafted on dry land");
            helper.setBlock(CENTER, Blocks.WATER);
        });
        helper.runAfterDelay(48, () -> {
            var result = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                    new AABB(helper.absolutePos(CENTER)).inflate(2), e -> e.getItem().is(ModItems.STRANGE_STAFF.get()));
            helper.assertTrue(result.size() == 1 && result.getFirst().getItem().getDamageValue() == 0,
                    "Expected one intact staff in water");
            helper.assertTrue(!core.isAlive() && rod.getItem().getCount() == 1 && essence.getItem().getCount() == 1,
                    "Incorrect ingredient counts");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "biome")
    public static void staffBiomeRadius(GameTestHelper helper) {
        var level = helper.getLevel();
        var center = helper.absolutePos(CENTER).atY(80);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(center));
        var hand = InteractionHand.MAIN_HAND;
        var staff = new ItemStack(ModItems.STRANGE_STAFF.get());
        player.setItemInHand(hand, staff);
        for (int x = -16; x <= 16; x += 16) {
            for (int z = -16; z <= 16; z += 16) level.getChunk(center.offset(x, 0, z));
        }
        var old = level.getBiome(center);
        staff.use(level, player, hand);
        helper.assertTrue(staff.getDamageValue() == 0 && level.getBiome(center).equals(old), "Unintended cast");
        player.setShiftKeyDown(true);
        staff.use(level, player, hand);
        var replacement = level.getBiome(center);
        helper.assertTrue(!replacement.equals(old) && staff.getDamageValue() == staff.getMaxDamage() / 2,
                "Expected a different biome for half durability");
        int qx = QuartPos.fromBlock(center.getX()), qy = QuartPos.fromBlock(center.getY()), qz = QuartPos.fromBlock(center.getZ());
        for (int x = qx - 5; x <= qx + 5; x++) {
            for (int z = qz - 5; z <= qz + 5; z++) {
                int dx = QuartPos.toBlock(x) + 2 - center.getX();
                int dz = QuartPos.toBlock(z) + 2 - center.getZ();
                var expected = dx * dx + dz * dz + 4 <= 225 ? replacement : old;
                helper.assertTrue(level.getNoiseBiome(x, qy, z).equals(expected), "Wrong footprint at " + x + "," + z);
            }
        }
        helper.assertTrue(level.getNoiseBiome(qx, qy + 5, qz).equals(old), "Changed biome above sphere");
        player.getCooldowns().removeCooldown(staff.getItem());
        staff.use(level, player, hand);
        helper.assertTrue(staff.isEmpty(), "A full staff should last two casts");
        helper.succeed();
    }
}
