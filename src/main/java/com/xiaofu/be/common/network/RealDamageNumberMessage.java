package com.xiaofu.be.common.network;

import com.xiaofu.be.client.render.RealDamageNumberManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RealDamageNumberMessage {

    private final int entityId;
    private final float damage;
    private final boolean killed;

    public RealDamageNumberMessage(int entityId, float damage, boolean killed) {
        this.entityId = entityId;
        this.damage = damage;
        this.killed = killed;
    }

    public static void encode(RealDamageNumberMessage message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId);
        buffer.writeFloat(message.damage);
        buffer.writeBoolean(message.killed);
    }

    public static RealDamageNumberMessage decode(FriendlyByteBuf buffer) {
        return new RealDamageNumberMessage(buffer.readVarInt(), buffer.readFloat(), buffer.readBoolean());
    }

    public static void handle(RealDamageNumberMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RealDamageNumberManager.add(message.entityId, message.damage, message.killed)));
        context.get().setPacketHandled(true);
    }

}
