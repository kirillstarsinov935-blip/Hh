package ru.inventorybuddy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
@Mod(InventoryBuddy.MOD_ID)
public class InventoryBuddy {
 public static final String MOD_ID = "inventorybuddy";
 public InventoryBuddy() {
  FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientBuddy::onClientSetup);
 }
}
