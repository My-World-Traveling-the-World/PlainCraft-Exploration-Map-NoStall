package local.plaincraft.explorationmapnostall.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapItem.class)
public abstract class MapItemMixin {
    @Inject(method = "renderBiomePreviewMap", at = @At("HEAD"), cancellable = true)
    private static void plaincraft$skipBiomePreview(
            ServerLevel level,
            ItemStack stack,
            CallbackInfo callbackInfo) {
        callbackInfo.cancel();
    }
}
