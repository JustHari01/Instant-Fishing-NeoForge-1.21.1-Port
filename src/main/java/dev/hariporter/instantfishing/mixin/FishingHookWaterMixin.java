package dev.hariporter.instantfishing.mixin;

import dev.hariporter.instantfishing.InstantFishing;
import dev.hariporter.instantfishing.ScopedCast;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
abstract class FishingHookWaterMixin implements ScopedCast{
    @Shadow private int nibble;
    @Shadow private boolean openWater;
    @Shadow private int outOfWaterTime;
    @Shadow private Entity hookedIn;
    @Shadow private boolean calculateOpenWater(BlockPos pos){throw new AssertionError();}
    @Unique private UUID instantfishing$owner;
    @Unique private InteractionHand instantfishing$hand;
    @Unique private ItemStack instantfishing$rod;
    @Unique private boolean instantfishing$decided;

    @Override public void instantfishing$recordNativeCast(ServerPlayer caster,InteractionHand hand,ItemStack rod){
        if(instantfishing$owner==null&&hand!=null&&rod.is(Items.FISHING_ROD)&&!rod.isEmpty()){
            instantfishing$owner=caster.getUUID();instantfishing$hand=hand;instantfishing$rod=rod;
        }
    }

    @Inject(method="tick()V",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/projectile/FishingHook;catchingFish(Lnet/minecraft/core/BlockPos;)V"),
        cancellable=true,require=1,allow=1)
    private void instantfishing$onlyFirstMatchedNativeWetReel(CallbackInfo ci){
        FishingHook self=(FishingHook)(Object)this;
        if(instantfishing$decided||instantfishing$owner==null||!(self.level() instanceof ServerLevel l))return;
        instantfishing$decided=true;
        if(!InstantFishing.enabled()||self.isRemoved()||self.onGround()||hookedIn!=null
            ||!(self.getPlayerOwner() instanceof ServerPlayer owner)||owner.level()!=l||!owner.isAlive()||owner.isSpectator()
            ||!owner.getUUID().equals(instantfishing$owner)||owner.fishing!=self||self.distanceToSqr(owner)>1024)return;
        var pos=self.blockPosition();
        if(!l.hasChunkAt(pos)||!l.getWorldBorder().isWithinBounds(pos)||!l.getFluidState(pos).is(FluidTags.WATER))return;
        var via=instantfishing$hand;var rod=owner.getItemInHand(via);
        if(rod!=instantfishing$rod||rod.isEmpty()||!rod.is(Items.FISHING_ROD))return;
        // The normal hook only evaluates treasure geometry after a waiting interval.
        // Evaluate the same native predicate before advancing the permitted bite.
        openWater=outOfWaterTime<10&&l.hasChunksAt(pos.offset(-2,-1,-2),pos.offset(2,2,2))&&calculateOpenWater(pos);
        nibble=Math.max(1,nibble);
        // This REELS the still indexed exact bobber, never casts or manually edits inventory.
        // Vanilla owns loot, event veto, XP, actual hand damage/break and bobber removal.
        Items.FISHING_ROD.use(l,owner,via);
        ci.cancel();
    }
}
