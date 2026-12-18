package dev.hariporter.instantfishing.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.hariporter.instantfishing.InstantFishing;
import dev.hariporter.instantfishing.ScopedCast;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingRodItem.class)
abstract class FishingRodCastMixin{
    @WrapOperation(method="use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"),require=1,allow=1)
    private boolean instantfishing$nativeCast(Level level,Entity entity,Operation<Boolean> add,
            @Local(argsOnly=true) Player user,@Local(argsOnly=true) InteractionHand hand){
        if(level instanceof ServerLevel&&user instanceof ServerPlayer owner&&entity instanceof FishingHook hook
            &&hook.getPlayerOwner()==owner&&owner.fishing==hook&&InstantFishing.enabled()){
            var rod=owner.getItemInHand(hand);
            if(rod.is(Items.FISHING_ROD))((ScopedCast)hook).instantfishing$recordNativeCast(owner,hand,rod);
        }
        return add.call(level,entity);
    }
}
