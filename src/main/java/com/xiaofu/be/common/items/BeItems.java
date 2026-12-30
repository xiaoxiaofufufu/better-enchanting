package com.xiaofu.be.common.items;

import com.xiaofu.be.Be;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

public class BeItems {

    public static DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Be.MODID);


    public static void registerItems(IEventBus bus){
        ITEMS.register(bus);
    }




}
