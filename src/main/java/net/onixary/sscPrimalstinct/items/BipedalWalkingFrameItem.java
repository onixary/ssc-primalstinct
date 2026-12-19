package net.onixary.sscPrimalstinct.items;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.items.accessory.AccessoryItem;
import net.onixary.shapeShifterCurseFabric.util.Accessory.AccessoryUtils;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import java.util.List;

public final class BipedalWalkingFrameItem extends AccessoryItem {
    public BipedalWalkingFrameItem() { super(new Settings().maxCount(1)); }

    @Override public boolean canEquip(ItemStack stack, LivingEntity owner, SlotData slot) {
        return owner instanceof PlayerEntity player && WalkingFrame.isFeral(player)
                && switch (slot.slot().toString()) {
                    case "trinket:chest/cape", "curios:back", "accessories:cape" -> true;
                    default -> false;
                };
    }

    @Override public void onUnequip(ItemStack stack, LivingEntity owner, SlotData slot) {
        if (owner instanceof ServerPlayerEntity player) WalkingFrame.onRemoved(player);
    }

    @Override public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
        String slotKey = switch (AccessoryUtils.nowAccessoryModID) {
            case "curios" -> "curios.identifier.back";
            case "accessories" -> "accessories.slot.cape";
            case "trinkets" -> "trinkets.slot.chest.cape";
            default -> null;
        };
        var tooltip = slotKey == null ? Text.translatable("tooltip.ssc-primalstinct.bipedal_walking_frame.no_slot")
                : Text.translatable("tooltip.ssc-primalstinct.bipedal_walking_frame", Text.translatable(slotKey));
        lines.add(tooltip.formatted(Formatting.GRAY));
    }
}
