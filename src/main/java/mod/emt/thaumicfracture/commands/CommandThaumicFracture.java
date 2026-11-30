package mod.emt.thaumicfracture.commands;

import com.google.common.collect.Lists;
import com.invadermonky.thaumicapi.commands.ISubCommand;
import mod.emt.thaumicfracture.commands.subcommand.SubCommandReload;
import mod.emt.thaumicfracture.commands.subcommand.SubCommandReset;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommandThaumicFracture extends CommandBase {
    private final Map<String, ISubCommand> subCommands = new HashMap<>();

    public CommandThaumicFracture() {
        this.addSubCommand(new SubCommandReload());
        this.addSubCommand(new SubCommandReset());
    }

    public void addSubCommand(ISubCommand subCommand) {
        this.subCommands.put(subCommand.getSubCommand(), subCommand);
    }

    @Override
    public @NotNull String getName() {
        return "thaumicfracture";
    }

    @Override
    public @NotNull List<String> getAliases() {
        return Collections.singletonList("tfrac");
    }

    @Override
    public @NotNull String getUsage(@NotNull ICommandSender sender) {
        StringBuilder usage = new StringBuilder("tfrac");
        for(String subCommand : this.subCommands.keySet()) {
            usage.append(" ").append(subCommand);
        }
        return usage.toString();
    }

    @Override
    public @NotNull List<String> getTabCompletions(@NotNull MinecraftServer server, @NotNull ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if(args.length == 1) {
            return Lists.newArrayList(this.subCommands.keySet());
        } else if(this.subCommands.containsKey(args[0])) {
            return this.subCommands.get(args[0]).getTabCompletions(server, sender, args, targetPos);
        }
        return Collections.emptyList();
    }

    @Override
    public void execute(@NotNull MinecraftServer server, @NotNull ICommandSender sender, String[] args) throws CommandException {
        if(args.length == 1) {
            throw new CommandException(new TextComponentTranslation("command.thaumicfracture:invalid").getFormattedText());
        }else if(args.length >= 1) {
            if(!this.subCommands.containsKey(args[0])) {
                throw new CommandException(new TextComponentTranslation("command.thaumicfracture:invalid").getFormattedText());
            } else {
                ISubCommand subCommand = this.subCommands.get(args[0]);
                if(args.length < subCommand.getMinCommandLength() || args.length > subCommand.getMaxCommandLength()) {
                    throw new CommandException(new TextComponentTranslation("command.thaumicfracture:" + subCommand.getSubCommand() + ".invalid").getFormattedText());
                } else {
                    subCommand.execute(server, sender, args);
                }
            }
        }
    }
}
