package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;

public class MaceOptimizer extends Module {

    private boolean hasSmashed = false;

    public MaceOptimizer() {
        super("MaceOptimizer", "Auto Mace Smash on falling", 0, Category.COMBAT);
    }

    public void onUpdate() {
        if (mc.player == null || mc.world == null) return;

        // Reset the attack cooldown when you touch the floor
        if (mc.player.isOnGround()) {
            hasSmashed = false;
            return;
        }

        // You need to fall at least 2 blocks to trigger a heavy smash
        if (mc.player.fallDistance > 2.0F && !hasSmashed) {
            int maceSlot = findMace();
            if (maceSlot == -1) return;

            // Scan for targets within a safe 3.5 block melee range
            for (Entity target : mc.world.getEntities()) {
                if (target == mc.player || !(target instanceof LivingEntity)) continue;

                if (mc.player.distanceTo(target) <= 3.5F) {

                    // 1. Instantly Ghost Swap to the Mace on the server
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(maceSlot));

                    // 2. Automatically nuke the target
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);

                    // Lock it so it doesn't spam attack and get you kicked
                    hasSmashed = true;
                    break;
                }
            }
        }
    }

    private int findMace() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.MACE) {
                return i;
            }
        }
        return -1;
    }
}