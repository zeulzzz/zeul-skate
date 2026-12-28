package com.zeul.skate.registry;

import com.zeul.skate.ZeulSkateMod;
import com.zeul.skate.entity.SkateboardEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModEntities {
    public static final EntityType<SkateboardEntity> SKATEBOARD = Registry.register(
            Registries.ENTITY_TYPE,
            ZeulSkateMod.id("skateboard"),
            EntityType.Builder.create(SkateboardEntity::new, SpawnGroup.MISC)
                    .dimensions(0.85F, 0.25F)
                    .maxTrackingRange(8)
                    .build()
    );

    public static void register() {
        // Registros estáticos inicializados al cargar la clase
    }
}
