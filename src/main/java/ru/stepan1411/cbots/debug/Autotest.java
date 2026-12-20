package ru.stepan1411.cbots.debug;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import ru.stepan1411.cbots.Cbots;
import ru.stepan1411.cbots.api.CbotApi;
import ru.stepan1411.cbots.bot.BotManager;
import ru.stepan1411.cbots.bot.CbotPlayer;
import ru.stepan1411.cbots.bot.CbotPlayer.ActionMode;
import ru.stepan1411.cbots.bot.CbotPlayer.WalkDirection;
import ru.stepan1411.cbots.settings.CbotsSettings;

/**
 * Debug-only integration suite. Started when the JVM/server is launched with
 * {@code cbot-debug-autotest}; exercises every bot feature and stops the server when finished.
 */
public final class Autotest {

    private static final String FLAG = "cbot-debug-autotest";
    private static final int TIMEOUT_TICKS = 20 * 180;
    private static final List<Step> STEPS = new ArrayList<>();
    private static final List<String> REPORT = new ArrayList<>();

    private static boolean started;
    private static boolean finished;
    private static int nextStep;
    private static int waitTicks;
    private static int elapsedTicks;
    private static int passed;
    private static int failed;

    private static ServerLevel level;
    private static CbotPlayer bot;
    private static CbotPlayer target;
    private static String prefix;
    private static String botName;
    private static String targetName;
    private static int spawnX;
    private static int spawnZ;
    private static int spawnY;
    private static int targetX;
    private static int targetZ;
    private static int targetY;
    private static double startX;
    private static double startY;
    private static double startZ;
    private static double targetStartX;
    private static double targetStartY;
    private static double targetStartZ;
    private static double moveX;
    private static double moveZ;
    private static float targetHealthBefore;

    private static boolean originalLocatorBar;
    private static boolean originalLoadSkins;
    private static boolean originalBotCollision;
    private static int originalSpawnsPerTick;
    private static double originalMassSpawnOffset;
    private static int originalUseReleaseTicks;

    private Autotest() {
    }

    public static void init() {
        if (!isEnabled()) {
            return;
        }
        Cbots.LOGGER.info("[AutoTest] Enabled ({})", FLAG);
        ServerTickEvents.END_SERVER_TICK.register(Autotest::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> reset());
    }

