package io.github.anjoismysign.bukkitfreelancer;

import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

public class CustomerSettings {
    public static Path file(@NotNull String userId) {
        return Path.of("data", "users", userId, "settings.yml");
    }

    public static CustomerSettings saveFromId(@NotNull String userId,
            @NotNull String currentProject) {
        Path settings = CustomerSettings.file(userId);
        CustomerSettings customerSettings = new CustomerSettings(currentProject);
        BukkitFreelancer.saveYaml(settings, customerSettings);
        return customerSettings;
    }

    public CustomerSettings() {
    }

    public CustomerSettings(String currentProject) {
        this.currentProject = currentProject;
    }

    private String currentProject;

    public String getCurrentProject() {
        return currentProject;
    }

    public void setCurrentProject(String currentProject) {
        this.currentProject = currentProject;
    }
}
