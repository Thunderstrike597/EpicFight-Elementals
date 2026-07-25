package net.kenji.epic_fight_elementals.client.render;

import com.google.gson.JsonElement;
import com.mojang.blaze3d.vertex.PoseStack;
import net.kenji.epic_fight_elementals.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;
import org.jline.utils.Log;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.client.renderer.patched.item.RenderItemBase;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.model.armature.HumanoidArmature;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import java.util.Objects;

public class ElementalTachiRender extends RenderItemBase {
    public ItemStack bladeStack;
    private static final OpenMatrix4f SHEATH_LOCAL_OFFSET = buildSheathOffset();

    public ElementalTachiRender(JsonElement jsonElement) {
        super(jsonElement);
        if (jsonElement.getAsJsonObject().has("sheathed_renderer")) {
            this.bladeStack = new ItemStack((ItemLike) Objects.requireNonNull((Item) ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(jsonElement.getAsJsonObject().get("sheathed_renderer").getAsString()))));
        }else {
            this.bladeStack = new ItemStack((ItemLike) ModItems.FIRE_TACHI.get());
        }

    }
    private static OpenMatrix4f buildSheathOffset() {
        OpenMatrix4f m = new OpenMatrix4f();
        m.rotateDeg(180F, new Vec3f(0, 1, 0));  // orient it to lay along the hip - tune axis/angle
        m.translate(0.75F, 0.475F, 0.6F);       // then push it out to the hip position - tune
        m.scale(0.9F, 0.9F, 0.9F);
        return m;
    }

    public OpenMatrix4f getSheathMatrix(Joint torsoJoint, OpenMatrix4f[] poses) {
        // Copy the template every call — never mutate the shared static instance,
        // and never touch transformHolder (that belongs to the hand-held weapon).
        OpenMatrix4f local = new OpenMatrix4f(SHEATH_LOCAL_OFFSET);
        return local.mulFront(poses[torsoJoint.getId()]);
    }

    @Override
    public void renderItemInHand(ItemStack stack, LivingEntityPatch<?> entitypatch, InteractionHand hand, OpenMatrix4f[] poses, MultiBufferSource buffer, PoseStack poseStack, int packedLight, float partialTicks) {
        super.renderItemInHand(stack, entitypatch, hand, poses, buffer, poseStack, packedLight, partialTicks);

        ItemStack sheathStack = new ItemStack(stack.getItem(), 1);
        sheathStack.getOrCreateTag().putString("sheath", "sheath");
        poseStack.pushPose();
        OpenMatrix4f matrix = getSheathMatrix(Armatures.BIPED.get().torso, poses);
        MathUtils.mulStack(poseStack, matrix);


        BakedModel model = itemRenderer.getModel(sheathStack, entitypatch.getOriginal().level(), entitypatch.getOriginal(), 0);
        BakedModel resolvedModel = model.getOverrides().resolve(
                model,
                sheathStack,
                (ClientLevel) entitypatch.getOriginal().level(),
                entitypatch.getOriginal(),
                0
        );

        if (resolvedModel == null) {
            return;
        }
        Minecraft.getInstance().getItemRenderer().render(
                sheathStack,  // pass the real stack — resolve() will run against this
                ItemDisplayContext.NONE,
                false,
                poseStack,
                buffer,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                resolvedModel
        );
        poseStack.popPose();
    }

    public OpenMatrix4f getCorrectionMatrixForHand(LivingEntityPatch<?> entitypatch, Joint joint, OpenMatrix4f[] poses) {
        Joint parentJoint = null;
        Armature armature = entitypatch.getArmature();
        parentJoint = joint;

        if (parentJoint == null) {
            parentJoint = entitypatch.getArmature().rootJoint;
        }



        return transformHolder.mulFront(poses[parentJoint.getId()]);
    }
}
