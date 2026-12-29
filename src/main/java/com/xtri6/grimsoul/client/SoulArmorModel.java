package com.xtri6.grimsoul.client;

import com.xtri6.grimsoul.client.model.ModelIds;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** One piece of the Soul Steel armor in 3D. The coat of the chestplate swings with the wearer's legs. */
public class SoulArmorModel extends HumanoidModel<LivingEntity> {
   private static final Map<EquipmentSlot, SoulArmorModel> MODELS = new EnumMap<>(EquipmentSlot.class);
   private static EntityModelSet source;
   private final ModelPart coatBack;
   private final ModelPart coatFront;

   private SoulArmorModel(ModelPart root, boolean hasCoat) {
      super(root);
      this.coatBack = hasCoat ? this.body.getChild("coat_back") : null;
      this.coatFront = hasCoat ? this.body.getChild("coat_front") : null;
   }

   /** The model for an armor slot. It is built again after a resource reload. */
   public static SoulArmorModel get(EquipmentSlot slot) {
      EntityModelSet models = Minecraft.getInstance().getEntityModels();
      if (source != models || MODELS.isEmpty()) {
         source = models;
         MODELS.put(EquipmentSlot.HEAD, new SoulArmorModel(models.bakeLayer(ModelIds.SOUL_HELMET), false));
         MODELS.put(EquipmentSlot.CHEST, new SoulArmorModel(models.bakeLayer(ModelIds.SOUL_CHESTPLATE), true));
         MODELS.put(EquipmentSlot.LEGS, new SoulArmorModel(models.bakeLayer(ModelIds.SOUL_LEGGINGS), false));
         MODELS.put(EquipmentSlot.FEET, new SoulArmorModel(models.bakeLayer(ModelIds.SOUL_BOOTS), false));
      }

      return MODELS.get(slot);
   }

   /** Lets the coat hang straight down and get pushed by whichever leg moves into it. */
   public void hang(HumanoidModel<?> wearer, LivingEntity entity) {
      if (this.coatBack != null) {
         float sway = 0.04F * Mth.sin(AnimClock.time(0.0F) * 0.07F + entity.getId());
         float lean = wearer.body.xRot;
         float back = Math.max(0.0F, Math.max(wearer.rightLeg.xRot, wearer.leftLeg.xRot));
         float front = Math.min(0.0F, Math.min(wearer.rightLeg.xRot, wearer.leftLeg.xRot));
         this.coatBack.xRot = Math.min(1.5F, back * 0.95F + 0.1F + sway - lean * 0.6F);
         this.coatFront.xRot = Math.max(-1.6F, front * 0.95F - 0.06F + sway - lean);
      }
   }
}
