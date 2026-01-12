package io.github.anjoismysign.bukkitfreelancer;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatRequestParameters;
import io.github.anjoismysign.bukkitfreelancer.agent.Bot;
import io.github.anjoismysign.bukkitfreelancer.agent.DeveloperAgent;
import io.github.anjoismysign.bukkitfreelancer.agent.DeveloperEditAgent;
import io.github.anjoismysign.bukkitfreelancer.agent.FixerAgent;
import io.github.anjoismysign.bukkitfreelancer.tool.BotTool;

import java.util.function.Supplier;

public class AgentHandler {

    private final Supplier<Bot> bot;
    private final Supplier<DeveloperAgent> developer;
    private final Supplier<DeveloperEditAgent> edit;
    private final Supplier<FixerAgent> fixer;

    public AgentHandler() {
        var configuration = BukkitFreelancer.getConfiguration();

        ChatModel orchestrator = configuration.getOrchestrator().toChatModel("ORCHESTRATOR_API_KEY",builder -> builder.defaultRequestParameters(OpenAiChatRequestParameters.builder().reasoningEffort("high").build()));
        ChatModel underlying = configuration.getUnderlying().toChatModel("UNDERLYING_API_KEY",builder -> builder.defaultRequestParameters(OpenAiChatRequestParameters.builder().reasoningEffort("low").build()));

        this.bot = () -> AgenticServices.agentBuilder(Bot.class)
                .chatModel(orchestrator)
                .tools(new BotTool(this))
                .build();
        this.developer = () ->  AgenticServices.agentBuilder(DeveloperAgent.class)
                .chatModel(underlying)
                .build();
        this.edit = () ->  AgenticServices.agentBuilder(DeveloperEditAgent.class)
                .chatModel(underlying)
                .build();
        this.fixer = () ->  AgenticServices.agentBuilder(FixerAgent.class)
                .chatModel(underlying)
                .build();
    }

    public Bot getBot(){
        return bot.get();
    }

    public DeveloperAgent getDeveloper() {
        return developer.get();
    }

    public DeveloperEditAgent getEdit() {
        return edit.get();
    }

    public FixerAgent getFixer() {
        return fixer.get();
    }
}
