package io.github.anjoismysign.bukkitfreelancer.listener;

import io.github.anjoismysign.bukkitfreelancer.DiscordBot;
import io.github.anjoismysign.bukkitfreelancer.tool.CompilerTool;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.util.List;

public class WorkspaceListener extends ListenerAdapter {
    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        if (!event.getName().equalsIgnoreCase("workspace"))
            return;

        if (event.isFromGuild()) {
            event.reply("This command can only be used through DM.").setEphemeral(true).queue();
            return;
        }

        String userId = event.getUser().getId();
        CompilerTool compilerTool = CompilerTool.getInstance();
        List<String> projects = compilerTool.listProjects(userId);

        if (projects.isEmpty()) {
            event.reply("You have not created any projects yet.")
                    .setEphemeral(true)
                    .queue();
            return;
        }

        StringSelectMenu menu = StringSelectMenu.create(DiscordBot.PLUGINS_LIST_MENU_ID)
                .setPlaceholder("Select a project...")
                .addOptions(projects.stream()
                        .map(projectName -> net.dv8tion.jda.api.components.selections.SelectOption.of(projectName, projectName))
                        .toList())
                .build();

        event.reply("Your available projects:")
                .addComponents(ActionRow.of(menu))
                .setEphemeral(true)
                .queue();
    }
}