package com.zeul.skate.registry;

import com.zeul.skate.ZeulSkateMod;
import com.zeul.skate.entity.SkateboardVariant;
import com.zeul.skate.item.SkateboardItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModItems {
    public static final Item SKATEBOARD_ZEUL = registerBoard(SkateboardVariant.ZEUL);
    public static final Item SKATEBOARD_HAWK_SKULL = registerBoard(SkateboardVariant.HAWK_SKULL);
    public static final Item SKATEBOARD_HAWK_FALCON = registerBoard(SkateboardVariant.HAWK_FALCON);
    public static final Item SKATEBOARD_HAWK_POWELL = registerBoard(SkateboardVariant.HAWK_POWELL);
    public static final Item SKATEBOARD_HAWK_PRO_GOLD = registerBoard(SkateboardVariant.HAWK_PRO_GOLD);
    public static final Item SKATEBOARD_MOTORIZED = registerBoard(SkateboardVariant.MOTORIZED);

    private static Item registerBoard(SkateboardVariant variant) {
        return Registry.register(
                Registries.ITEM,
                ZeulSkateMod.id("skateboard_" + variant.getId()),
                new SkateboardItem(variant, new Item.Settings().maxCount(1))
        );
    }

    public static Item getItemForVariant(SkateboardVariant variant) {
        return switch (variant) {
            case ZEUL -> SKATEBOARD_ZEUL;
            case HAWK_SKULL -> SKATEBOARD_HAWK_SKULL;
            case HAWK_FALCON -> SKATEBOARD_HAWK_FALCON;
            case HAWK_POWELL -> SKATEBOARD_HAWK_POWELL;
            case HAWK_PRO_GOLD -> SKATEBOARD_HAWK_PRO_GOLD;
            case MOTORIZED -> SKATEBOARD_MOTORIZED;
        };
    }

    public static void register() {
        // Registros estáticos inicializados al cargar la clase
    }
}
