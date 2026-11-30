package dev.xardas.nekorointegrations.jade;

import java.util.ArrayList;
import java.util.List;

import com.ldtteam.domumornamentum.block.IMateriallyTexturedBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.config.IPluginConfig;

/** Domum Ornamentum blocks (also MineColonies' and Structurize's): the materials they are made of. */
final class DomumJade implements IBlockComponentProvider {
    private static final DomumJade INSTANCE = new DomumJade();
    private static final ResourceLocation UID = NekoroJadePlugin.id("domum_materials");

    private DomumJade() { }

    static void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(INSTANCE, Block.class);
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlock() instanceof IMateriallyTexturedBlock)) return;
        // the materials are in the picked item's own tooltip lines
        ItemStack stack = accessor.getPickedResult();
        if (stack.isEmpty()) return;
        List<Component> lines = new ArrayList<>();
        stack.getItem().appendHoverText(stack, Item.TooltipContext.of(accessor.getLevel()), lines, TooltipFlag.Default.NORMAL);
        for (Component line : lines) {
            if (line.getContents() instanceof TranslatableContents t && t.getKey().equals("domum_ornamentum.origin.tooltip")) continue;
            if (line.getContents() instanceof PlainTextContents text && text.text().isEmpty() && line.getSiblings().isEmpty()) continue;
            tooltip.add(line);
        }
    }
}
