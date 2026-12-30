package com.xiaofu.be.common.enchantment;

import com.xiaofu.be.Be;
import com.xiaofu.be.common.enchantment.en.RealDamageEnchantment;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class BeEnchantment {


    public static DeferredRegister<Enchantment> BeEnchantments = DeferredRegister.create(Registries.ENCHANTMENT, Be.MODID);
    public static RegistryObject<Enchantment> RealDamageEnchantment = BeEnchantments.register("real_damage", () -> new RealDamageEnchantment());


    public static boolean hasRealDamage(ItemStack stack) {
        return stack.getItem() instanceof SwordItem && EnchantmentHelper.getItemEnchantmentLevel(RealDamageEnchantment.get(), stack) > 0;
    }

    public static void registerEnchantments(IEventBus bus) {
        BeEnchantments.register(bus);
    }

}
