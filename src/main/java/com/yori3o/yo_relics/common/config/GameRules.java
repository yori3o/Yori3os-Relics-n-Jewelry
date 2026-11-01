package com.yori3o.yo_relics.common.config;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;

/** Disk/editable settings and authoritative/client runtime rules never share a mutable object. */
public final class GameRules {
  private static volatile Snapshot server = Snapshot.of(new CommonConfig(), new ServerConfig());
  private static volatile Snapshot client = server;

  private GameRules() {}

  public static Snapshot server() {
    return server;
  }

  public static Snapshot client() {
    return client;
  }

  public static Snapshot forLevel(Level level) {
    return level.isClientSide() ? client : server;
  }

  /** Called once at server startup, or on the integrated server thread after the host saves. */
  public static void updateFromConfig() {
    server = Snapshot.of(CommonConfig.HANDLER.instance(), ServerConfig.HANDLER.instance());
  }

  public static void acceptServerRules(Snapshot rules) {
    client = rules;
  }

  public static void resetClient() {
    client = Snapshot.of(CommonConfig.HANDLER.instance(), ServerConfig.HANDLER.instance());
  }

  public static final class Snapshot {
    public final float amethystRingOxygenBonus;
    public final float diamondRingDamageBonus;
    public final float emeraldRingHealthBonus;
    public final float netheriteRingArmorBonus;
    public final float quartzRingBlockBreakSpeedBonus;
    public final float goldenAgletSpeedBonus;
    public final int amethystAgletSafeFallDistanceBonus;
    public final float distortedShieldArmorBonus;
    public final float frostyShieldArmorBonus;
    public final float frostyShieldKnockbackResistanceBonus;
    public final float frostyShieldSpeedBonus;
    public final float netheriteShieldArmorBonus;
    public final float netheriteShieldKnockbackResistanceBonus;
    public final float celestialAegisKnockbackResistanceBonus;
    public final float celestialAegisArmorBonus;
    public final float celestialAegisHealthBonus;
    public final int dashDistortedShieldCooldown;
    public final int dashCelestialAegisCooldown;
    public final float fallenArcherQuiverDamageBonus;
    public final float fallenArcherQuiverStealthBonus;
    public final float fallenArcherQuiverSaveArrowChance;
    public final float sunAmuletSpellDamageBonus;
    public final float hunterBeltArmorBonus;
    public final int hunterBeltLootingChanceBonus;
    public final float reinforcedHunterBeltArmorBonus;
    public final int reinforcedHunterBeltLootingChanceBonus;
    public final int reinforcedHunterBeltAmuletSlotBonus;
    public final int voidAmuletCooldown;
    public final int voidAmuletHealthReduction;
    public final float ancientWisdomSpellCooldown;
    public final int fireSpellCooldown;
    public final int fireSpellXpCost;
    public final int fireSpellDamage;
    public final int frostySpellCooldown;
    public final int frostySpellXpCost;
    public final int frostySpellDamage;
    public final int natureSpellCooldown;
    public final int natureSpellXpCost;
    public final int natureSpellDamage;
    public final float crimsonCovenantRingDamageMultiplier;
    public final int crimsonCovenantRingHealthReduction;
    public final int rageMaximum;
    public final float rageActivationFraction;
    public final float rageCostPerTick;
    public final int rageSyncInterval;
    public final float rageSpeedBonus;
    public final float rageDamageBonus;
    public final float rageArmorBonus;
    public final float dashStrength;
    public final float aegisDashStrength;
    public final float dashExhaustion;

