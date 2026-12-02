package com.example.xray;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class XrayScreen extends Screen {
	private static final int CELL_W = 104;
	private static final int CELL_H = 20;
	private static final int GAP = 2;

	private final List<String> allIds = XrayState.allBlockIds();
	private List<String> filtered = allIds;
	private final List<Button> gridButtons = new ArrayList<>();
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
		search = new EditBox(this.font, 10, 8, 150, 20, Component.literal("Search blocks"));
		search.setValue(query);
		search.setResponder(text -> {
			query = text;
			applyFilter();
			page = 0;
			rebuildGrid();
		});
		addRenderableWidget(search);

		int x = 164;
		addRenderableWidget(Button.builder(Component.literal("All"), b -> setAllFiltered(true))
				.bounds(x, 8, 36, 20).build());
		x += 38;
		addRenderableWidget(Button.builder(Component.literal("None"), b -> setAllFiltered(false))
				.bounds(x, 8, 40, 20).build());
		x += 42;
		addRenderableWidget(Button.builder(Component.literal("Defaults"), b -> {
			XrayState.resetDefaults();
			rebuildGrid();
		}).bounds(x, 8, 60, 20).build());
		x += 62;
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(x, 8, 40, 20).build());

		int y = this.height - 26;
		addRenderableWidget(Button.builder(Component.literal("<"), b -> changePage(-1))
				.bounds(this.width / 2 - 80, y, 30, 20).build());
		pageLabel = Button.builder(Component.literal(""), b -> {
		}).bounds(this.width / 2 - 48, y, 96, 20).build();
		pageLabel.active = false;
		addRenderableWidget(pageLabel);
		addRenderableWidget(Button.builder(Component.literal(">"), b -> changePage(1))
				.bounds(this.width / 2 + 50, y, 30, 20).build());

		applyFilter();
		rebuildGrid();
	}

	private void applyFilter() {
		String q = query.toLowerCase().trim();
		if (q.isEmpty()) {
			filtered = allIds;
		} else {
			List<String> result = new ArrayList<>();
			for (String id : allIds) {
				if (id.contains(q)) {
					result.add(id);
				}
			}
			filtered = result;
		}
	}

	private void setAllFiltered(boolean on) {
		for (String id : filtered) {
			XrayState.set(id, on);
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
		for (Button b : gridButtons) {
			removeWidget(b);
		}
		gridButtons.clear();

		int cols = Math.max(1, (this.width - 20) / (CELL_W + GAP));
		int rows = Math.max(1, (this.height - 34 - 30) / (CELL_H + GAP));
		perPage = cols * rows;
		int pages = Math.max(1, (filtered.size() + perPage - 1) / perPage);
		if (page >= pages) {
			page = pages - 1;
		}

		int startX = (this.width - cols * (CELL_W + GAP)) / 2 + GAP / 2;
		int start = page * perPage;
		for (int i = 0; i < perPage && start + i < filtered.size(); i++) {
			String id = filtered.get(start + i);
			int cx = startX + (i % cols) * (CELL_W + GAP);
			int cy = 34 + (i / cols) * (CELL_H + GAP);
			Button button = Button.builder(label(id), b -> {
				XrayState.set(id, !XrayState.has(id));
				b.setMessage(label(id));
			}).bounds(cx, cy, CELL_W, CELL_H).build();
			gridButtons.add(button);
			addRenderableWidget(button);
		}

		pageLabel.setMessage(Component.literal("Page " + (page + 1) + "/" + pages + " (" + filtered.size() + ")"));
	}

	private static Component label(String id) {
		boolean on = XrayState.has(id);
		String name = id.startsWith("minecraft:") ? id.substring(10) : id;
		return Component.literal((on ? "[x] " : "[ ] ") + name)
				.withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY);
	}

	@Override
	public void onClose() {
		XrayState.save();
		XrayState.refresh();
		super.onClose();
	}
}
