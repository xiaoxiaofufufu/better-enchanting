package com.xiaofu.be.common.network;

import com.xiaofu.be.Be;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class BeNetwork {

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel Channel = NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath(Be.MODID, "main"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
    private static int Id = 0;

    public static void register() {
        Channel.registerMessage(Id++, RealDamageNumberMessage.class, RealDamageNumberMessage::encode, RealDamageNumberMessage::decode, RealDamageNumberMessage::handle);
    }

}
