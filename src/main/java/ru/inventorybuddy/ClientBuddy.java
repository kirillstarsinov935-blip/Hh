package ru.inventorybuddy;

import java.util.Random;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.util.InputMappings;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = InventoryBuddy.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientBuddy {
 private static final Minecraft MC = Minecraft.getInstance();
 private static final Random RNG = new Random();
 private static final String[] MODES = {"Survival", "PvP", "BedWars"};
 private static final String[] IDLE = {"Я тут, если что.", "Проверь инвентарь.", "Не забывай смотреть по сторонам.", "Неплохой момент передохнуть.", "Я слежу за ситуацией."};
 private static int mode = 0;
 private static long nextIdle = 0L, lastWarning = 0L;
 private static KeyBinding modeKey, phraseKey;

 public static void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
  event.enqueueWork(() -> {
   modeKey = new KeyBinding("key.inventorybuddy.mode", KeyConflictContext.IN_GAME, InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.inventorybuddy");
   phraseKey = new KeyBinding("key.inventorybuddy.phrase", KeyConflictContext.IN_GAME, InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.inventorybuddy");
   ClientRegistry.registerKeyBinding(modeKey); ClientRegistry.registerKeyBinding(phraseKey); scheduleIdle();
  });
 }

 @SubscribeEvent public static void onOverlay(RenderGameOverlayEvent.Post event) {
  if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || MC.player == null || MC.world == null) return;
  int x = event.getWindow().getScaledWidth() - 112;
  MC.fontRenderer.drawStringWithShadow(event.getMatrixStack(), "● Buddy", x, 8, 0xFFFFFF);
  MC.fontRenderer.drawStringWithShadow(event.getMatrixStack(), "Mode: " + MODES[mode], x, 19, 0xAAAAAA);
 }

 @SubscribeEvent public static void onTick(TickEvent.ClientTickEvent event) {
  if (event.phase != TickEvent.Phase.END || MC.player == null || MC.world == null) return;
  if (modeKey != null) while (modeKey.isPressed()) { mode = (mode + 1) % MODES.length; say("Режим: " + MODES[mode]); }
  if (phraseKey != null) while (phraseKey.isPressed()) say(IDLE[RNG.nextInt(IDLE.length)]);
  long now = System.currentTimeMillis();
  if (now >= nextIdle) { say(IDLE[RNG.nextInt(IDLE.length)]); scheduleIdle(); }
  if (now - lastWarning > 9000L) { String warning = getWarning(); if (warning != null) { say(TextFormatting.YELLOW + warning); lastWarning = now; } }
 }
 private static void scheduleIdle() { nextIdle = System.currentTimeMillis() + (45 + RNG.nextInt(76)) * 1000L; }
 private static String getWarning() {
  if (MC.player.getHealth() <= 6.0F) return "Мало здоровья — отступи и восстановись.";
  if (MC.player.getFoodStats().getFoodLevel() <= 6) return "Голодно. Не забудь поесть.";
  for (ItemStack stack : MC.player.getArmorInventoryList()) if (!stack.isEmpty() && stack.isDamageable() && stack.getMaxDamage() - stack.getDamage() <= Math.max(1, stack.getMaxDamage() / 5)) return "Броня почти сломалась!";
  if (mode == 2) { int wool = 0; for (int i=0;i<MC.player.inventory.getSizeInventory();i++) { ItemStack s=MC.player.inventory.getStackInSlot(i); if (!s.isEmpty() && (s.getItem()==Items.WHITE_WOOL || s.getItem()==Items.BLACK_WOOL || s.getItem()==Items.RED_WOOL || s.getItem()==Items.BLUE_WOOL)) wool += s.getCount(); } if (wool <= 8) return "Шерсти мало — проверь запас блоков."; }
  if (mode != 0) for (net.minecraft.entity.player.PlayerEntity other : MC.world.getPlayers()) if (other != MC.player && MC.player.getDistance(other) < 8.0D) return "Рядом игрок! Будь осторожен.";
  return null;
 }
 @SubscribeEvent public static void onPlayerHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
  if (MC.player == null || event.getEntityLiving() != MC.player || event.getAmount() <= 0.0F) return;
  long now = System.currentTimeMillis();
  if (now - lastDamageNotice >= 2500L) {
   say(TextFormatting.RED + "Получил урон! Проверь здоровье и ситуацию вокруг.");
   lastDamageNotice = now;
  }
 }
 private static long lastDamageNotice = 0L;

 private static void say(String message) { if (MC.player != null) MC.player.sendMessage(new StringTextComponent("§8[§fBuddy§8] §r" + message), MC.player.getUniqueID()); }
}
