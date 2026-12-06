package dev.xardas.nekorointegrations.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.neoforged.fml.loading.LoadingModList;

/**
 * Adds the mixins into other mods only when those mods are installed. Listing them in the JSON would make Mixin
 * look for the missing classes and write warnings into the log.
 */
public final class IntegrationsMixinPlugin implements IMixinConfigPlugin {
    private static boolean loaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    @Override
    public List<String> getMixins() {
        List<String> mixins = new ArrayList<>();
        if (loaded("cobblemon")) {
            mixins.add("PokemonFoodMixin");
        }
        // Dynamic Trees - Create does the same; with it installed, its version is used
        if (loaded("create") && loaded("dynamictrees") && !loaded("cdtc")) {
            mixins.add("CreateDynamicTreeMixin");
            mixins.add("CreateSawMixin");
            mixins.add("CreateSawContraptionMixin");
        }
        return mixins;
    }

    @Override public void onLoad(String mixinPackage) { }
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) { }
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) { }
}
