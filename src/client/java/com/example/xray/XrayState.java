package com.example.xray;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class XrayState {
	public static volatile boolean enabled = false;

	private static final Set<String> selectedIds = new HashSet<>();
	private static volatile Set<Block> selectedBlocks = Collections.newSetFromMap(new IdentityHashMap<>());
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("xray_blocks.txt");

	public static boolean isSelected(BlockState state) {
		return selectedBlocks.contains(state.getBlock());
	}

	public static boolean has(String id) {
		return selectedIds.contains(id);
	}

	public static void set(String id, boolean on) {
		if (on) {
			selectedIds.add(id);
		} else {
			selectedIds.remove(id);
		}
	}

	public static List<String> allBlockIds() {
		List<String> ids = new ArrayList<>();
		for (Block block : BuiltInRegistries.BLOCK) {
			ids.add(BuiltInRegistries.BLOCK.getKey(block).toString());
		}
		Collections.sort(ids);
		return ids;
	}

	public static void resetDefaults() {
		selectedIds.clear();
		for (String id : allBlockIds()) {
			String path = id.substring(id.indexOf(':') + 1);
			if (path.endsWith("_ore") || path.equals("ancient_debris") || path.equals("spawner")
					|| path.equals("trial_spawner") || path.equals("chest") || path.equals("ender_chest")) {
				selectedIds.add(id);
			}
		}
	}

	public static void load() {
		selectedIds.clear();
		try {
			if (Files.exists(FILE)) {
				for (String line : Files.readAllLines(FILE)) {
					if (!line.isBlank()) {
						selectedIds.add(line.trim());
					}
				}
			} else {
				resetDefaults();
			}
		} catch (IOException e) {
			resetDefaults();
		}
		rebuild();
	}

	public static void save() {
		try {
			Files.write(FILE, new ArrayList<>(selectedIds));
		} catch (IOException ignored) {
		}
	}

	public static void rebuild() {
		Set<Block> set = Collections.newSetFromMap(new IdentityHashMap<>());
		for (Block block : BuiltInRegistries.BLOCK) {
			if (selectedIds.contains(BuiltInRegistries.BLOCK.getKey(block).toString())) {
				set.add(block);
			}
		}
		selectedBlocks = set;
	}

	public static void toggle() {
		enabled = !enabled;
		remesh();
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) {
			mc.player.sendSystemMessage(Component.literal("X-Ray " + (enabled ? "ON" : "OFF")));
		}
	}

	public static void refresh() {
		rebuild();
		if (enabled) {
			remesh();
		}
	}

	private static void remesh() {
		Minecraft mc = Minecraft.getInstance();
		mc.smartCull = !enabled;
		if (mc.levelRenderer != null) {
			mc.levelRenderer.allChanged();
		}
	}
}
