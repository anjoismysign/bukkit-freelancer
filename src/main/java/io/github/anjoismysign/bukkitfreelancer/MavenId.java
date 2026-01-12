package io.github.anjoismysign.bukkitfreelancer;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Locale;

public record MavenId(@NotNull String artifact,
                      @NotNull String group) {

    private static final String DEFAULT_PKG = "me.dizzy";

    public static MavenId of(@NotNull String pluginName){
        String packageId = DEFAULT_PKG + "." + pluginName.toLowerCase(Locale.ROOT);
        String packagePath = packageId.replace(".", File.separator);
        return new MavenId(pluginName, packagePath);
    }

}
