package io.github.anjoismysign.bukkitfreelancer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.utils.FileUpload;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class BukkitFreelancer {
    private static BukkitFreelancerConfiguration CONFIGURATION;

    public static BukkitFreelancerConfiguration getConfiguration() {
        return CONFIGURATION;
    }

    private static JDA JDA;

    public static void main(String[] args) {
        reload();
        DiscordBot bot = new DiscordBot();
        JDA = bot.JDA;
    }

    public static void reload() {
        CONFIGURATION = loadYaml(Path.of("data", "configuration.yml"), BukkitFreelancerConfiguration.class);
    }

    public static void setupYaml(@NotNull Path targetPath) {
        if (Files.exists(targetPath)) {
            System.out.println("Configuration file already exists. Skipping export.");
            return;
        }
        try (InputStream inputStream = BukkitFreelancer.class.getResourceAsStream("/configuration.yml")) {
            if (inputStream == null) {
                throw new RuntimeException("Resource 'configuration.yml' not found inside JAR!");
            }
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Successfully exported default configuration.yml");
        } catch (IOException exception) {
            System.err.println("Failed to save configuration file: " + exception.getMessage());
            exception.printStackTrace();
        }
    }

    public static <T> T loadYaml(@NotNull Path path,
            Class<T> clazz) {
        File configFile = path.toFile();
        if (!configFile.exists()) {
            setupYaml(path);
        }
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        try {
            return mapper.readValue(configFile, clazz);
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }

    public static void saveYaml(@NotNull Path path,
            @NotNull Object object) {
        File file = path.toFile();
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        try {
            if (!file.isFile()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }
            mapper.writeValue(path.toFile(), object);
        } catch (IOException exception) {
            log(exception);
        }
    }

    public static void log(@NotNull String message) {
        JDA.retrieveUserById(1298337089816887356L).queue(user -> {
            user.openPrivateChannel().queue(privateChannel -> {
                if (message.length() <= 2000) {
                    privateChannel.sendMessage(message).queue();
                } else {
                    FileUpload file = FileUpload.fromData(message.getBytes(), "log.txt");
                    privateChannel.sendMessage("Log was too long for Discord, see attached file:")
                            .addFiles(file)
                            .queue();
                }
            });
        }, throwable -> {
            System.err.println("Failed to retrieve user: " + throwable.getMessage());
        });
    }

    public static void log(@NotNull Throwable throwable) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        throwable.printStackTrace(printWriter);
        String stacktrace = stringWriter.toString();
        log(stacktrace);
    }
}
