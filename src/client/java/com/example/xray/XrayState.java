package com.example.xray;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class XrayState {
    public record Entry(String id, String name, Block block, ItemStack icon) {
    }

    public static volatile boolean enabled = false;

    private static final Set<String> selectedIds = new HashSet<>();
    private static volatile Set<Block> selectedBlocks =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("xray_blocks.txt");

    private static List<Entry> entries;
    private static boolean addedNightVision = false;

    public static List<Entry> entries() {
        if (entries == null) {
            List<Entry> list = new ArrayList<>();

            for (Block block : BuiltInRegistries.BLOCK) {
                String id = BuiltInRegistries.BLOCK.getKey(block).toString();
                list.add(new Entry(id, prettyName(id), block, iconFor(block)));
            }

            list.sort(Comparator.comparing(
                    Entry::name,
                    String.CASE_INSENSITIVE_ORDER
            ));

            entries = List.copyOf(list);
        }

        return entries;
    }

    private static String prettyName(String id) {
        String path = id.substring(id.indexOf(':') + 1);
        StringBuilder sb = new StringBuilder();

        for (String word : path.split("_")) {
            if (word.isEmpty()) {
                continue;
            }

            if (sb.length() > 0) {
                sb.append(' ');
            }

            sb.append(Character.toUpperCase(word.charAt(0)));
            sb.append(word.substring(1));
        }

        return sb.toString();
    }

    private static ItemStack iconFor(Block block) {
        Item item = block.asItem();

        if (item == Items.AIR) {
            if (block == Blocks.WATER) {
                item = Items.WATER_BUCKET;
            } else if (block == Blocks.LAVA) {
                item = Items.LAVA_BUCKET;
            }
        }

        return new ItemStack(item);
    }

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

    public static void resetDefaults() {
        selectedIds.clear();

        for (Entry entry : entries()) {
            String id = entry.id();
            String path = id.substring(id.indexOf(':') + 1);

            if (path.endsWith("_ore")
                    || path.equals("ancient_debris")
                    || path.equals("spawner")
                    || path.equals("trial_spawner")
                    || path.equals("chest")
                    || path.equals("ender_chest")) {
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
            if (selectedIds.contains(
                    BuiltInRegistries.BLOCK.getKey(block).toString())) {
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
            mc.player.sendSystemMessage(
                    Component.literal("X-Ray " + (enabled ? "ON" : "OFF"))
            );
        }
    }

    public static void refresh() {
        rebuild();

        if (enabled) {
            remesh();
        }
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null) {
            addedNightVision = false;
            return;
        }

        if (enabled) {
            if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                mc.player.addEffect(new MobEffectInstance(
                        MobEffects.NIGHT_VISION,
                        MobEffectInstance.INFINITE_DURATION,
                        0,
                        false,
                        false,
                        false
                ));

                addedNightVision = true;
            }
        } else if (addedNightVision) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            addedNightVision = false;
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
