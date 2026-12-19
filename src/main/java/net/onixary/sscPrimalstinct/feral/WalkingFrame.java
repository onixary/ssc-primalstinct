package net.onixary.sscPrimalstinct.feral;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.RestrictArmorPower;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.player_form.ISubForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.util.Accessory.AccessoryUtils;
import net.onixary.sscPrimalstinct.inventory.InventoryLockManager;
import net.onixary.sscPrimalstinct.items.RegPrimalstinctItems;
import net.onixary.sscPrimalstinct.power.PowerPlanResolver;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class WalkingFrame {
    private WalkingFrame() {}
    // Transition detection only. The slot, not this set, grants the exemption.
    private static final Set<ServerPlayerEntity> wornLastTick = Collections.newSetFromMap(new WeakHashMap<>());

    public static boolean isFeral(PlayerEntity player) {
        var form = FormUtils.getPlayerForm(player);
        if (form.getBodyType() == PlayerFormBodyType.FERAL) return true;
        var state = RegFeralComponent.FERAL.get(player);
        return state.active() && form.getFormID().equals(state.source())
                && !(form instanceof ISubForm sub && sub.isSubForm());
    }

    public static boolean active(PlayerEntity player) {
        if (!isFeral(player)) return false;
        // SSC maps its cape item tag to Curios Back; both other backends call the slot Cape.
        String slot = "curios".equals(AccessoryUtils.nowAccessoryModID) ? "back" : "cape";
        var stacks = AccessoryUtils.getEntitySlot(player, null, "chest", slot);
        return stacks != null && stacks.stream().anyMatch(s -> s != null && s.isOf(RegPrimalstinctItems.BIPEDAL_WALKING_FRAME));
    }

    /** Apoli shares an instance across grants. An independent source must retain its veto. */
    public static boolean onlyFormSources(PlayerEntity player, Power power) {
        var sources = PowerHolderComponent.KEY.get(player).getSources(power.getType());
        var origin = FormUtils.getPlayerForm(player).getFormLayer().getRight();
        return !sources.isEmpty() && sources.stream().allMatch(id -> origin.equals(id) || isProgressionSource(id));
    }

    private static boolean isProgressionSource(Identifier id) {
        return id.equals(PowerPlanResolver.FORM_BASE_SOURCE) || (id.getNamespace().equals(PowerPlanResolver.FORM_BASE_SOURCE.getNamespace())
                && id.getPath().matches("level_[0-9]+"));
    }

    public static void onRemoved(ServerPlayerEntity player) {
        // Accessory callbacks may run before or after the backend replaces the stack.
        wornLastTick.add(player);
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerManager().getPlayerList().forEach(WalkingFrame::tick));
    }

    public static void tick(ServerPlayerEntity player) {
        if (active(player)) {
            if (wornLastTick.add(player)) InventoryLockManager.updateRule(player);
        } else if (wornLastTick.remove(player)) {
            InventoryLockManager.updateRule(player);
            // Unconditional Apoli restrictions normally expel armor only when gained.
            // They stayed attached, so revalidate the actual equipment against the current form.
            var restrictions = PowerHolderComponent.getPowers(player, RestrictArmorPower.class);
            for (var slot : EquipmentSlot.values()) {
                if (slot.getType() != EquipmentSlot.Type.ARMOR) continue;
                var stack = player.getEquippedStack(slot);
                if (!stack.isEmpty() && restrictions.stream().anyMatch(p -> !p.canEquip(stack, slot))) {
                    player.equipStack(slot, ItemStack.EMPTY);
                    player.dropItem(stack, false);
                }
            }
        }
    }
}
