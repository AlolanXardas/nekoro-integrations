package dev.xardas.nekorointegrations.jade;

import java.util.ArrayList;
import java.util.List;

import com.minecolonies.api.blocks.AbstractBlockBarrel;
import com.minecolonies.api.blocks.AbstractBlockHut;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.colony.IVisitorViewData;
import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.colony.buildings.IRSComponent;
import com.minecolonies.api.colony.buildings.views.IBuildingView;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.api.tileentities.AbstractTileEntityBarrel;
import com.minecolonies.api.tileentities.AbstractTileEntityColonyBuilding;
import com.minecolonies.core.blocks.BlockDecorationController;
import com.minecolonies.core.tileentities.TileEntityDecorationController;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;

/** MineColonies in Jade: huts and decoration controllers, the compost barrel, colonists and visitors. */
final class ColonyJade {
    private ColonyJade() { }

    static void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(Building.INSTANCE, AbstractTileEntityColonyBuilding.class);
        registration.registerBlockDataProvider(Building.INSTANCE, TileEntityDecorationController.class);
        registration.registerBlockDataProvider(Barrel.INSTANCE, AbstractTileEntityBarrel.class);
    }

    static void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(Building.INSTANCE, AbstractBlockHut.class);
        registration.registerBlockComponent(Building.INSTANCE, BlockDecorationController.class);
        registration.registerBlockComponent(Style.INSTANCE, AbstractBlockHut.class);
        registration.registerBlockComponent(Style.INSTANCE, BlockDecorationController.class);
        registration.registerBlockComponent(Workers.INSTANCE, AbstractBlockHut.class);
        registration.registerBlockComponent(Barrel.INSTANCE, AbstractBlockBarrel.class);
        registration.registerEntityComponent(Colonist.INSTANCE, AbstractEntityCitizen.class);
        registration.registerEntityComponent(Visitor.INSTANCE, AbstractEntityCitizen.class);
    }

    /** Building type and level ("Farm 3"; a custom name above it), or the blueprint of a decoration. Also sends the style. */
    static final class Building implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        static final Building INSTANCE = new Building();
        private static final ResourceLocation UID = NekoroJadePlugin.id("colony_building");

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        @Override
        public int getDefaultPriority() {
            return -3000;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof AbstractTileEntityColonyBuilding hut) {
                IBuilding building = hut.getBuilding();
                if (building == null || building instanceof IRSComponent) return;
                data.putString("nekoro_building_type", building.getBuildingType().getTranslationKey());
                data.putInt("nekoro_building_level", building.getBuildingLevel());
                data.putString("nekoro_building_name", building.getCustomName());
                data.putString("nekoro_style", building.getStructurePack());
            } else if (accessor.getBlockEntity() instanceof TileEntityDecorationController deco) {
                data.putString("nekoro_blueprint", deco.getBlueprintPath());
                data.putString("nekoro_style", deco.getPackName());
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains("nekoro_building_type")) {
                // Jade's title already names the hut ("Town Hall"), so only a custom name and the level are added
                String name = data.getString("nekoro_building_name");
                if (!name.isEmpty()) tooltip.add(Component.literal(name));
                tooltip.add(Component.translatable("nekorointegrations.jade.colony.level", data.getInt("nekoro_building_level")));
            } else if (data.contains("nekoro_blueprint")) {
                tooltip.add(Component.literal(data.getString("nekoro_blueprint")).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    /** The building style (structure pack). */
    static final class Style implements IBlockComponentProvider {
        static final Style INSTANCE = new Style();
        private static final ResourceLocation UID = NekoroJadePlugin.id("colony_style");

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        @Override
        public int getDefaultPriority() {
            return -2999;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            String style = accessor.getServerData().getString("nekoro_style");
            if (!style.isEmpty()) tooltip.add(Component.translatable("nekorointegrations.jade.colony.style",
                    Component.literal(style).withStyle(ChatFormatting.DARK_GREEN)));
        }
    }

    /** Colonists assigned to the hut, from the colony data the client already has ("Farmer: Anna Smith"). */
    static final class Workers implements IBlockComponentProvider {
        static final Workers INSTANCE = new Workers();
        private static final ResourceLocation UID = NekoroJadePlugin.id("colony_workers");

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (!(accessor.getBlockEntity() instanceof AbstractTileEntityColonyBuilding hut)) return;
            IBuildingView building = hut.getBuildingView();
            if (building == null || building.getColony() == null) return;
            for (int id : building.getAllAssignedCitizens()) {
                ICitizenDataView citizen = building.getColony().getCitizen(id);
                if (citizen == null) continue;
                MutableComponent line = Component.empty();
                if (!citizen.getJob().isEmpty()) line.append(Component.translatable(citizen.getJob())).append(": ");
                tooltip.add(line.append(Component.literal(citizen.getName()).withStyle(ChatFormatting.GRAY)));
            }
        }
    }

    /** Compost barrel: how full it is, how far composting got, or that it is ready. */
    static final class Barrel implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        static final Barrel INSTANCE = new Barrel();
        private static final ResourceLocation UID = NekoroJadePlugin.id("colony_barrel");
        /** Items that fill a barrel, and ticks of composting (MineColonies' own numbers). */
        private static final int FULL = 64;
        private static final int COMPOST_TICKS = 1200;

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof AbstractTileEntityBarrel barrel)) return;
            data.putBoolean("nekoro_barrel_done", barrel.isDone());
            data.putBoolean("nekoro_barrel_working", barrel.checkIfWorking());
            data.putInt("nekoro_barrel_items", barrel.getItems());
            data.putInt("nekoro_barrel_timer", barrel.getUpdateTag(accessor.getLevel().registryAccess()).getInt("timer"));
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (!data.contains("nekoro_barrel_items")) return;
            if (data.getBoolean("nekoro_barrel_done")) {
                tooltip.add(Component.translatable("nekorointegrations.jade.colony.barrel_ready").withStyle(ChatFormatting.GREEN));
            } else if (data.getBoolean("nekoro_barrel_working")) {
                int percent = Math.min(100, data.getInt("nekoro_barrel_timer") * 100 / COMPOST_TICKS);
                tooltip.add(Component.translatable("nekorointegrations.jade.colony.barrel_composting", percent + "%"));
            } else {
                int percent = Math.min(100, data.getInt("nekoro_barrel_items") * 100 / FULL);
                tooltip.add(Component.translatable("nekorointegrations.jade.colony.barrel_filled", percent + "%"));
            }
        }
    }

    /** A colonist's job, or visitor, child, unemployed; with ♂ or ♀. */
    static final class Colonist implements IEntityComponentProvider {
        static final Colonist INSTANCE = new Colonist();
        private static final ResourceLocation UID = NekoroJadePlugin.id("colony_colonist");

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        @Override
        public int getDefaultPriority() {
            return -2000;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof AbstractEntityCitizen citizen)) return;
            ICitizenDataView data = citizen.getCitizenDataView();
            if (data == null) return;
            Component job = !data.getJob().isEmpty() ? Component.translatable(data.getJob())
                    : Component.translatable("nekorointegrations.jade.colony." + (data instanceof IVisitorViewData ? "visitor"
                    : data.isChild() ? "child" : "unemployed"));
            tooltip.add(Component.literal(data.isFemale() ? "♀ " : "♂ ")
                    .withStyle(data.isFemale() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA).append(job.copy().withStyle(ChatFormatting.WHITE)));
        }
    }

    /** What a visitor in the tavern asks for to join the colony. */
    static final class Visitor implements IEntityComponentProvider {
        static final Visitor INSTANCE = new Visitor();
        private static final ResourceLocation UID = NekoroJadePlugin.id("colony_visitor_cost");

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof AbstractEntityCitizen citizen)
                    || !(citizen.getCitizenDataView() instanceof IVisitorViewData visitor)) return;
            IElementHelper helper = IElementHelper.get();
            List<IElement> line = new ArrayList<>();
            line.add(helper.text(Component.translatable("nekorointegrations.jade.colony.recruit_cost")));
            line.add(helper.spacer(4, 1));
            line.add(helper.smallItem(visitor.getRecruitCost()));
            tooltip.add(line);
        }
    }
}
