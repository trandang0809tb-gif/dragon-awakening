package com.dragonawakening.world;

import com.dragonawakening.DragonAwakening;
import com.dragonawakening.config.DragonConfig;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.entity.EasternDragonGuardianEntity;
import com.dragonawakening.entity.WesternDragonGuardianEntity;
import com.dragonawakening.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates Eastern Dragon Shrines (Overworld Jungle/Bamboo Jungle) and
 * Western Dragon Nests (Nether Basalt Deltas/Crimson Forest).
 * Works safely in both new worlds and previously generated worlds using chunk-seeded checks
 * and SavedData persistence so locator items always find the exact coordinates.
 */
public class DragonStructureGenerator {
    private static final ResourceKey<LootTable> EASTERN_TREASURE_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "chests/eastern_treasure"));
    private static final ResourceKey<LootTable> WESTERN_TREASURE_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(DragonAwakening.MOD_ID, "chests/western_treasure"));

    private static final int MIN_STRUCTURE_SPACING = 320; // blocks

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        ChunkPos cp = event.getChunk().getPos();

        // Spread checks cleanly on a coarse grid so structures are rare & never spam
        if (Math.abs(cp.x) % 18 != 9 || Math.abs(cp.z) % 18 != 9) return;

        BlockPos center = new BlockPos(cp.getMiddleBlockX(), 64, cp.getMiddleBlockZ());
        StructureRecord record = StructureRecord.get(sl);

        if (sl.dimension().equals(Level.OVERWORLD)) {
            if (isTooClose(record.easternShrines, center, MIN_STRUCTURE_SPACING)) return;
            var biome = sl.getBiome(center);
            if ((biome.is(BiomeTags.IS_JUNGLE) || biome.is(Biomes.BAMBOO_JUNGLE))
                    && sl.random.nextDouble() < DragonConfig.COMMON.shrineSpawnChance.get()) {
                int y = sl.getHeight(Heightmap.Types.WORLD_SURFACE_WG, center.getX(), center.getZ());
                if (y > 60 && y < 140) {
                    buildEasternShrine(sl, new BlockPos(center.getX(), y, center.getZ()));
                    record.easternShrines.add(new BlockPos(center.getX(), y, center.getZ()));
                    record.setDirty();
                }
            }
        } else if (sl.dimension().equals(Level.NETHER)) {
            if (isTooClose(record.westernNests, center, MIN_STRUCTURE_SPACING)) return;
            var biome = sl.getBiome(center);
            if ((biome.is(Biomes.BASALT_DELTAS) || biome.is(Biomes.CRIMSON_FOREST))
                    && sl.random.nextDouble() < DragonConfig.COMMON.nestSpawnChance.get()) {
                BlockPos nestPos = findNetherFloor(sl, center.getX(), center.getZ());
                if (nestPos != null) {
                    buildWesternNest(sl, nestPos);
                    record.westernNests.add(nestPos);
                    record.setDirty();
                }
            }
        }
    }

    public static BlockPos findNearestStructure(ServerLevel sl, BlockPos origin, DragonVariant variant) {
        StructureRecord rec = StructureRecord.get(sl);
        List<BlockPos> list = (variant == DragonVariant.WESTERN) ? rec.westernNests : rec.easternShrines;
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : list) {
            double d = origin.distSqr(p);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    public static void buildEasternShrine(ServerLevel sl, BlockPos base) {
        int r = 8;
        // Stone floor platform & clear interior
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                boolean border = Math.abs(dx) == r || Math.abs(dz) == r;
                sl.setBlock(base.offset(dx, -1, dz),
                        border ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 3);
                for (int dy = 0; dy <= 7; dy++) {
                    sl.setBlock(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        // Jade-styled eastern roof pillars & hanging lanterns
        int[][] corners = {{-r + 1, -r + 1}, {-r + 1, r - 1}, {r - 1, -r + 1}, {r - 1, r - 1}};
        for (int[] c : corners) {
            for (int dy = 0; dy <= 6; dy++) {
                sl.setBlock(base.offset(c[0], dy, c[1]), Blocks.DARK_PRISMARINE.defaultBlockState(), 3);
            }
            sl.setBlock(base.offset(c[0], 7, c[1]), Blocks.LANTERN.defaultBlockState(), 3);
        }
        // Central Eastern Dragon Statue pillar + altar
        sl.setBlock(base.offset(0, 0, -5), Blocks.PRISMARINE_BRICKS.defaultBlockState(), 3);
        sl.setBlock(base.offset(0, 1, -5), Blocks.PRISMARINE_BRICKS.defaultBlockState(), 3);
        sl.setBlock(base.offset(0, 2, -5), Blocks.GOLD_BLOCK.defaultBlockState(), 3);
        sl.setBlock(base.offset(0, 3, -5), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        sl.setBlock(base.offset(0, 0, -3), Blocks.GOLD_BLOCK.defaultBlockState(), 3);

        // Two Dragon Treasure chests
        placeLootChest(sl, base.offset(-2, 0, -4), EASTERN_TREASURE_LOOT);
        placeLootChest(sl, base.offset(2, 0, -4), EASTERN_TREASURE_LOOT);

        // Spawn Eastern Dragon Guardian boss
        EasternDragonGuardianEntity boss = new EasternDragonGuardianEntity(ModEntities.EASTERN_GUARDIAN.get(), sl);
        boss.moveTo(base.getX() + 0.5, base.getY() + 1.0, base.getZ() + 2.5, 180.0f, 0.0f);
        sl.addFreshEntity(boss);

        StructureRecord rec = StructureRecord.get(sl);
        rec.easternShrines.add(base);
        rec.setDirty();
    }

    public static void buildWesternNest(ServerLevel sl, BlockPos base) {
        int r = 9;
        // Blackstone arena floor & lava moat ring
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > r + 0.4) continue;
                boolean moat = dist >= r - 1.2 && dist <= r - 0.1;
                sl.setBlock(base.offset(dx, -1, dz),
                        moat ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
                for (int dy = 0; dy <= 8; dy++) {
                    sl.setBlock(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        // Jagged obsidian / basalt spires around the nest
        int[][] spires = {{-7, -6}, {7, -6}, {-7, 6}, {7, 6}};
        for (int[] s : spires) {
            for (int dy = 0; dy <= 6; dy++) {
                sl.setBlock(base.offset(s[0], dy, s[1]), dy == 6 ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.GILDED_BLACKSTONE.defaultBlockState(), 3);
            }
        }
        // Two Western Treasure chests
        placeLootChest(sl, base.offset(-2, 0, -5), WESTERN_TREASURE_LOOT);
        placeLootChest(sl, base.offset(2, 0, -5), WESTERN_TREASURE_LOOT);

        // Spawn Western Dragon Guardian boss
        WesternDragonGuardianEntity boss = new WesternDragonGuardianEntity(ModEntities.WESTERN_GUARDIAN.get(), sl);
        boss.moveTo(base.getX() + 0.5, base.getY() + 1.0, base.getZ() + 2.5, 180.0f, 0.0f);
        sl.addFreshEntity(boss);

        StructureRecord rec = StructureRecord.get(sl);
        rec.westernNests.add(base);
        rec.setDirty();
    }

    private static void placeLootChest(ServerLevel sl, BlockPos pos, ResourceKey<LootTable> loot) {
        sl.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
        if (sl.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(loot, sl.random.nextLong());
        }
    }

    private static BlockPos findNetherFloor(ServerLevel sl, int x, int z) {
        for (int y = 90; y >= 34; y--) {
            BlockPos p = new BlockPos(x, y, z);
            if (!sl.getBlockState(p.below()).isAir() && sl.getBlockState(p).isAir() && sl.getBlockState(p.above()).isAir()) {
                return p;
            }
        }
        return null;
    }

    private static boolean isTooClose(List<BlockPos> existing, BlockPos candidate, int minDist) {
        double minSq = (double) minDist * minDist;
        for (BlockPos p : existing) {
            if (p.distSqr(candidate) < minSq) return true;
        }
        return false;
    }

    public static class StructureRecord extends SavedData {
        public final List<BlockPos> easternShrines = new ArrayList<>();
        public final List<BlockPos> westernNests = new ArrayList<>();

        public static StructureRecord get(ServerLevel sl) {
            return sl.getDataStorage().computeIfAbsent(
                    new Factory<>(StructureRecord::new, StructureRecord::load),
                    DragonAwakening.MOD_ID + "_structures"
            );
        }

        public static StructureRecord load(CompoundTag tag, HolderLookup.Provider registries) {
            StructureRecord rec = new StructureRecord();
            ListTag east = tag.getList("EasternShrines", Tag.TAG_INT_ARRAY);
            for (int i = 0; i < east.size(); i++) {
                int[] arr = east.getIntArray(i);
                if (arr.length == 3) rec.easternShrines.add(new BlockPos(arr[0], arr[1], arr[2]));
            }
            ListTag west = tag.getList("WesternNests", Tag.TAG_INT_ARRAY);
            for (int i = 0; i < west.size(); i++) {
                int[] arr = west.getIntArray(i);
                if (arr.length == 3) rec.westernNests.add(new BlockPos(arr[0], arr[1], arr[2]));
            }
            return rec;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag east = new ListTag();
            for (BlockPos p : easternShrines) {
                east.add(net.minecraft.nbt.IntArrayTag.valueOf(new int[]{p.getX(), p.getY(), p.getZ()}));
            }
            tag.put("EasternShrines", east);

            ListTag west = new ListTag();
            for (BlockPos p : westernNests) {
                west.add(net.minecraft.nbt.IntArrayTag.valueOf(new int[]{p.getX(), p.getY(), p.getZ()}));
            }
            tag.put("WesternNests", west);
            return tag;
        }
    }
}
