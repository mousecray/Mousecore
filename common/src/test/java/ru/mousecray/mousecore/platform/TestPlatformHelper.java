package ru.mousecray.mousecore.platform;

import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.platform.PlatformHelper;

import javax.annotation.Nonnull;

public class TestPlatformHelper extends PlatformHelper {
    @Override public String getPlatformName()           { return "Test"; }
    @Override public boolean isModLoaded(String modId)  { return false; }
    @Override public boolean isDevelopmentEnvironment() { return true; }
    @Override public String getEnvironmentName()        { return "TestEnvironment"; }
    @Override public boolean isClientSide()             { return true; }
    @Override public boolean isServerRunning()          { return false; }
    @Override public boolean isOnClientThread()         { return true; }
    @Override public boolean isOnServerThread()         { return false; }

    @Override
    public boolean executeOnClient(Runnable task) {
        task.run();
        return true;
    }
    
    @Override
    public boolean executeOnServer(Runnable task) {
        task.run();
        return true;
    }

    @Nonnull @Override public String getGameLocale()       { return "en_us"; }
    @Nonnull @Override public ConfigLang getGameLanguage() { return ConfigLang.EN_US; }
}