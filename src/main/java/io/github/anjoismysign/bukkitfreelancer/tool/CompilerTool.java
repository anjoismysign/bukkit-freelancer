package io.github.anjoismysign.bukkitfreelancer.tool;

import io.github.anjoismysign.aesthetic.DirectoryAssistant;
import io.github.anjoismysign.bukkitfreelancer.BukkitFreelancer;
import io.github.anjoismysign.bukkitfreelancer.BukkitFreelancerConfiguration;
import io.github.anjoismysign.bukkitfreelancer.ProjectContentGatherer;
import io.github.anjoismysign.bukkitfreelancer.ProjectTreeGenerator;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class CompilerTool {
    private static CompilerTool INSTANCE;

    public static CompilerTool getInstance(){
        if (INSTANCE == null){
            INSTANCE = new CompilerTool();
        }
        return INSTANCE;
    }

    private CompilerTool(){}

    private Path projectsPath(){
        BukkitFreelancerConfiguration configuration = BukkitFreelancer.getConfiguration();
        Path projectsPath = Paths.get(configuration.getProjectsPath()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(projectsPath);
        } catch (IOException exception) {
            throw new RuntimeException("Could not create storage root", exception);
        }
        return projectsPath;
    }

    public Path projectPath(String userId, String projectName){
        return projectsPath().resolve(userId).resolve(projectName);
    }

    public void deleteProject(String userId, String projectName){
        var projectPath = projectPath(userId, projectName);
        var directory = projectPath.toFile();
        if (!directory.isDirectory()){
            return;
        }
        DirectoryAssistant.of(directory).deleteRecursively();
    }

    public void saveFile(String userId, String projectName, String relativePath, String content) {
        Path projectPath = projectPath(userId,projectName);
        Path filePath = projectPath.resolve(relativePath);
        System.out.println(filePath);
        try {
            Files.createDirectories(filePath.getParent());
            Files.writeString(filePath, content);
        } catch (IOException e) {
            throw new RuntimeException("Could not save file: " + relativePath, e);
        }
    }

    public List<String> listProjects(String userId) {
        Path userPath = projectsPath().resolve(userId);
        if (!Files.exists(userPath))
            return List.of();
        try (Stream<Path> stream = Files.list(userPath)) {
            return stream.filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return List.of();
        }
    }

    public String zipProject(String userId, String projectName) {
        Path projectPath = projectPath(userId,projectName);
        Path zipFile = projectsPath().resolve(userId).resolve(projectName + ".zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile.toFile()))) {
            Files.walk(projectPath).forEach(path -> {
                if (Files.isDirectory(path))
                    return;
                try {
                    String name = projectPath.relativize(path).toString();
                    zos.putNextEntry(new ZipEntry(name));
                    Files.copy(path, zos);
                    zos.closeEntry();
                } catch (IOException ignored) {
                }
            });
            return zipFile.toString();
        } catch (IOException exception) {
            throw new RuntimeException("Could not zip project", exception);
        }
    }

    public String getProjectContext(String userId, String projectName) {
        Path projectPath = projectsPath().resolve(userId).resolve(projectName);
        if (!Files.exists(projectPath))
            return "Project does not exist.";
        String tree = ProjectTreeGenerator.generate(projectPath.toString(), 15);
        String content = ProjectContentGatherer.gather(projectPath.toString(), 15);
        return "# Project structure\n" + tree + "\n\n# Source code\n" + content;
    }

    public BuildResult build(String projectPathString) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("mvn", "clean", "package");
            processBuilder.directory(new File(projectPathString));
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            StringBuilder logs = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logs.append(line).append("\n");
                }
            }
            int exitCode = process.waitFor();
            boolean success = exitCode == 0;

            String jarPath = null;
            if (success) {
                Path targetDir = Paths.get(projectPathString).resolve("target");
                if (Files.exists(targetDir)) {
                    try (Stream<Path> stream = Files.list(targetDir)) {
                        jarPath = stream
                                .filter(p -> p.toString().endsWith(".jar") && !p.toString().endsWith("-sources.jar"))
                                .findFirst()
                                .map(Path::toString)
                                .orElse(null);
                    }
                }
            }

            return new BuildResult(success, logs.toString(), jarPath);
        } catch (Exception e) {
            return new BuildResult(false, e.getMessage(), null);
        }
    }

    public Path getProjectPath(String userId, String projectName) {
        return projectsPath().resolve(userId).resolve(projectName);
    }

    public static class BuildResult {
        public final boolean success;
        public final String logs;
        public final String jarPath;

        public BuildResult(boolean success, String logs, String jarPath) {
            this.success = success;
            this.logs = logs;
            this.jarPath = jarPath;
        }
    }
}
