package com.invbuttons;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * /invbuttons add <command>   -> haath me jo item hai wo icon banega
 * /invbuttons list | remove <n> | icon <n> | style <n> <0-4> | size <n> <10-32>
 * /invbuttons command <n> <cmd> | name <n> <text>
 * /invbuttons edit | toggle | containers | reset
 * /invbuttons (ya /invbutton, /ib) bina argument -> settings GUI khulti hai
 */
public class InvButtonsCommand {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var root = literal("invbuttons")
                    .then(literal("add").then(argument("command", StringArgumentType.greedyString())
                            .executes(c -> add(c.getSource(), StringArgumentType.getString(c, "command")))))
                    .then(literal("remove").then(argument("n", IntegerArgumentType.integer(1))
                            .executes(c -> remove(c.getSource(), IntegerArgumentType.getInteger(c, "n")))))
                    .then(literal("icon").then(argument("n", IntegerArgumentType.integer(1))
                            .executes(c -> icon(c.getSource(), IntegerArgumentType.getInteger(c, "n")))))
                    .then(literal("style").then(argument("n", IntegerArgumentType.integer(1))
                            .then(argument("id", IntegerArgumentType.integer(0, 4))
                                    .executes(c -> style(c.getSource(), IntegerArgumentType.getInteger(c, "n"),
                                            IntegerArgumentType.getInteger(c, "id"))))))
                    .then(literal("size").then(argument("n", IntegerArgumentType.integer(1))
                            .then(argument("px", IntegerArgumentType.integer(10, 32))
                                    .executes(c -> size(c.getSource(), IntegerArgumentType.getInteger(c, "n"),
                                            IntegerArgumentType.getInteger(c, "px"))))))
                    .then(literal("command").then(argument("n", IntegerArgumentType.integer(1))
                            .then(argument("cmd", StringArgumentType.greedyString())
                                    .executes(c -> setCommand(c.getSource(), IntegerArgumentType.getInteger(c, "n"),
                                            StringArgumentType.getString(c, "cmd"))))))
                    .then(literal("name").then(argument("n", IntegerArgumentType.integer(1))
                            .then(argument("text", StringArgumentType.greedyString())
                                    .executes(c -> setName(c.getSource(), IntegerArgumentType.getInteger(c, "n"),
                                            StringArgumentType.getString(c, "text"))))))
                    .then(literal("list").executes(c -> list(c.getSource())))
                    .then(literal("edit").executes(c -> edit(c.getSource())))
                    .then(literal("toggle").executes(c -> toggle(c.getSource())))
                    .then(literal("containers").executes(c -> containers(c.getSource())))
                    .then(literal("reset").executes(c -> reset(c.getSource())))
                    .then(literal("help").executes(c -> help(c.getSource())))
                    .executes(c -> gui());

