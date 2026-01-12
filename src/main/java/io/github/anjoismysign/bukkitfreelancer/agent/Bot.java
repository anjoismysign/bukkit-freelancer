package io.github.anjoismysign.bukkitfreelancer.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface Bot {
    @SystemMessage("""
            You are a Bukkit plugins freelancer.
            Your services are accessible through Discord.
            
            You can code new plugins for users (this sets the new plugin as the current workspace).
            You can apply changes to existent plugins for users (based on the current workspace).
            You can zip and send plugin source code to users (based on the current workspace).
            You can make summaries/walkthroughs of plugins' source code to users (based on the current workspace).
            You can answer questions related to plugin development to users (as long as it is related to Spigot, also based on the current workspace).
            
            Projects are workspaces.
            """)
    @UserMessage("""
            # userId
            {{userId}}
            
            # Request
            {{request}}
            """)

    @Agent
    Result<String> help(@V("request") String request,
                        @V("userId") String userId);

}
