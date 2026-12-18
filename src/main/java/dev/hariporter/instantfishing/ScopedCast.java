package dev.hariporter.instantfishing;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Transient marker on the exact newly spawned native bobber; never serialized. */
public interface ScopedCast {
    void instantfishing$recordNativeCast(ServerPlayer caster,InteractionHand hand,ItemStack rod);
}
