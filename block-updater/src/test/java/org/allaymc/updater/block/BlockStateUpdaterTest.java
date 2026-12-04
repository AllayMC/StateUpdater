package org.allaymc.updater.block;

import org.cloudburstmc.nbt.NbtMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author IWareQ
 */
class BlockStateUpdaterTest {
    @Test
    void update_from_legacy() {
        var stone = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:stone")
                        .putInt("val", 1)
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:granite", stone.getString("name"));
        assertTrue(stone.getCompound("states").isEmpty());

        var goldenRail = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:golden_rail")
                        .putInt("val", 6)
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:golden_rail", goldenRail.getString("name"));
        var goldenRailStates = goldenRail.getCompound("states");
        assertEquals(0, goldenRailStates.getByte("rail_data_bit"));
        assertEquals(0, goldenRailStates.getInt("rail_direction"));
    }

    @Test
    void remapState() {
        var anvil = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:anvil")
                        .putCompound("states", NbtMap.builder()
                                .putString("damage", "very_damaged")
                                .putInt("direction", 3)
                                .build())
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:damaged_anvil", anvil.getString("name"));
        assertEquals("east", anvil.getCompound("states").getString("minecraft:cardinal_direction"));
    }

    @Test
    void testRenameId() {
        var dandelion = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:yellow_flower")
                        .putCompound("states", NbtMap.EMPTY)
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:dandelion", dandelion.getString("name"));
    }

    @Test
    void testStonebrick() {
        var defaultStoneBricks = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:stonebrick")
                        .putCompound("states", NbtMap.builder()
                                .putString("stone_brick_type", "default")
                                .build()
                        )
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:stone_bricks", defaultStoneBricks.getString("name"));
    }

    @Test
    void testRemapWood() {
        var wood0 = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:wood")
                        .putCompound("states", NbtMap.builder()
                                .putBoolean("stripped_bit", false)
                                .putString("wood_type", "oak")
                                .putString("pillar_axis", "y")
                                .build()
                        )
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:oak_wood", wood0.getString("name"));
        assertFalse(wood0.getCompound("states").containsKey("stripped_bit"));
        assertFalse(wood0.getCompound("states").containsKey("wood_type"));
        assertTrue(wood0.getCompound("states").containsKey("pillar_axis"));

        var wood1 = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:wood")
                        .putCompound("states", NbtMap.builder()
                                .putBoolean("stripped_bit", true)
                                .putString("wood_type", "birch")
                                .putString("pillar_axis", "y")
                                .build()
                        )
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:stripped_birch_wood", wood1.getString("name"));
        assertFalse(wood1.getCompound("states").containsKey("stripped_bit"));
        assertFalse(wood1.getCompound("states").containsKey("wood_type"));
        assertTrue(wood1.getCompound("states").containsKey("pillar_axis"));
    }

    @Test
    void testRemapTnt() {
        var tnt0 = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:tnt")
                        .putCompound("states", NbtMap.builder()
                                .putBoolean("allow_underwater_bit", false)
                                .build()
                        )
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:tnt", tnt0.getString("name"));
        assertTrue(tnt0.getCompound("states").isEmpty());

        var tnt1 = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:tnt")
                        .putCompound("states", NbtMap.builder()
                                .putBoolean("allow_underwater_bit", true)
                                .build()
                        )
                        .build(),
                BlockStateUpdaters.LATEST_VERSION
        );
        assertEquals("minecraft:underwater_tnt", tnt1.getString("name"));
        assertTrue(tnt1.getCompound("states").isEmpty());
    }

    @Test
    void testRequiredVersionUpdater() {
        var creakingHeart0 = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:creaking_heart")
                        .putCompound("states", NbtMap.builder()
                                .putBoolean("active", true)
                                .putBoolean("natural", true)
                                .putString("pillar_axis", "x")
                                .build()
                        )
                        .build(),
                BlockStateUpdater_1_21_60.INSTANCE.getVersion()
        );
        assertEquals("minecraft:creaking_heart", creakingHeart0.getString("name"));
        var states = creakingHeart0.getCompound("states");
        assertFalse(states.isEmpty());
        assertFalse(states.containsKey("active"));
        assertEquals("awake", states.getString("creaking_heart_state"));
    }

    @Test
    void test1_26_60AddedProperties() {
        var chorusPlant = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:chorus_plant")
                        .putCompound("states", NbtMap.EMPTY)
                        .build(),
                BlockStateUpdater_1_26_60.INSTANCE.getVersion()
        );
        assertEquals("minecraft:chorus_plant", chorusPlant.getString("name"));
        var chorusStates = chorusPlant.getCompound("states");
        assertEquals((byte) 0, chorusStates.getByte("minecraft:connection_down"));
        assertEquals((byte) 0, chorusStates.getByte("minecraft:connection_east"));
        assertEquals((byte) 0, chorusStates.getByte("minecraft:connection_north"));
        assertEquals((byte) 0, chorusStates.getByte("minecraft:connection_south"));
        assertEquals((byte) 0, chorusStates.getByte("minecraft:connection_up"));
        assertEquals((byte) 0, chorusStates.getByte("minecraft:connection_west"));

        var fire = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:fire")
                        .putCompound("states", NbtMap.builder()
                                .putInt("age", 7)
                                .build())
                        .build(),
                BlockStateUpdater_1_26_60.INSTANCE.getVersion()
        );
        assertEquals("minecraft:fire", fire.getString("name"));
        var fireStates = fire.getCompound("states");
        assertEquals(7, fireStates.getInt("age"));
        assertEquals((byte) 0, fireStates.getByte("minecraft:connection_east"));
        assertEquals((byte) 0, fireStates.getByte("minecraft:connection_north"));
        assertEquals((byte) 0, fireStates.getByte("minecraft:connection_south"));
        assertEquals((byte) 0, fireStates.getByte("minecraft:connection_up"));
        assertEquals((byte) 0, fireStates.getByte("minecraft:connection_west"));

        var redstoneWire = BlockStateUpdaters.updateBlockState(
                NbtMap.builder()
                        .putString("name", "minecraft:redstone_wire")
                        .putCompound("states", NbtMap.builder()
                                .putInt("redstone_signal", 15)
                                .build())
                        .build(),
                BlockStateUpdater_1_26_60.INSTANCE.getVersion()
        );
        assertEquals("minecraft:redstone_wire", redstoneWire.getString("name"));
        var redstoneStates = redstoneWire.getCompound("states");
        assertEquals(15, redstoneStates.getInt("redstone_signal"));
        assertEquals("none", redstoneStates.getString("redstone_east"));
        assertEquals("none", redstoneStates.getString("redstone_north"));
        assertEquals("none", redstoneStates.getString("redstone_south"));
        assertEquals("none", redstoneStates.getString("redstone_west"));
    }
}
