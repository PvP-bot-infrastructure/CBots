package ru.stepan1411.cbots.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.stepan1411.cbots.bot.CbotPlayer;

/**
 * Bots have a fake connection that never sends the "client loaded" packet, so vanilla treats
 * them as invulnerable forever. Pretend the client loaded for bots only, keeping all normal
 * player damage rules (creative bypass, gamerules, enchantment immunity, ...).
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Redirect(
            method = "isInvulnerableTo",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;hasClientLoaded()Z"
            )
    )
    private boolean cbots$hasClientLoaded(ServerGamePacketListenerImpl connection) {
        if ((Object) this instanceof CbotPlayer) {
            return true;
        }
        return connection.hasClientLoaded();
    }
}
