import com.yori3o.yo_relics.common.accessory.AccessoryBehavior;
import com.yori3o.yo_relics.common.accessory.AccessorySlot;
import com.yori3o.yo_relics.common.accessory.DropRule;
import com.yori3o.yo_relics.impl.EquipmentPlatform;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.common.capability.ItemizedCurioCapability;

/** Exercise the actual production adapter through Curios 9.5.1's dispatch bridge. */
public final class CuriosDropRegression {
  public static void main(String[] args) throws Exception {
    Class<?> adapter = null;
    for (int i = 1; i <= 4; i++) {
      var candidate = Class.forName(EquipmentPlatform.class.getName() + "$" + i, false,
          EquipmentPlatform.class.getClassLoader());
      if (ICurioItem.class.isAssignableFrom(candidate)) { adapter = candidate; break; }
    }
    if (adapter == null) throw new AssertionError("Production Curios adapter not found");
    var constructor = adapter.getDeclaredConstructor(AccessoryBehavior.class);
    constructor.setAccessible(true);
    for (DropRule rule : DropRule.values()) {
      AccessoryBehavior behavior = new AccessoryBehavior() {
        @Override public DropRule getDropRule(ItemStack stack, AccessorySlot slot, LivingEntity entity) {
          return rule;
        }
      };
      ICurioItem callback = (ICurioItem) constructor.newInstance(behavior);
      ICurio wrapped = new ItemizedCurioCapability(callback, null);
      var slot = new SlotContext("ring", null, 0, false, false);
      var expected = rule == DropRule.KEEP ? ICurio.DropRule.ALWAYS_KEEP : ICurio.DropRule.DEFAULT;
      if (wrapped.getDropRule(slot, null, false) != expected
          || wrapped.getDropRule(slot, null, 0, false) != expected)
        throw new AssertionError("Curios bridge lost drop rule " + rule);
      System.out.println("PASS Curios bridge: " + rule + " -> " + expected + " (both overloads)");
    }
  }
}
