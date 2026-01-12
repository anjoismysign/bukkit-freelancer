package io.github.anjoismysign.bukkitfreelancer.tool;

import dev.langchain4j.agent.tool.Tool;
import io.github.anjoismysign.bukkitfreelancer.AgentHandler;
import io.github.anjoismysign.bukkitfreelancer.BukkitFreelancer;
import io.github.anjoismysign.bukkitfreelancer.CustomerSettings;
import io.github.anjoismysign.bukkitfreelancer.DiscordBot;
import io.github.anjoismysign.bukkitfreelancer.MavenId;
import io.github.anjoismysign.bukkitfreelancer.ProjectPrompt;
import io.github.anjoismysign.bukkitfreelancer.ResponseSender;
import io.github.anjoismysign.bukkitfreelancer.filecontent.FileContentsWrapper;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.selections.SelectOption;
import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.utils.FileUpload;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BotTool {

    @NotNull
    private final CompilerTool compilerTool;
    @NotNull
    private final AgentHandler handler;

    public BotTool(@NotNull AgentHandler botHandler) {
        this.compilerTool = CompilerTool.getInstance();
        this.handler = botHandler;
    }

    @Tool(value = """
            Codes a new plugin.
            The current project/workspace is set automatically by this new plugin.
            'userId' is the user's Discord ID.
            'request' is what the user wants you to code.
            'pluginName' is the name of the plugin (later used in plugin.yml). If the user didn't specify it, you will choose it.
            """)
    public void codeNewPlugin(String userId,
                              String request,
                              String pluginName) {
        System.out.println(request);
        ResponseSender sender = ResponseSender.ofUserId(userId);

        MavenId projectDetails = MavenId.of(pluginName);
        String artifactId = projectDetails.artifact();

        compilerTool.deleteProject(userId, artifactId);

        FileContentsWrapper wrapper;
        try {
            wrapper = handler.getDeveloper().develop(artifactId, projectDetails.group(), request);
            ProjectPrompt prompt = new ProjectPrompt(request, new ArrayList<>());
            prompt.save(userId, artifactId);
        } catch (Throwable throwable){
            String message = throwable.getMessage();
            if (message.length() <= 2000) {
                sender.sendMessage(message);
            } else {
                FileUpload fileUpload = FileUpload.fromData(request.getBytes(), "error_log.txt");
                sender.sendFileUpload(fileUpload, "Log was too long for Discord, see attached file:");
            }
            return;
        }

        wrapper.getContents().forEach(fileContent -> {
            compilerTool.saveFile(userId, pluginName, fileContent.path(), fileContent.content());
        });

        compileAndSend(userId, pluginName, sender, wrapper.getWalkthrough());
    }

    @Tool(value = """
            Edits the current project.
            You don't need to call 'getCurrentProjectContext' since an abstraction does it already.
            'userId' is the user's Discord ID.
            'request' is what the user wants you to do/edit.
            """)
    public void editCurrentPlugin(String userId,
                                  String request) {
        ResponseSender.ofUserId(userId, sender -> {
            Path path = CustomerSettings.file(userId);
            if (!path.toFile().isFile()) {
                sender.sendMessage("You have not created any projects yet");
                return;
            }
            CustomerSettings settings = BukkitFreelancer.loadYaml(path, CustomerSettings.class);
            String artifactId = settings.getCurrentProject();
            sender.sendMessage("Editing " + artifactId + "...");

            MavenId projectDetails = MavenId.of(artifactId);

            String context = compilerTool.getProjectContext(userId, artifactId);

            FileContentsWrapper wrapper;
            try {
                wrapper = handler.getEdit().edit(projectDetails.artifact(), projectDetails.group(), request, context);
                ProjectPrompt prompt = ProjectPrompt.of(userId, artifactId);
                List<String> edits = new ArrayList<>(prompt.getEdits());
                edits.add(request);
                prompt.setEdits(edits);
                prompt.save(userId, artifactId);
            } catch (Throwable throwable){
                String message = throwable.getMessage();
                if (message.length() <= 2000) {
                    sender.sendMessage(message);
                } else {
                    FileUpload fileUpload = FileUpload.fromData(request.getBytes(), "error_log.txt");
                    sender.sendFileUpload(fileUpload, "Log was too long for Discord, see attached file:");
                }
                return;
            }

            wrapper.getContents().forEach(fileContent -> {
                compilerTool.saveFile(userId, artifactId, fileContent.path(), fileContent.content());
            });

            compileAndSend(userId, artifactId, sender, wrapper.getWalkthrough());
        });
    }

    @Tool(value = """
            Compresses and sends the current project to the Discord user.
            'userId' is the user's Discord ID.
            """)
    public void zipAndSendSourceCode(String userId) {
        ResponseSender.ofUserId(userId, sender -> {
            Path path = CustomerSettings.file(userId);
            if (!path.toFile().isFile()) {
                sender.sendMessage("You have not created any projects yet");
                return;
            }
            CustomerSettings settings = BukkitFreelancer.loadYaml(path, CustomerSettings.class);
            String pluginName = settings.getCurrentProject();
            String zipPath = compilerTool.zipProject(userId, pluginName);
            sender.sendFile(new File(zipPath), "Here is your source code for " + pluginName);
        });
    }

    @Tool(value = """
            Compiles the current project and sends the resulting JAR file to the Discord user.
            'userId' is the user's Discord ID.
            """)
    public void sendPluginJar(String userId) {
        ResponseSender.ofUserId(userId, sender -> {
            Path path = CustomerSettings.file(userId);
            if (!path.toFile().isFile()) {
                sender.sendMessage("You have not created any projects yet");
                return;
            }
            CustomerSettings settings = BukkitFreelancer.loadYaml(path, CustomerSettings.class);
            String pluginName = settings.getCurrentProject();

            sender.sendMessage("Building JAR for " + pluginName + "...");

            Path projectPath = compilerTool.getProjectPath(userId, pluginName);
            CompilerTool.BuildResult result = compilerTool.build(projectPath.toString());

            if (result.success && result.jarPath != null) {
                File jarFile = new File(result.jarPath);
                sender.sendFile(jarFile, "Build successful! Here is your plugin JAR: " + jarFile.getName());
            } else {
                sender.sendMessage("Build failed. I couldn't generate the JAR file.");
                if (result.logs != null && !result.logs.isEmpty()) {
                    sender.sendMessage("Logs:\n" + result.logs);
                }
            }
        });
    }

    @Tool(value = """
            Prompts the user with a selection menu to change their current active project.
            'userId' is the user's Discord ID.
            """)
    public void changeWorkspace(String userId) {
        List<String> projects = compilerTool.listProjects(userId);

        if (projects.isEmpty()) {
            ResponseSender.ofUserId(userId, sender ->
                    sender.sendMessage("You have not created any projects yet."));
            return;
        }

        StringSelectMenu menu = StringSelectMenu.create(DiscordBot.PLUGINS_LIST_MENU_ID)
                .setPlaceholder("Select a project...")
                .addOptions(projects.stream()
                        .map(projectName -> SelectOption.of(projectName, projectName))
                        .toList())
                .build();

        DiscordBot.getInstance().getJDA().retrieveUserById(userId).queue(user -> {
            user.openPrivateChannel().queue(channel -> {
                channel.sendMessage("Please select the project you want to work on:")
                        .addComponents(ActionRow.of(menu))
                        .queue();
            });
        });
    }

    @Tool(value = """
            Returns the name of the current workspace (active project) for the user.
            'userId' is the user's Discord ID.
            """)
    public String getCurrentWorkspaceName(String userId) {
        Path path = CustomerSettings.file(userId);
        if (!path.toFile().isFile()) {
            return "No active workspace. The user hasn't created any projects yet.";
        }
        CustomerSettings settings = BukkitFreelancer.loadYaml(path, CustomerSettings.class);
        String currentProject = settings.getCurrentProject();
        if (currentProject == null || currentProject.isEmpty()) {
            return "No project currently selected.";
        }
        return currentProject;
    }

    @Tool(value = """
            Gets the full context (project-tree and source code) of the current project.
            This is useful in case a user makes a question about the current source code.
            """)
    public String getCurrentProjectContext(String userId) {
        Path path = CustomerSettings.file(userId);
        if (!path.toFile().isFile()) {
            return "Error! User hasn't created any projects yet!";
        }
        CustomerSettings settings = BukkitFreelancer.loadYaml(path, CustomerSettings.class);
        String pluginName = settings.getCurrentProject();
        return compilerTool.getProjectContext(userId, pluginName);
    }

    private void compileAndSend(@NotNull String userId,
                                @NotNull String pluginName,
                                @NotNull ResponseSender sender,
                                @Nullable String walkthrough) {
        Path path = compilerTool.getProjectPath(userId, pluginName);

        int maxRetries = 5;
        CompilerTool.BuildResult result = null;
        for (int index = 0; index < maxRetries; index++) {
            result = compilerTool.build(path.toString());
            if (result.success) {
                if (walkthrough != null) {
                    sender.sendMessage(walkthrough);
                }
                sender.sendFile(new File(result.jarPath), "Build successful! Here is your plugin.");
                CustomerSettings.saveFromId(userId, pluginName);
                return;
            } else {
                String context = compilerTool.getProjectContext(userId, pluginName);
                MavenId projectDetails = MavenId.of(pluginName);
                FileContentsWrapper wrapper = handler.getFixer().fix(projectDetails.artifact(), projectDetails.group(),result.logs, context);
                wrapper.getContents().forEach(fileContent -> {
                    compilerTool.saveFile(userId, pluginName, fileContent.path(), fileContent.content());
                });
            }
        }
        sender.sendMessage("Failed to compile after multiple attempts.");
        BukkitFreelancer.log(result.logs);
    }

}
