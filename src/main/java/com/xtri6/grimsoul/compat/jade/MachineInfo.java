package com.xtri6.grimsoul.compat.jade;

import com.xtri6.grimsoul.blockentity.EssenceSpawnerBlockEntity;
import com.xtri6.grimsoul.blockentity.ReaperBlockEntity;
import com.xtri6.grimsoul.blockentity.SimulationChamberBlockEntity;
import com.xtri6.grimsoul.blockentity.SoulForgeBlockEntity;
import com.xtri6.grimsoul.client.GuiStyle;
import com.xtri6.grimsoul.link.MachineLink;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

final class MachineInfo {
   private static final String ROOT = "grimsoul";
   static final MachineInfo.Server SERVER = new MachineInfo.Server();
   static final MachineInfo.Client CLIENT = new MachineInfo.Client();

   private MachineInfo() {
   }

   static ResourceLocation uid(String path) {
      return ResourceLocation.fromNamespaceAndPath("grimsoul", path);
   }

   static final class Client implements IBlockComponentProvider {
      public ResourceLocation getUid() {
         return MachineInfo.uid("machine_client");
      }

      public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
         if (accessor.getServerData().contains("grimsoul")) {
            CompoundTag info = accessor.getServerData().getCompound("grimsoul");
            if (info.contains("Enabled")) {
               tooltip.add(
                  Component.translatable(
                     "jade.grimsoul.power", new Object[]{Component.translatable(info.getBoolean("Enabled") ? "gui.grimsoul.on" : "gui.grimsoul.off")}
                  )
               );
            }

            if (info.contains("Xp")) {
               tooltip.add(Component.translatable("jade.grimsoul.xp", new Object[]{GuiStyle.compact(info.getInt("Xp"))}));
            }

            if (info.contains("Essence")) {
               tooltip.add(Component.translatable("jade.grimsoul.essence", GuiStyle.compact(info.getInt("Essence"))));
            }

            if (info.getBoolean("Linked")) {
               tooltip.add(Component.translatable("jade.grimsoul.linked").withStyle(ChatFormatting.AQUA));
            }

            if (info.contains("Mob")) {
               ResourceLocation key = ResourceLocation.parse(info.getString("Mob"));
               EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(key);
               tooltip.add(Component.translatable("jade.grimsoul.mob", new Object[]{type.getDescription().copy().withStyle(ChatFormatting.LIGHT_PURPLE)}));
            }

            if (info.contains("Energy")) {
               tooltip.add(
                  Component.translatable(
                     "jade.grimsoul.energy", new Object[]{GuiStyle.compact(info.getInt("Energy")), GuiStyle.compact(info.getInt("MaxEnergy"))}
                  )
               );
            }
         }
      }
   }

   static final class Server implements IServerDataProvider<BlockAccessor> {
      public ResourceLocation getUid() {
         return MachineInfo.uid("machine_server");
      }

      public void appendServerData(CompoundTag data, BlockAccessor accessor) {
         BlockEntity be = accessor.getBlockEntity();
         CompoundTag info = new CompoundTag();
         if (be instanceof ReaperBlockEntity reaper) {
            ContainerData d = reaper.getDataAccess();
            info.putBoolean("Enabled", d.get(18) != 0);
            int xp = d.get(11) & 65535 | (d.get(12) & 65535) << 16;
            info.putInt("Xp", xp);
            info.putInt("Essence", reaper.getEssence().getFluidAmount());
         } else if (be instanceof EssenceSpawnerBlockEntity spawner) {
            spawner.getCapturedMob().ifPresent(type -> info.putString("Mob", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()));
         } else if (be instanceof SimulationChamberBlockEntity chamber) {
            chamber.getCoreMob().ifPresent(type -> info.putString("Mob", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()));
         }

         if (be instanceof SoulForgeBlockEntity forge) {
            info.putInt("Essence", forge.getEssence().getFluidAmount());
         }

         if (be instanceof MachineLink.Holder machine) {
            info.putBoolean("Linked", machine.link().area(be.getLevel(), be.getBlockPos()) != null);
         }

         if (be != null && be.getLevel() != null) {
            IEnergyStorage energy = (IEnergyStorage)be.getLevel().getCapability(EnergyStorage.BLOCK, be.getBlockPos(), (Direction)null);
            if (energy != null) {
               info.putInt("Energy", energy.getEnergyStored());
               info.putInt("MaxEnergy", energy.getMaxEnergyStored());
            }
         }

         data.put("grimsoul", info);
      }
   }
}
