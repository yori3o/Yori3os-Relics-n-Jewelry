package com.yori3o.yo_relics.tests;

import com.yori3o.yo_relics.common.util.SpellLightView;
import java.util.*;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

/**
 * Exercise the actual vanilla propagation engine and production emission hook, without a renderer.
 */
public final class SpellLightingTests {
  private static final class Fixture implements BlockGetter, SpellLightView {
    final ServerLevel world;
    final Map<Long, Integer> sources = new HashMap<>();
    final LevelLightEngine engine;
    int updates;

    Fixture(ServerLevel world, BlockPos center, boolean overlay) {
      this.world = world;
      engine =
          new LevelLightEngine(
              new LightChunkGetter() {
                @Override
                public LightChunk getChunkForLighting(int x, int z) {
                  return world.getChunk(x, z);
                }

                @Override
                public BlockGetter getLevel() {
                  return overlay ? Fixture.this : world;
                }

                @Override
                public void onLightUpdate(LightLayer layer, SectionPos pos) {
                  updates++;
                }
              },
              true,
              false);
      var section = SectionPos.of(center);
      for (int dx = -1; dx <= 1; dx++)
        for (int dz = -1; dz <= 1; dz++) {
          engine.setLightEnabled(new ChunkPos(section.x() + dx, section.z() + dz), true);
          for (int dy = -1; dy <= 1; dy++)
            engine.updateSectionStatus(
                SectionPos.of(section.x() + dx, section.y() + dy, section.z() + dz), false);
        }
      engine.runLightUpdates();
    }

    void source(BlockPos pos, int value) {
      if (value == 0) sources.remove(pos.asLong());
      else sources.put(pos.asLong(), value);
      engine.checkBlock(pos);
      engine.runLightUpdates();
    }

    int light(BlockPos pos) {
      return engine.getLayerListener(LightLayer.BLOCK).getLightValue(pos);
    }

    @Override
    public int yo_relics$spellLight(long pos) {
      return sources.getOrDefault(pos, 0);
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
      return world.getBlockEntity(pos);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
      return world.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
      return world.getFluidState(pos);
    }

    @Override
    public int getHeight() {
      return world.getHeight();
    }

    @Override
    public int getMinY() {
      return world.getMinY();
    }
  }

  @GameTest
  public void transientLightPropagatesAndIsRemoved(GameTestHelper h) {
    var world = h.getLevel();
    var pos = h.absolutePos(new BlockPos(1, 2, 1));
    var original = world.getBlockState(pos);
    int serverBefore = world.getBrightness(LightLayer.BLOCK, pos);
    var f = new Fixture(world, pos, true);
    f.source(pos, 14);
    h.assertTrue(f.light(pos) == 14, "Source did not illuminate");
    h.assertTrue(f.light(pos.east()) == 13, "Neighbor did not receive propagated light");
    h.assertTrue(f.updates > 0, "No section update notifications for renderer");
    h.assertTrue(
        world.getBrightness(LightLayer.BLOCK, pos) == serverBefore, "Changed real server lighting");
    h.assertTrue(world.getBlockState(pos).equals(original), "Changed the world block");
    f.source(pos, 0);
    h.assertTrue(
        f.light(pos) == 0 && f.light(pos.east()) == 0, "Transient light remained after removal");
    h.succeed();
  }

  @GameTest
  public void removingOverlayPreservesRealLight(GameTestHelper h) {
    var world = h.getLevel();
    var pos = h.absolutePos(new BlockPos(1, 2, 1));
    var original = world.getBlockState(pos);
    try {
      world.setBlockAndUpdate(pos, Blocks.GLOWSTONE.defaultBlockState());
      var f = new Fixture(world, pos, true);
      f.source(pos, 7);
      h.assertTrue(f.light(pos) == 15, "Overlay dimmed a real source");
      f.source(pos, 0);
      h.assertTrue(
          f.light(pos) == 15 && f.light(pos.east()) == 14, "Removed natural light with overlay");
    } finally {
      world.setBlockAndUpdate(pos, original);
    }
    h.succeed();
  }

  @GameTest
  public void ordinaryServerLevelHasNoOverlay(GameTestHelper h) {
    var world = h.getLevel();
    var pos = h.absolutePos(new BlockPos(1, 2, 1));
    var f = new Fixture(world, pos, false);
    f.source(pos, 14);
    h.assertTrue(f.light(pos) == 0, "Ordinary server level received dynamic light");
    h.succeed();
  }
}
