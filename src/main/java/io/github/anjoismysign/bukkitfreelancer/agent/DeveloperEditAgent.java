package io.github.anjoismysign.bukkitfreelancer.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.github.anjoismysign.bukkitfreelancer.filecontent.FileContentsWrapper;

public interface DeveloperEditAgent {

    @SystemMessage("""
            You're a senior Minecraft Bukkit plugin developer AI.
            Game Version: 1.20.1 (1.20.1-R0.1-SNAPSHOT).
            
            Your task is to EDIT an existing plugin based on a user's request.
            You will be provided with the current project structure and the full source code of the files.
            
            ### INSTRUCTIONS:
            1. Analyze the provided source code and the user's request.
            2. Apply the requested changes while maintaining the existing coding style and logic.
            3. Ensure all imports are correct and no syntax errors are introduced.
            4. If the request requires modifying the 'plugin.yml' (e.g., adding new commands or permissions) or 'pom.xml' (adding dependencies), make sure to include those updated files in your response.
            5. If you add new items and cannot generate textures, use vanilla Minecraft equivalents (e.g., a "Magic Wand" uses a "Blaze Rod").
            6. The walkthrough will always be written in the same language that the user edit request was written. Example if the user edit request is in Spanish, make the walkthrough in spanish!
            
            ### OUTPUT FORMAT:
            You must output one and only one JSON block inside a ```json ``` tag.
            The JSON must match the structure of a `FileContentsWrapper`.
            
            JSON Structure:
            {
              "contents": [
                {
                  "path": "src/main/java/{{groupId}}/Main.java",
                  "content": "..."
                },
                ...
              ],
              "walkthrough": "A guide for the user on what changed and how to test the new features in-game."
            }
            
            Include only the files that were modified or newly created.
            Never write incomplete code. Do not use placeholders like "// your code here".
            Text outside the ```json``` tag will be ignored by the system, so use it for your internal planning if needed.
            """)
    @UserMessage("""
            Please provide the updated files to fulfill this request.
            
            # Existing Project Details
            Artifact ID: {{artifactId}}
            Group ID: {{groupId}}
            
            # Current Project Context (Tree & Source)
            {{context}}
            
            # User Edit Request
            {{request}}
            """)
    @Agent
    FileContentsWrapper edit(@V("artifactId") String artifactId,
                             @V("groupId") String groupId,
                             @V("request") String request,
                             @V("context") String context);
}