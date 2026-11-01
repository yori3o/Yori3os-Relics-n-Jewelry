package com.yori3o.yo_relics.tests;

import com.yori3o.yo_relics.common.accessory.*;
import com.yori3o.yo_relics.common.accessory.AccessoryBehavior;
import com.yori3o.yo_relics.common.accessory.AccessorySlot;
import com.yori3o.yo_relics.common.client.SpellVisuals;
import com.yori3o.yo_relics.common.config.*;
import com.yori3o.yo_relics.common.event.EventsHandler;
import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.init.ComponentRegistry;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.item.VoidAmulet;
import com.yori3o.yo_relics.common.network.*;
import com.yori3o.yo_relics.common.server.AbilityActions;
import com.yori3o.yo_relics.common.server.AbilityState;
import com.yori3o.yo_relics.common.server.RageServerHandler;
import com.yori3o.yo_relics.common.server.SpellHandler;
import com.yori3o.yo_relics.common.spell.*;
import com.yori3o.yo_relics.common.util.PlayerCustomData;
import eu.pb4.trinkets.api.TrinketsApi;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

public final class RelicRegressionTests {
  private static final Identifier RING_PENALTY =
      Identifier.fromNamespaceAndPath("yo_relics", "max_health_after_die_decrease");
  private static final Identifier SUN_BONUS =
      Identifier.fromNamespaceAndPath("yo_relics", "dynamic/sun_amulet/damage");

  private static void equip(Player player, String slot, Item item) {
    var access = TrinketsApi.getAttachment(player).getSlotAccess(slot, 0);
    if (access == null || !access.set(item == null ? ItemStack.EMPTY : item.getDefaultInstance())) {
      throw new AssertionError("Cannot set slot " + slot);
    }
  }

  private static void tick(Player player, Item item) {
    ((AccessoryBehavior) item).tick(item.getDefaultInstance(), new AccessorySlot(null), player);
  }

  private static void near(GameTestHelper helper, double expected, double actual) {
    helper.assertTrue(
        Math.abs(expected - actual) < 0.00001, "Expected " + expected + ", got " + actual);
  }

