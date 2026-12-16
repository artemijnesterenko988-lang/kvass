package gg.kvas.client;
import com.kvas.gui.KvasClickGuiScreen;
import com.kvas.gui.KvasModuleAdapter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
public final class KvasClient implements ClientModInitializer {
 private static KeyBinding openGuiKey;
 @Override public void onInitializeClient(){
  KvasModules.initialize();KvasConfig.load();
  openGuiKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.kvas.clickgui",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,"category.kvas.general"));
  ClientTickEvents.END_CLIENT_TICK.register(client->{while(openGuiKey.wasPressed()){if(client.currentScreen instanceof KvasClickGuiScreen)client.setScreen(null);else if(client.currentScreen==null)client.setScreen(new KvasClickGuiScreen(KvasModuleAdapter.all(),KvasModuleAdapter.categories()));}});
  ClientCommandRegistrationCallback.EVENT.register((dispatcher,registryAccess)->dispatcher.register(ClientCommandManager.literal("kvas").executes(context->{context.getSource().getClient().setScreen(new KvasClickGuiScreen(KvasModuleAdapter.all(),KvasModuleAdapter.categories()));return 1;})));
  ClientLifecycleEvents.CLIENT_STOPPING.register(client->KvasConfig.save());
 }
}