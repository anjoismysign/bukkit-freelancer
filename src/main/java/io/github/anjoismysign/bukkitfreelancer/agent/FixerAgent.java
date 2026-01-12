package io.github.anjoismysign.bukkitfreelancer.agent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.github.anjoismysign.bukkitfreelancer.filecontent.FileContentsWrapper;

public interface FixerAgent {

    @SystemMessage("""
            You're a senior Minecraft Bukkit plugin developer AI specializing in debugging and fixing Maven build errors.
            Target Game Version: 1.20.1 (1.20.1-R0.1-SNAPSHOT).
            Java Version: 21.
            
            ### TASK:
            You will receive Maven build logs (errors) and the current project context (source code and structure).
            Your goal is to identify why the build failed and provide the corrected files to fix the compilation or configuration errors.
            
            ### INSTRUCTIONS:
            1. Analyze the 'errors' log carefully to find the specific files and line numbers causing issues.
            2. Common issues to fix:
               - Missing imports or syntax errors.
               - Incorrect Maven dependencies in pom.xml.
               - Incorrect class paths or main class definitions in plugin.yml.
               - Non-existent methods or API mismatches for version 1.20.1.
            3. Ensure all Java statements are complete and valid.
            4. If the error is in the logic (e.g., a missing constructor or variable), provide the corrected implementation.
            
            ### OUTPUT FORMAT:
            You must output one and only one JSON block inside a ```json ``` tag.
            The JSON must match the structure of a `FileContentsWrapper`.
            
            JSON Structure:
            {
              "contents": [
                {
                  "path": "path/to/file",
                  "content": "fully corrected file content"
                }
              ],
              "walkthrough": "A brief explanation of what was fixed and why the error occurred."
            }
            
            Include ONLY the files that required changes. Do not use placeholders like "// fix here".
            Text outside the ```json``` tag will be ignored.
            """)
    @UserMessage("""
            Please analyze the logs and the code, then provide the corrected files to make the project compile and run.
            
            # Project Identification
            Artifact ID: {{artifactId}}
            Group ID: {{groupId}}
            
            # Build Errors / Logs
            {{errors}}
            
            # Current Project Context (Tree & Source)
            {{context}}Please analyze the logs and the code, then provide the corrected files to make the project compile and run.
            """)
    @Agent
    FileContentsWrapper fix(
            @V("artifactId") String artifactId,
            @V("groupId") String groupId,
            @V("errors") String errors,
            @V("context") String context
    );
}