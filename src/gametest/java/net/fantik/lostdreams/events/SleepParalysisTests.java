package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.ModEntities;
import net.fantik.lostdreams.entity.SleepParalysisEntity;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.fantik.lostdreams.world.dimension.NullZoneDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class SleepParalysisTests {
    private static BlockPos bedroom(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos head = helper.absolutePos(new BlockPos(2, 1, 2));
        for (BlockPos floor : BlockPos.betweenClosed(head.offset(-2, -1, -2), head.offset(2, -1, 2))) {
            level.setBlock(floor, Blocks.STONE.defaultBlockState(), 2);
        }
        var bed = Blocks.CYAN_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        level.setBlock(head.south(), bed.setValue(BedBlock.PART, BedPart.FOOT), 18);
        level.setBlock(head, bed.setValue(BedBlock.PART, BedPart.HEAD), 18);
        return head;
    }

    private static void click(ServerPlayer player, ItemStack stack, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.gameMode.useItemOn(player, player.serverLevel(), stack, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    @GameTest(template = "empty", batch = "nightmare")
    public static void regularPillow(GameTestHelper helper) {
        var level = helper.getLevel();
        var head = bedroom(helper);
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setPos(Vec3.atBottomCenterOf(head.east()));
            click(player, new ItemStack(ModItems.PILLOW.get()), head.south());
            helper.assertTrue(SleepEventHandler.CURSE_TYPE_NULL.equals(level.getBlockEntity(head)
                    .getPersistentData().getString(SleepEventHandler.CURSE_TAG)), "Ordinary pillow tag missing");
            var range = new AABB(head).inflate(6);
            SleepEventHandler.wakeWithPillow(player, head, 85);
            helper.assertTrue(player.level() == level && level.getEntitiesOfClass(SleepParalysisEntity.class, range).isEmpty(),
                    "Expected a quiet wake-up");
            for (int roll : new int[]{70, 84}) {
                SleepEventHandler.wakeWithPillow(player, head, roll);
                var mobs = level.getEntitiesOfClass(SleepParalysisEntity.class, range);
                helper.assertTrue(player.level() == level && mobs.size() == 1, "Missing nightmare at " + roll);
                var mob = mobs.getFirst();
                helper.assertTrue(!mob.getBoundingBox().intersects(player.getBoundingBox())
                        && level.noCollision(mob) && mob.hasLineOfSight(player), "Unsafe nightmare position");
                mob.discard();
            }
            SleepEventHandler.wakeWithPillow(player, new BlockPos(0, 80, 0), 69);
            helper.assertTrue(NullZoneDimension.isNullZone(player.level()), "Expected Null Zone");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "thread")
    public static void threadReturn(GameTestHelper helper) {
        var level = helper.getLevel();
        var head = bedroom(helper);
        var input = CraftingInput.of(2, 2, List.of(new ItemStack(Items.STRING), new ItemStack(Items.STRING),
                new ItemStack(ModItems.SLEEP_PARALYSIS_BLOOD.get()), new ItemStack(Items.STRING)));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
        var thread = recipe.value().assemble(input, level.registryAccess());
        helper.assertTrue(thread.is(ModItems.BOUND_THREAD.get()) && thread.getCount() == 1, "Incorrect recipe");
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setPos(Vec3.atBottomCenterOf(head.west()));
            for (BlockPos half : List.of(head.south(), head)) {
                click(player, thread, half);
                var link = thread.get(DataComponents.LODESTONE_TRACKER);
                helper.assertTrue(link != null && link.target().orElseThrow().equals(GlobalPos.of(level.dimension(), head))
                        && !player.isSleeping(), "Binding failed at " + half);
            }
            var homeBed = level.getBlockState(head);
            level.setBlock(head, Blocks.AIR.defaultBlockState(), 18);
            thread.use(level, player, InteractionHand.MAIN_HAND);
            helper.assertTrue(thread.getCount() == 1, "Thread consumed for a missing bed");
            level.setBlock(head, homeBed, 18);
            var elsewhere = level.getServer().getLevel(ApartmentsDimension.APARTMENTS_KEY);
            player.teleportTo(elsewhere, 55.5, 17, 25.5, 0, 0);
            // A low solid ceiling rules out every stand-up position, even on top of the bed.
            for (var pos : BlockPos.betweenClosed(head.offset(-2, 1, -2), head.offset(2, 1, 2))) {
                level.setBlock(pos, Blocks.STONE.defaultBlockState(), 18);
            }
            thread.use(elsewhere, player, InteractionHand.MAIN_HAND);
            helper.assertTrue(player.level() == elsewhere && thread.getCount() == 1,
                    "Thread consumed or player moved despite blocked landing");
            for (var pos : BlockPos.betweenClosed(head.offset(-2, 1, -2), head.offset(2, 1, 2))) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
            }
            player.fallDistance = 40;
            thread.use(elsewhere, player, InteractionHand.MAIN_HAND);
            helper.assertTrue(player.level() == level && player.blockPosition().closerThan(head, 3)
                    && player.fallDistance == 0 && thread.isEmpty(), "Cross-dimensional return failed");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "nightmare")
    public static void nightmareLoot(GameTestHelper helper) {
        var level = helper.getLevel();
        var type = ModEntities.SLEEP_PARALYSIS.get();
        var entity = type.create(level);
        var loot = level.getServer().reloadableRegistries().getLootTable(type.getDefaultLootTable());
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, entity)
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .withParameter(LootContextParams.ORIGIN, entity.position()).create(LootContextParamSets.ENTITY);
        int blood = 0;
        for (int seed = 1; seed <= 128; seed++) {
            var drops = loot.getRandomItems(params, seed * 104729L);
            helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(Items.BONE))
                    && drops.stream().anyMatch(stack -> stack.is(Items.ROTTEN_FLESH)), "Missing guaranteed loot");
            if (drops.stream().anyMatch(stack -> stack.is(ModItems.SLEEP_PARALYSIS_BLOOD.get()))) blood++;
        }
        helper.assertTrue(blood > 64 && blood < 128, "Blood should be common but not guaranteed");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "nightmare")
    public static void nullPillowNightmare(GameTestHelper helper) {
        var level = helper.getLevel();
        var head = bedroom(helper);
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setPos(Vec3.atBottomCenterOf(head.east()));
            click(player, new ItemStack(ModItems.NULL_PILLOW.get()), head.south());
            helper.assertTrue(SleepEventHandler.CURSE_TYPE_LUCID.equals(level.getBlockEntity(head)
                    .getPersistentData().getString(SleepEventHandler.CURSE_TAG)), "Missing Null Pillow");
            var range = new AABB(head).inflate(6);
            for (int i = 90; i < 100; i++) {
                SleepEventHandler.teleportToTierOne(player, head, i / 100f);
                var mobs = level.getEntitiesOfClass(SleepParalysisEntity.class, range);
                helper.assertTrue(player.level() == level && mobs.size() == (i < 95 ? 1 : 0), "Incorrect roll " + i);
                for (var mob : mobs) {
                    helper.assertTrue(mob.getType() == ModEntities.NULL_SLEEP_PARALYSIS.get()
                            && mob.blockPosition().equals(head) && level.noCollision(mob)
                            && !mob.getBoundingBox().intersects(player.getBoundingBox()), "Unsafe mattress spawn");
                    var loot = level.getServer().reloadableRegistries().getLootTable(mob.getType().getDefaultLootTable());
                    var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, mob)
                            .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                            .withParameter(LootContextParams.ORIGIN, mob.position()).create(LootContextParamSets.ENTITY);
                    var drops = loot.getRandomItems(params, i * 104729L);
                    for (var item : List.of(Items.ROTTEN_FLESH, Items.BONE, ModItems.NULL_SLEEP_PARALYSIS_BLOOD.get(),
                            ModItems.LUCID_ESSENCE.get())) {
                        helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(item)), "Missing " + item);
                    }
                    mob.discard();
                }
            }
            level.setBlock(head.above(2), Blocks.STONE.defaultBlockState(), 18);
            SleepEventHandler.teleportToTierOne(player, head, 0.92f);
            var mobs = level.getEntitiesOfClass(SleepParalysisEntity.class, range);
            helper.assertTrue(mobs.size() == 1 && mobs.getFirst().blockPosition().equals(head.south()),
                    "Blocked pillow should use the foot of the bed");
            mobs.getFirst().discard();
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "thread")
    public static void nullThreadUpgrade(GameTestHelper helper) {
        var level = helper.getLevel();
        var head = bedroom(helper);
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setPos(Vec3.atBottomCenterOf(head.east()));
            var thread = new ItemStack(ModItems.BOUND_THREAD.get());
            var blood = new ItemStack(ModItems.NULL_SLEEP_PARALYSIS_BLOOD.get());
            var input = CraftingInput.of(2, 1, List.of(blood, thread));
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
            var empty = recipe.value().assemble(input, level.registryAccess());
            helper.assertTrue(empty.is(ModItems.NULL_BOUND_THREAD.get()) && !empty.has(DataComponents.LODESTONE_TRACKER),
                    "Unbound thread unexpectedly gained a destination");
            click(player, thread, head.south());
            var bound = CraftingInput.of(1, 2, List.of(thread, blood));
            var improved = recipe.value().assemble(bound, level.registryAccess());
            helper.assertTrue(improved.getMaxDamage() == 3 && improved.get(DataComponents.LODESTONE_TRACKER) != null
                    && improved.get(DataComponents.LODESTONE_TRACKER).equals(thread.get(DataComponents.LODESTONE_TRACKER)),
                    "Binding lost during upgrade");
            player.setItemInHand(InteractionHand.MAIN_HAND, improved);
            var elsewhere = level.getServer().getLevel(ApartmentsDimension.APARTMENTS_KEY);
            for (int i = 0; i < 3; i++) {
                if (i == 1) {
                    var state = level.getBlockState(head);
                    level.setBlock(head, Blocks.AIR.defaultBlockState(), 18);
                    improved.use(level, player, InteractionHand.MAIN_HAND);
                    helper.assertTrue(improved.getDamageValue() == 1, "Missing bed spent a charge");
                    level.setBlock(head, state, 18);
                    click(player, improved, head);
                    helper.assertTrue(improved.getDamageValue() == 1 && !player.isSleeping(), "Rebinding refilled thread");
                }
                player.teleportTo(elsewhere, 55.5, 17, 25.5, 0, 0);
                improved.use(elsewhere, player, InteractionHand.MAIN_HAND);
                helper.assertTrue(player.level() == level && player.blockPosition().closerThan(head, 3),
                        "Return failed on use " + (i + 1));
                helper.assertTrue(i < 2 ? !improved.isEmpty() && improved.getDamageValue() == i + 1
                        : improved.isEmpty(), "Incorrect charge count after use " + (i + 1));
            }
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "strange_nightmare")
    public static void strangePillowNightmare(GameTestHelper helper) {
        var level = helper.getLevel();
        var head = bedroom(helper);
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setPos(Vec3.atBottomCenterOf(head.east()));
            click(player, new ItemStack(ModItems.STRANGE_PILLOW.get()), head.south());
            var range = new AABB(head).inflate(6);
            for (int roll = 80; roll < 100; roll++) {
                SleepEventHandler.wakeWithStrangePillow(player, head, roll);
                var mobs = level.getEntitiesOfClass(SleepParalysisEntity.class, range);
                helper.assertTrue(player.level() == level && mobs.size() == (roll < 90 ? 1 : 0), "Bad roll " + roll);
                if (mobs.isEmpty()) continue;
                var mob = mobs.getFirst();
                helper.assertTrue(mob.getType() == ModEntities.STRANGE_SLEEP_PARALYSIS.get()
                        && mob.blockPosition().equals(head) && level.noCollision(mob)
                        && !mob.getBoundingBox().intersects(player.getBoundingBox()), "Unsafe strange nightmare");
                var loot = level.getServer().reloadableRegistries().getLootTable(mob.getType().getDefaultLootTable());
                var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, mob)
                        .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                        .withParameter(LootContextParams.ORIGIN, mob.position()).create(LootContextParamSets.ENTITY);
                var drops = loot.getRandomItems(params, roll * 104729L);
                helper.assertTrue(drops.size() == 3, "Unexpected extra loot");
                for (var item : List.of(ModItems.STRANGE_ESSENCE.get(), ModItems.BLUE_CLAW.get(),
                        ModItems.STRANGE_SLEEP_PARALYSIS_BLOOD.get())) {
                    helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(item)), "Missing " + item);
                }
                mob.discard();
            }
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    private static ItemStack upgrade(GameTestHelper helper, ItemStack base, ItemStack reagent) {
        var level = helper.getLevel();
        var input = CraftingInput.of(2, 1, List.of(reagent, base));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow()
                .value().assemble(input, level.registryAccess());
    }

    @GameTest(template = "empty", batch = "thread")
    public static void strangeThreadUpgrade(GameTestHelper helper) {
        var level = helper.getLevel();
        var head = bedroom(helper);
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setPos(Vec3.atBottomCenterOf(head.east()));
            var thread = new ItemStack(ModItems.NULL_BOUND_THREAD.get());
            var blood = new ItemStack(ModItems.STRANGE_SLEEP_PARALYSIS_BLOOD.get());
            click(player, thread, head);
            thread.setDamageValue(2);
            helper.assertTrue(upgrade(helper, thread, blood).getDamageValue() == 2, "Spent charges were restored");
            thread.setDamageValue(0);
            var improved = upgrade(helper, thread, blood);
            helper.assertTrue(improved.is(ModItems.STRANGE_BOUND_THREAD.get()) && improved.getMaxDamage() == 6
                    && improved.get(DataComponents.LODESTONE_TRACKER) != null
                    && improved.get(DataComponents.LODESTONE_TRACKER).equals(thread.get(DataComponents.LODESTONE_TRACKER)),
                    "Expected six returns and an intact bed link");
            player.setItemInHand(InteractionHand.MAIN_HAND, improved);
            for (int i = 1; i <= 6; i++) {
                player.setPos(Vec3.atBottomCenterOf(head.east(8)));
                improved.use(level, player, InteractionHand.MAIN_HAND);
                helper.assertTrue(player.blockPosition().closerThan(head, 3), "Failed return " + i);
                helper.assertTrue(i == 6 ? improved.isEmpty() : improved.getDamageValue() == i, "Bad charge " + i);
            }
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "strange_nightmare")
    public static void clawSwordBonuses(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockServerPlayerInLevel();
        try {
            var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var knockback = registry.getOrThrow(Enchantments.KNOCKBACK);
            var looting = registry.getOrThrow(Enchantments.LOOTING);
            var target = ModEntities.STRANGE_SLEEP_PARALYSIS.get().create(level);
            for (boolean enchanted : new boolean[]{false, true}) {
                var sword = new ItemStack(Items.NETHERITE_SWORD);
                sword.setDamageValue(37);
                sword.set(DataComponents.CUSTOM_NAME, Component.literal("Test"));
                if (enchanted) {
                    sword.enchant(looting, 3);
                    sword.enchant(knockback, 2);
                }
                var result = upgrade(helper, sword, new ItemStack(ModItems.BLUE_CLAW.get()));
                helper.assertTrue(result.is(ModItems.BLUE_CLAW_SWORD.get()) && result.is(ItemTags.SWORDS)
                        && result.getDamageValue() == 37 && result.getHoverName().getString().equals("Test")
                        && result.getTagEnchantments().equals(sword.getTagEnchantments()), "Lost sword data");
                helper.assertTrue(result.supportsEnchantment(looting) && result.supportsEnchantment(knockback),
                        "Upgraded sword cannot be enchanted");
                var slot = EquipmentSlot.MAINHAND;
                var before = sword.get(DataComponents.ATTRIBUTE_MODIFIERS);
                var after = result.get(DataComponents.ATTRIBUTE_MODIFIERS);
                helper.assertTrue(after.compute(0, slot) == before.compute(0, slot) + 2, "Incorrect attack bonus");
                player.setItemInHand(InteractionHand.MAIN_HAND, result);
                int lootLevel = enchanted ? 6 : 3;
                int knockLevel = enchanted ? 5 : 3;
                helper.assertTrue(EnchantmentHelper.getEnchantmentLevel(looting, player) == lootLevel
                        && result.getAllEnchantments(registry).getLevel(looting) == lootLevel, "Incorrect looting");
                helper.assertTrue(EnchantmentHelper.modifyKnockback(level, result, target,
                        level.damageSources().playerAttack(player), 0) == knockLevel, "Incorrect knockback");
                var again = CraftingInput.of(1, 2, List.of(result, new ItemStack(ModItems.BLUE_CLAW.get())));
                helper.assertTrue(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, again, level).isEmpty(),
                        "Duplicate claw upgrade allowed");
            }
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }
}
