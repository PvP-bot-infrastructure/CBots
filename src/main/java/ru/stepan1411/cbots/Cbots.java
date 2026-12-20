package ru.stepan1411.cbots;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.stepan1411.cbots.bot.BotManager;
import ru.stepan1411.cbots.command.CbotCommand;
import ru.stepan1411.cbots.debug.Autotest;
import ru.stepan1411.cbots.settings.CbotsSettings;
import ru.stepan1411.cbots.stats.StatsReporter;

public class Cbots implements ModInitializer {

    public static final String MOD_ID = "cbots";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CbotsSettings.init();
        BotManager.init();
        StatsReporter.init();
        CommandRegistrationCallback.EVENT.register(CbotCommand::register);
        Autotest.init();
    }
}
