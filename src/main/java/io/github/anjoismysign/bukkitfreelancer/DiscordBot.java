package io.github.anjoismysign.bukkitfreelancer;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.tool.ToolExecution;
import io.github.anjoismysign.bukkitfreelancer.listener.ReloadListener;
import io.github.anjoismysign.bukkitfreelancer.listener.WorkspaceListener;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.requests.restaction.CommandListUpdateAction;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class DiscordBot extends ListenerAdapter {

    public static final String PLUGINS_LIST_MENU_ID = "plugins:list";
    private static DiscordBot instance;

    private AgentHandler handler;
    protected final JDA JDA;

    public DiscordBot() {
        instance = this;
        this.handler = new AgentHandler();
        String token = Objects.requireNonNull(System.getenv("DISCORD_TOKEN"), "'DISCORD_TOKEN' environment variable is not set");
        this.JDA = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.DIRECT_MESSAGES, GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(this)
                .addEventListeners(new ReloadListener(), new WorkspaceListener())
                .build();

        CommandListUpdateAction commands = JDA.updateCommands();
        commands.addCommands(
                Commands.slash("workspace", "Selects workspace")
                        .setDefaultPermissions(DefaultMemberPermissions.DISABLED)
        ).queue();
    }

    @Override
    public void onStringSelectInteraction(StringSelectInteractionEvent event) {
        if (!event.getComponentId().equals(PLUGINS_LIST_MENU_ID)) {
            return;
        }
        List<String> selected = event.getValues();
        if (selected.isEmpty()){
            return;
        }
        String first = selected.getFirst();
        String id = event.getUser().getId();
        Path path = CustomerSettings.file(id);
        CustomerSettings settings = new CustomerSettings(first);
        BukkitFreelancer.saveYaml(path, settings);
        event.reply("Selected: "+first).setEphemeral(true).queue();
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot())
            return;
        if (!event.isFromType(ChannelType.PRIVATE))
            return;
        event.getChannel().sendTyping().queue();
        String userId = event.getAuthor().getId();
        String request = getRequest(event);
        Result<String> output = handler.getBot().help(request, userId);
        String content = output.content();
        List<ToolExecution> toolExecutions = output.toolExecutions();
        for (ToolExecution toolExecution : toolExecutions) {
            ToolExecutionRequest executionRequest = toolExecution.request();
            String requestName = executionRequest.name();
            switch (requestName.toLowerCase(Locale.ROOT)) {
                case "codenewplugin", "editcurrentplugin" -> {
                    return;
                }
            }
        }
        ResponseSender.ofUserId(userId, sender->{
            sender.sendMessage(content);
        });
    }

    @NotNull
    private static String getRequest(MessageReceivedEvent event) {
        String messageContent = event.getMessage().getContentRaw();
        Message referencedMessage = event.getMessage().getReferencedMessage();
        String request = messageContent;
        if (referencedMessage != null) {
            String replyContent = referencedMessage.getContentRaw();
            String authorName = referencedMessage.getAuthor().getName();

            request = """
            --- REPLY CONTEXT ---
            The user is replying to a previous message.
            Author of that message: %s
            Content being replied to:
            "%s"
            ---------------------
            New instruction/request from user:
            %s
            """.formatted(authorName, replyContent, messageContent);
        }
        return request;
    }

    public JDA getJDA() {
        return JDA;
    }

    public AgentHandler getAgentHandler() {
        return handler;
    }

    public void reload(){
        BukkitFreelancer.reload();
        handler = new AgentHandler();
    }

    public static DiscordBot getInstance(){
        return instance;
    }
}
