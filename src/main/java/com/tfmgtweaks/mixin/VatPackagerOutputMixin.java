package com.tfmgtweaks.mixin;

import com.drmangotea.tfmg.content.machinery.vat.base.VatBlockEntity;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.CapManipulationBehaviourBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Item Packagers advertise and package finished vat products, not recipe ingredients. */
@Mixin(value = CapManipulationBehaviourBase.class, remap = false)
public abstract class VatPackagerOutputMixin {
    @Inject(method = "getInventory", at = @At("RETURN"), cancellable = true)
    private void tfmgtweaks$useVatOutputInventory(CallbackInfoReturnable<Object> cir) {
        var behaviour = (CapManipulationBehaviourBase<?, ?>) (Object) this;
        if (cir.getReturnValue() == null
                || !(behaviour.blockEntity instanceof PackagerBlockEntity packager)
                || packager.getType() != AllBlockEntityTypes.PACKAGER.get()
                || behaviour != packager.targetInventory) {
            return;
        }
        var level = packager.getLevel();
        if (level != null && level.getBlockEntity(behaviour.getTarget().getConnectedPos()) instanceof VatBlockEntity vat) {
            VatBlockEntity controller = vat.getControllerBE();
            if (controller != null) {
                cir.setReturnValue(controller.outputInventory);
            }
        }
    }
}
