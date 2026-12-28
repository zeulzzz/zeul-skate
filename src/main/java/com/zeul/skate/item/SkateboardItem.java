package com.zeul.skate.item;

import com.zeul.skate.entity.SkateboardEntity;
import com.zeul.skate.entity.SkateboardVariant;
import com.zeul.skate.registry.ModEntities;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class SkateboardItem extends Item {
    private final SkateboardVariant variant;

    public SkateboardItem(SkateboardVariant variant, Settings settings) {
        super(settings);
        this.variant = variant;
    }

    public SkateboardVariant getVariant() {
        return variant;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (!world.isClient) {
            Vec3d pos = context.getHitPos();
            SkateboardEntity board = new SkateboardEntity(ModEntities.SKATEBOARD, world);
            board.setVariant(this.variant);
            board.refreshPositionAndAngles(pos.x, pos.y + 0.05, pos.z, context.getPlayerYaw(), 0.0F);
            world.spawnEntity(board);

            if (context.getPlayer() != null && !context.getPlayer().isCreative()) {
                context.getStack().decrement(1);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.zeul_skate." + variant.getId()).formatted(Formatting.GRAY));
        if (variant.isMotorized()) {
            tooltip.add(Text.translatable("tooltip.zeul_skate.motorized_hint").formatted(Formatting.AQUA));
        } else {
            tooltip.add(Text.translatable("tooltip.zeul_skate.controls_hint").formatted(Formatting.DARK_PURPLE));
        }
    }
}
