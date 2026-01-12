package io.github.anjoismysign.bukkitfreelancer;

import io.github.anjoismysign.bukkitfreelancer.tool.CompilerTool;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;

public class ProjectPrompt {
    public static ProjectPrompt of(@NotNull String userId,
                                   @NotNull String artifactId){
        Path projectPath = CompilerTool.getInstance().getProjectPath(userId, artifactId);
        Path filePath = projectPath.resolve("projectprompt.yml");
        return BukkitFreelancer.loadYaml(filePath, ProjectPrompt.class);
    }

    private String initial;
    private List<String> edits;

    public ProjectPrompt(){}

    public ProjectPrompt(String initial, List<String> edits) {
        this.initial = initial;
        this.edits = edits;
    }

    public void save(@NotNull String userId,
                     @NotNull String artifactId){
        Path projectPath = CompilerTool.getInstance().getProjectPath(userId, artifactId);
        Path filePath = projectPath.resolve("projectprompt.yml");
        BukkitFreelancer.saveYaml(filePath, this);
    }

    public String getInitial() {
        return initial;
    }

    public void setInitial(String initial) {
        this.initial = initial;
    }

    public List<String> getEdits() {
        return edits;
    }

    public void setEdits(List<String> edits) {
        this.edits = edits;
    }
}
