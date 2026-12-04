package ru.mousecray.mousecore.core.config.build.struct;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.build.struct.ConfigDisablerBuilder;
import ru.mousecray.mousecore.api.config.build.struct.ConfigSectionBuilder;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.core.config.build.MouseConfigBuilderImpl;
import ru.mousecray.mousecore.core.config.build.par.AbstractConfigChildBuilderImpl;
import ru.mousecray.mousecore.core.config.par.ConfigParDisablerImpl;
import ru.mousecray.mousecore.core.config.sect.ConfigSectImpl;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

@MethodReturnsNonnullByDefault
@ParametersAreNonnullByDefault
public final class ConfigSectionBuilderImpl extends AbstractConfigChildBuilderImpl implements ConfigSectionBuilder {
    private ConfigParDisablerImpl disablePar;

    private ConfigSectionBuilderImpl(MouseConfigBuilderImpl configBuilder, @Nullable String path, DisplayName name) {
        super(configBuilder, path, name);
    }

    @Nullable String getPath() { return path; }

    public static ConfigSectionBuilderImpl create(MouseConfigBuilderImpl configBuilder, DisplayName name, @Nullable String path) {
        return new ConfigSectionBuilderImpl(
                Objects.requireNonNull(configBuilder), path == null ? "" : path,
                Objects.requireNonNull(name)
        );
    }

    @Override
    public ConfigSectionBuilderImpl setCommentKey(String key) {
        super.setCommentKey(key);
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl setDisplayNameKey(String key) {
        super.setDisplayNameKey(key);
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl setComment(@Nullable String comment) {
        super.setComment(comment);
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl setComment(ConfigLang lang, String comment) {
        super.setComment(lang, comment);
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl setDisplayName(String displayName) {
        super.setDisplayName(displayName);
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl setDisplayName(ConfigLang lang, String name) {
        super.setDisplayName(lang, name);
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl setCanBeDisabled() {
        canBeDisabled = true;
        return this;
    }

    @Override public ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler(String displayName) {
        return ConfigDisablerBuilderImpl.create(this, Objects.requireNonNull(displayName), false);
    }

    @Override public ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler() {
        return ConfigDisablerBuilderImpl.create(this, "Disabler", true);
    }

    @Override public ConfigDisablerBuilder<ConfigSectionBuilder> createDisabler(DisplayName name) {
        return ConfigDisablerBuilderImpl.create(this, Objects.requireNonNull(name), false);
    }

    @Override public ConfigDisablerBuilder<ConfigSectionBuilder> createDisablerKey(String translationKey) {
        return ConfigDisablerBuilderImpl.createKey(this, Objects.requireNonNull(translationKey));
    }

    @Override
    public void addDisabler(ConfigParDisablerImpl disabler) {
        if (disablePar != null && configBuilder.logger != null) {
            configBuilder.logger.atWarn()
                    .withPrefix(LogPrefixes.CONFIG)
                    .withStyle(ConsoleColor.YELLOW_BG)
                    .log("Disabler '{0}' in ConfigSection '{1}.{2}' was overwritten by Disabler '{3}'",
                            disablePar.getName().getInternalName(), path, name.getInternalName(), disabler.getName().getInternalName());
        }
        disablePar = disabler;
        canBeDisabled = true;
    }

    @Override
    public ConfigSectionBuilderImpl setSide(@Nullable ConfigSide side) {
        super.setSide(side);
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl markDeprecated() {
        super.markDeprecated();
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl markUnused() {
        super.markUnused();
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl markExperimental() {
        super.markExperimental();
        return this;
    }

    @Override
    public ConfigSectionBuilderImpl setThreadSafe() {
        super.setThreadSafe();
        return this;
    }

    @Override public MouseConfigBuilderImpl buildSection() {
        ConfigSectImpl section = new ConfigSectImpl(name, canBeDisabled, disablePar, comment);
        applyMetadata(section);
        configBuilder.putSection(path, section);
        return configBuilder;
    }
}