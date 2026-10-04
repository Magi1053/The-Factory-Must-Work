package com.tfmgtweaks.mixin;

import com.drmangotea.tfmg.content.machinery.vat.base.VatBlockEntity;
import com.drmangotea.tfmg.recipes.VatMachineRecipe;
import com.tfmgtweaks.vat.VatInputOnlyItemWrapper;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Restricts item insertion to the vat's input slots.
 * Prefers the most specific matching recipe and re-checks it every lazyTick.
 */
@Mixin(VatBlockEntity.class)
public abstract class VatBlockEntityCapabilityFixMixin {

    @Inject(method = "getNewItemCapability", at = @At("RETURN"), cancellable = true)
    private void tfmgtweaks$restrictItemInsertToInput(CallbackInfoReturnable<IItemHandlerModifiable> cir) {
        VatBlockEntity self = (VatBlockEntity) (Object) this;
        if (self.isController()) {
            cir.setReturnValue(new VatInputOnlyItemWrapper(self.inputInventory, self.outputInventory));
        }
    }

    @Inject(method = "lazyTick", at = @At("HEAD"))
    private void tfmgtweaks$reevaluateRecipeEveryLazyTick(CallbackInfo ci) {
        VatBlockEntity self = (VatBlockEntity) (Object) this;
        if (self.isController() && self.getLevel() != null && !self.getLevel().isClientSide) {
            self.recipe = self.getMatchingRecipe();
        }
    }

    @Redirect(method = "getMatchingRecipe", at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/foundation/recipe/RecipeFinder;get(Ljava/lang/Object;Lnet/minecraft/world/level/Level;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private List<RecipeHolder<? extends Recipe<?>>> tfmgtweaks$sortBySpecificity(
            Object cacheKey, net.minecraft.world.level.Level level, java.util.function.Predicate<RecipeHolder<? extends Recipe<?>>> conditions) {
        List<RecipeHolder<? extends Recipe<?>>> list = new ArrayList<>(
                com.simibubi.create.foundation.recipe.RecipeFinder.get(cacheKey, level, conditions));
        list.sort(Comparator.comparingInt(
                (RecipeHolder<? extends Recipe<?>> holder) -> ((VatMachineRecipe) holder.value()).getIngredients().size()
        ).reversed());
        return list;
    }
}
