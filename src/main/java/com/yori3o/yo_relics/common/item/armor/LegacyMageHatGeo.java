//? if <26.1 {
/*package com.yori3o.yo_relics.common.item.armor;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.model.GeoModel;
public final class LegacyMageHatGeo extends ArmorItem implements GeoItem {
 private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
 public LegacyMageHatGeo(Item.Properties properties) { super(com.yori3o.yo_relics.impl.LegacyMageHat.MATERIAL, ArmorItem.Type.HELMET, properties); }
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
 @Override public void createGeoRenderer(java.util.function.Consumer<GeoRenderProvider> out) {
  out.accept(new GeoRenderProvider() {
   private GeoArmorRenderer<LegacyMageHatGeo> renderer;
   @Override public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(T entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<T> original) {
    if (renderer == null) renderer = new GeoArmorRenderer<>(new GeoModel<LegacyMageHatGeo>() {
     @Override public Identifier getModelResource(LegacyMageHatGeo item) { return Identifier.fromNamespaceAndPath("yo_relics", "geo/armor/mage_hat.geo.json"); }
     @Override public Identifier getTextureResource(LegacyMageHatGeo item) { return Identifier.fromNamespaceAndPath("yo_relics", "textures/armor/mage_hat.png"); }
     @Override public Identifier getAnimationResource(LegacyMageHatGeo item) { return Identifier.fromNamespaceAndPath("yo_relics", "animations/mage_hat.animation.json"); }
    });
    renderer.prepForRender(entity, stack, slot, original);
    return renderer;
   }
  });
 }
}
*///? }
