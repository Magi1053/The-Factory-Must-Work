package com.tfmgtweaks;

import com.drmangotea.tfmg.base.TFMGCreativeTabs;
import com.drmangotea.tfmg.registry.TFMGBlocks;
import com.mojang.logging.LogUtils;
import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.tfmgtweaks.advancement.TFMGTweaksTriggers;
import com.tfmgtweaks.config.TFMGTweaksConfig;
import com.tfmgtweaks.registry.TFMGTweaksBlockEntities;
import com.tfmgtweaks.registry.TFMGTweaksBlocks;
import com.tfmgtweaks.registry.TFMGTweaksFluids;
import com.tfmgtweaks.registry.TFMGTweaksItems;
import com.tfmgtweaks.vat.VatInputOnlyItemWrapper;
import com.tfmgtweaks.worldgen.TFMGTweaksFeatures;
import com.tfmgtweaks.worldgen.TFMGTweaksPlacementModifiers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;

@Mod(TFMGTweaks.MOD_ID)
public class TFMGTweaks {

    public static final String MOD_ID = "tfmgtweaks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TFMGTweaks(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Create: The Factory Must WORK initializing");

        TFMGTweaksSoundEvents.init();

        TFMGTweaksBlocks.BLOCKS.register(modEventBus);
        TFMGTweaksItems.ITEMS.register(modEventBus);
        TFMGTweaksBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        TFMGTweaksFeatures.FEATURES.register(modEventBus);
        TFMGTweaksPlacementModifiers.PLACEMENT_MODIFIERS.register(modEventBus);
        TFMGTweaksFluids.FLUID_TYPES.register(modEventBus);
        TFMGTweaksFluids.FLUIDS.register(modEventBus);
        TFMGTweaksFluids.BLOCKS.register(modEventBus);

        modEventBus.addListener(this::buildCreativeModeTabContents);
        modEventBus.addListener(this::onRegister);
        modEventBus.addListener(this::commonSetup);

        modContainer.registerConfig(ModConfig.Type.COMMON, TFMGTweaksConfig.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            UnpackingHandler handler = (level, pos, state, side, items, orderContext, simulate) -> {
                IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
                return inventory instanceof VatInputOnlyItemWrapper vat && vat.unpack(items, simulate);
            };
            UnpackingHandler.REGISTRY.register(TFMGBlocks.STEEL_CHEMICAL_VAT.get(), handler);
            UnpackingHandler.REGISTRY.register(TFMGBlocks.CAST_IRON_CHEMICAL_VAT.get(), handler);
            UnpackingHandler.REGISTRY.register(TFMGBlocks.FIREPROOF_CHEMICAL_VAT.get(), handler);
        });
    }

    private void onRegister(RegisterEvent event) {
        if (event.getRegistry() == BuiltInRegistries.TRIGGER_TYPES) {
            TFMGTweaksTriggers.register();
        }
    }

    private void buildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() != TFMGCreativeTabs.TFMG_MAIN.get()) {
            return;
        }
        event.accept(TFMGTweaksItems.OIL_ROCK.get());
        event.accept(TFMGTweaksItems.STEAM_BUCKET.get());
        event.accept(TFMGTweaksItems.BURNING_FUEL_BUCKET.get());
    }
}
