package io.github.anjoismysign.bukkitfreelancer;

import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.utils.FileUpload;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.function.Consumer;

public interface ResponseSender {
    static ResponseSender ofUserId(@NotNull String userId){
        User user = DiscordBot.getInstance().getJDA().retrieveUserById(userId).complete();
        return new ResponseSender() {
            @Override
            public void sendMessage(String message) {
                user.openPrivateChannel().queue(channel->{
                    if (message.length() <= 2000) {
                        channel.sendMessage(message).queue();
                    } else {
                        FileUpload file = FileUpload.fromData(message.getBytes(), "log.txt");
                        channel.sendMessage("Log was too long for Discord, see attached file:")
                                .addFiles(file)
                                .queue();
                    }
                });
            }

            @Override
            public void sendFile(File file, String message) {
                user.openPrivateChannel().queue(channel -> channel.sendMessage(message)
                        .addFiles(FileUpload.fromData(file))
                        .queue());
            }

            @Override
            public void sendFileUpload(FileUpload fileUpload, String message) {
                user.openPrivateChannel().queue(channel -> channel.sendMessage(message)
                        .addFiles(fileUpload)
                        .queue());
            }
        };
    }

    static void ofUserId(@NotNull String userId,
                         @NotNull Consumer<ResponseSender> consumer){
        DiscordBot.getInstance().getJDA().retrieveUserById(userId).queue(user -> {
            consumer.accept(new ResponseSender() {
                @Override
                public void sendMessage(String message) {
                    user.openPrivateChannel().queue(channel->{
                        if (message.length() <= 2000) {
                            channel.sendMessage(message).queue();
                        } else {
                            FileUpload file = FileUpload.fromData(message.getBytes(), "log.txt");
                            channel.sendMessage("Log was too long for Discord, see attached file:")
                                    .addFiles(file)
                                    .queue();
                        }
                    });
                }

                @Override
                public void sendFile(File file, String message) {
                    user.openPrivateChannel().queue(channel -> channel.sendMessage(message)
                            .addFiles(FileUpload.fromData(file))
                            .queue());
                }

                @Override
                public void sendFileUpload(FileUpload fileUpload, String message) {
                    user.openPrivateChannel().queue(channel -> channel.sendMessage(message)
                            .addFiles(fileUpload)
                            .queue());
                }
            });
        }, BukkitFreelancer::log);
    }

    void sendMessage(String message);

    void sendFile(File file, String message);

    void sendFileUpload(FileUpload fileUpload, String message);
}
