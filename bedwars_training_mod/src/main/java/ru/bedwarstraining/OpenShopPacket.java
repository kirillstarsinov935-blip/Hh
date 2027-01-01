package ru.bedwarstraining;

import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class OpenShopPacket {
    public static void encode(OpenShopPacket packet, PacketBuffer buffer) {}
    public static OpenShopPacket decode(PacketBuffer buffer) { return new OpenShopPacket(); }

    public static void handle(OpenShopPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> Minecraft.getInstance().setScreen(new ShopScreen())));
        context.setPacketHandled(true);
    }
}