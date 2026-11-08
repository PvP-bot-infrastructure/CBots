package ru.stepan1411.cbots.api;

import java.util.Collection;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import ru.stepan1411.cbots.bot.BotManager;
import ru.stepan1411.cbots.bot.CbotPlayer;
import ru.stepan1411.cbots.bot.CbotPlayer.ActionMode;
import ru.stepan1411.cbots.bot.CbotPlayer.WalkDirection;

/**
 * Public API for controlling CBots from other mods.
 *
 * <h2>Outside the tick loop</h2>
 * Every action method is synchronous: it does the work immediately in the calling thread instead
 * of scheduling it for the bot's next tick. That is what makes attribute swaps possible — for
 * example {@link #attackWithSlot(CbotPlayer, int)} switches the hotbar slot, refreshes the item
 * attribute modifiers (attack damage, attack speed, movement speed, ...) and performs the attack
 * in the same call, so the hit already uses the new weapon's stats.
 *
 * <p>Entity state belongs to the server thread, so call these methods from server-thread code:
 * commands, tick events, packet handlers. The API never defers work to a later tick.
 *
 * <p>Example:
 * <pre>{@code
 * CbotPlayer bot = CbotApi.getBot("TestBot");
 * CbotApi.attackWithSlot(bot, 1);    // slot change + modifier refresh + attack
 * }</pre>
 */
public final class CbotApi {

    private CbotApi() {
    }

    // ---------------------------------------------------------------------
    // Lookup
    // ---------------------------------------------------------------------

    /** All live bots. */
    public static Collection<CbotPlayer> getBots() {
        return BotManager.getBots();
    }

    /** Returns the bot with this name, or {@code null}. Case-insensitive. */
    public static CbotPlayer getBot(String name) {
        return BotManager.getBot(name);
    }

    /**
     * Resolves a name or a selector ({@code @a}, {@code @p}, {@code @r}) relative to a level and
     * a position. Returns an empty list when nothing matches.
     */
    public static List<CbotPlayer> resolve(String selector, ServerLevel level, Vec3 sourcePosition) {
        return BotManager.resolve(selector, level, sourcePosition);
    }

    // ---------------------------------------------------------------------
    // Lifecycle
    // ---------------------------------------------------------------------

    /** Spawns a bot and returns it. Throws if the name is invalid or already taken. */
    public static CbotPlayer spawn(ServerLevel level, Vec3 position, float yaw, float pitch, String name) {
        return BotManager.spawn(level, position.x, position.y, position.z, yaw, pitch, name);
    }

    /** Spawns a bot and returns it. Throws if the name is invalid or already taken. */
    public static CbotPlayer spawn(ServerLevel level, double x, double y, double z,
                                   float yaw, float pitch, String name) {
        return BotManager.spawn(level, x, y, z, yaw, pitch, name);
    }

    /** Disconnects the bot and removes it from the bot list. */
    public static void remove(CbotPlayer bot) {
        BotManager.remove(bot);
    }

    /** Disconnects the bot with this name. Returns {@code false} when no such bot exists. */
    public static boolean remove(String name) {
        return BotManager.remove(name);
    }

    // ---------------------------------------------------------------------
    // Repeating modes (these do run on subsequent ticks by design)
    // ---------------------------------------------------------------------

    /** Sets the attack mode that {@link CbotPlayer#tick()} repeats. */
    public static void setAttackMode(CbotPlayer bot, ActionMode mode, float intervalSeconds) {
        bot.setAttackMode(mode, intervalSeconds);
    }

    /** Sets the use mode that {@link CbotPlayer#tick()} repeats. */
    public static void setUseMode(CbotPlayer bot, ActionMode mode, float intervalSeconds) {
        bot.setUseMode(mode, intervalSeconds);
    }

    // ---------------------------------------------------------------------
    // Immediate actions
    // ---------------------------------------------------------------------

    /** Performs one left click immediately (raycast from the current look direction). */
    public static void attack(CbotPlayer bot) {
        bot.attackNow();
    }

    /** Performs a mace smash immediately. Returns {@code false} when the smash requirements are not met. */
    public static boolean smash(CbotPlayer bot) {
        return bot.trySmashAttack();
    }

    /** Performs one right click immediately. */
    public static void use(CbotPlayer bot) {
        bot.useNow();
    }

    /** Requests a jump on the next movement tick. */
    public static void jump(CbotPlayer bot) {
        bot.jump();
    }

    /** Sets the bot's yaw and pitch immediately. */
    public static void rotate(CbotPlayer bot, float yaw, float pitch) {
        bot.rotate(yaw, pitch);
    }

    /** Starts walking in a direction. {@code ticks <= 0} walks until stopped. */
    public static void walk(CbotPlayer bot, WalkDirection direction, int ticks) {
        bot.walk(direction, ticks);
    }

    /** Stops walking immediately. */
    public static void stopWalking(CbotPlayer bot) {
        bot.stopWalking();
    }

    /** Enables or disables sprinting. */
    public static void setSprint(CbotPlayer bot, boolean sprint) {
        bot.setSprint(sprint);
    }

    /** Selects a hotbar slot. Item attribute modifiers update on the next tick. */
    public static void selectSlot(CbotPlayer bot, int slot) {
        bot.selectSlot(slot);
    }

    /** Swaps main and off hands and applies the new attribute modifiers immediately. */
    public static void swapHands(CbotPlayer bot) {
        bot.swapHands();
    }

    /**
     * Low-level primitive: runs vanilla equipment detection now, updating item attribute
     * modifiers, enchantment location effects and the equipment packet without waiting for a tick.
     */
    public static void applyEquipmentChanges(CbotPlayer bot) {
        bot.applyEquipmentChanges();
    }

    /** Drops one item or the whole selected stack. */
    public static void drop(CbotPlayer bot, boolean wholeStack) {
        bot.dropItem(wholeStack);
    }

    // ---------------------------------------------------------------------
    // Attribute swap helpers
    // ---------------------------------------------------------------------

    /**
     * Attribute swap + attack in one call: selects the slot, applies the new modifiers
     * immediately and performs one left click.
     */
    public static void attackWithSlot(CbotPlayer bot, int slot) {
        bot.selectSlot(slot);
        bot.applyEquipmentChanges();
        bot.attackNow();
    }

    /**
     * Attribute swap + right click in one call: selects the slot, applies the new modifiers
     * immediately and performs one right click.
     */
    public static void useWithSlot(CbotPlayer bot, int slot) {
        bot.selectSlot(slot);
        bot.applyEquipmentChanges();
        bot.useNow();
    }
}