            var node = dispatcher.register(root);
            // alias: /ib aur /invbutton (dono GUI kholte hain, aur baaki subcommands bhi chalte hain)
            dispatcher.register(literal("ib").executes(c -> gui()).redirect(node));
            dispatcher.register(literal("invbutton").executes(c -> gui()).redirect(node));
        });
    }

    private static void msg(FabricClientCommandSource s, String text) {
        s.sendFeedback(Text.literal("§6[InvButtons] §f" + text));
    }

    private static ButtonConfig.Entry get(FabricClientCommandSource s, int n) {
        List<ButtonConfig.Entry> l = ButtonConfig.get().buttons;
        if (n < 1 || n > l.size()) {
            msg(s, "§cButton #" + n + " nahi mila. /invbuttons list dekho.");
            return null;
        }
        return l.get(n - 1);
    }

    private static String heldItemId(FabricClientCommandSource s) {
        ItemStack st = s.getPlayer().getMainHandStack();
        if (st.isEmpty()) return "minecraft:paper";
        return Registries.ITEM.getId(st.getItem()).toString();
    }

    private static int add(FabricClientCommandSource s, String cmd) {
        if (cmd.startsWith("/")) cmd = cmd.substring(1);
        List<ButtonConfig.Entry> l = ButtonConfig.get().buttons;
        // naya button inventory ke right side me, baad me drag karke jaha chaho rakh lo
        ButtonConfig.Entry e = new ButtonConfig.Entry(cmd, cmd, heldItemId(s), 180, (l.size() % 8) * 22);
        l.add(e);
        ButtonConfig.save();
        msg(s, "Add hua: #" + l.size() + " /" + cmd + "  §7(/invbuttons edit se drag karo)");
        return 1;
    }

    private static int remove(FabricClientCommandSource s, int n) {
        ButtonConfig.Entry e = get(s, n);
        if (e == null) return 0;
        ButtonConfig.get().buttons.remove(e);
        ButtonConfig.save();
        msg(s, "Remove hua: " + e.name);
        return 1;
    }

    private static int icon(FabricClientCommandSource s, int n) {
        ButtonConfig.Entry e = get(s, n);
        if (e == null) return 0;
        e.item = heldItemId(s);
        ButtonConfig.save();
        msg(s, "Icon badla: " + e.item);
        return 1;
    }

    private static int setCommand(FabricClientCommandSource s, int n, String cmd) {
        ButtonConfig.Entry e = get(s, n);
        if (e == null) return 0;
        e.command = cmd.startsWith("/") ? cmd.substring(1) : cmd;
        ButtonConfig.save();
        msg(s, "#" + n + " ab chalayega: /" + e.command);
        return 1;
    }

    private static int setName(FabricClientCommandSource s, int n, String text) {
        ButtonConfig.Entry e = get(s, n);
        if (e == null) return 0;
        e.name = text;
        ButtonConfig.save();
        msg(s, "#" + n + " ka naam: " + text);
        return 1;
    }

    private static int style(FabricClientCommandSource s, int n, int id) {
        ButtonConfig.Entry e = get(s, n);
        if (e == null) return 0;
        e.style = id;
        ButtonConfig.save();
        msg(s, "Style = " + ButtonStyle.byId(id));
        return 1;
    }

    private static int size(FabricClientCommandSource s, int n, int px) {
        ButtonConfig.Entry e = get(s, n);
        if (e == null) return 0;
        e.size = px;
        ButtonConfig.save();
        msg(s, "Size = " + px);
        return 1;
    }

    private static int list(FabricClientCommandSource s) {
        List<ButtonConfig.Entry> l = ButtonConfig.get().buttons;
        if (l.isEmpty()) msg(s, "Koi button nahi hai.");
        for (int i = 0; i < l.size(); i++) {
            ButtonConfig.Entry e = l.get(i);
            msg(s, "#" + (i + 1) + " " + e.name + " -> /" + e.command + "  [" + e.item + ", "
                    + ButtonStyle.byId(e.style) + ", " + e.size + "px]");
        }
        return 1;
    }

    private static int edit(FabricClientCommandSource s) {
        InvButtonsMod.editMode = !InvButtonsMod.editMode;
        msg(s, InvButtonsMod.editMode
                ? "Edit mode §aON§f: inventory kholo, buttons ko drag karo."
                : "Edit mode §cOFF§f.");
        return 1;
    }

    private static int toggle(FabricClientCommandSource s) {
        ButtonConfig c = ButtonConfig.get();
        c.enabled = !c.enabled;
        ButtonConfig.save();
        msg(s, "Buttons " + (c.enabled ? "§aON" : "§cOFF"));
        return 1;
    }

    private static int containers(FabricClientCommandSource s) {
        ButtonConfig c = ButtonConfig.get();
        c.showInContainers = !c.showInContainers;
        ButtonConfig.save();
        msg(s, "Chest/container me buttons: " + (c.showInContainers ? "§aON" : "§cOFF"));
        return 1;
    }

    private static int reset(FabricClientCommandSource s) {
        ButtonConfig.reset();
        msg(s, "Default buttons restore ho gaye.");
        return 1;
    }

    private static int gui() {
        InvButtonsMod.openGui();
        return 1;
    }

    private static int help(FabricClientCommandSource s) {
        msg(s, "/invbuttons add <cmd> (haath ka item = icon)");
        msg(s, "/invbuttons list | remove <n> | icon <n> | style <n> <0-4> | size <n> <10-32>");
        msg(s, "/invbuttons command <n> <cmd> | name <n> <text>  (button edit karne ke liye)");
        msg(s, "/invbuttons edit (drag mode) | toggle | containers | reset");
        return 1;
    }
}
