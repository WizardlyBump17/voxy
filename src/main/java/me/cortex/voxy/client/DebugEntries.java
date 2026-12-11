package me.cortex.voxy.client;

import me.cortex.voxy.client.core.IVoxyRenderSystemHolder;
import me.cortex.voxy.client.core.util.GPUTiming;
import me.cortex.voxy.commonImpl.VoxyCommon;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class DebugEntries {
    public static final ResourceKey<DebugScreenEntry> GPU_DEBUG = key(Identifier.fromNamespaceAndPath("voxy", "gpu_debug"));
    public static final ResourceKey<DebugScreenEntry> VERSION_DEBUG = key(Identifier.fromNamespaceAndPath("voxy", "version"));
    public static final ResourceKey<DebugScreenEntry> VOXY_DEBUG = key(Identifier.fromNamespaceAndPath("voxy", "debug"));

    private static ResourceKey<DebugScreenEntry> key(Identifier identifier) {
        return ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, identifier);
    }

    public static void registerEntries(WritableRegistry<DebugScreenEntry> registry) {
        Registry.register(registry, VERSION_DEBUG, new DebugScreenEntry() {
            @Override
            public void display(DebugScreenDisplayer lines, @Nullable Level level, @Nullable LevelChunk levelChunk, @Nullable LevelChunk levelChunk2) {
                if (!VoxyCommon.isAvailable()) {
                    lines.addPriorityLine(ChatFormatting.RED + "voxy-"+VoxyCommon.MOD_VERSION);//Voxy installed, not avalible
                    return;
                }
                var instance = VoxyCommon.getInstance();
                if (instance == null) {
                    lines.addPriorityLine(ChatFormatting.YELLOW + "voxy-" + VoxyCommon.MOD_VERSION);//Voxy avalible, no instance active
                    return;
                }
                //Voxy instance active
                lines.addPriorityLine((IVoxyRenderSystemHolder.getNullable()==null?ChatFormatting.DARK_GREEN:ChatFormatting.GREEN)+"voxy-"+VoxyCommon.MOD_VERSION);
            }
        });

        Registry.register(registry, VOXY_DEBUG, new VoxyDebugScreenEntry());

        Registry.register(registry, GPU_DEBUG, new DebugScreenEntry() {
            @Override
            public void display(DebugScreenDisplayer debugScreenDisplayer, @Nullable Level level, @Nullable LevelChunk levelChunk, @Nullable LevelChunk levelChunk2) {

            }
        });
    }

    private static boolean previousGpuDebugEnabled = false;
    public static void onRebuild(Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> allStatuses, List<ResourceKey<DebugScreenEntry>> enabled) {
        var entry = allStatuses.getOrDefault(GPU_DEBUG, DebugScreenEntryStatus.NEVER);
        if ((entry!=DebugScreenEntryStatus.NEVER)!=previousGpuDebugEnabled) {
            previousGpuDebugEnabled ^= true;

            GPUTiming.INSTANCE.setEnabled(previousGpuDebugEnabled);
            RenderStatistics.enabled = previousGpuDebugEnabled;
            var renderer = Minecraft.getInstance().levelExtractor;
            if (renderer!=null)renderer.allChanged();
        }
    }
}