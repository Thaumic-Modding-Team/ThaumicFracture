package mod.emt.thaumicfracture.commands.subcommand;

import com.google.common.collect.Lists;
import com.invadermonky.thaumicapi.commands.ISubCommand;
import mod.emt.thaumicfracture.dimension.world.OreVeinGenerator;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Collections;
import java.util.List;

public class SubCommandReload implements ISubCommand {
    @Override
    public String getSubCommand() {
        return "reload";
    }

    @Override
    public int getMinCommandLength() {
        return 2;
    }

    @Override
    public int getMaxCommandLength() {
        return 2;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
        if(args.length == 2) {
            return Lists.newArrayList("oreGen");
        }
        return Collections.emptyList();
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        // /tfrac reload oreGen
        String command = args[1];
        if (command.equals("oreGen")) {
            OreVeinGenerator.loadOreGenSettingsFromConfig();
            sender.sendMessage(new TextComponentTranslation("command.thaumicfracture:reload.ore_gen.success"));
        } else {
            throw new CommandException(new TextComponentTranslation("command.thaumicfracture:reload.invalid").getFormattedText());
        }
    }
}
