package com.yori3o.yo_relics.common.item.type;

 
import com.yori3o.yo_relics.common.init.AttributeRegistry;
import com.yori3o.yo_relics.common.init.ItemRegistry;
import com.yori3o.yo_relics.common.YoRelicsClient;
import com.yori3o.yo_relics.common.client.CooldownHandler;
import com.yori3o.yo_relics.common.client.WidgetsHandler;
import com.yori3o.yo_relics.common.network.ClientSender;
import com.yori3o.yo_relics.common.util.XpUtil;

import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;

import eu.pb4.trinkets.api.callback.TrinketCallback;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketSlotAccess;

import java.util.function.BiConsumer;
import java.util.function.Consumer;



public class SpellbookItem extends Item implements TrinketCallback {


    private boolean spellKeyWasDown = false;

    private int damage;
    private int cooldown;
    private int xpCost;

    private Holder<Attribute> damageAttribute;
    private String type; // "fire", "frosty"...


    public SpellbookItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public boolean canEquip(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        TrinketAttachment component = TrinketsApi.getAttachment(entity);
        if (component == null) return true;

        for (Tuple<TrinketSlotAccess,ItemStack> a : component.getEquipped(stack.getItem())) {
            if (!a.getA().equals(slot)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
        return true;
    }

    @Override
    public void forEachTrinketModifier(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity, Identifier id,
                                       BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
            damageAttribute, 
            new AttributeModifier(id.withSuffix("yo_relics/damage_" + type + "_spellbook"), damage, Operation.ADD_VALUE)
        );
        consumer.accept(
            AttributeRegistry.SPELL_COOLDOWN, 
            new AttributeModifier(id.withSuffix("yo_relics/spell_cooldown_" + type + "_spellbook"), cooldown, Operation.ADD_VALUE)
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("item.yo_relics." + type + "_spellbook.desc", YoRelicsClient.SPELL.getTranslatedKeyMessage()).withColor(0xAAAAAA));
        consumer.accept(Component.translatable("tooltip.yo_relics.spell_xp_cost", xpCost).withColor(0x5555FF));
        consumer.accept(Component.empty());
    }

    @Override
    public void tick(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        Level world = entity.level();

        if (world.isClientSide()) {     
            boolean down = YoRelicsClient.SPELL.isDown();

            if (down && !spellKeyWasDown) {
                spellCast(world, (Player)entity, stack);
            }

            spellKeyWasDown = down;      
        }
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
	}

    public boolean spellCast(Level world, Player player, ItemStack stack) {
        long lastUse = CooldownHandler.spellLastUse;
        if (world.getGameTime() - lastUse >= CooldownHandler.spellLastCooldown) {
            
            boolean notNeededXp = player.isCreative() || ancientWisdomEquipped(player);

            if (notNeededXp || (XpUtil.getTotalXp(player.experienceLevel, player.experienceProgress) >= xpCost) ) {
                WidgetsHandler.setActiveSpellWidget(true);
                CooldownHandler.spellLastUse = world.getGameTime();
                CooldownHandler.spellLastCooldown = (int)(player.getAttributeValue(AttributeRegistry.SPELL_COOLDOWN) * 20);

                ClientSender.castSpell(type);

                return true;
            } else {
                player.sendOverlayMessage(
                    Component.translatable("message.yo_relics.not_enough_experience").withColor(0xFFBD1E1E)
                );
                return false;
            }
        }

        return false;
    }

    public static boolean ancientWisdomEquipped(Player player) {
        TrinketAttachment component = TrinketsApi.getAttachment(player);
        if (component != null) {
            return component.isEquipped(ItemRegistry.ANCIENT_WISDOM);
        }
        return false;
    }

    public void setAttributes(int damage, int cooldown, int xpCost, String type, Holder<Attribute> damageAttribute) {
        this.damage = damage;
        this.cooldown = cooldown;
        this.xpCost = xpCost;
        this.type = type;
        this.damageAttribute = damageAttribute;
    }

    public void updateAttributes() {}
}