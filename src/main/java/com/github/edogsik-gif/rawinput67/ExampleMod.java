package com.github.edogsikgif.rawinput67;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = "rawinput67", name = "RawInput 1.8.9", version = "1.0", clientSideOnly = true)
public class ExampleMod {

    public static RawMouseHelper rawMouseHelper;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        rawMouseHelper = new RawMouseHelper();
        Minecraft.getMinecraft().mouseHelper = rawMouseHelper;

        ClientCommandHandler.instance.registerCommand(new CommandBase() {
            @Override
            public String getCommandName() {
                return "rescan";
            }

            @Override
            public String getCommandUsage(ICommandSender sender) {
                return "/rescan";
            }

            @Override
            public int getRequiredPermissionLevel() {
                return 0;
            }

            @Override
            public void processCommand(ICommandSender sender, String[] args) {
                rawMouseHelper.rescan();
                sender.addChatMessage(new ChatComponentText("§a[RawInput] §fМышь переподключена!"));
            }
        });
    }
}