    private static boolean isEnabled() {
        String property = System.getProperty(FLAG);
        if (property != null && !"false".equalsIgnoreCase(property.trim())) {
            return true;
        }
        String env = System.getenv(FLAG);
        if (env != null && !"false".equalsIgnoreCase(env.trim())) {
            return true;
        }
        if (System.getProperty("sun.java.command", "").contains(FLAG)) {
            return true;
        }
        try {
            return ProcessHandle.current().info().arguments()
                    .map(args -> java.util.Arrays.stream(args).anyMatch(arg -> arg.contains(FLAG)))
                    .orElse(false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void reset() {
        started = false;
        finished = false;
        nextStep = 0;
        waitTicks = 0;
        elapsedTicks = 0;
        passed = 0;
        failed = 0;
        STEPS.clear();
        REPORT.clear();
    }

    private static void tick(MinecraftServer server) {
        if (finished) {
            return;
        }
        elapsedTicks++;
        if (!started) {
            started = true;
            try {
                buildSteps();
            } catch (Throwable throwable) {
                failed++;
                log("INIT FAILED: " + describe(throwable));
                log(throwable);
                finish(server);
                return;
            }
            log("BEGIN cbot-debug-autotest");
        }
        if (elapsedTicks > TIMEOUT_TICKS) {
            failed++;
            log("FAIL timeout after " + TIMEOUT_TICKS + " ticks");
            finish(server);
            return;
        }
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }
        if (nextStep >= STEPS.size()) {
            finish(server);
            return;
        }

        Step step = STEPS.get(nextStep++);
        if (step.action != null) {
            try {
                step.action.accept(server);
                passed++;
                log("PASS " + step.name);
            } catch (Throwable throwable) {
                failed++;
                log("FAIL " + step.name + ": " + describe(throwable));
                log(throwable);
            }
        }
        waitTicks = step.waitAfter;
    }

    private static void finish(MinecraftServer server) {
        if (finished) {
            return;
        }
        finished = true;
        try {
            cleanupBots();
        } catch (Throwable throwable) {
            log("cleanup failed: " + describe(throwable));
        }
        restoreSettings();
        String result = failed == 0 ? "PASS" : "FAIL";
        log("RESULT " + result + " passed=" + passed + " failed=" + failed + " ticks=" + elapsedTicks);
        writeReport(server);
        Cbots.LOGGER.info("[AutoTest] Stopping server");
        server.halt(false);
    }

    private static void saveSettings() {
        CbotsSettings settings = CbotsSettings.get();
        originalLocatorBar = settings.isLocatorBar();
        originalLoadSkins = settings.isLoadSkins();
        originalBotCollision = settings.isBotCollision();
        originalSpawnsPerTick = settings.getSpawnsPerTick();
        originalMassSpawnOffset = settings.getMassSpawnOffset();
        originalUseReleaseTicks = settings.getUseReleaseTicks();
        settings.setLoadSkins(false);
    }

    private static void restoreSettings() {
        if (level == null) {
            return;
        }
        try {
            CbotsSettings settings = CbotsSettings.get();
            settings.setLocatorBar(originalLocatorBar);
            settings.setLoadSkins(originalLoadSkins);
            settings.setBotCollision(originalBotCollision);
            settings.setSpawnsPerTick(originalSpawnsPerTick);
            settings.setMassSpawnOffset(originalMassSpawnOffset);
            settings.setUseReleaseTicks(originalUseReleaseTicks);
        } catch (Throwable ignored) {
            // Best effort when the server is stopping.
        }
    }

    private static void cleanupBots() {
        if (prefix == null) {
            return;
        }
        for (CbotPlayer player : new ArrayList<>(BotManager.getBots())) {
            if (player.getBotName().startsWith(prefix)) {
                BotManager.remove(player);
            }
        }
    }

    private static void buildSteps() {
        prefix = "AT" + String.format(Locale.ROOT, "%06x", System.nanoTime() & 0xffffffL);
        botName = prefix + "B";
        targetName = prefix + "T";

        step("prepare spawn point", server -> {
            saveSettings();
            level = server.overworld();
            Vec3 position = server.createCommandSourceStack().getPosition();
            spawnX = (int) Math.floor(position.x);
            spawnZ = (int) Math.floor(position.z);
            spawnY = 100;
            targetX = spawnX + 2;
            targetZ = spawnZ;
            targetY = spawnY;
            for (int dx = -16; dx <= 16; dx++) {
                for (int dz = -16; dz <= 16; dz++) {
                    BlockPos floor = new BlockPos(spawnX + dx, spawnY - 1, spawnZ + dz);
                    level.getChunkAt(floor);
                    level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
                    for (int dy = 0; dy < 3; dy++) {
                        level.setBlockAndUpdate(new BlockPos(spawnX + dx, spawnY + dy, spawnZ + dz), Blocks.AIR.defaultBlockState());
                    }
                }
            }
            startX = spawnX + 0.5D;
            startY = spawnY;
            startZ = spawnZ + 0.5D;
            targetStartX = targetX + 0.5D;
            targetStartY = spawnY;
            targetStartZ = targetZ + 0.5D;
            log("spawn point " + spawnX + "," + spawnY + "," + spawnZ);
        });

        step("spawn main bot", server -> {
            bot = CbotApi.spawn(level, startX, startY, startZ, 0.0F, 0.0F, botName);
            check(bot != null, "bot is null");
            check(BotManager.getBot(botName) == bot, "bot not registered");
            check(server.getPlayerList().getPlayer(bot.getUUID()) != null, "bot not in player list");
            check(bot.isAlive(), "bot is not alive");
            check(bot.getHealth() > 0.0F, "bot has no health");
            check(bot.getFoodData().getFoodLevel() == 20, "bot food is not full");
            check(bot.getInventory().isEmpty(), "new bot inventory is not empty");
        });

        step("spawn target bot", server -> {
            target = CbotApi.spawn(level, targetStartX, targetStartY, targetStartZ,
                    0.0F, 0.0F, targetName);
            check(target != null, "target is null");
            check(BotManager.getBot(targetName) == target, "target not registered");
        });

        waitTicks(10);

        step("settings and command surface", server -> {
            runCommand(server, "cbot settings");
            runCommand(server, "cbot settings locator-bar true");
            check(CbotsSettings.get().isLocatorBar(), "locator-bar true failed");
            runCommand(server, "cbot settings locator-bar false");
            check(!CbotsSettings.get().isLocatorBar(), "locator-bar false failed");
            runCommand(server, "cbot settings spawns-per-tick 7");
            check(CbotsSettings.get().getSpawnsPerTick() == 7, "spawns-per-tick failed");
            runCommand(server, "cbot settings mass-spawn-offset 0.25");
            check(Math.abs(CbotsSettings.get().getMassSpawnOffset() - 0.25D) < 1e-6D, "mass-spawn-offset failed");
            runCommand(server, "cbot settings use-release-ticks 60");
            check(CbotsSettings.get().getUseReleaseTicks() == 60, "use-release-ticks failed");
            runCommand(server, "cbot settings load-skins false");
            check(!CbotsSettings.get().isLoadSkins(), "load-skins false failed");
            runCommand(server, "cbot settings bot-collision false");
            check(!CbotsSettings.get().isBotCollision(), "bot-collision false failed");
            runCommand(server, "cbot settings bot-collision true");
            check(CbotsSettings.get().isBotCollision(), "bot-collision true failed");
            runCommand(server, "cbot info @a");
            runCommand(server, "cbot info " + botName);
            runCommand(server, "cbot slot " + botName + " 3");
            check(bot.getInventory().getSelectedSlot() == 3, "slot command failed");
            runCommand(server, "cbot slot " + botName + " 0");
            runCommand(server, "cbot rotate " + botName + " 90 0");
            check(Math.abs(bot.getYRot() - 90.0F) < 0.01F, "rotate command failed");
            runCommand(server, "cbot rotate " + botName + " 0 0");
            runCommand(server, "cbot walk " + botName + " sprint on");
            runCommand(server, "cbot walk " + botName + " sprint off");
            runCommand(server, "cbot jump " + botName);
            runCommand(server, "cbot attack " + botName + " stop");
            runCommand(server, "cbot attack " + botName + " once");
            runCommand(server, "cbot attack " + botName + " interval 0.1");
            runCommand(server, "cbot attack " + botName + " stop");
            runCommand(server, "cbot use " + botName + " stop");
            runCommand(server, "cbot use " + botName + " once");
            runCommand(server, "cbot use " + botName + " stop");
        });

        step("bot collision setting", server -> {
            CbotsSettings.get().setBotCollision(false);
            bot.setDeltaMovement(Vec3.ZERO);
            target.setDeltaMovement(Vec3.ZERO);
            bot.push(target);
            check(bot.getDeltaMovement().lengthSqr() == 0.0D && target.getDeltaMovement().lengthSqr() == 0.0D,
                    "disabled bot collision still pushed bots");

            CbotsSettings.get().setBotCollision(true);
            bot.setDeltaMovement(Vec3.ZERO);
            target.setDeltaMovement(Vec3.ZERO);
            bot.push(target);
            check(bot.getDeltaMovement().lengthSqr() > 0.0D || target.getDeltaMovement().lengthSqr() > 0.0D,
                    "enabled bot collision did not push bots");
            bot.setDeltaMovement(Vec3.ZERO);
            target.setDeltaMovement(Vec3.ZERO);
            bot.teleportTo(startX, startY, startZ);
            resetTarget();
        });

        step("movement start", server -> {
            CbotApi.stopWalking(bot);
            CbotApi.rotate(bot, 0.0F, 0.0F);
            moveX = bot.getX();
            moveZ = bot.getZ();
            CbotApi.setSprint(bot, true);
            CbotApi.walk(bot, WalkDirection.FORWARD, 10);
        });

        waitTicks(12);

        step("verify movement and stop", server -> {
            double dx = bot.getX() - moveX;
            double dz = bot.getZ() - moveZ;
            check(dx * dx + dz * dz > 0.01D, "bot did not move");
            CbotApi.stopWalking(bot);
            CbotApi.setSprint(bot, false);
            CbotApi.jump(bot);
            bot.teleportTo(startX, startY, startZ);
        });

        waitTicks(5);

        step("inventory and equipment", server -> {
            CbotApi.selectSlot(bot, 0);
            bot.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
            bot.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
            CbotApi.applyEquipmentChanges(bot);
            check(bot.getMainHandItem().is(Items.DIAMOND_SWORD), "main hand setup failed");
            CbotApi.swapHands(bot);
            check(bot.getMainHandItem().is(Items.SHIELD), "swapHands main failed");
            check(bot.getItemInHand(InteractionHand.OFF_HAND).is(Items.DIAMOND_SWORD), "swapHands off failed");
            CbotApi.swapHands(bot);

            ItemStack stack = new ItemStack(Items.COBBLESTONE);
            stack.setCount(5);
            bot.getInventory().setItem(0, stack);
            CbotApi.selectSlot(bot, 0);
            CbotApi.drop(bot, false);
            check(bot.getInventory().getItem(0).getCount() == 4, "drop one failed");
            CbotApi.drop(bot, true);
            check(bot.getInventory().getItem(0).isEmpty(), "drop all failed");

            boolean threw = false;
            try {
                bot.selectSlot(9);
            } catch (IllegalArgumentException expected) {
                threw = true;
            }
            check(threw, "invalid slot accepted");
            threw = false;
            try {
                CbotApi.rotate(bot, Float.NaN, 0.0F);
            } catch (IllegalArgumentException expected) {
                threw = true;
            }
            check(threw, "invalid rotation accepted");
        });

        waitTicks(20);

        step("melee attack prepare", server -> {
            resetTarget();
            prepareWeapon(Items.DIAMOND_SWORD, 0);
            target.setHealth(20.0F);
            aimAt(bot, target);
            targetHealthBefore = target.getHealth();
        });

        waitTicks(1);

        step("melee attack", server -> CbotApi.attack(bot));

        waitTicks(2);

        step("verify melee attack", server -> {
            check(target.getHealth() < targetHealthBefore || target.isDeadOrDying(), "target was not damaged");
        });

        waitTicks(20);

        step("attackWithSlot prepare", server -> {
            resetTarget();
            bot.getInventory().setItem(0, new ItemStack(Items.STICK));
            bot.getInventory().setItem(1, new ItemStack(Items.DIAMOND_SWORD));
            target.setHealth(20.0F);
            aimAt(bot, target);
            targetHealthBefore = target.getHealth();
        });

        waitTicks(1);

        step("attackWithSlot", server -> CbotApi.attackWithSlot(bot, 1));

        waitTicks(2);

        step("verify attackWithSlot", server -> {
            check(target.getHealth() < targetHealthBefore || target.isDeadOrDying(), "attackWithSlot did not damage");
        });

        waitTicks(20);

        step("constant attack start", server -> {
            resetTarget();
            target.setHealth(20.0F);
            prepareWeapon(Items.STICK, 0);
            aimAt(bot, target);
            targetHealthBefore = target.getHealth();
            CbotApi.setAttackMode(bot, ActionMode.CONSTANTLY, 0.0F);
        });

        waitTicks(25);

        step("verify constant attack", server -> {
            CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
            check(target.getHealth() < targetHealthBefore || target.isDeadOrDying(), "constant attack did not damage");
        });

        waitTicks(60);

        step("mace smash prepare", server -> {
            resetTarget();
            target.setHealth(20.0F);
            prepareWeapon(Items.MACE, 0);
            aimAt(bot, target);
            targetHealthBefore = target.getHealth();
        });

        waitTicks(40);

        step("mace smash", server -> {
            check(CbotApi.smash(bot), "smash returned false (main=" + bot.getMainHandItem()
                    + " charge=" + bot.getAttackStrengthScale(0.5F) + " target=" + target.getHealth() + ")");
        });

        waitTicks(2);

        step("verify mace smash", server -> {
            check(target.getHealth() < targetHealthBefore || target.isDeadOrDying(), "smash did not damage");
        });

        waitTicks(10);

        step("food use", server -> {
            CbotApi.setUseMode(bot, ActionMode.STOP, 0.0F);
            CbotApi.rotate(bot, 0.0F, -90.0F);
            CbotApi.selectSlot(bot, 0);
            ItemStack food = new ItemStack(Items.COOKED_BEEF);
            food.setCount(2);
            bot.getInventory().setItem(0, food);
            bot.getFoodData().setFoodLevel(10);
            bot.getFoodData().setSaturation(0.0F);
            CbotApi.use(bot);
        });

        waitTicks(45);

        step("verify food use", server -> {
            check(bot.getFoodData().getFoodLevel() > 10,
                    "food level did not increase (food=" + bot.getFoodData().getFoodLevel()
                            + " selected=" + bot.getInventory().getSelectedSlot()
                            + " item0=" + bot.getInventory().getItem(0)
                            + " using=" + bot.isUsingItem() + " useItem=" + bot.getUseItem()
                            + " main=" + bot.getMainHandItem() + " health=" + bot.getHealth()
                            + " y=" + bot.getY() + ")");
            check(!bot.isUsingItem(), "bot still using food");
        });

        step("bow release", server -> {
            CbotsSettings.get().setUseReleaseTicks(8);
            CbotApi.setUseMode(bot, ActionMode.STOP, 0.0F);
            CbotApi.rotate(bot, 0.0F, -90.0F);
            CbotApi.selectSlot(bot, 0);
            bot.getInventory().setItem(0, new ItemStack(Items.BOW));
            ItemStack arrows = new ItemStack(Items.ARROW);
            arrows.setCount(5);
            bot.getInventory().setItem(5, arrows);
            CbotApi.use(bot);
        });

        waitTicks(15);

        step("verify bow release", server -> {
            check(!bot.isUsingItem(), "bow was not released");
            check(bot.getInventory().getItem(5).getCount() < 5,
                    "arrow was not consumed (arrows=" + bot.getInventory().getItem(5).getCount()
                            + " main=" + bot.getMainHandItem() + " useItem=" + bot.getUseItem() + ")");
            CbotsSettings.get().setUseReleaseTicks(60);
            CbotApi.setUseMode(bot, ActionMode.STOP, 0.0F);
        });

        step("persistence save", server -> {
            String persistName = prefix + "P";
            CbotPlayer persist = CbotApi.spawn(level, startX, startY, startZ, 0.0F, 0.0F, persistName);
            check(persist != null, "persist bot is null");
            ItemStack diamonds = new ItemStack(Items.DIAMOND);
            diamonds.setCount(3);
            persist.getInventory().setItem(0, diamonds);
            CbotApi.remove(persist);
            check(BotManager.getBot(persistName) == null, "persist bot was not removed");
        });

        waitTicks(1);

        step("persistence load", server -> {
            String persistName = prefix + "P";
            CbotPlayer persist = CbotApi.spawn(level, startX, startY, startZ, 0.0F, 0.0F, persistName);
            check(persist != null, "reloaded persist bot is null");
            ItemStack restored = persist.getInventory().getItem(0);
            check(restored.is(Items.DIAMOND), "saved item type was not restored");
            check(restored.getCount() == 3, "saved item count was not restored");
            CbotApi.remove(persist);
        });

        step("series spawn", server -> {
            runCommand(server, "cbot spawn " + prefix + "s 2");
            runCommand(server, "cbot mass-spawn " + prefix + "m 2");
        });

        waitTicks(8);

        step("verify series and remove command", server -> {
            check(BotManager.getBot(prefix + "s1") != null, "series bot 1 missing");
            check(BotManager.getBot(prefix + "s2") != null, "series bot 2 missing");
            check(BotManager.getBot(prefix + "m1") != null, "mass bot 1 missing");
            check(BotManager.getBot(prefix + "m2") != null, "mass bot 2 missing");
            runCommand(server, "cbot remove " + prefix + "s1");
            check(BotManager.getBot(prefix + "s1") == null, "remove command failed");
        });

        step("death setup", server -> {
            String deathName = prefix + "D";
            CbotPlayer dying = CbotApi.spawn(level, startX, startY, startZ, 0.0F, 0.0F, deathName);
            check(dying != null, "death bot is null");
            dying.setHealth(1.0F);
            check(dying.hurtServer(level, level.damageSources().generic(), 10.0F), "lethal damage failed");
            check(dying.isBotDead(), "bot was not marked dead");
        });

        waitTicks(30);

        step("verify death disconnect", server -> {
            check(BotManager.getBot(prefix + "D") == null, "dead bot was not disconnected");
        });

        step("respawn after death", server -> {
            String deathName = prefix + "D";
            CbotPlayer revived = CbotApi.spawn(level, startX, startY, startZ, 0.0F, 0.0F, deathName);
            check(revived != null, "revived bot is null");
            check(revived.isAlive(), "revived bot is not alive");
            check(revived.getHealth() > 0.0F, "revived bot has no health");
            check(revived.deathTime == 0, "revived bot kept death animation time");
            check(!revived.isDeadOrDying(), "revived bot is still dying");
        });

        waitTicks(5);

        step("verify respawn after death", server -> {
            String deathName = prefix + "D";
            CbotPlayer revived = BotManager.getBot(deathName);
            check(revived != null, "revived bot disconnected");
            check(revived.isAlive(), "revived bot died after respawn");
            check(!revived.isRemoved(), "revived bot was removed");
        });

        step("cleanup bots", server -> {
            cleanupBots();
            for (CbotPlayer remaining : BotManager.getBots()) {
                if (remaining.getBotName().startsWith(prefix)) {
                    throw new AssertionError("bot still registered: " + remaining.getBotName());
                }
            }
        });
    }

    private static void resetTarget() {
        target.teleportTo(targetStartX, targetStartY, targetStartZ);
    }

    private static void prepareWeapon(Item item, int slot) {
        CbotApi.selectSlot(bot, slot);
        bot.getInventory().setItem(slot, new ItemStack(item));
        CbotApi.applyEquipmentChanges(bot);
    }

    private static void aimAt(CbotPlayer player, CbotPlayer destination) {
        double dx = destination.getX() - player.getX();
        double dy = destination.getY() + 0.9D - player.getEyeY();
        double dz = destination.getZ() - player.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        CbotApi.rotate(player, yaw, pitch);
    }

    private static void runCommand(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void log(String text) {
        REPORT.add(text);
        Cbots.LOGGER.info("[AutoTest] {}", text);
    }

    private static void log(Throwable throwable) {
        StringWriter writer = new StringWriter();
        throwable.printStackTrace(new PrintWriter(writer));
        for (String line : writer.toString().split("\\R")) {
            Cbots.LOGGER.error("[AutoTest] {}", line);
        }
        REPORT.add(writer.toString());
    }

    private static String describe(Throwable throwable) {
        return throwable.getClass().getSimpleName() + (throwable.getMessage() == null ? "" : ": " + throwable.getMessage());
    }

    private static void writeReport(MinecraftServer server) {
        try {
            Path path = server.getServerDirectory().resolve("cbot-autotest.log");
            Files.writeString(path, String.join(System.lineSeparator(), REPORT) + System.lineSeparator(), StandardCharsets.UTF_8);
            Cbots.LOGGER.info("[AutoTest] Report written to {}", path.toAbsolutePath());
        } catch (IOException exception) {
            Cbots.LOGGER.warn("[AutoTest] Could not write report: {}", exception.getMessage());
        }
    }

    private static void step(String name, Consumer<MinecraftServer> action) {
        STEPS.add(new Step(name, action, 0));
    }

    private static void waitTicks(int ticks) {
        STEPS.add(new Step(null, null, ticks));
    }

    private static final class Step {
        final String name;
        final Consumer<MinecraftServer> action;
        final int waitAfter;

        Step(String name, Consumer<MinecraftServer> action, int waitAfter) {
            this.name = name;
            this.action = action;
            this.waitAfter = waitAfter;
        }
    }
}
