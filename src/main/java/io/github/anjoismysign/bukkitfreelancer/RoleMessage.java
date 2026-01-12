package io.github.anjoismysign.bukkitfreelancer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessageType;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public record RoleMessage(String role, String content) {

    public static List<RoleMessage> listOf(ChatMemoryStore store, int memory){
        List<RoleMessage> list = new ArrayList<>();
        store.getMessages(memory).forEach(chatMessage -> {
            String role;
            String message;
            if (chatMessage.type() == ChatMessageType.AI){
                role = "assistant";
                message = ((AiMessage) chatMessage).text();
            }
            else if (chatMessage.type() == ChatMessageType.USER){
                role = "user";
                message = ((UserMessage) chatMessage).singleText();
            }
            else {
                return;
            }
            list.add(new RoleMessage(role, message));
        });
        return List.copyOf(list);
    }

    public static void save(List<RoleMessage> list, Path directory, String fileName){
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            String json = gson.toJson(list);
            if (directory.toFile().exists()) {
                Files.writeString(directory.resolve(fileName), json,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            } else {
                BukkitFreelancer.log(json);
            }
        } catch (IOException exception) {
            BukkitFreelancer.log(exception);
        }
    }

}
