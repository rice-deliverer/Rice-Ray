package com.example.xray;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class XrayScreen extends Screen {
    private static final int CELL_W = 140;
    private static final int CELL_H = 20;
    private static final int GAP = 2;

    private final List<XrayState.Entry> allEntries = XrayState.entries();
    private List<XrayState.Entry> filtered = allEntries;

    private final List<Button> gridButtons = new ArrayList<>();
    private final List<XrayState.Entry> gridEntries = new ArrayList<>();

    private EditBox search;
    private Button pageLabel;

    private String query = "";
    private int page = 0;
    private int perPage = 1;

    public XrayScreen() {
        super(Component.literal("X-Ray"));
    }

    @Override
    protected void init() {
        search = new EditBox(
                this.font,
                10,
                8,
                150,
                20,
                Component.literal("Search blocks")
        );

        search.setValue(query);

        search.setResponder(text -> {
            query = text;
            applyFilter();
            page = 0;
            rebuildGrid();
        });

        addRenderableWidget(search);

        int x = 164;

        addRenderableWidget(Button.builder(
                Component.literal("All"),
                b -> setAllFiltered(true)
        ).bounds(x, 8, 36, 20).build());

        x += 38;

        addRenderableWidget(Button.builder(
                Component.literal("None"),
                b -> setAllFiltered(false)
        ).bounds(x, 8, 40, 20).build());

        x += 42;

        addRenderableWidget(Button.builder(
                Component.literal("Defaults"),
                b -> {
                    XrayState.resetDefaults();
                    rebuildGrid();
                }
        ).bounds(x, 8, 60, 20).build());

        x += 62;

        addRenderableWidget(Button.builder(
                Component.literal("Done"),
                b -> onClose()
        ).bounds(x, 8, 40, 20).build());

        int y = this.height - 26;

        addRenderableWidget(Button.builder(
                Component.literal("<"),
                b -> changePage(-1)
        ).bounds(this.width / 2 - 80, y, 30, 20).build());

        pageLabel = Button.builder(
                Component.literal(""),
                b -> {
                }
        ).bounds(this.width / 2 - 48, y, 96, 20).build();

        pageLabel.active = false;
        addRenderableWidget(pageLabel);

        addRenderableWidget(Button.builder(
                Component.literal(">"),
                b -> changePage(1)
        ).bounds(this.width / 2 + 50, y, 30, 20).build());

        applyFilter();
        rebuildGrid();
    }

    private void applyFilter() {
        String q = query.toLowerCase().trim();

        if (q.isEmpty()) {
            filtered = allEntries;
        } else {
            List<XrayState.Entry> result = new ArrayList<>();

            for (XrayState.Entry entry : allEntries) {
                if (entry.name().toLowerCase().contains(q)
                        || entry.id().toLowerCase().contains(q)) {
                    result.add(entry);
                }
            }

            filtered = result;
        }
    }

    private void setAllFiltered(boolean on) {
        for (XrayState.Entry entry : filtered) {
            XrayState.set(entry.id(), on);
        }

        rebuildGrid();
    }

    private void changePage(int delta) {
        page += delta;

        if (page < 0) {
            page = 0;
        }

        rebuildGrid();
    }

    private void rebuildGrid() {
        for (Button button : gridButtons) {
            removeWidget(button);
        }

        gridButtons.clear();
        gridEntries.clear();

        int cols = Math.max(1, (this.width - 20) / (CELL_W + GAP));
        int rows = Math.max(1, (this.height - 34 - 30) / (CELL_H + GAP));

        perPage = cols * rows;

        int pages = Math.max(
                1,
                (filtered.size() + perPage - 1) / perPage
        );

        if (page >= pages) {
            page = pages - 1;
        }

        int startX = (this.width - cols * (CELL_W + GAP)) / 2 + GAP / 2;
        int start = page * perPage;

        for (int i = 0; i < perPage && start + i < filtered.size(); i++) {
            XrayState.Entry entry = filtered.get(start + i);

            int cx = startX + (i % cols) * (CELL_W + GAP);
            int cy = 34 + (i / cols) * (CELL_H + GAP);

            Button button = Button.builder(
                    label(entry),
                    b -> {
                        XrayState.set(
                                entry.id(),
                                !XrayState.has(entry.id())
                        );

                        b.setMessage(label(entry));
                    }
            ).bounds(cx, cy, CELL_W, CELL_H).build();

            gridButtons.add(button);
            gridEntries.add(entry);

            addRenderableWidget(button);
        }

        pageLabel.setMessage(Component.literal(
                "Page " + (page + 1) + "/" + pages
                        + " (" + filtered.size() + ")"
        ));
    }

    private static Component label(XrayState.Entry entry) {
        boolean on = XrayState.has(entry.id());
        Component name = Component.literal(entry.name());

        if (on) {
            return name.withStyle(
                    ChatFormatting.GREEN,
                    ChatFormatting.BOLD
            );
        }

        return name.withStyle(ChatFormatting.GRAY);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        for (int i = 0; i < gridButtons.size(); i++) {
            Button button = gridButtons.get(i);

            graphics.fakeItem(
                    gridEntries.get(i).icon(),
                    button.getX() + 3,
                    button.getY() + 2
            );
        }
    }

    @Override
    public void onClose() {
        XrayState.save();
        XrayState.refresh();
        super.onClose();
    }
}