    private Snapshot(CommonConfig common, ServerConfig server) {
      amethystRingOxygenBonus =
          Float.isFinite(common.amethystRingOxygenBonus)
              ? Math.clamp(common.amethystRingOxygenBonus, 0, 10)
              : 0.6f;
      diamondRingDamageBonus =
          Float.isFinite(common.diamondRingDamageBonus)
              ? Math.clamp(common.diamondRingDamageBonus, 0, 10)
              : 1f;
      emeraldRingHealthBonus =
          Float.isFinite(common.emeraldRingHealthBonus)
              ? Math.clamp(common.emeraldRingHealthBonus, 0, 10)
              : 2f;
      netheriteRingArmorBonus =
          Float.isFinite(common.netheriteRingArmorBonus)
              ? Math.clamp(common.netheriteRingArmorBonus, 0, 10)
              : 3f;
      quartzRingBlockBreakSpeedBonus =
          Float.isFinite(common.quartzRingBlockBreakSpeedBonus)
              ? Math.clamp(common.quartzRingBlockBreakSpeedBonus, 0, 2)
              : 0.15f;
      goldenAgletSpeedBonus =
          Float.isFinite(common.goldenAgletSpeedBonus)
              ? Math.clamp(common.goldenAgletSpeedBonus, 0, 1)
              : 0.05f;
      amethystAgletSafeFallDistanceBonus =
          Math.clamp(common.amethystAgletSafeFallDistanceBonus, 0, 10);
      distortedShieldArmorBonus =
          Float.isFinite(common.distortedShieldArmorBonus)
              ? Math.clamp(common.distortedShieldArmorBonus, 0, 10)
              : 2f;
      frostyShieldArmorBonus =
          Float.isFinite(common.frostyShieldArmorBonus)
              ? Math.clamp(common.frostyShieldArmorBonus, 0, 10)
              : 7f;
      frostyShieldKnockbackResistanceBonus =
          Float.isFinite(common.frostyShieldKnockbackResistanceBonus)
              ? Math.clamp(common.frostyShieldKnockbackResistanceBonus, 0, 1)
              : 0.2f;
      frostyShieldSpeedBonus =
          Float.isFinite(common.frostyShieldSpeedBonus)
              ? Math.clamp(common.frostyShieldSpeedBonus, -1, 1)
              : -0.15f;
      netheriteShieldArmorBonus =
          Float.isFinite(common.netheriteShieldArmorBonus)
              ? Math.clamp(common.netheriteShieldArmorBonus, 0, 10)
              : 4f;
      netheriteShieldKnockbackResistanceBonus =
          Float.isFinite(common.netheriteShieldKnockbackResistanceBonus)
              ? Math.clamp(common.netheriteShieldKnockbackResistanceBonus, 0, 1f)
              : 1f;
      celestialAegisKnockbackResistanceBonus =
          Float.isFinite(common.celestialAegisKnockbackResistanceBonus)
              ? Math.clamp(common.celestialAegisKnockbackResistanceBonus, 0, 1)
              : 1f;
      celestialAegisArmorBonus =
          Float.isFinite(common.celestialAegisArmorBonus)
              ? Math.clamp(common.celestialAegisArmorBonus, 0, 10)
              : 8f;
      celestialAegisHealthBonus =
          Float.isFinite(common.celestialAegisHealthBonus)
              ? Math.clamp(common.celestialAegisHealthBonus, 0, 10)
              : 4f;
      dashDistortedShieldCooldown = Math.clamp(common.dashDistortedShieldCooldown, 0, 30);
      dashCelestialAegisCooldown = Math.clamp(common.dashCelestialAegisCooldown, 0, 30);
      fallenArcherQuiverDamageBonus =
          Float.isFinite(common.fallenArcherQuiverDamageBonus)
              ? Math.clamp(common.fallenArcherQuiverDamageBonus, 0, 1)
              : 0.1f;
      fallenArcherQuiverStealthBonus =
          Float.isFinite(common.fallenArcherQuiverStealthBonus)
              ? Math.clamp(common.fallenArcherQuiverStealthBonus, 0, 1)
              : 0.2f;
      fallenArcherQuiverSaveArrowChance =
          Float.isFinite(common.fallenArcherQuiverSaveArrowChance)
              ? Math.clamp(common.fallenArcherQuiverSaveArrowChance, 0, 1)
              : 0.3f;
      sunAmuletSpellDamageBonus =
          Float.isFinite(common.sunAmuletSpellDamageBonus)
              ? Math.clamp(common.sunAmuletSpellDamageBonus, -1, 1)
              : 0.05f;
      hunterBeltArmorBonus =
          Float.isFinite(common.hunterBeltArmorBonus)
              ? Math.clamp(common.hunterBeltArmorBonus, 0, 10)
              : 1f;
      hunterBeltLootingChanceBonus = Math.clamp(common.hunterBeltLootingChanceBonus, 0, 100);
      reinforcedHunterBeltArmorBonus =
          Float.isFinite(common.reinforcedHunterBeltArmorBonus)
              ? Math.clamp(common.reinforcedHunterBeltArmorBonus, 0, 10)
              : 2f;
      reinforcedHunterBeltLootingChanceBonus =
          Math.clamp(common.reinforcedHunterBeltLootingChanceBonus, 0, 100);
      reinforcedHunterBeltAmuletSlotBonus =
          Math.clamp(common.reinforcedHunterBeltAmuletSlotBonus, 0, 10);
      voidAmuletCooldown = Math.clamp(common.voidAmuletCooldown, 0, 400);
      voidAmuletHealthReduction = Math.clamp(common.voidAmuletHealthReduction, -10, 10);
      ancientWisdomSpellCooldown =
          Float.isFinite(common.ancientWisdomSpellCooldown)
              ? Math.clamp(common.ancientWisdomSpellCooldown, -1, 1)
              : -0.07f;
      fireSpellCooldown = Math.clamp(common.fireSpellCooldown, 0, 30);
      fireSpellXpCost = Math.clamp(common.fireSpellXpCost, 0, 40);
      fireSpellDamage = Math.clamp(common.fireSpellDamage, 0, 10);
      frostySpellCooldown = Math.clamp(common.frostySpellCooldown, 0, 30);
      frostySpellXpCost = Math.clamp(common.frostySpellXpCost, 0, 40);
      frostySpellDamage = Math.clamp(common.frostySpellDamage, 0, 10);
      natureSpellCooldown = Math.clamp(common.natureSpellCooldown, 0, 30);
      natureSpellXpCost = Math.clamp(common.natureSpellXpCost, 0, 40);
      natureSpellDamage = Math.clamp(common.natureSpellDamage, 0, 10);
      crimsonCovenantRingDamageMultiplier =
          Float.isFinite(common.crimsonCovenantRingDamageMultiplier)
              ? Math.clamp(common.crimsonCovenantRingDamageMultiplier, 0, 5)
              : 1.40f;
      crimsonCovenantRingHealthReduction =
          Math.clamp(common.crimsonCovenantRingHealthReduction, -10, 10);
      rageMaximum = Math.clamp(server.rageMaximum, 1, 100000);
      rageActivationFraction =
          Float.isFinite(server.rageActivationFraction)
              ? Math.clamp(server.rageActivationFraction, 0, 1)
              : 0.99f;
      rageCostPerTick =
          Float.isFinite(server.rageCostPerTick)
              ? Math.clamp(server.rageCostPerTick, 0.01f, 1000)
              : 4.5f;
      rageSyncInterval = Math.clamp(server.rageSyncInterval, 1, 100);
      rageSpeedBonus =
          Float.isFinite(server.rageSpeedBonus) ? Math.clamp(server.rageSpeedBonus, 0, 10) : 0.20f;
      rageDamageBonus =
          Float.isFinite(server.rageDamageBonus)
              ? Math.clamp(server.rageDamageBonus, 0, 10)
              : 0.50f;
      rageArmorBonus =
          Float.isFinite(server.rageArmorBonus) ? Math.clamp(server.rageArmorBonus, 0, 100) : 4f;
      dashStrength =
          Float.isFinite(server.dashStrength) ? Math.clamp(server.dashStrength, 0, 5) : 0.72f;
      aegisDashStrength =
          Float.isFinite(server.aegisDashStrength)
              ? Math.clamp(server.aegisDashStrength, 0, 5)
              : 0.9f;
      dashExhaustion =
          Float.isFinite(server.dashExhaustion) ? Math.clamp(server.dashExhaustion, 0, 10) : 0.66f;
    }

