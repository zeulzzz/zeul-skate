package com.zeul.skate.registry;

import com.zeul.skate.ZeulSkateMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public class ModItemGroups {
    public static final ItemGroup ZEUL_SKATE_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            ZeulSkateMod.id("zeul_skate_group"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemGroup.zeul_skate.main"))
                    .icon(() -> new ItemStack(ModItems.SKATEBOARD_ZEUL))
                    .entries((context, entries) -> {
                        entries.add(ModItems.SKATEBOARD_ZEUL);
                        entries.add(ModItems.SKATEBOARD_HAWK_SKULL);
                        entries.add(ModItems.SKATEBOARD_HAWK_FALCON);
                        entries.add(ModItems.SKATEBOARD_HAWK_POWELL);
                        entries.add(ModItems.SKATEBOARD_HAWK_PRO_GOLD);
                        entries.add(ModItems.SKATEBOARD_MOTORIZED);
                    })
                    .build()
    );

    public static void register() {
        // Registros estáticos inicializados al cargar la clase
    }
}
