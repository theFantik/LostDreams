package net.fantik.lostdreams.item.custom;

import net.fantik.lostdreams.entity.ChessDeployment;
import net.fantik.lostdreams.entity.ChessPieceEntity;
import net.fantik.lostdreams.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

public final class SummoningGrimoireItem extends Item {
    private static final String ROSTER = "LostDreamsGrimoire";
    private static final String DEPLOYED = "Deployed";
    private static final int LIMIT = 6;

    public SummoningGrimoireItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    // One entry per original piece. A fused pair shares a deployed UUID until recall.
    // The player owns the roster so swapping books cannot transfer or duplicate troops.
    private static ListTag roster(Player player) {
        var data = player.getPersistentData();
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains(ROSTER, Tag.TAG_LIST)) {
            persisted.put(ROSTER, new ListTag());
            data.put(Player.PERSISTED_NBT_TAG, persisted);
        }
        return persisted.getList(ROSTER, Tag.TAG_COMPOUND);
    }

    private static boolean deployed(Tag tag, UUID id) {
        return tag instanceof CompoundTag entry && entry.hasUUID(DEPLOYED) && entry.getUUID(DEPLOYED).equals(id);
    }

    public static boolean isActive(Player player, UUID id) {
        return roster(player).stream().anyMatch(entry -> deployed(entry, id));
    }

    public static void fallen(Player player, UUID id) {
        roster(player).removeIf(entry -> deployed(entry, id));
    }

    public static void merge(Player player, UUID first, UUID second) {
        for (Tag entry : roster(player)) {
            if (deployed(entry, second)) ((CompoundTag) entry).putUUID(DEPLOYED, first);
        }
    }

    private static int recall(ServerPlayer player) {
        int count = 0;
        for (Tag tag : roster(player)) {
            var entry = (CompoundTag) tag;
            if (!entry.hasUUID(DEPLOYED)) continue;
            UUID id = entry.getUUID(DEPLOYED);
            entry.remove(DEPLOYED);
            count++;
            // Unloaded troops validate their deployment on their next server tick.
            for (ServerLevel level : player.getServer().getAllLevels()) {
                if (level.getEntity(id) instanceof ChessPieceEntity piece && piece.belongsTo(player)) {
                    piece.ejectPassengers();
                    piece.discard();
                }
            }
        }
        return count;
    }

    private static boolean summon(ServerPlayer player) {
        ListTag entries = roster(player);
        var reserve = entries.stream().map(t -> (CompoundTag) t).filter(t -> !t.hasUUID(DEPLOYED)).toList();
        if (reserve.isEmpty() && entries.size() >= LIMIT) return false;
        var random = player.getRandom();
        CompoundTag entry;
        if (reserve.isEmpty()) {
            entry = new CompoundTag();
            int whites = (int) entries.stream().filter(t -> ((CompoundTag) t).getString("Piece").startsWith("white_")).count();
            boolean white = whites * 2 == entries.size() ? random.nextBoolean() : whites * 2 < entries.size();
            var pool = ModEntities.CHESS_FIGURES.stream().filter(f -> f.white() == white).toList();
            entry.putString("Piece", pool.get(random.nextInt(pool.size())).id());
        } else {
            entry = reserve.get(random.nextInt(reserve.size()));
        }
        var figure = ModEntities.CHESS_FIGURES.stream().filter(f -> f.id().equals(entry.getString("Piece"))).findFirst();
        if (figure.isEmpty()) {
            entries.remove(entry);
            return false;
        }
        ServerLevel level = player.serverLevel();
        var piece = figure.get().type().get().create(level);
        if (piece == null || !ChessDeployment.place(level, piece, player.position(), 2)) return false;
        piece.bindTo(player);
        if (!level.addFreshEntity(piece)) return false;
        entry.putUUID(DEPLOYED, piece.getUUID());
        if (reserve.isEmpty()) entries.add(entry);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user instanceof ServerPlayer player) {
            if (player.isShiftKeyDown()) {
                int count = recall(player);
                player.displayClientMessage(Component.translatable("message.lostdreams.grimoire_recall", count), true);
            } else if (!summon(player)) {
                player.displayClientMessage(Component.translatable("message.lostdreams.grimoire_full"), true);
                return InteractionResultHolder.fail(stack);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS,
                    1, player.isShiftKeyDown() ? 0.65F : 1.2F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".hint").withStyle(ChatFormatting.AQUA));
    }
}