    public static Snapshot of(CommonConfig common, ServerConfig server) {
      return new Snapshot(common, server);
    }

    public void write(FriendlyByteBuf buf) {
      buf.writeFloat(amethystRingOxygenBonus);
      buf.writeFloat(diamondRingDamageBonus);
      buf.writeFloat(emeraldRingHealthBonus);
      buf.writeFloat(netheriteRingArmorBonus);
      buf.writeFloat(quartzRingBlockBreakSpeedBonus);
      buf.writeFloat(goldenAgletSpeedBonus);
      buf.writeInt(amethystAgletSafeFallDistanceBonus);
      buf.writeFloat(distortedShieldArmorBonus);
      buf.writeFloat(frostyShieldArmorBonus);
      buf.writeFloat(frostyShieldKnockbackResistanceBonus);
      buf.writeFloat(frostyShieldSpeedBonus);
      buf.writeFloat(netheriteShieldArmorBonus);
      buf.writeFloat(netheriteShieldKnockbackResistanceBonus);
      buf.writeFloat(celestialAegisKnockbackResistanceBonus);
      buf.writeFloat(celestialAegisArmorBonus);
      buf.writeFloat(celestialAegisHealthBonus);
      buf.writeInt(dashDistortedShieldCooldown);
      buf.writeInt(dashCelestialAegisCooldown);
      buf.writeFloat(fallenArcherQuiverDamageBonus);
      buf.writeFloat(fallenArcherQuiverStealthBonus);
      buf.writeFloat(fallenArcherQuiverSaveArrowChance);
      buf.writeFloat(sunAmuletSpellDamageBonus);
      buf.writeFloat(hunterBeltArmorBonus);
      buf.writeInt(hunterBeltLootingChanceBonus);
      buf.writeFloat(reinforcedHunterBeltArmorBonus);
      buf.writeInt(reinforcedHunterBeltLootingChanceBonus);
      buf.writeInt(reinforcedHunterBeltAmuletSlotBonus);
      buf.writeInt(voidAmuletCooldown);
      buf.writeInt(voidAmuletHealthReduction);
      buf.writeFloat(ancientWisdomSpellCooldown);
      buf.writeInt(fireSpellCooldown);
      buf.writeInt(fireSpellXpCost);
      buf.writeInt(fireSpellDamage);
      buf.writeInt(frostySpellCooldown);
      buf.writeInt(frostySpellXpCost);
      buf.writeInt(frostySpellDamage);
      buf.writeInt(natureSpellCooldown);
      buf.writeInt(natureSpellXpCost);
      buf.writeInt(natureSpellDamage);
      buf.writeFloat(crimsonCovenantRingDamageMultiplier);
      buf.writeInt(crimsonCovenantRingHealthReduction);
      buf.writeInt(rageMaximum);
      buf.writeFloat(rageActivationFraction);
      buf.writeFloat(rageCostPerTick);
      buf.writeInt(rageSyncInterval);
      buf.writeFloat(rageSpeedBonus);
      buf.writeFloat(rageDamageBonus);
      buf.writeFloat(rageArmorBonus);
      buf.writeFloat(dashStrength);
      buf.writeFloat(aegisDashStrength);
      buf.writeFloat(dashExhaustion);
    }

