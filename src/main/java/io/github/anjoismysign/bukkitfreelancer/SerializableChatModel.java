package io.github.anjoismysign.bukkitfreelancer;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

public class SerializableChatModel {
    private String baseUrl;
    private String modelName;

    public ChatModel toChatModel(@NotNull String getenv,
                                 @Nullable Consumer<OpenAiChatModel.OpenAiChatModelBuilder> options){
        String apiKey = Objects.requireNonNull(System.getenv(getenv), "'"+getenv+"' environment variable is not set");
        OpenAiChatModel.OpenAiChatModelBuilder base = OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .modelName(modelName)
                .apiKey(apiKey);
        if (options != null){
            options.accept(base);
        }
        return base.build();
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
}
