import com.yori3o.yo_relics.common.util.*;

public final class RegressionTests {
  private static int checks;

  private static void equal(double expected, double actual) {
    checks++;
    if (expected != actual) throw new AssertionError(expected + " != " + actual);
  }

  public static void main(String[] args) {
    long base = 0;
    for (int level = 0; level <= 500; level++) {
      int next =
          level >= 30
              ? 112 + (level - 30) * 9
              : level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
      equal(base, XpUtil.getTotalXp(level, 0));
      equal(base + Math.round(.5 * next), XpUtil.getTotalXp(level, .5f));
      base += next;
    }
    equal(0, XpUtil.getTotalXp(-1, Float.NaN));
    equal(Integer.MAX_VALUE, XpUtil.getTotalXp(Integer.MAX_VALUE, 1));
    equal(-1, AbilityRules.healthChange(20, -1, 6));
    equal(-1, AbilityRules.healthChange(7, -10, 6));
    equal(0, AbilityRules.healthChange(4, -10, 6));
    equal(-.5, AbilityRules.healthChange(2.5, -2, 2));
    equal(2, AbilityRules.healthChange(20, 2, 6));
    equal(-.9, AbilityRules.directionalSpeed(.3, -.9));
    equal(.9, AbilityRules.directionalSpeed(-.3, .9));
    equal(-1.2, AbilityRules.directionalSpeed(-1.2, -.9));
    equal(-.3, AbilityRules.directionalSpeed(-.3, 0));
    equal(1200, AbilityRules.rageCharge(1200, 0, 0));
    equal(1, AbilityRules.rageCharge(0, 299, 899));
    equal(5, AbilityRules.rageCharge(5, 300, 900));
    equal(4, AbilityRules.rageCharge(5, 900, 900));
    equal(0, AbilityRules.rageCharge(0, 900, 1500));
    equal(9, AbilityRules.rageCharge(100, 1000, 2000, 10));
    equal(10, AbilityRules.rageCharge(10, 0, 0, 10));
    equal(0, AbilityRules.rageCharge(0, 1000, 2000, 10));
    equal(1, AbilityRules.validDashInput(1, 1) ? 1 : 0);
    equal(1, AbilityRules.validDashInput(-1, 0) ? 1 : 0);
    equal(0, AbilityRules.validDashInput(0, 0) ? 1 : 0);
    equal(0, AbilityRules.validDashInput(Float.NaN, 1) ? 1 : 0);
    equal(0, AbilityRules.validDashInput(1, Float.POSITIVE_INFINITY) ? 1 : 0);
    equal(0, AbilityRules.validDashInput(1.01f, 0) ? 1 : 0);
    var selection = new SelectionModel<String>();
    selection.open(java.util.List.of("fire", "frosty", "fire", "nature"), null);
    equal(1, selection.isOpen() ? 1 : 0);
    equal(3, selection.entries().size());
    equal(0, selection.index());
    selection.scroll(1);
    equal(2, selection.index());
    selection.scroll(-1);
    equal(0, selection.index());
    selection.scroll(-.5);
    equal(0, selection.index());
    selection.scroll(-.5);
    equal(1, selection.index());
    selection.scroll(Double.NaN);
    equal(1, selection.index());
    selection.scroll(Double.POSITIVE_INFINITY);
    equal(1, selection.index());
    selection.reconcile(java.util.List.of("nature", "frosty"));
    equal(1, selection.index());
    selection.reconcile(java.util.List.of("nature"));
    equal(0, selection.index());
    selection.reconcile(java.util.List.of());
    equal(0, selection.isOpen() ? 1 : 0);
    selection.open(java.util.List.of("fire", "frosty", "nature"), "nature");
    equal(2, selection.index());
    for (int i = 0; i < 1000; i++) {
      selection.scroll(-1);
      equal(i % 3, selection.index());
    }
    selection.close();
    equal(0, selection.scroll(1) ? 1 : 0);
    selection.open(java.util.List.of("fire"), "missing");
    selection.scroll(1);
    equal(0, selection.index());
    selection.scroll(-1000000);
    equal(0, selection.index());
    selection.reset();
    equal(0, selection.entries().size());
    equal(14, SpellLightRules.castLevel(7, false));
    equal(7, SpellLightRules.castLevel(7, true));
    equal(14, SpellLightRules.castLevel(23, false));
    equal(0, SpellLightRules.castLevel(-1, false));
    equal(0, SpellLightRules.castLevel(32, false));
    equal(0, SpellLightRules.hitLevel(20, false));
    equal(6, SpellLightRules.hitLevel(4, false));
    equal(3, SpellLightRules.hitLevel(4, true));
    equal(7, SpellLightRules.strength(14, .5f));
    equal(0, SpellLightRules.strength(14, 0));
    equal(0, SpellLightRules.strength(14, Float.NaN));
    for (int age = 0; age < 40; age++) {
      int fire = SpellLightRules.castLevel(age, false),
          frost = SpellLightRules.castLevel(age, true);
      equal(1, fire >= 0 && fire <= 14 && frost >= 0 && frost <= 7 ? 1 : 0);
      if (age > 0 && age < 8) equal(1, fire >= SpellLightRules.castLevel(age - 1, false) ? 1 : 0);
      if (age > 23) equal(1, fire <= SpellLightRules.castLevel(age - 1, false) ? 1 : 0);
    }
    equal(14, AbilityRules.scaleDamage(10, 1.4));
    equal(Float.MAX_VALUE, AbilityRules.scaleDamage(Float.MAX_VALUE, 1.4));
    equal(Float.MAX_VALUE, AbilityRules.scaleDamage(Float.MAX_VALUE, Double.MAX_VALUE));
    equal(Float.MAX_VALUE, AbilityRules.scaleDamage(Float.POSITIVE_INFINITY, 1.4));
    equal(0, AbilityRules.scaleDamage(Float.NaN, 1.4));
    equal(0, AbilityRules.scaleDamage(-1, 1.4));
    equal(0, AbilityRules.scaleDamage(Float.POSITIVE_INFINITY, 0));
    equal(10, AbilityRules.scaleDamage(10, Double.NaN));
    var ringSound = new EquipSoundState();
    equal(0, ringSound.update(false, true) ? 1 : 0);
    equal(1, ringSound.update(true, true) ? 1 : 0); // Actual first equip.
    equal(0, ringSound.update(true, true) ? 1 : 0); // Duplicate packet.
    equal(0, ringSound.update(false, false) ? 1 : 0); // Death does not remove a kept ring.
    equal(0, ringSound.update(true, false) ? 1 : 0);
    equal(0, ringSound.update(true, true) ? 1 : 0); // Respawn with the same ring.
    equal(0, ringSound.update(true, true) ? 1 : 0); // Portal/continued equipment.
    equal(0, ringSound.update(false, true) ? 1 : 0); // Genuine removal while alive.
    equal(1, ringSound.update(true, true) ? 1 : 0); // Re-equip still sounds.
    ringSound.reset(); // Disconnect starts a new equipment session.
    equal(0, ringSound.update(true, true) ? 1 : 0); // Already equipped on login.
    equal(0, ringSound.update(true, true) ? 1 : 0); // Restored equipment callback.
    var initiallyDead = new EquipSoundState();
    equal(0, initiallyDead.update(true, false) ? 1 : 0);
    equal(0, initiallyDead.update(true, true) ? 1 : 0);
    var beforePlayerSpawn = new EquipSoundState();
    equal(0, beforePlayerSpawn.update(true, false) ? 1 : 0);
    equal(0, beforePlayerSpawn.update(true, true) ? 1 : 0);
    System.out.println("Passed " + checks + " regression assertions");
  }
}