    public static Snapshot read(FriendlyByteBuf buf) {
      var common = new CommonConfig();
      var server = new ServerConfig();
      common.amethystRingOxygenBonus = buf.readFloat();
      common.diamondRingDamageBonus = buf.readFloat();
      common.emeraldRingHealthBonus = buf.readFloat();
      common.netheriteRingArmorBonus = buf.readFloat();
      common.quartzRingBlockBreakSpeedBonus = buf.readFloat();
      common.goldenAgletSpeedBonus = buf.readFloat();
      common.amethystAgletSafeFallDistanceBonus = buf.readInt();
      common.distortedShieldArmorBonus = buf.readFloat();
      common.frostyShieldArmorBonus = buf.readFloat();
      common.frostyShieldKnockbackResistanceBonus = buf.readFloat();
      common.frostyShieldSpeedBonus = buf.readFloat();
      common.netheriteShieldArmorBonus = buf.readFloat();
      common.netheriteShieldKnockbackResistanceBonus = buf.readFloat();
      common.celestialAegisKnockbackResistanceBonus = buf.readFloat();
      common.celestialAegisArmorBonus = buf.readFloat();
      common.celestialAegisHealthBonus = buf.readFloat();
      common.dashDistortedShieldCooldown = buf.readInt();
      common.dashCelestialAegisCooldown = buf.readInt();
      common.fallenArcherQuiverDamageBonus = buf.readFloat();
      common.fallenArcherQuiverStealthBonus = buf.readFloat();
      common.fallenArcherQuiverSaveArrowChance = buf.readFloat();
      common.sunAmuletSpellDamageBonus = buf.readFloat();
      common.hunterBeltArmorBonus = buf.readFloat();
      common.hunterBeltLootingChanceBonus = buf.readInt();
      common.reinforcedHunterBeltArmorBonus = buf.readFloat();
      common.reinforcedHunterBeltLootingChanceBonus = buf.readInt();
      common.reinforcedHunterBeltAmuletSlotBonus = buf.readInt();
      common.voidAmuletCooldown = buf.readInt();
      common.voidAmuletHealthReduction = buf.readInt();
      common.ancientWisdomSpellCooldown = buf.readFloat();
      common.fireSpellCooldown = buf.readInt();
      common.fireSpellXpCost = buf.readInt();
      common.fireSpellDamage = buf.readInt();
      common.frostySpellCooldown = buf.readInt();
      common.frostySpellXpCost = buf.readInt();
      common.frostySpellDamage = buf.readInt();
      common.natureSpellCooldown = buf.readInt();
      common.natureSpellXpCost = buf.readInt();
      common.natureSpellDamage = buf.readInt();
      common.crimsonCovenantRingDamageMultiplier = buf.readFloat();
      common.crimsonCovenantRingHealthReduction = buf.readInt();
      server.rageMaximum = buf.readInt();
      server.rageActivationFraction = buf.readFloat();
      server.rageCostPerTick = buf.readFloat();
      server.rageSyncInterval = buf.readInt();
      server.rageSpeedBonus = buf.readFloat();
      server.rageDamageBonus = buf.readFloat();
      server.rageArmorBonus = buf.readFloat();
      server.dashStrength = buf.readFloat();
      server.aegisDashStrength = buf.readFloat();
      server.dashExhaustion = buf.readFloat();
      return of(common, server);
    }
  }
}
