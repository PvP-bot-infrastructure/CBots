package ru.stepan1411.cbots.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes {@link LivingEntity}'s per-tick equipment detection so the bot API can apply item
 * attribute modifiers immediately instead of waiting for the next tick.
 */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    @Invoker("detectEquipmentUpdates")
    void cbots$detectEquipmentUpdates();
}
