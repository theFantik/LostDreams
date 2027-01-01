package net.fantik.lostdreams.client;

import net.fantik.lostdreams.item.DreamKnowledge;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.lwjgl.glfw.GLFW;

import java.util.List;

import static net.fantik.lostdreams.client.DreamGuide.label;

public final class DreamMythologyScreen extends Screen {
    private static final int WIDTH = 418, HEIGHT = 244, TEXT_X = 219, TEXT_WIDTH = 180;
    private static final int INK = 0x39283E, PURPLE = 0x583467, GOLD = 0x9B602C;
    private static final int INDEX_Y = 36, ROW = 14;
    private static final int GRID_X = TEXT_X + 2, GRID_Y = 47, COLUMNS = 11, ROWS = 6, CELL = 16;
    private static int lastChapter, lastPage, lastVisited;
    private final DreamKnowledge knowledge;

    private final List<DreamGuide.Chapter> chapters;
    private int chapter, page;
    private float scale, left, top;
    private int mouseX, mouseY;
    private ItemStack hovered = ItemStack.EMPTY;

    public static void open(DreamKnowledge knowledge) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.setScreen(new DreamMythologyScreen(new DreamGuide(mc.level, knowledge)));
    }

    private DreamMythologyScreen(DreamGuide guide) {
        super(ModItems.DREAM_MYTHOLOGY.get().getDescription());
        knowledge = guide.knowledge();
        chapters = guide.chapters();
        if (lastVisited != knowledge.visited()) {
            lastChapter = lastPage = 0;
            lastVisited = knowledge.visited();
        }
        chapter = Math.min(lastChapter, chapters.size() - 1);
        page = Math.min(lastPage, pages().size() - 1);
    }

    @Override
    protected void init() {
        scale = Math.min(1f, Math.min((width - 4f) / WIDTH, (height - 4f) / HEIGHT));
        left = Math.round((width - WIDTH * scale) / 2);
        top = Math.round((height - HEIGHT * scale) / 2);
    }

    @Override public boolean isPauseScreen() { return false; }

    private List<DreamGuide.Page> pages() {
        return chapters.get(chapter).pages();
    }

    private void select(int nextChapter, int nextPage) {
        if (nextChapter < 0 || nextChapter >= chapters.size()) return;
        if (chapter == nextChapter && page == nextPage) return;
        chapter = lastChapter = nextChapter;
        page = lastPage = nextPage;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1f));
    }

    private void turn(int direction) {
        if (page + direction >= pages().size()) select(chapter + 1, 0);
        else if (page + direction < 0) {
            if (chapter > 0) select(chapter - 1, chapters.get(chapter - 1).pages().size() - 1);
        } else select(chapter, page + direction);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        switch (key) {
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_PAGE_UP -> turn(-1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_PAGE_DOWN -> turn(1);
            case GLFW.GLFW_KEY_UP -> select(chapter - 1, 0);
            case GLFW.GLFW_KEY_DOWN -> select(chapter + 1, 0);
            case GLFW.GLFW_KEY_HOME -> select(0, 0);
            case GLFW.GLFW_KEY_END -> select(chapters.size() - 1, 0);
            default -> { return super.keyPressed(key, scan, modifiers); }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (dy != 0) turn(dy > 0 ? -1 : 1);
        return true;
    }

    private void pointer(double x, double y) {
        mouseX = Mth.floor((x - left) / scale);
        mouseY = Mth.floor((y - top) / scale);
    }

    private boolean over(int x, int y, int w, int h) {
        return mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return super.mouseClicked(x, y, button);
        pointer(x, y);
        if (over(16, INDEX_Y, 174, ROW * chapters.size())) select((mouseY - INDEX_Y) / ROW, 0);
        else if (over(395, 4, 18, 18)) onClose();
        else if (catalogue() && over(GRID_X, GRID_Y, COLUMNS * CELL, ROWS * CELL)) {
            int selected = gridStart() + (mouseY - GRID_Y) / CELL * COLUMNS + (mouseX - GRID_X) / CELL;
            if (selected < pages().size()) select(chapter, selected);
        }
        else if (over(TEXT_X, 211, 38, 19)) turn(-1);
        else if (over(361, 211, 38, 19)) turn(1);
        else return false;
        return true;
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float partialTick) {
        renderBackground(g, x, y, partialTick);
        pointer(x, y);
        hovered = ItemStack.EMPTY;
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(scale, scale, 1);
        drawCover(g);
        drawIndex(g);
        drawPage(g, pages().get(page));
        g.pose().popPose();
        if (!hovered.isEmpty()) g.renderTooltip(font, hovered, x, y);
        else if (over(395, 4, 18, 18)) g.renderTooltip(font, label("close"), x, y);
    }

    private void drawCover(GuiGraphics g) {
        g.fill(4, 6, 418, 244, 0x600B061D);
        g.fill(0, 1, 416, 239, 0xFF251933);
        g.fill(2, 3, 414, 237, 0xFF543765);
        g.renderOutline(4, 5, 408, 230, 0xFFC18F54);
        g.fill(8, 10, 408, 233, 0xFF9E6E45);
        g.fill(9, 9, 407, 231, 0xFFE0BA81);
        g.fill(10, 8, 406, 229, 0xFFFFE8B6);
        g.fill(11, 9, 405, 228, 0xFFFFF0CD);
        g.fillGradient(11, 9, 405, 228, 0x00FFDF98, 0x44EFB86C);
        for (int offset = 0; offset < 8; offset++) {
            int shade = ((8 - offset) * 9 << 24) | 0x693D25;
            g.fill(203 - offset, 8, 204 - offset, 229, shade);
            g.fill(205 + offset, 8, 206 + offset, 229, shade);
        }
        g.fill(204, 7, 205, 231, 0xFFAB7E58);
        for (int y = 28; y < 225; y += 36) {
            g.fill(200, y, 209, y + 2, 0xFF8B633B);
            g.fill(201, y, 208, y + 1, 0xFFFFD284);
        }
        g.fill(397, 3, 411, 21, over(395, 4, 18, 18) ? 0xFFB54355 : 0xFF77304B);
        g.drawString(font, "×", 401, 9, 0xFFFFD589, false);
    }

    private void center(GuiGraphics g, Component text, int x, int y, int colour) {
        g.drawString(font, text, x - font.width(text) / 2, y, colour, false);
    }

    private void drawIndex(GuiGraphics g) {
        g.fill(16, 15, 190, 33, 0xFF523164);
        g.fill(16, 33, 190, 34, 0xFFD99E4D);
        center(g, title, 103, 20, 0xFFFFDF92);
        star(g, 27, 24, 0xFFFFDA81);
        star(g, 178, 24, 0xFFFFDA81);
        for (int i = 0; i < chapters.size(); i++) {
            int y = INDEX_Y + i * ROW;
            var entry = chapters.get(i);
            boolean active = i == chapter;
            boolean hot = over(16, y, 174, ROW);
            if (active || hot) {
                g.fill(16, y, 190, y + ROW, active ? 0xFFDDC3AA : 0xFFF3D69A);
                g.fill(16, y, 18, y + ROW, active ? 0xFF68386F : 0xFFCB893B);
            }
            g.pose().pushPose();
            g.pose().translate(21, y + 1, 0);
            g.pose().scale(0.8125f, 0.8125f, 1f);
            g.renderItem(entry.icon(), 0, 0);
            g.pose().popPose();
            g.drawString(font, entry.name(), 40, y + 4, active ? PURPLE : INK, false);
            g.drawString(font, active ? ">" : String.valueOf(i + 1), 174, y + 4, GOLD, false);
        }
        g.fill(20, 219, 186, 220, 0xFFC18F54);
        center(g, label("visited", knowledge.count(), knowledge.total()), 103, 221, GOLD);
    }

    private static void star(GuiGraphics g, int x, int y, int colour) {
        g.fill(x - 1, y - 1, x + 2, y + 2, colour);
        g.fill(x, y - 3, x + 1, y + 4, colour);
        g.fill(x - 3, y, x + 4, y + 1, colour);
    }

    private void drawPage(GuiGraphics g, DreamGuide.Page entry) {
        slot(g, entry.icon(), TEXT_X + 1, 19, false);
        var heading = font.split(entry.title(), TEXT_WIDTH - 28);
        int y = heading.size() > 1 ? 17 : 22;
        for (var line : heading) {
            g.drawString(font, line, TEXT_X + 24, y, PURPLE, false);
            y += 10;
        }
        y = Math.max(40, y + 2);
        g.fill(TEXT_X, y, TEXT_X + TEXT_WIDTH, y + 1, 0xFFC18F54);
        star(g, TEXT_X + 90, y, 0xFF89534E);
        if (catalogue()) {
            drawGrid(g);
            if (entry.ritual() != null) {
                drawRitual(g, entry.ritual(), 151);
                g.drawWordWrap(font, entry.text(), TEXT_X, 176, TEXT_WIDTH, INK);
            } else if (entry.recipe() == null) {
                g.drawWordWrap(font, entry.text(), TEXT_X, 155, TEXT_WIDTH, INK);
            }
        } else {
            y += 8;
            var lines = font.split(entry.text(), TEXT_WIDTH);
            int end = entry.recipe() != null ? 149 : entry.ritual() != null ? 174 : 209;
            int lineHeight = Math.min(12, (end - y) / Math.max(1, lines.size()));
            for (var line : lines) {
                g.drawString(font, line, TEXT_X, y, INK, false);
                y += lineHeight;
            }
            if (entry.ritual() != null) drawRitual(g, entry.ritual(), 181);
        }
        if (entry.recipe() != null) drawRecipe(g, entry.recipe(), entry.icon());

        g.fill(TEXT_X, 210, TEXT_X + TEXT_WIDTH, 211, 0xFFC18F54);
        if (chapter > 0 || page > 0) arrow(g, TEXT_X, false);
        if (chapter < chapters.size() - 1 || page < pages().size() - 1) arrow(g, 361, true);
        center(g, Component.literal((page + 1) + " / " + pages().size()), 309, 216, GOLD);
    }

    private boolean catalogue() {
        return chapter == chapters.size() - 1;
    }

    private int gridStart() {
        return page / (COLUMNS * ROWS) * (COLUMNS * ROWS);
    }

    private void drawGrid(GuiGraphics g) {
        int start = gridStart();
        int count = Math.min(COLUMNS * ROWS, pages().size() - start);
        for (int i = 0; i < count; i++) {
            int x = GRID_X + i % COLUMNS * CELL;
            int y = GRID_Y + i / COLUMNS * CELL;
            var item = pages().get(start + i).icon();
            boolean selected = start + i == page;
            boolean hot = over(x, y, CELL, CELL);
            if (hot) hovered = item;
            g.fill(x, y, x + CELL, y + CELL, selected ? 0xFFC7A1BC : hot ? 0xFFFFFEF2 : 0x24A47240);
            g.renderOutline(x, y, CELL, CELL, selected ? 0xFF783F6F : 0x55FFF2D5);
            g.pose().pushPose();
            g.pose().translate(x + 2, y + 2, 0);
            g.pose().scale(0.75f, 0.75f, 1);
            g.renderItem(item, 0, 0);
            g.pose().popPose();
        }
    }

    private void arrow(GuiGraphics g, int x, boolean next) {
        boolean hot = over(x, 211, 38, 19);
        if (hot) g.fill(x, 213, x + 38, 227, 0xFFE7C38F);
        int colour = hot ? 0xFF843C77 : 0xFF895337;
        g.fill(x + 9, 219, x + 29, 221, colour);
        for (int i = 0; i <= 4; i++) {
            int tip = next ? x + 28 - i : x + 8 + i;
            g.fill(tip, 219 - i, tip + 2, 221 + i, colour);
        }
    }

    private int cycle(int size) {
        return (minecraft.player.tickCount / 30) % size;
    }

    private void drawRecipe(GuiGraphics g, Recipe<?> recipe, ItemStack output) {
        boolean cooking = recipe instanceof AbstractCookingRecipe;
        int columns = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
        var ingredients = recipe.getIngredients();
        for (int i = 0; i < (cooking ? 1 : 9); i++) {
            int index = i % 3 < columns ? i / 3 * columns + i % 3 : -1;
            ItemStack item = ItemStack.EMPTY;
            if (index >= 0 && index < ingredients.size()) {
                var options = ingredients.get(index).getItems();
                if (options.length > 0) item = options[cycle(options.length)];
            }
            slot(g, item, 230 + i % 3 * 18, (cooking ? 170 : 152) + i / 3 * 18, true);
        }
        String type = cooking ? "smelting" : recipe instanceof ShapedRecipe ? "shaped" : "shapeless";
        center(g, label(type), 344, 157, GOLD);
        drawResult(g, output, 328, 178);
    }

    private void drawRitual(GuiGraphics g, DreamRitual ritual, int y) {
        g.fill(TEXT_X, y - 6, TEXT_X + TEXT_WIDTH, y + 22, 0x40C39150);
        slot(g, ritual.stations().get(cycle(ritual.stations().size())), 226, y, true);
        g.drawString(font, "+", 251, y + 5, GOLD, false);
        int x = 288 - 10 * (ritual.inputs().size() - 1);
        for (var input : ritual.inputs()) {
            slot(g, input, x, y, true);
            x += 20;
        }
        drawResult(g, ritual.result(), 343, y);
    }

    private void drawResult(GuiGraphics g, ItemStack result, int x, int y) {
        g.fill(x - 12, y + 7, x + 6, y + 9, 0xFF975236);
        for (int i = 0; i < 5; i++) g.fill(x + 6 - i, y + 7 - i, x + 7 - i, y + 9 + i, 0xFF975236);
        g.renderOutline(x + 18, y - 3, 22, 22, 0xFF995933);
        slot(g, result, x + 21, y, true);
    }

    private void slot(GuiGraphics g, ItemStack stack, int x, int y, boolean cell) {
        if (cell) {
            g.fill(x - 1, y - 1, x + 17, y + 17, 0xFFB99163);
            g.fill(x, y, x + 16, y + 16, 0xFFF7DEAB);
        }
        if (stack.isEmpty()) return;
        if (over(x, y, 16, 16)) {
            g.fill(x, y, x + 16, y + 16, 0xFFFFF4DF);
            hovered = stack;
        }
        g.renderItem(stack, x, y);
        if (cell) g.renderItemDecorations(font, stack, x, y);
    }
}
