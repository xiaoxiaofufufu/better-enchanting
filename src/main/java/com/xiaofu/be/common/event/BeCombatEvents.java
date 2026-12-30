package com.xiaofu.be.common.event;

import com.xiaofu.be.Be;
import com.xiaofu.be.common.enchantment.BeEnchantment;
import com.xiaofu.be.common.network.BeNetwork;
import com.xiaofu.be.common.network.RealDamageNumberMessage;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = Be.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BeCombatEvents {

    @SubscribeEvent
    static void onLivingDamage(LivingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        if (!BeEnchantment.hasRealDamage(player.getMainHandItem())) {
            return;
        }
        LivingEntity target = event.getEntity();
        boolean killed = target.getHealth() - event.getAmount() <= 0.0F;
        BeNetwork.Channel.send(PacketDistributor.TRACKING_ENTITY.with(() -> target), new RealDamageNumberMessage(target.getId(), event.getAmount(), killed));
    }

}
