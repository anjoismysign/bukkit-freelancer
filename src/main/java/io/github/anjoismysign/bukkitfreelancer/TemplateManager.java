package io.github.anjoismysign.bukkitfreelancer;

import java.util.Locale;

public class TemplateManager {

    public static String getPluginYml(String projectName, String pluginName) {
        return """
                name: %s
                version: 1.0
                main: me.dizzy.%s.Main
                api-version: '1.20'
                """.formatted(projectName, pluginName.toLowerCase(Locale.ROOT));
    }

    public static String getPomXml(String projectName) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <project xmlns="http://maven.apache.org/POM/4.0.0"
                         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
                    <modelVersion>4.0.0</modelVersion>
                    <groupId>me.dizzy</groupId>
                    <artifactId>%s</artifactId>
                    <version>1.0</version>
                    <properties>
                        <maven.compiler.source>21</maven.compiler.source>
                        <maven.compiler.target>21</maven.compiler.target>
                        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
                    </properties>
                    <repositories>
                        <repository>
                            <id>spigot-repo</id>
                            <url>https://hub.spigotmc.org/nexus/content/repositories/snapshots/</url>
                        </repository>
                    </repositories>
                    <dependencies>
                        <dependency>
                            <groupId>org.spigotmc</groupId>
                            <artifactId>spigot-api</artifactId>
                            <version>1.20.1-R0.1-SNAPSHOT</version>
                            <scope>provided</scope>
                        </dependency>
                    </dependencies>
                </project>
                """
                .formatted(projectName);
    }
}
