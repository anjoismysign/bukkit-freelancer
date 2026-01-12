package io.github.anjoismysign.bukkitfreelancer.listener;

import io.github.anjoismysign.bukkitfreelancer.DiscordBot;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class ReloadListener extends ListenerAdapter {
  @Override
  public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
    if (!event.getName().equalsIgnoreCase("reload"))
      return;
    if (!event.isFromGuild()) {
      event.reply("This command can only be used in a server.").setEphemeral(true).queue();
      return;
    }
    if (!event.getMember().hasPermission(Permission.ADMINISTRATOR)) {
      event.reply("You do not have permission to use this command.").setEphemeral(true).queue();
      return;
    }
    DiscordBot.getInstance().reload();
    String message = "Configuration reloaded!";
    event.reply(message).queue();
  }
}