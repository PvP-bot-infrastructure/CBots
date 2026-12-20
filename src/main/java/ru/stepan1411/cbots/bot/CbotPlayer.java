package ru.stepan1411.cbots.bot;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ru.stepan1411.cbots.mixin.LivingEntityAccessor;
import ru.stepan1411.cbots.settings.CbotsSettings;

/**
 * A real {@link ServerPlayer} that is ticked without a network connection.
 * <p>
 * Vanilla ticks a player in two places:
 * <ul>
 *     <li>{@link ServerLevel} calls {@link ServerPlayer#tick()} (game mode, containers, advancements...)</li>
 *     <li>the Netty connection calls {@link ServerPlayer#doTick()} (physics, hunger, health, items...)</li>
 * </ul>
 * Both are executed here. The only vanilla work that is skipped is the network keep-alive.
 * <p>
 * Actions mimic real packets:
 * <ul>
 *     <li>attack = left click: raycast from the current look direction, then the same checks as
 *     {@code ServerGamePacketListenerImpl#handleAttack} + a punch swing;</li>
 *     <li>use = right click: same block/entity/item flow as the client.</li>
 * </ul>
 * The bot never aims or walks by itself while attacking.
 */
public final class CbotPlayer extends ServerPlayer {

    public enum WalkDirection {
        FORWARD,
        BACKWARD,
        LEFT,
        RIGHT
    }

    public enum ActionMode {
        ONCE,
        INTERVAL,
        CONSTANTLY,
        STOP
    }

    /**
     * How long the bot stays dead before it disconnects. One second lets the death animation
     * and loot drops finish, exactly like a real client that closes after dying.
     */
    static final int DEATH_DISCONNECT_DELAY_TICKS = 20;

    private final String botName;
    private int deathTicks = DEATH_DISCONNECT_DELAY_TICKS;
    private boolean botDead;

    private WalkDirection walkDirection;
    private int walkTicks = -1;
    private int jumpTicks;
    private boolean sprint = true;

    private ActionMode attackMode = ActionMode.STOP;
    private int attackIntervalTicks = 20;
    private int attackTimer;

    private ActionMode useMode = ActionMode.STOP;
    private int useIntervalTicks = 20;
    private int useTimer;
    private int useTicksHeld;
    private Vec3 lastMove = Vec3.ZERO;

    public CbotPlayer(MinecraftServer server, ServerLevel level, GameProfile profile) {
        super(server, level, profile, ClientInformation.createDefault());
        this.botName = profile.name();
    }

    @Override
    public void tick() {
        if (this.isRemoved()) {
            return;
        }

        double startX = this.getX();
        double startY = this.getY();
        double startZ = this.getZ();

        // Full vanilla ServerPlayer tick: game mode, containers, camera, advancements, ...
        super.tick();

        // Inputs must be set before the physics tick.
        this.tickController();

        // The part normally called by the Netty connection (tickPlayer -> player.doTick()).
        this.doTick();

        // Chunk/entity tracking is not updated for bots: they have no client and would otherwise
        // make every other bot track them, which is quadratic. Real players still track bots via
        // their own chunk moves.

        // The client reports this as lastKnownClientMovement; kinetic weapons (spear) use it.
        this.lastMove = new Vec3(
                this.getX() - startX,
                this.getY() - startY,
                this.getZ() - startZ
        );
    }

    private void tickController() {
        if (this.isDeadOrDying()) {
            this.zza = 0.0F;
            this.xxa = 0.0F;
            this.yya = 0.0F;
            this.setJumping(false);
            this.setSprinting(false);
            return;
        }

        float forward = 0.0F;
        float strafe = 0.0F;
        boolean jumping = this.jumpTicks > 0;

        if (this.jumpTicks > 0) {
            this.jumpTicks--;
        }

        if (this.walkDirection != null) {
            switch (this.walkDirection) {
                case FORWARD -> forward = 1.0F;
                case BACKWARD -> forward = -1.0F;
                case LEFT -> strafe = 1.0F;
                case RIGHT -> strafe = -1.0F;
            }

            if (this.walkTicks > 0 && --this.walkTicks == 0) {
                this.walkDirection = null;
            }
        }

        // A real client stops using an item when that item breaks or disappears. Server players
        // do not always get that update, so make sure a stale "use" state cannot keep applying
        // the movement penalty with an empty stack.
        if (this.isUsingItem()) {
            ItemStack used = this.getUseItem();
            ItemStack held = this.getItemInHand(this.getUsedItemHand());
            if (used.isEmpty() || !ItemStack.isSameItemSameComponents(used, held)) {
                this.stopUsingItem();
                this.useTicksHeld = 0;
            }
        }

        // A real client applies the "using an item" movement penalty in LocalPlayer#aiStep,
        // before the input is sent to the server. The multiplier and the sprint permission come
        // from the item's USE_EFFECTS component: shields/food/bows slow the player down and
        // prevent sprinting, while kinetic weapons (spears) allow both.
        UseEffects useEffects = this.isUsingItem()
                ? this.getUseItem().getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)
                : null;

