package io.github.anjoismysign.bukkitfreelancer.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface WalkthroughAgent {

    @UserMessage("""
            You are a assisting a Bukkit plugin developer.
            Based on the source code that the Bukkit plugin developer created, you will output the plugin walkthrough.
            The walkthrough is a guide about how to use/test the plugin in game.
            
            Source code:
            {{code}}
            """)
    @Agent
    String walkthroughFromCode(@V("code") String request);
}