  private static ServerPlayer serverPlayer(GameTestHelper helper) {
    return (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
  }

  @GameTest
  public void sunFollowsRingChanges(GameTestHelper h) {
    Player player = h.makeMockPlayer(GameType.SURVIVAL);
    player.getAttribute(AttributeRegistry.SPELL_DAMAGE).setBaseValue(10);
    Item sun = ItemRegistry.SUN_AMULET.get();
    equip(player, "other/amulet", sun);
    tick(player, sun);
    near(h, 10, player.getAttributeValue(AttributeRegistry.SPELL_DAMAGE));
    equip(player, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    tick(player, sun);
    near(
        h,
        10 * (1 + CommonConfig.HANDLER.instance().sunAmuletSpellDamageBonus),
        player.getAttributeValue(AttributeRegistry.SPELL_DAMAGE));
    equip(player, "hand/ring", null);
    tick(player, sun);
    near(h, 10, player.getAttributeValue(AttributeRegistry.SPELL_DAMAGE));
    h.succeed();
  }

  @GameTest
  public void unequipRemovesBonusAfterRingRemoval(GameTestHelper h) {
    Player player = h.makeMockPlayer(GameType.SURVIVAL);
    player.getAttribute(AttributeRegistry.SPELL_DAMAGE).setBaseValue(10);
    Item sun = ItemRegistry.SUN_AMULET.get();
    equip(player, "other/amulet", sun);
    equip(player, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    tick(player, sun);
    h.assertTrue(
        player.getAttribute(AttributeRegistry.SPELL_DAMAGE).hasModifier(SUN_BONUS),
        "Missing initial bonus");
    equip(player, "hand/ring", null);
    equip(player, "other/amulet", null);
    ((AccessoryBehavior) sun).onUnequip(sun.getDefaultInstance(), new AccessorySlot(null), player);
    near(h, 10, player.getAttributeValue(AttributeRegistry.SPELL_DAMAGE));
    h.succeed();
  }

  @GameTest
  public void ancientWisdomFollowsRingChanges(GameTestHelper h) {
    Player player = h.makeMockPlayer(GameType.SURVIVAL);
    player.getAttribute(AttributeRegistry.SPELL_COOLDOWN).setBaseValue(10);
    Item wisdom = ItemRegistry.ANCIENT_WISDOM.get();
    equip(player, "other/amulet", wisdom);
    equip(player, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    tick(player, wisdom);
    near(
        h,
        10 * (1 + CommonConfig.HANDLER.instance().ancientWisdomSpellCooldown),
        player.getAttributeValue(AttributeRegistry.SPELL_COOLDOWN));
    equip(player, "hand/ring", null);
    tick(player, wisdom);
    near(h, 10, player.getAttributeValue(AttributeRegistry.SPELL_COOLDOWN));
    h.succeed();
  }

  @GameTest
  public void unchangedBonusKeepsModifierInstance(GameTestHelper h) {
    Player player = h.makeMockPlayer(GameType.SURVIVAL);
    Item sun = ItemRegistry.SUN_AMULET.get();
    equip(player, "other/amulet", sun);
    equip(player, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    tick(player, sun);
    var first = player.getAttribute(AttributeRegistry.SPELL_DAMAGE).getModifier(SUN_BONUS);
    tick(player, sun);
    h.assertTrue(
        first != null
            && first == player.getAttribute(AttributeRegistry.SPELL_DAMAGE).getModifier(SUN_BONUS),
        "Unchanged modifier was recreated");
    h.succeed();
  }

  @GameTest
  public void quiverWorksWithoutOptionalAttributes(GameTestHelper h) {
    Player player = h.makeMockPlayer(GameType.SURVIVAL);
    tick(player, ItemRegistry.FALLEN_ARCHER_QUIVER.get());
    h.succeed();
  }

  @GameTest
  public void livingRespawnPreservesBothHealthPenalties(GameTestHelper h) {
    ServerPlayer oldPlayer = serverPlayer(h), fresh = serverPlayer(h);
    oldPlayer
        .getAttribute(Attributes.MAX_HEALTH)
        .addPermanentModifier(
            new AttributeModifier(RING_PENALTY, -2, AttributeModifier.Operation.ADD_VALUE));
    oldPlayer
        .getAttribute(Attributes.MAX_HEALTH)
        .addPermanentModifier(
            new AttributeModifier(
                VoidAmulet.HEALTH_MODIFIER_ID, -1, AttributeModifier.Operation.ADD_VALUE));
    ((PlayerCustomData) oldPlayer).setCrimsonCovenantRingWasReceived(true);
    ((PlayerCustomData) oldPlayer).setVoidAmuletLastUse(1234);
    EventsHandler.afterRespawn(oldPlayer, fresh, true);
    near(h, 17, fresh.getMaxHealth());
    h.assertTrue(((PlayerCustomData) fresh).isCrimsonCovenantRingWasReceived(), "Lost ring flag");
    h.assertTrue(((PlayerCustomData) fresh).getVoidAmuletLastUse() == 1234, "Lost amulet cooldown");
    h.succeed();
  }

  @GameTest
  public void deathAddsOnePenaltyToExistingPenalty(GameTestHelper h) {
    ServerPlayer oldPlayer = serverPlayer(h), fresh = serverPlayer(h);
    oldPlayer
        .getAttribute(Attributes.MAX_HEALTH)
        .addPermanentModifier(
            new AttributeModifier(RING_PENALTY, -2, AttributeModifier.Operation.ADD_VALUE));
    equip(oldPlayer, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    EventsHandler.afterRespawn(oldPlayer, fresh, false);
    near(
        h,
        18 + CommonConfig.HANDLER.instance().crimsonCovenantRingHealthReduction,
        fresh.getMaxHealth());
    h.succeed();
  }

  @GameTest
  public void missingSpellbookDoesNotConsumeExperience(GameTestHelper h) {
    ServerPlayer player = serverPlayer(h);
    player.giveExperiencePoints(100);
    int before = player.totalExperience;
    SpellHandler.spellCast(SpellId.FIRE, player);
    h.assertTrue(player.totalExperience == before, "Rejected spell consumed XP");
    h.assertTrue(AbilityState.trySpell(player, 20), "Rejected spell consumed cooldown");
    AbilityState.forget(player);
    h.succeed();
  }

  @GameTest
  public void droppedEquipmentCannotFundDeathPenalty(GameTestHelper h) {
    ServerPlayer oldPlayer = serverPlayer(h), fresh = serverPlayer(h);
    oldPlayer
        .getAttribute(Attributes.MAX_HEALTH)
        .addPermanentModifier(
            new AttributeModifier(RING_PENALTY, -13, AttributeModifier.Operation.ADD_VALUE));
    oldPlayer
        .getAttribute(Attributes.MAX_HEALTH)
        .addTransientModifier(
            new AttributeModifier(
                Identifier.fromNamespaceAndPath("yo_relics_regression", "temporary_health"),
                4,
                AttributeModifier.Operation.ADD_VALUE));
    equip(oldPlayer, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    CommonConfig config = CommonConfig.HANDLER.instance();
    int previous = config.crimsonCovenantRingHealthReduction;
    try {
      config.crimsonCovenantRingHealthReduction = -10;
      GameRules.updateFromConfig();
      EventsHandler.afterRespawn(oldPlayer, fresh, false);
      near(h, 6, fresh.getMaxHealth());
    } finally {
      config.crimsonCovenantRingHealthReduction = previous;
      GameRules.updateFromConfig();
    }
    h.succeed();
  }

  @GameTest
  public void invalidSpellOrdinalIsRejectedByCodec(GameTestHelper h) {
    var buffer = new FriendlyByteBuf(Unpooled.buffer());
    boolean rejected = false;
    try {
      buffer.writeVarInt(1);
      buffer.writeVarInt(1000);
      try {
        CastSpellPayload.CODEC.decode(buffer);
      } catch (RuntimeException expected) {
        rejected = true;
      }
    } finally {
      buffer.release();
    }
    h.assertTrue(rejected, "Unknown spell ordinal decoded");
    h.succeed();
  }

  @GameTest
  public void missingRelicsRejectDashAndRage(GameTestHelper h) {
    ServerPlayer player = serverPlayer(h);
    h.assertFalse(AbilityState.tryDash(player), "Dash accepted without shield");
    h.assertFalse(AbilityState.tryRage(player), "Rage accepted without ring");
    AbilityState.forget(player);
    h.succeed();
  }

  private static void equipBook(ServerPlayer player, int index, Item item) {
    var slot = TrinketsApi.getAttachment(player).getSlotAccess("other/spellbook", index);
    if (slot == null || !slot.set(item.getDefaultInstance()))
      throw new AssertionError("Missing book slot " + index);
    tick(player, item);
  }

  private static void seedRage(ServerPlayer player) {
    try {
      var of = AbilityState.class.getDeclaredMethod("of", ServerPlayer.class);
      of.setAccessible(true);
      var field = AbilityState.class.getDeclaredField("rage");
      field.setAccessible(true);
      field.setFloat(of.invoke(null, player), GameRules.server().rageMaximum);
    } catch (ReflectiveOperationException e) {
      throw new AssertionError(e);
    }
  }

  @GameTest
  public void oneBookGrantsTwoSpells(GameTestHelper h) {
    var player = serverPlayer(h);
    equipBook(player, 0, RegressionItems.DUAL_BOOK);
    h.assertTrue(
        Spells.available(player).equals(java.util.List.of(SpellId.FIRE, SpellId.FROSTY)),
        "Multi-spell composition failed");
    var stack = TrinketsApi.getAttachment(player).getSlotAccess("other/spellbook", 0).get();
    stack.set(ComponentRegistry.SPELLS.get(), java.util.List.of(SpellId.FROSTY, SpellId.NATURE));
    h.assertTrue(
        Spells.available(player).equals(java.util.List.of(SpellId.FROSTY, SpellId.NATURE)),
        "Stack component changes must update available spells without an attribute tick");
    h.assertTrue(
        RegressionItems.DUAL_BOOK.getDefaultInstance().get(ComponentRegistry.SPELLS.get())
            .equals(java.util.List.of(SpellId.FIRE, SpellId.FROSTY)),
        "Changing one stack must not modify the item's defaults");
    stack.set(ComponentRegistry.SPELLS.get(), java.util.List.of());
    h.assertTrue(Spells.available(player).isEmpty(), "Empty spell list still grants a spell");
    h.succeed();
  }

  @GameTest
  public void twoBooksHaveIndependentParameters(GameTestHelper h) {
    var player = serverPlayer(h);
    equipBook(player, 0, ItemRegistry.FIRE_SPELLBOOK.get());
    equipBook(player, 1, ItemRegistry.NATURE_SPELLBOOK.get());
    h.assertTrue(
        Spells.available(player).equals(java.util.List.of(SpellId.FIRE, SpellId.NATURE)),
        "Second book slot missing");
    near(h, GameRules.server().fireSpellDamage, Spells.damage(player, SpellId.FIRE));
    near(h, GameRules.server().natureSpellDamage, Spells.damage(player, SpellId.NATURE));
    near(h, GameRules.server().fireSpellCooldown * 20, Spells.cooldown(player, SpellId.FIRE));
    near(h, GameRules.server().natureSpellCooldown * 20, Spells.cooldown(player, SpellId.NATURE));
    h.succeed();
  }

  @GameTest
  public void duplicateSpellGrantsDoNotDuplicateDamage(GameTestHelper h) {
    var player = serverPlayer(h);
    equipBook(player, 0, RegressionItems.DUAL_BOOK);
    equipBook(player, 1, ItemRegistry.FIRE_SPELLBOOK.get());
    h.assertTrue(
        ItemRegistry.FIRE_SPELLBOOK.get().getDefaultInstance().get(ComponentRegistry.SPELLS.get())
            .equals(java.util.List.of(SpellId.FIRE)),
        "Default spell component missing");
    h.assertTrue(Spells.available(player).size() == 2, "Duplicate spell in menu");
    near(h, GameRules.server().fireSpellDamage, Spells.damage(player, SpellId.FIRE));
    h.succeed();
  }

  @GameTest
  public void removingBookPreservesOtherGrants(GameTestHelper h) {
    var player = serverPlayer(h);
    equipBook(player, 0, RegressionItems.DUAL_BOOK);
    equipBook(player, 1, ItemRegistry.FIRE_SPELLBOOK.get());
    h.assertTrue(
        TrinketsApi.getAttachment(player).getSlotAccess("other/spellbook", 0).set(ItemStack.EMPTY),
        "Cannot remove first book");
    RegressionItems.DUAL_BOOK.onUnequip(
        RegressionItems.DUAL_BOOK.getDefaultInstance(), new AccessorySlot(null), player);
    h.assertTrue(
        Spells.available(player).equals(java.util.List.of(SpellId.FIRE)),
        "Removed another book's spell grant");
    h.succeed();
  }

  @GameTest
  public void sharedBonusesApplyPerSpell(GameTestHelper h) {
    var player = serverPlayer(h);
    equipBook(player, 0, RegressionItems.DUAL_BOOK);
    var id = Identifier.fromNamespaceAndPath("yo_relics_regression", "bonus");
    player
        .getAttribute(AttributeRegistry.SPELL_DAMAGE)
        .addTransientModifier(
            new AttributeModifier(id, .5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    player
        .getAttribute(AttributeRegistry.FIRE_SPELL_DAMAGE)
        .addTransientModifier(new AttributeModifier(id, 2, AttributeModifier.Operation.ADD_VALUE));
    player
        .getAttribute(AttributeRegistry.SPELL_COOLDOWN)
        .addTransientModifier(
            new AttributeModifier(id, -.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    near(h, (GameRules.server().fireSpellDamage + 2) * 1.5, Spells.damage(player, SpellId.FIRE));
    near(h, GameRules.server().frostySpellDamage * 1.5, Spells.damage(player, SpellId.FROSTY));
    near(
        h,
        Math.round(GameRules.server().frostySpellCooldown * .9 * 20),
        Spells.cooldown(player, SpellId.FROSTY));
    h.succeed();
  }

  @GameTest
  public void insufficientExperienceHasNoSideEffects(GameTestHelper h) {
    var player = serverPlayer(h);
    equipBook(player, 0, ItemRegistry.FIRE_SPELLBOOK.get());
    h.assertTrue(
        SpellHandler.spellCast(SpellId.FIRE, player) == ActionOutcome.NOT_ENOUGH_XP,
        "No XP accepted");
    near(h, 0, AbilityState.snapshot(player).spellRemaining());
    near(h, 0, player.totalExperience);
    h.succeed();
  }

  @GameTest
  public void spellsShareOneServerCooldown(GameTestHelper h) {
    var player = serverPlayer(h);
    equipBook(player, 0, RegressionItems.DUAL_BOOK);
    player.giveExperiencePoints(1000);
    h.assertTrue(
        SpellHandler.spellCast(SpellId.FIRE, player) == ActionOutcome.ACCEPTED,
        "First cast rejected");
    int after = player.totalExperience;
    h.assertTrue(
        SpellHandler.spellCast(SpellId.FROSTY, player) == ActionOutcome.COOLDOWN,
        "Switching spell bypassed cooldown");
    near(h, after, player.totalExperience);
    AbilityState.forget(player);
    h.succeed();
  }

  @GameTest
  public void wisdomWaivesExperienceCost(GameTestHelper h) {
    var player = serverPlayer(h);
    equipBook(player, 0, ItemRegistry.FIRE_SPELLBOOK.get());
    equip(player, "other/amulet", ItemRegistry.ANCIENT_WISDOM.get());
    h.assertTrue(
        SpellHandler.spellCast(SpellId.FIRE, player) == ActionOutcome.ACCEPTED,
        "Wisdom failed to waive cost");
    near(h, 0, player.totalExperience);
    AbilityState.forget(player);
    h.succeed();
  }

  @GameTest
  public void deathClearsRageAndCooldowns(GameTestHelper h) {
    var oldPlayer = serverPlayer(h);
    var fresh = serverPlayer(h);
    equip(oldPlayer, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    equip(oldPlayer, "other/amulet", ItemRegistry.DISTORTED_SHIELD.get());
    seedRage(oldPlayer);
    h.assertTrue(AbilityState.tryRage(oldPlayer), "Rage fixture failed");
    h.assertTrue(AbilityState.tryDash(oldPlayer), "Dash fixture failed");
    AbilityState.trySpell(oldPlayer, 200);
    EventsHandler.afterRespawn(oldPlayer, fresh, false);
    var state = AbilityState.snapshot(fresh);
    near(h, 0, state.rage());
    near(h, 0, state.dashRemaining());
    near(h, 0, state.spellRemaining());
    h.assertFalse(state.usingRage(), "Rage survived death");
    h.assertFalse(
        fresh
            .getAttribute(Attributes.ATTACK_DAMAGE)
            .hasModifier(RageServerHandler.DAMAGE_MODIFIER_ID),
        "Rage bonus survived death");
    h.succeed();
  }

  @GameTest
  public void aliveCloneKeepsRageAndCooldowns(GameTestHelper h) {
    var oldPlayer = serverPlayer(h);
    var fresh = serverPlayer(h);
    equip(oldPlayer, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    equip(oldPlayer, "other/amulet", ItemRegistry.DISTORTED_SHIELD.get());
    seedRage(oldPlayer);
    AbilityState.tryRage(oldPlayer);
    AbilityState.tryDash(oldPlayer);
    AbilityState.trySpell(oldPlayer, 200);
    var before = AbilityState.snapshot(oldPlayer);
    equip(fresh, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    EventsHandler.afterRespawn(oldPlayer, fresh, true);
    h.assertTrue(before.equals(AbilityState.snapshot(fresh)), "Alive clone lost ability state");
    h.assertTrue(
        fresh
            .getAttribute(Attributes.ATTACK_DAMAGE)
            .hasModifier(RageServerHandler.DAMAGE_MODIFIER_ID),
        "Active rage bonus not restored");
    AbilityState.forget(fresh);
    h.succeed();
  }

  @GameTest
  public void logoutForgetsAbilitySession(GameTestHelper h) {
    var player = serverPlayer(h);
    equip(player, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    seedRage(player);
    AbilityState.tryRage(player);
    AbilityState.trySpell(player, 200);
    AbilityState.forget(player);
    var state = AbilityState.snapshot(player);
    near(h, 0, state.rage());
    near(h, 0, state.spellRemaining());
    h.assertFalse(state.usingRage(), "Rage session leaked");
    h.assertFalse(
        player.getAttribute(Attributes.ARMOR).hasModifier(RageServerHandler.ARMOR_MODIFIER_ID),
        "Rage modifier leaked");
    h.succeed();
  }

  @GameTest
  public void replayedRequestsAreRejected(GameTestHelper h) {
    var oldPlayer = serverPlayer(h);
    var fresh = serverPlayer(h);
    h.assertTrue(AbilityState.acceptRequest(oldPlayer, 1), "First request rejected");
    h.assertFalse(AbilityState.acceptRequest(oldPlayer, 1), "Replay accepted");
    h.assertFalse(AbilityState.acceptRequest(oldPlayer, -1), "Invalid request accepted");
    h.assertTrue(AbilityState.acceptRequest(oldPlayer, 3), "New request rejected");
    h.assertFalse(AbilityState.acceptRequest(oldPlayer, 2), "Old request accepted");
    AbilityState.replacePlayer(oldPlayer, fresh, true);
    h.assertFalse(AbilityState.acceptRequest(fresh, 3), "Replay after portal accepted");
    h.assertTrue(AbilityState.acceptRequest(fresh, 4), "New request after portal rejected");
    AbilityState.forget(fresh);
    h.succeed();
  }

  @GameTest
  public void savedSettingsDoNotMutateRuntimeUntilApplied(GameTestHelper h) {
    var config = CommonConfig.HANDLER.instance();
    int previous = config.fireSpellDamage;
    var before = GameRules.server();
    try {
      config.fireSpellDamage = previous + 1;
      near(h, previous, GameRules.server().fireSpellDamage);
      GameRules.updateFromConfig();
      near(h, previous + 1, GameRules.server().fireSpellDamage);
      near(h, previous, before.fireSpellDamage);
    } finally {
      config.fireSpellDamage = previous;
      GameRules.updateFromConfig();
    }
    h.succeed();
  }

  @GameTest
  public void remoteRulesNeverOverwriteSavedSettings(GameTestHelper h) {
    var local = GameRules.client();
    var saved = CommonConfig.HANDLER.instance();
    int previous = saved.fireSpellDamage;
    try {
      var remote = new CommonConfig();
      remote.fireSpellDamage = previous + 1;
      GameRules.acceptServerRules(GameRules.Snapshot.of(remote, new ServerConfig()));
      near(h, previous + 1, GameRules.client().fireSpellDamage);
      near(h, previous, saved.fireSpellDamage);
    } finally {
      GameRules.acceptServerRules(local);
    }
    h.succeed();
  }

  @GameTest
  public void invalidConfigValuesAreSanitized(GameTestHelper h) {
    var common = new CommonConfig();
    var server = new ServerConfig();
    common.fireSpellDamage = -500;
    common.fireSpellXpCost = -20;
    server.rageCostPerTick = Float.NaN;
    server.dashStrength = Float.POSITIVE_INFINITY;
    server.rageSyncInterval = 0;
    var rules = GameRules.Snapshot.of(common, server);
    near(h, 0, rules.fireSpellDamage);
    near(h, 0, rules.fireSpellXpCost);
    h.assertTrue(
        Float.isFinite(rules.rageCostPerTick) && rules.rageCostPerTick > 0, "Invalid rage cost");
    h.assertTrue(Float.isFinite(rules.dashStrength), "Invalid dash strength");
    h.assertTrue(rules.rageSyncInterval >= 1, "Invalid sync interval");
    h.succeed();
  }

  @GameTest
  public void equippedBonusesRefreshAndClampHealth(GameTestHelper h) {
    var player = serverPlayer(h);
    var item = ItemRegistry.EMERALD_RING.get();
    var config = CommonConfig.HANDLER.instance();
    float previous = config.emeraldRingHealthBonus;
    try {
      equip(player, "hand/ring", item);
      tick(player, item);
      near(h, 20 + previous, player.getMaxHealth());
      config.emeraldRingHealthBonus = 7;
      tick(player, item);
      near(h, 20 + previous, player.getMaxHealth());
      GameRules.updateFromConfig();
      tick(player, item);
      near(h, 27, player.getMaxHealth());
      player.setHealth(27);
      ((RelicItem) item).onUnequip(item.getDefaultInstance(), new AccessorySlot(null), player);
      near(h, 20, player.getMaxHealth());
      near(h, 20, player.getHealth());
    } finally {
      config.emeraldRingHealthBonus = previous;
      GameRules.updateFromConfig();
      ManagedRelicModifiers.forget(player);
    }
    h.succeed();
  }

  @GameTest
  public void configuredSlotCountsRefresh(GameTestHelper h) {
    var player = serverPlayer(h);
    var item = ItemRegistry.REINFORCED_HUNTER_BELT.get();
    var config = CommonConfig.HANDLER.instance();
    int previous = config.reinforcedHunterBeltAmuletSlotBonus;
    try {
      equip(player, "legs/belt", item);
      config.reinforcedHunterBeltAmuletSlotBonus = 2;
      GameRules.updateFromConfig();
      com.yori3o.yo_relics.impl.EquipmentPlatform.refreshSlotModifiers(player);
      near(h, 3, TrinketsApi.getAttachment(player).getInventory("other/amulet").getContainerSize());
    } finally {
      config.reinforcedHunterBeltAmuletSlotBonus = previous;
      GameRules.updateFromConfig();
    }
    h.succeed();
  }

  @GameTest
  public void actionAndRulesCodecsRoundTrip(GameTestHelper h) {
    var buffer = new FriendlyByteBuf(Unpooled.buffer());
    try {
      var expected =
          new ActionResultPayload(
              123,
              AbilityKind.SPELL,
              ActionOutcome.COOLDOWN,
              new AbilitySnapshot(123, true, 40, 80, 50, 100, 123.5f, true));
      ActionResultPayload.CODEC.encode(buffer, expected);
      h.assertTrue(
          expected.equals(ActionResultPayload.CODEC.decode(buffer)),
          "Action reply changed in transit");
      SendCommonConfigPayload.CODEC.encode(buffer, new SendCommonConfigPayload(GameRules.server()));
      var rules = SendCommonConfigPayload.CODEC.decode(buffer).rules();
      near(h, GameRules.server().fireSpellDamage, rules.fireSpellDamage);
      near(h, GameRules.server().rageCostPerTick, rules.rageCostPerTick);
      h.assertTrue(buffer.readableBytes() == 0, "Trailing config bytes");
    } finally {
      buffer.release();
    }
    h.succeed();
  }

  @GameTest
  public void spellVisualsHaveSparseShortLivedBudgets(GameTestHelper h) {
    int[] counts = new int[3];
    int[] greens = new int[2];
    int[] spores = new int[2];
    var frames = new java.util.HashSet<Integer>();
    for (var spell : SpellId.values()) {
      for (int age = 0; age < 20; age++) {
        final int frame = age;
        SpellVisuals.emit(
            spell,
            Vec3.ZERO,
            new Vec3(0, 1, 0),
            age,
            1,
            new double[SpellVisuals.FROST_SPIKES],
            (type, point, lifetime, anchored) -> {
              counts[spell.ordinal()]++;
              if (type == net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR)
                spores[lifetime == SpellVisuals.NATURAL_LIFETIME ? 0 : 1]++;
              h.assertTrue(
                  anchored
                      ? lifetime == 24
                      : lifetime == SpellVisuals.NATURAL_LIFETIME
                              && type
                                  == net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR
                          || lifetime >= 24 && lifetime <= 30,
                  "Particle should remain visible");
              if (spell == SpellId.NATURE
                  && type == net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER) greens[0]++;
              if (spell == SpellId.NATURE
                  && type == net.minecraft.core.particles.ParticleTypes.COMPOSTER) greens[1]++;
              h.assertTrue(
                  Double.isFinite(point.x) && Double.isFinite(point.y) && Double.isFinite(point.z),
                  "Invalid vertical geometry");
              if (spell == SpellId.FIRE && point.horizontalDistance() > .4) frames.add(frame);
            });
      }
    }
    near(h, 416, counts[SpellId.FIRE.ordinal()]);
    near(h, 460, counts[SpellId.FROSTY.ordinal()]);
    near(h, 326, counts[SpellId.NATURE.ordinal()]);
    near(h, 48, spores[0]);
    near(h, 48, spores[1]);
    h.assertTrue(greens[0] >= 150 && greens[1] >= 50, "Nature must include bright green particles");
    h.assertTrue(
        frames.equals(java.util.Set.of(0, 1, 2, 3, 4, 5, 6, 7)), "Circle must have eight passes");
    h.succeed();
  }

  @GameTest
  public void staleClonedBonusesAreRemoved(GameTestHelper h) {
    var oldPlayer = serverPlayer(h);
    var fresh = serverPlayer(h);
    var id = Identifier.fromNamespaceAndPath("yo_relics", "managed/unequipped/item");
    fresh
        .getAttribute(AttributeRegistry.FIRE_SPELL_DAMAGE)
        .addTransientModifier(new AttributeModifier(id, 1, AttributeModifier.Operation.ADD_VALUE));
    fresh
        .getAttribute(Attributes.MAX_HEALTH)
        .addTransientModifier(new AttributeModifier(id, 4, AttributeModifier.Operation.ADD_VALUE));
    fresh.setHealth(24);
    EventsHandler.afterRespawn(oldPlayer, fresh, false);
    near(h, 20, fresh.getMaxHealth());
    near(h, 20, fresh.getHealth());
    near(h, 0, fresh.getAttributeValue(AttributeRegistry.FIRE_SPELL_DAMAGE));
    h.assertTrue(Spells.available(fresh).isEmpty(), "Unequipped spell survived clone");
    h.succeed();
  }

  @GameTest
  public void rebuildingBonusesPreservesValidHealth(GameTestHelper h) {
    var player = serverPlayer(h);
    equip(player, "hand/ring", ItemRegistry.EMERALD_RING.get());
    tick(player, ItemRegistry.EMERALD_RING.get());
    equip(player, "other/amulet", ItemRegistry.CELESTIAL_AEGIS.get());
    tick(player, ItemRegistry.CELESTIAL_AEGIS.get());
    float maximum = player.getMaxHealth();
    player.setHealth(maximum);
    ManagedRelicModifiers.rebuild(player);
    near(h, maximum, player.getMaxHealth());
    near(h, maximum, player.getHealth());
    h.succeed();
  }

  @GameTest
  public void acceptedDashPreservesVerticalMovement(GameTestHelper h) {
    var player = serverPlayer(h);
    equip(player, "other/amulet", ItemRegistry.DISTORTED_SHIELD.get());
    player.setDeltaMovement(0, .42, 0);
    h.assertTrue(
        AbilityActions.dash(player, 1, 1, 0) == ActionOutcome.ACCEPTED, "Valid dash rejected");
    near(h, .42, player.getDeltaMovement().y);
    h.assertTrue(
        AbilityActions.dash(player, 2, 1, 0) == ActionOutcome.COOLDOWN, "Dash cooldown bypassed");
    AbilityState.forget(player);
    h.succeed();
  }

  @GameTest
  public void invalidDashDoesNotConsumeCooldown(GameTestHelper h) {
    var player = serverPlayer(h);
    equip(player, "other/amulet", ItemRegistry.DISTORTED_SHIELD.get());
    h.assertTrue(
        AbilityActions.dash(player, 1, Float.NaN, 0) == ActionOutcome.INVALID_REQUEST,
        "NaN input accepted");
    near(h, 0, AbilityState.snapshot(player).dashRemaining());
    h.assertTrue(
        AbilityActions.dash(player, 2, 1, 0) == ActionOutcome.ACCEPTED,
        "Rejected input consumed cooldown");
    AbilityState.forget(player);
    h.succeed();
  }

  @GameTest
  public void dyingClearsCooldownsBeforeRespawn(GameTestHelper h) {
    var player = serverPlayer(h);
    equip(player, "hand/ring", ItemRegistry.CRIMSON_COVENANT_RING.get());
    equip(player, "other/amulet", ItemRegistry.DISTORTED_SHIELD.get());
    seedRage(player);
    AbilityState.tryRage(player);
    AbilityState.tryDash(player);
    AbilityState.trySpell(player, 100);
    player.setHealth(0);
    AbilityState.tick(player);
    var state = AbilityState.snapshot(player);
    near(h, 0, state.rage());
    near(h, 0, state.dashRemaining());
    near(h, 0, state.spellRemaining());
    h.assertFalse(state.usingRage(), "Dead player retained active rage");
    AbilityState.forget(player);
    h.succeed();
  }

  private static void checkFrozenSlotModifiers(GameTestHelper h, Item item, String sourceSlot) {
    var player = serverPlayer(h);
    var slot = TrinketsApi.getAttachment(player).getSlotAccess(sourceSlot, 0);
    var id = Identifier.fromNamespaceAndPath("trinkets", "slot_count/other/amulet");
    var registry = net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE;
    h.assertTrue(registry.containsKey(id), "Slot attribute was not registered at startup");
    int size = registry.size();
    int[] count = {0};
    for (int repeat = 0; repeat < 3; repeat++) {
      var stack = item.getDefaultInstance();
      eu.pb4.trinkets.api.callback.TrinketCallback.getCallback(stack)
          .forEachTrinketModifier(
              stack,
              slot,
              player,
              eu.pb4.trinkets.api.SlotAttributes.getIdentifier(slot),
              (attribute, modifier) -> {
                h.assertTrue(
                    attribute.unwrapKey().orElseThrow().identifier().equals(id),
                    "Wrong slot-count attribute");
                count[0]++;
              });
    }
    near(h, 3, count[0]);
    near(h, size, registry.size());
    h.succeed();
  }

  @GameTest
  public void ringTooltipModifiersAfterRegistryFreeze(GameTestHelper h) {
    checkFrozenSlotModifiers(h, ItemRegistry.CRIMSON_COVENANT_RING.get(), "hand/ring");
  }

  @GameTest
  public void beltTooltipModifiersAfterRegistryFreeze(GameTestHelper h) {
    checkFrozenSlotModifiers(h, ItemRegistry.REINFORCED_HUNTER_BELT.get(), "legs/belt");
  }

  @GameTest
  public void frostIciclesGrowFromTheGround(GameTestHelper h) {
    var origin = new Vec3(10, 4, 10);
    long seed = 123;
    double[] ground = new double[SpellVisuals.FROST_SPIKES];
    java.util.Arrays.fill(ground, 4.5);
    var base = SpellVisuals.frostSpikeBase(origin, seed, 0);
    var heights = new java.util.ArrayList<Double>();
    for (int age = 0; age < SpellVisuals.duration(SpellId.FROSTY); age++) {
      SpellVisuals.emit(
          SpellId.FROSTY,
          origin,
          new Vec3(0, 0, 1),
          age,
          seed,
          ground,
          (type, point, lifetime, anchored) -> {
            if (Math.abs(point.x - base.x) < .000001 && Math.abs(point.z - base.z) < .000001) {
              h.assertTrue(anchored && lifetime == 24, "Icicle must be anchored and persist");
              heights.add(point.y);
            }
          });
    }
    near(h, 6, heights.size());
    double previous = 4.5;
    for (double height : heights) {
      h.assertTrue(height > previous && height < 6.0, "Icicle must grow upwards");
      previous = height;
    }
    h.succeed();
  }

  @GameTest
  public void frostDoesNotDrawFloatingIciclesWithoutGround(GameTestHelper h) {
    double[] ground = new double[SpellVisuals.FROST_SPIKES];
    java.util.Arrays.fill(ground, Double.NaN);
    int[] count = {0};
    for (int age = 0; age < SpellVisuals.duration(SpellId.FROSTY); age++)
      SpellVisuals.emit(
          SpellId.FROSTY,
          Vec3.ZERO,
          new Vec3(0, 0, 1),
          age,
          1,
          ground,
          (type, point, lifetime, anchored) -> count[0]++);
    near(h, 418, count[0]);
    h.succeed();
  }

  @GameTest
  public void hitAurasUseTheSpellParticleAndStaySmall(GameTestHelper h) {
    var feet = new Vec3(20, 3, 20);
    for (var spell : SpellId.values()) {
      int[] count = {0};
      for (int age = 0; age < 10; age++)
        SpellVisuals.hit(
            spell,
            feet,
            .6f,
            1.8f,
            age,
            4,
            (type, point, lifetime, anchored) -> {
              count[0]++;
              h.assertTrue(type == SpellVisuals.particle(spell), "Wrong hit particle");
              h.assertTrue(
                  point.subtract(feet).horizontalDistance() < .5
                      && point.y > feet.y
                      && point.y < feet.y + 1.8,
                  "Aura escaped target bounds");
              near(h, 18, lifetime);
            });
      near(h, 16, count[0]);
    }
    // Sparse particles must sit outside large creatures too, rather than disappearing inside their
    // model.
    SpellVisuals.hit(
        SpellId.FIRE,
        feet,
        6,
        8,
        0,
        4,
        (type, point, lifetime, anchored) -> {
          h.assertTrue(
              point.subtract(feet).horizontalDistance() > 3, "Aura hidden inside a large target");
          h.assertTrue(
              point.y > feet.y && point.y < feet.y + 8, "Large target aura has wrong height");
        });
    h.succeed();
  }

  @GameTest
  public void spellHitCodecKeepsTargetAndFallback(GameTestHelper h) {
    var buffer = new FriendlyByteBuf(Unpooled.buffer());
    try {
      var expected =
          new SpellHitPayload(
              Identifier.withDefaultNamespace("overworld"),
              SpellId.FROSTY,
              42,
              new Vec3(1, 2, 3),
              .6f,
              1.8f,
              123L);
      SpellHitPayload.CODEC.encode(buffer, expected);
      h.assertTrue(
          expected.equals(SpellHitPayload.CODEC.decode(buffer)), "Hit payload changed in transit");
      near(h, 0, buffer.readableBytes());
    } finally {
      buffer.release();
    }
    h.succeed();
  }

  @GameTest
  public void spellDamageHandlesInvulnerableAndKilledTargets(GameTestHelper h) {
    var player = serverPlayer(h);
    var immune =
        h.spawn(
            net.minecraft.world.entity.EntityTypes.ZOMBIE,
            new net.minecraft.core.BlockPos(3, 2, 1));
    immune.setPermanentlyInvulnerable(true);
    var source =
        player
            .damageSources()
            .source(
                com.yori3o.yo_relics.common.server.damagesource.DamageTypes.YO_RELICS_FIRE_SPELL,
                player);
    float immuneHealth = immune.getHealth();
    h.assertFalse(
        com.yori3o.yo_relics.common.server.ServerDamage.spell(immune, source, 5, SpellId.FIRE),
        "Invulnerable hit accepted");
    near(h, immuneHealth, immune.getHealth());
    var target =
        h.spawn(
            net.minecraft.world.entity.EntityTypes.ZOMBIE,
            new net.minecraft.core.BlockPos(1, 2, 1));
    float before = target.getHealth();
    h.assertTrue(
        com.yori3o.yo_relics.common.server.ServerDamage.spell(target, source, 5, SpellId.FIRE),
        "Valid hit rejected");
    h.assertTrue(target.getHealth() < before, "No actual damage");
    var dying =
        h.spawn(
            net.minecraft.world.entity.EntityTypes.ZOMBIE,
            new net.minecraft.core.BlockPos(2, 2, 1));
    dying.setHealth(1);
    h.assertTrue(
        com.yori3o.yo_relics.common.server.ServerDamage.spell(dying, source, 10, SpellId.FIRE),
        "Killing hit rejected");
    h.assertFalse(dying.isAlive(), "Target survived killing hit");
    h.succeed();
  }
}