        if (useEffects != null && !this.isPassenger()) {
            forward *= useEffects.speedMultiplier();
            strafe *= useEffects.speedMultiplier();
        }

        this.zza = forward;
        this.xxa = strafe;
        this.yya = 0.0F;
        this.setJumping(jumping);

        this.setSprinting(this.sprint
                && (forward != 0.0F || strafe != 0.0F)
                && (useEffects == null || useEffects.canSprint()));

        // Attack and use are independent of movement and never rotate the bot.
        this.tickAttack();
        this.tickUse();
    }

    private void tickAttack() {
        if (this.attackMode == ActionMode.STOP || this.isUsingItem()) {
            return;
        }

        if (this.attackTimer > 0) {
            this.attackTimer--;
            return;
        }

        // Holding LMB attacks at the normal attack cooldown, not every single tick.
        if (this.attackMode == ActionMode.CONSTANTLY && this.getAttackStrengthScale(0.5F) < 0.9F) {
            return;
        }

        // Do not waste the charge by clicking air while waiting for a target. Spears do their
        // own (longer) raycast, so they are excluded from this check.
        if (this.attackMode == ActionMode.CONSTANTLY
                && !this.getMainHandItem().has(DataComponents.PIERCING_WEAPON)
                && this.pickEntityUnderCrosshair() == null) {
            return;
        }

        this.pressLeftClick();

        switch (this.attackMode) {
            case ONCE -> this.attackMode = ActionMode.STOP;
            case INTERVAL -> this.attackTimer = Math.max(0, this.attackIntervalTicks - 1);
            case CONSTANTLY -> this.attackTimer = 0;
            case STOP -> {
            }
        }
    }

    private boolean canPerformAction() {
        return !this.isRemoved() && !this.isDeadOrDying() && !this.isSpectator();
    }

    /**
     * Mimics a real left click: pick the entity under the current crosshair and use exactly the
     * server-side checks from {@code handleAttack}, then send the punch swing.
     */
    private void pressLeftClick() {
        if (!this.canPerformAction()) {
            return;
        }
        ItemStack mainHand = this.getMainHandItem();

        if (!mainHand.isItemEnabled(this.level().enabledFeatures())) {
            return;
        }
        if (this.cannotAttackWithItem(mainHand, 0)) {
            return;
        }

        // Spears (and any other PIERCING_WEAPON items) use the STAB action, not the normal
        // ServerboundAttackPacket. PiercingWeapon#attack does its own multi-target raycast,
        // stab attacks, swing and attack-strength reset.
        PiercingWeapon piercingWeapon = mainHand.get(DataComponents.PIERCING_WEAPON);
        if (piercingWeapon != null) {
            piercingWeapon.attack(this, EquipmentSlot.MAINHAND);
            return;
        }

        Entity target = this.pickEntityUnderCrosshair();
        if (target != null && target != this && target.isAttackable()
                && this.level().getWorldBorder().isWithinBounds(target.blockPosition())
                && this.isWithinAttackRange(mainHand, target.getBoundingBox(), 3.0D)
                && !this.cannotAttackWithItem(mainHand, 5)) {
            this.attack(target);
        }

        // The client sends ServerboundPunchPacket after an attack click, even when it misses.
        this.swingAttackAnimation(InteractionHand.MAIN_HAND, mainHand);
        this.resetAttackStrengthTicker();
    }

    /**
     * The same raycast the client uses in {@code LocalPlayer#raycastHitResult}.
     */
    private Entity pickEntityUnderCrosshair() {
        HitResult hit = this.pickClientHitResult();
        if (hit instanceof EntityHitResult entityHit) {
            return entityHit.getEntity();
        }
        return null;
    }

    private HitResult pickClientHitResult() {
        double blockRange = this.blockInteractionRange();
        double entityRange = this.entityInteractionRange();
        double maxDistance = Math.max(blockRange, entityRange);

        Vec3 from = this.getEyePosition(1.0F);
        HitResult blockHit = this.pick(maxDistance, 1.0F, false);
        double blockDistanceSq = blockHit.getLocation().distanceToSqr(from);
        double maxDistanceSq = maxDistance * maxDistance;

        if (blockHit.getType() != HitResult.Type.MISS) {
            maxDistanceSq = blockDistanceSq;
            maxDistance = Math.sqrt(maxDistanceSq);
        }

        Vec3 direction = this.getViewVector(1.0F);
        Vec3 to = from.add(direction.scale(maxDistance));
        AABB box = this.getBoundingBox().expandTowards(direction.scale(maxDistance)).inflate(1.0D);

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                this,
                from,
                to,
                box,
                EntitySelector.CAN_BE_PICKED,
                maxDistanceSq
        );

        if (entityHit != null
                && entityHit.getLocation().distanceToSqr(from) < blockDistanceSq
                && entityHit.getLocation().closerThan(from, entityRange)) {
            return entityHit;
        }

        if (blockHit.getType() != HitResult.Type.MISS
                && blockHit.getLocation().closerThan(from, blockRange)) {
            return blockHit;
        }

        return null;
    }

    private void tickUse() {
        if (this.isUsingItem()) {
            this.useTicksHeld++;
            int releaseTicks = CbotsSettings.get().getUseReleaseTicks();
            if (releaseTicks > 0 && this.useTicksHeld >= releaseTicks) {
                this.useTicksHeld = 0;
                this.releaseUsingItem();
            }
            return;
        }

        this.useTicksHeld = 0;
        if (this.useMode == ActionMode.STOP) {
            return;
        }

        if (this.useTimer > 0) {
            this.useTimer--;
            return;
        }

        this.pressRightClick();

        switch (this.useMode) {
            case ONCE -> this.useMode = ActionMode.STOP;
            case INTERVAL -> this.useTimer = Math.max(0, this.useIntervalTicks - 1);
            // Holding right click in vanilla repeats use every 4 ticks (rightClickDelay).
            case CONSTANTLY -> this.useTimer = 3;
            case STOP -> {
            }
        }
    }

    /**
     * Mimics a real right click. The flow is the same as {@code Minecraft#startUseItem} and the
     * corresponding {@code handleUseItemOn}/{@code handleInteract}/{@code handleUseItem} handlers.
     */
    private void pressRightClick() {
        if (!this.canPerformAction()) {
            return;
        }
        InteractionHand hand = InteractionHand.MAIN_HAND;
        ItemStack stack = this.getMainHandItem();

        if (stack.isEmpty() || !stack.isItemEnabled(this.level().enabledFeatures())) {
            return;
        }

        HitResult hit = this.pickClientHitResult();
        if (hit instanceof BlockHitResult blockHit) {
            this.useOnBlock(hand, stack, blockHit);
        } else if (hit instanceof EntityHitResult entityHit) {
            this.useOnEntity(hand, stack, entityHit);
        } else {
            this.useInAir(hand, stack);
        }
    }

    private void useOnBlock(InteractionHand hand, ItemStack stack, BlockHitResult blockHit) {
        BlockPos pos = blockHit.getBlockPos();

        if (!this.isWithinBlockInteractionRange(pos, 1.0D)) {
            return;
        }
        if (this.level().getServer().isUnderSpawnProtection(this.level(), pos, this)) {
            return;
        }
        if (!this.level().mayInteract(this, pos)) {
            return;
        }

        InteractionResult result = this.gameMode.useItemOn(this, this.level(), stack, hand, blockHit);
        this.swingAfterSuccess(hand, stack, result);

        // The client falls back to ServerboundUseItemPacket only when the block use passed.
        if (result == InteractionResult.PASS) {
            this.useInAir(hand, stack);
        }
    }

    private void useOnEntity(InteractionHand hand, ItemStack stack, EntityHitResult entityHit) {
        Entity target = entityHit.getEntity();

        if (!this.level().getWorldBorder().isWithinBounds(target.blockPosition())) {
            return;
        }
        if (!this.isWithinEntityInteractionRange(target, 0.0D)) {
            this.useInAir(hand, stack);
            return;
        }

        InteractionResult result = this.interactOn(target, hand, entityHit.getLocation());
        this.swingAfterSuccess(hand, stack, result);

        // Any non-success interaction falls through to using the item in the air.
        if (!result.consumesAction()) {
            this.useInAir(hand, stack);
        }
    }

    private void useInAir(InteractionHand hand, ItemStack stack) {
        InteractionResult result = this.gameMode.useItem(this, this.level(), stack, hand);
        this.swingAfterSuccess(hand, stack, result);
    }

    private void swingAfterSuccess(InteractionHand hand, ItemStack stack, InteractionResult result) {
        // Exact server-side rule: only SwingSource != NONE plays the swing animation.
        // Food, potions, bows, shields etc. return CONSUME/SUCCESS_SERVER with different sources,
        // so they no longer play a fake attack animation.
        if (result instanceof InteractionResult.Success success && success.shouldSwing()) {
            this.swingInteractAnimation(
                    hand,
                    stack,
                    success.swingSource() != InteractionResult.SwingSource.PREDICTED
            );
        }
    }

    private void swingAttackAnimation(InteractionHand hand, ItemStack stack) {
        //? if >=26.3 {
        this.swing(hand, stack.getAttackAnimation(), false);
        //?} else {
        /*this.swing(hand);
        *///?}
    }

    private void swingInteractAnimation(InteractionHand hand, ItemStack stack, boolean broadcast) {
        //? if >=26.3 {
        this.swingAndResetAttackStrength(hand, stack.getInteractAnimation(), broadcast);
        //?} else {
        /*this.swing(hand);
        this.resetAttackStrengthTicker();
        *///?}
    }

    @Override
    public Vec3 getKnownMovement() {
        // ServerPlayer normally reports the last client movement packet. A fake player has no
        // client, so report the actual server-side position delta for kinetic spear damage.
        return this.lastMove;
    }

    @Override
    public Vec3 getKnownSpeed() {
        return this.lastMove;
    }

    @Override
    public boolean isClientAuthoritative() {
        // A real player's movement is client-authoritative; the server skips checkFallDamage()
        // and other local-instance logic. A fake player has no client, so the server must be
        // authoritative: this makes fallDistance, mace smash, fall damage and crits update.
        return false;
    }

    @Override
    protected void markHurt() {
        // Vanilla marks ServerPlayer velocity for ClientboundSetEntityMotionPacket and then
        // Player#causeExtraKnockback reverts deltaMovement on the server, expecting the real
        // client to apply the impulse. A fake player has no client, so keep syncVelocity false
        // and let the server-side knockback move the bot normally.
    }

    @Override
    public void push(Entity entity) {
        if (!CbotsSettings.get().isBotCollision() && entity instanceof CbotPlayer) {
            return;
        }
        super.push(entity);
    }

    @Override
    public boolean canHarmPlayer(Player player) {
        // Bots are damageable even when the PvP game rule is disabled.
        return true;
    }

    @Override
    public void die(DamageSource source) {
        if (this.botDead) {
            return;
        }
        this.botDead = true;
        this.deathTicks = DEATH_DISCONNECT_DELAY_TICKS;
        super.die(source);
    }

    @Override
    public void awardStat(Stat<?> stat, int amount) {
        // ServerPlayer records stats on every tick; bots do not need that bookkeeping.
    }

    public void walk(WalkDirection direction, int ticks) {
        this.walkDirection = direction;
        this.walkTicks = ticks <= 0 ? -1 : ticks;
    }

    public void setSprint(boolean sprint) {
        this.sprint = sprint;
    }

    public void stopWalking() {
        this.walkDirection = null;
        this.walkTicks = 0;
        this.zza = 0.0F;
        this.xxa = 0.0F;
        this.yya = 0.0F;
        this.setSprinting(false);
    }

    public void jump() {
        this.jumpTicks = Math.max(this.jumpTicks, 5);
    }

    public void rotate(float yaw, float pitch) {
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            throw new IllegalArgumentException("Yaw and pitch must be finite.");
        }
        float wrappedYaw = Mth.wrapDegrees(yaw);
        float clampedPitch = Math.max(-90.0F, Math.min(90.0F, pitch));
        this.setYRot(wrappedYaw);
        this.setXRot(clampedPitch);
        this.setYHeadRot(wrappedYaw);
        this.setYBodyRot(wrappedYaw);
    }

    public void selectSlot(int slot) {
        if (slot < 0 || slot > 8) {
            throw new IllegalArgumentException("Slot must be between 0 and 8.");
        }
        // Mirrors the vanilla client: switching the held slot cancels item use.
        if (this.getInventory().getSelectedSlot() != slot) {
            this.stopUsingItem();
            this.useTicksHeld = 0;
        }
        this.getInventory().setSelectedSlot(slot);
    }

    /**
     * Swaps the main and off hands the same way {@code ServerGamePacketListenerImpl} does for
     * {@code SWAP_ITEM_WITH_OFFHAND}, then applies the new attribute modifiers immediately.
     */
    public void swapHands() {
        if (this.isSpectator()) {
            return;
        }

        ItemStack offHand = this.getItemInHand(InteractionHand.OFF_HAND);
        this.setItemInHand(InteractionHand.OFF_HAND, this.getItemInHand(InteractionHand.MAIN_HAND));
        this.setItemInHand(InteractionHand.MAIN_HAND, offHand);
        this.stopUsingItem();
        this.useTicksHeld = 0;
        this.applyEquipmentChanges();
    }

    /**
     * Forces the vanilla equipment update that normally happens once per tick: item attribute
     * modifiers, enchantment location effects and the equipment packet are applied now.
     * <p>
     * This is what lets callers work outside the tick loop, e.g. swap a weapon and attack in the
     * same call with the new weapon's attack damage and speed already in place.
     */
    public void applyEquipmentChanges() {
        ((LivingEntityAccessor) (Object) this).cbots$detectEquipmentUpdates();
    }

    /**
     * Performs one left click immediately, outside the normal attack-mode tick.
     */
    public void attackNow() {
        if (this.canPerformAction()) {
            this.pressLeftClick();
        }
    }

    /**
     * Performs one right click immediately, outside the normal use-mode tick.
     */
    public void useNow() {
        if (this.canPerformAction() && !this.isUsingItem()) {
            this.pressRightClick();
        }
    }

    public void dropItem(boolean wholeStack) {
        if (this.canPerformAction()) {
            this.drop(wholeStack);
        }
    }

    public void setAttackMode(ActionMode mode, float intervalSeconds) {
        this.attackMode = mode;
        this.attackTimer = 0;
        if (mode == ActionMode.INTERVAL) {
            this.attackIntervalTicks = Math.max(1, Math.round(intervalSeconds * 20.0F));
        }
    }

    public void setUseMode(ActionMode mode, float intervalSeconds) {
        this.useMode = mode;
        this.useTimer = 0;
        if (mode == ActionMode.INTERVAL) {
            this.useIntervalTicks = Math.max(1, Math.round(intervalSeconds * 20.0F));
        } else if (mode == ActionMode.STOP) {
            this.stopUsingItem();
            this.useTicksHeld = 0;
        }
    }

    /**
     * Performs a vanilla mace smash without requiring a long physical fall.
     * Used by {@code /cbot attack <bot> smash}. The damage, sound and AoE knockback are
     * the same as a real smash from five blocks of fall distance.
     */
    public boolean trySmashAttack() {
        if (!this.canPerformAction()) {
            return false;
        }
        ItemStack mainHand = this.getMainHandItem();
        if (!(mainHand.getItem() instanceof MaceItem)) {
            return false;
        }
        if (!mainHand.isItemEnabled(this.level().enabledFeatures())
                || this.cannotAttackWithItem(mainHand, 0)) {
            return false;
        }

        Entity target = this.pickEntityUnderCrosshair();
        if (target == null || target == this || !target.isAttackable()
                || !this.level().getWorldBorder().isWithinBounds(target.blockPosition())
                || !this.isWithinAttackRange(mainHand, target.getBoundingBox(), 3.0D)) {
            return false;
        }

        // 5.0 is above MaceItem.SMASH_ATTACK_FALL_THRESHOLD and gives the 12 + 2*(5-3)
        // fall bonus, exactly like falling five blocks.
        this.fallDistance = Math.max(this.fallDistance, 5.0D);
        this.attack(target);
        this.swingAttackAnimation(InteractionHand.MAIN_HAND, mainHand);
        this.resetAttackStrengthTicker();
        return true;
    }

    public String getBotName() {
        return this.botName;
    }

    public boolean isBotDead() {
        return this.botDead;
    }

    int decrementDeathTicks() {
        return --this.deathTicks;
    }
}
