package archives.tater.segfault.client;

import archives.tater.segfault.Segfault;
import archives.tater.segfault.client.render.debug.AllocationDebugRenderer;
import archives.tater.segfault.client.render.pip.GuiStructureRenderer;
import archives.tater.segfault.client.screen.ConstructorScreen;
import archives.tater.segfault.client.screen.DestructorScreen;
import archives.tater.segfault.client.screen.SingleSlotScreen;
import archives.tater.segfault.client.screen.StructDesignerScreen;
import archives.tater.segfault.registry.SegfaultModComponents;
import archives.tater.segfault.registry.SegfaultModDebug;
import archives.tater.segfault.registry.SegfaultModMenus;
import archives.tater.segfault.registry.SegfaultModNetworking;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.debug.v1.ClientDebugSubscriptionRegistry;
import net.fabricmc.fabric.api.client.debug.v1.renderer.DebugRendererRegistry;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugEntryNoop;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;

public class SegfaultClient implements ClientModInitializer {
	public static final ResourceKey<DebugScreenEntry> DEBUG_CHUNK_GRID = ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, Segfault.id("chunk_grid"));

	public static final SegfaultClientConfig CONFIG = SegfaultClientConfig.createToml(
			FabricLoader.getInstance().getConfigDir(),
			Segfault.MOD_ID,
			"client",
			SegfaultClientConfig.class
	);

	public static final KeyMapping keyDebugChunkGrid = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.segfault.debug.chunk_grid", 0, KeyMapping.Category.DEBUG));
	public static final Component DEBUG_CHUNK_GRID_ON = Component.translatable("debug.segfault.chunk_grid.on");
	public static final Component DEBUG_CHUNK_GRID_OFF = Component.translatable("debug.segfault.chunk_grid.off");

	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		ItemComponentTooltipProviderRegistry.addFirst(SegfaultModComponents.STORED_POINTER);
		ItemComponentTooltipProviderRegistry.addFirst(SegfaultModComponents.POINTER);
		ItemComponentTooltipProviderRegistry.addFirst(SegfaultModComponents.STRUCT_TEMPLATE);
		Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, DEBUG_CHUNK_GRID, new DebugEntryNoop());
		var menus = (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN;
		MenuScreens.register(menus, SegfaultModMenus.SINGLE_SLOT, SingleSlotScreen::new);
		MenuScreens.register(menus, SegfaultModMenus.CONSTRUCTOR, ConstructorScreen::new);
		MenuScreens.register(menus, SegfaultModMenus.DEREFERENCER, SingleSlotScreen::new);
		MenuScreens.register(menus, SegfaultModMenus.DESTRUCTOR, DestructorScreen::new);
		MenuScreens.register(menus, SegfaultModMenus.STRUCT_DESIGNER, StructDesignerScreen::new);
		PictureInPictureRendererRegistry.register(GuiStructureRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(SegfaultModNetworking.TELEPORT_SOUND, (_, context) -> {
			context.client().getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.PLAYER_TELEPORT, context.player().getRandom().nextFloat() * 0.4F + 0.8F, 1));
		});

		var renderAllocations = CONFIG.client.allocationDebugRenderer;
		ClientDebugSubscriptionRegistry.register(SegfaultModDebug.ALLOCATION, renderAllocations);
		DebugRendererRegistry.register(SegfaultModDebug.ALLOCATION, _ -> new AllocationDebugRenderer(), renderAllocations);
	}
}