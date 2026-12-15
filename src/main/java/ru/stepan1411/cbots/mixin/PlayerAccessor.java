package ru.stepan1411.cbots.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Allows replacing a player's immutable {@link GameProfile} when a skin arrives after the bot
 * has already spawned.
 */
@Mixin(Player.class)
public interface PlayerAccessor {

    @Mutable
    @Accessor("gameProfile")
    void cbots$setGameProfile(GameProfile profile);
}
