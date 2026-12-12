package ru.stepan1411.cbots.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.stepan1411.cbots.bot.CbotPlayer;

/**
 * Keeps bots out of entity-tracking recipient lists.
 * <p>
 * Vanilla makes every player in a chunk track every entity around it. Bots have no client, so
 * making 600 bots track each other is pure quadratic work (and was freezing the server tick).
 * Real players still track bots; bots simply never track anything.
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class ChunkMapTrackedEntityMixin {

    @Inject(method = "updatePlayer", at = @At("HEAD"), cancellable = true)
    private void cbots$skipBotTracking(ServerPlayer player, CallbackInfo callback) {
        if (player instanceof CbotPlayer) {
            callback.cancel();
        }
    }
}
