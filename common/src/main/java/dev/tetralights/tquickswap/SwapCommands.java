package dev.tetralights.tquickswap;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

public final class SwapCommands {
    private SwapCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(root());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> root() {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("swap")
            .executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                LangHelper.ensureLanguageAvailable(p.getServer(), p.clientInformation().language());
                DualStore store = DualStore.of(ctx.getSource().getServer());
                ProfileType current = store.last(p.getUUID());
                ProfileType target = (current == ProfileType.CREATIVE) ? ProfileType.SURVIVAL : ProfileType.CREATIVE;
                ProfileOps.swapTo(p, target, store);
                ctx.getSource().sendSuccess(() -> LangHelper.tr(p, "message.tquickswap.switched", target.displayName()).withStyle(ChatFormatting.AQUA), true);
                return 1;
            })
            .then(Commands.literal("status").executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                LangHelper.ensureLanguageAvailable(p.getServer(), p.clientInformation().language());
                var server = ctx.getSource().getServer();
                DualStore store = DualStore.of(server);
                ProfileType current = store.last(p.getUUID());

                Component survPrimary = timestampComponent(p, store.lastModified(p.getUUID(), ProfileType.SURVIVAL), ChatFormatting.GRAY);
                Component survB1 = timestampComponent(p, store.lastBackupModified(p.getUUID(), ProfileType.SURVIVAL, 1), ChatFormatting.DARK_AQUA);
                Component survB2 = timestampComponent(p, store.lastBackupModified(p.getUUID(), ProfileType.SURVIVAL, 2), ChatFormatting.DARK_AQUA);
                Component creatPrimary = timestampComponent(p, store.lastModified(p.getUUID(), ProfileType.CREATIVE), ChatFormatting.GRAY);
                Component creatB1 = timestampComponent(p, store.lastBackupModified(p.getUUID(), ProfileType.CREATIVE, 1), ChatFormatting.DARK_AQUA);
                Component creatB2 = timestampComponent(p, store.lastBackupModified(p.getUUID(), ProfileType.CREATIVE, 2), ChatFormatting.DARK_AQUA);

                ctx.getSource().sendSuccess(() -> titleKey(p, "command.tquickswap.status.title"), false);
                ctx.getSource().sendSuccess(() -> infoLine(p, "command.tquickswap.status.current", colored(current.displayName(), ChatFormatting.AQUA)), false);
                ctx.getSource().sendSuccess(() -> infoLine(p, "command.tquickswap.status.saved_survival", survPrimary), false);
                ctx.getSource().sendSuccess(() -> infoLine(p, "command.tquickswap.status.backups_survival", survB1, survB2), false);
                ctx.getSource().sendSuccess(() -> infoLine(p, "command.tquickswap.status.saved_creative", creatPrimary), false);
                ctx.getSource().sendSuccess(() -> infoLine(p, "command.tquickswap.status.backups_creative", creatB1, creatB2), false);
                return 1;
            }))
            .then(Commands.literal("help").executes(ctx -> {
                var src = ctx.getSource();
                ServerPlayer p = src.getPlayer();
                LangHelper.ensureLanguageAvailable(src.getServer(), p != null ? p.clientInformation().language() : null);

                src.sendSuccess(() -> titleKey(p, "command.tquickswap.help.title"), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.help.summary"), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.help.usage"), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.help.examples"), false);
                src.sendSuccess(() -> link("Source ", "https://github.com/COMPANYNAMEHERE/TQuickSwap", LangHelper.tr(p, "menu.tquickswap.button.click")), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.help.config"), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.help.menu"), false);
                return 1;
            }))
            .then(Commands.literal("menu").executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                LangHelper.ensureLanguageAvailable(p.getServer(), p.clientInformation().language());
                var server = ctx.getSource().getServer();
                DualStore store = DualStore.of(server);
                ProfileType current = store.last(p.getUUID());
                ProfileType target = current == ProfileType.CREATIVE ? ProfileType.SURVIVAL : ProfileType.CREATIVE;
                boolean canConfigure = ctx.getSource().hasPermission(3);

                ctx.getSource().sendSuccess(() -> titleKey(p, "command.tquickswap.menu.title"), false);
                ctx.getSource().sendSuccess(() -> infoLine(p, "command.tquickswap.menu.current", colored(current.displayName(), ChatFormatting.AQUA)), false);
                        ctx.getSource().sendSuccess(() -> commandLink(p, LangHelper.tr(p, "command.tquickswap.menu.switch", target.displayName()), "/swap " + target.commandKey(), ChatFormatting.GOLD), false);

                ctx.getSource().sendSuccess(() -> toggleLine(p, "command.tquickswap.menu.toggle.gamemode", Config.switchGamemodeOnSwap(), "/swap config gamemode", canConfigure), false);
                ctx.getSource().sendSuccess(() -> toggleLine(p, "command.tquickswap.menu.toggle.alerts", Config.notifyOnSwap(), "/swap config alerts", canConfigure), false);
                ctx.getSource().sendSuccess(() -> toggleLine(p, "command.tquickswap.menu.toggle.backupalerts", Config.notifyOnBackupRestore(), "/swap config backupalerts", canConfigure), false);

                ctx.getSource().sendSuccess(() -> titleKey(p, "command.tquickswap.menu.snapshots"), false);
                ctx.getSource().sendSuccess(() -> backupLine(p, store, ProfileType.SURVIVAL, canConfigure), false);
                ctx.getSource().sendSuccess(() -> backupLine(p, store, ProfileType.CREATIVE, canConfigure), false);
                return 1;
            }))
            .then(Commands.literal("stats").executes(ctx -> {
                SwapMetrics.ComponentData data = SwapMetrics.componentData();
                var src = ctx.getSource();
                ServerPlayer p = src.getPlayer();
                LangHelper.ensureLanguageAvailable(src.getServer(), p != null ? p.clientInformation().language() : null);

                boolean isOp = src.hasPermission(3);
                src.sendSuccess(() -> titleKey(p, "command.tquickswap.stats.title"), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.total", literal(data.totalSwaps())), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.survival", literal(data.swapsToSurvival())), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.creative", literal(data.swapsToCreative())), false);
                src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.distance", literal(data.lastSwapDistance())), false);

                if (isOp) {
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.backups", literal(data.backupsUsed())), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.backups.corrupt", literal(data.backupsDueToCorruption())), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.backups.missing", literal(data.backupsDueToMissing())), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.corrupt.primary", literal(data.primaryCorruptionDetected())), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.corrupt.backup", literal(data.backupCorruptionDetected())), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.manual", literal(data.manualRestores())), false);
                } else {
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.backups", literal(data.backupsUsed())), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.manual", literal(data.manualRestores())), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.stats.notice.ops"), false);
                }
                return 1;
            }))
            .then(Commands.literal("config")
                .executes(ctx -> {
                    if (!ctx.getSource().hasPermission(3)) {
                        ServerPlayer p = ctx.getSource().getPlayer();
                        LangHelper.ensureLanguageAvailable(ctx.getSource().getServer(), p != null ? p.clientInformation().language() : null);
                        ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.only_ops", "/swap config").withStyle(ChatFormatting.RED));
                        return 0;
                    }
                    var src = ctx.getSource();
                    ServerPlayer p = src.getPlayer();
                    LangHelper.ensureLanguageAvailable(src.getServer(), p != null ? p.clientInformation().language() : null);

                    src.sendSuccess(() -> titleKey(p, "command.tquickswap.config.title"), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.config.usage"), false);
                    src.sendSuccess(() -> configEntry(p, "command.tquickswap.menu.toggle.gamemode", Config.switchGamemodeOnSwap()), false);
                    src.sendSuccess(() -> configEntry(p, "command.tquickswap.menu.toggle.alerts", Config.notifyOnSwap()), false);
                    src.sendSuccess(() -> configEntry(p, "command.tquickswap.menu.toggle.backupalerts", Config.notifyOnBackupRestore()), false);
                    return 1;
                })
                .then(Commands.literal("help").executes(ctx -> {
                    if (!ctx.getSource().hasPermission(3)) {
                        ServerPlayer p = ctx.getSource().getPlayer();
                        LangHelper.ensureLanguageAvailable(ctx.getSource().getServer(), p != null ? p.clientInformation().language() : null);
                        ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.only_ops", "/swap config help").withStyle(ChatFormatting.RED));
                        return 0;
                    }
                    var src = ctx.getSource();
                    ServerPlayer p = src.getPlayer();
                    LangHelper.ensureLanguageAvailable(src.getServer(), p != null ? p.clientInformation().language() : null);

                    src.sendSuccess(() -> titleKey(p, "command.tquickswap.config.title"), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.config.help.gamemode"), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.config.help.alerts"), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.config.help.backup"), false);
                    src.sendSuccess(() -> infoLine(p, "command.tquickswap.config.help.reload"), false);
                    return 1;
                }))
                .then(Commands.literal("gamemode").executes(ctx -> {
                    if (!ctx.getSource().hasPermission(3)) {
                        ServerPlayer p = ctx.getSource().getPlayer();
                        LangHelper.ensureLanguageAvailable(ctx.getSource().getServer(), p != null ? p.clientInformation().language() : null);
                        ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.only_ops", "/swap config gamemode").withStyle(ChatFormatting.RED));
                        return 0;
                    }
                    boolean now = Config.toggleSwitchGamemodeOnSwap();
                    ServerPlayer p = ctx.getSource().getPlayer();
                    ctx.getSource().sendSuccess(() -> LangHelper.tr(p, "command.tquickswap.config.gamemode", boolWord(p, now).copy().withStyle(ChatFormatting.AQUA)), true);
                    return 1;
                }))
                .then(Commands.literal("alerts").executes(ctx -> {
                    if (!ctx.getSource().hasPermission(3)) {
                        ServerPlayer p = ctx.getSource().getPlayer();
                        LangHelper.ensureLanguageAvailable(ctx.getSource().getServer(), p != null ? p.clientInformation().language() : null);
                        ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.only_ops", "/swap config alerts").withStyle(ChatFormatting.RED));
                        return 0;
                    }
                    boolean now = Config.toggleNotifyOnSwap();
                    ServerPlayer p = ctx.getSource().getPlayer();
                    ctx.getSource().sendSuccess(() -> LangHelper.tr(p, "command.tquickswap.config.alerts", boolWord(p, now).copy().withStyle(ChatFormatting.AQUA)), true);
                    return 1;
                }))
                .then(Commands.literal("backupalerts").executes(ctx -> {
                    if (!ctx.getSource().hasPermission(3)) {
                        ServerPlayer p = ctx.getSource().getPlayer();
                        LangHelper.ensureLanguageAvailable(ctx.getSource().getServer(), p != null ? p.clientInformation().language() : null);
                        ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.only_ops", "/swap config backupalerts").withStyle(ChatFormatting.RED));
                        return 0;
                    }
                    boolean now = Config.toggleNotifyOnBackupRestore();
                    ServerPlayer p = ctx.getSource().getPlayer();
                    ctx.getSource().sendSuccess(() -> LangHelper.tr(p, "command.tquickswap.config.backupalerts", boolWord(p, now).copy().withStyle(ChatFormatting.AQUA)), true);
                    return 1;
                }))
                .then(Commands.literal("reload").executes(ctx -> {
                    if (!ctx.getSource().hasPermission(3)) {
                        ServerPlayer p = ctx.getSource().getPlayer();
                        LangHelper.ensureLanguageAvailable(ctx.getSource().getServer(), p != null ? p.clientInformation().language() : null);
                        ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.only_ops", "/swap config reload").withStyle(ChatFormatting.RED));
                        return 0;
                    }
                    Config.reload();
                    ServerPlayer p = ctx.getSource().getPlayer();
                    ctx.getSource().sendSuccess(() -> LangHelper.tr(p, "command.tquickswap.config.reloaded").withStyle(ChatFormatting.AQUA), true);
                    return 1;
                }))
            )
            .then(Commands.literal("restore")
                .then(Commands.argument("profile", StringArgumentType.word())
                    .suggests((c, b) -> {
                        b.suggest("survival");
                        b.suggest("creative");
                        return b.buildFuture();
                    })
                    .then(Commands.argument("slot", IntegerArgumentType.integer(1, 2))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            LangHelper.ensureLanguageAvailable(p.getServer(), p.clientInformation().language());

                            if (!ctx.getSource().hasPermission(3)) {
                                ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.only_ops", "/swap restore").withStyle(ChatFormatting.RED));
                                return 0;
                            }
                            String profileRaw = StringArgumentType.getString(ctx, "profile").toUpperCase(Locale.ROOT);
                            ProfileType profile;
                            try {
                                profile = ProfileType.valueOf(profileRaw);
                            } catch (IllegalArgumentException ex) {
                                ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.profile.unknown", profileRaw.toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.RED));
                                return 0;
                            }
                            int slot = IntegerArgumentType.getInteger(ctx, "slot");
                            DualStore store = DualStore.of(ctx.getSource().getServer());
                            ProfileType activeBefore = store.last(p.getUUID());
                            var restored = store.restoreBackup(p.getUUID(), profile, slot);
                            if (restored.isEmpty()) {
                                ctx.getSource().sendFailure(LangHelper.tr(p, "command.tquickswap.backup.none", slot, profile.displayName()).withStyle(ChatFormatting.RED));
                                return 0;
                            }

                            if (activeBefore == profile) {
                                ProfileOps.apply(p, restored.get());
                                ctx.getSource().sendSuccess(() -> LangHelper.tr(p, "command.tquickswap.backup.applied", slot, profile.displayName()).withStyle(ChatFormatting.AQUA), true);
                                p.sendSystemMessage(LangHelper.tr(p, "message.tquickswap.backup_manual", slot, profile.displayName()).withStyle(ChatFormatting.GOLD));
                            } else {
                                ctx.getSource().sendSuccess(() -> LangHelper.tr(p, "command.tquickswap.backup.restored", slot, profile.displayName(), profile.commandKey()).withStyle(ChatFormatting.GRAY), false);
                            }
                            return 1;
                        })
                    )
                )
            )
            .then(Commands.argument("mode", StringArgumentType.word())
                .suggests((c, b) -> {
                    b.suggest("survival");
                    b.suggest("creative");
                    return b.buildFuture();
                })
                .executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    LangHelper.ensureLanguageAvailable(p.getServer(), p.clientInformation().language());
                    ProfileType target = ProfileType.valueOf(StringArgumentType.getString(ctx, "mode").toUpperCase(Locale.ROOT));
                    DualStore store = DualStore.of(ctx.getSource().getServer());
                    ProfileOps.swapTo(p, target, store);
                    ctx.getSource().sendSuccess(() -> LangHelper.tr(p, "message.tquickswap.switched", target.displayName()).withStyle(ChatFormatting.AQUA), true);
                    return 1;
                })
            );

        return root;
    }

    private static Component titleKey(ServerPlayer p, String key) {
        return Component.literal("== ").withStyle(ChatFormatting.DARK_GRAY)
            .append(LangHelper.tr(p, key).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
            .append(Component.literal(" ==").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static MutableComponent infoLine(ServerPlayer p, String key, Object... args) {
        return LangHelper.tr(p, key, args).withStyle(ChatFormatting.GRAY);
    }

    private static Component link(String prefix, String url, Component suffix) {
        return Component.literal(prefix).withStyle(ChatFormatting.GRAY)
            .append(Component.literal(url)
                .setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)
                    .withUnderlined(true)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url))))
            .append(Component.literal(" ").withStyle(ChatFormatting.DARK_GRAY))
            .append(suffix.copy().withStyle(ChatFormatting.DARK_GRAY));
    }

    private static Component commandLink(ServerPlayer p, Component label, String command, ChatFormatting color) {
        MutableComponent base = label.copy().withStyle(style -> style
            .withColor(color)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                LangHelper.tr(p, "command.tquickswap.menu.button_hint", command)))
        );
        return base.append(Component.literal(" "))
            .append(LangHelper.tr(p, "menu.tquickswap.button.click").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static Component toggleLine(ServerPlayer p, String labelKey, boolean value, String command, boolean canToggle) {
        MutableComponent state = stateLabel(p, value)
            .withStyle(style -> style
                .withColor(value ? ChatFormatting.GREEN : ChatFormatting.RED)
                .withBold(true));
        if (canToggle) {
            state = state.withStyle(style -> style
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    LangHelper.tr(p, "command.tquickswap.menu.button_hint", command)))
            );
        }
        return LangHelper.tr(p, "command.tquickswap.config.entry",
            LangHelper.tr(p, labelKey), state).withStyle(ChatFormatting.GRAY);
    }

    private static Component configEntry(ServerPlayer p, String labelKey, boolean value) {
        return LangHelper.tr(p, "command.tquickswap.config.entry",
            LangHelper.tr(p, labelKey), boolWord(p, value).copy().withStyle(ChatFormatting.AQUA))
            .withStyle(ChatFormatting.GRAY);
    }

    private static Component backupLine(ServerPlayer player, DualStore store, ProfileType profile, boolean canRestore) {
        Component primary = timestampComponent(player, store.lastModified(player.getUUID(), profile), ChatFormatting.AQUA);
        Component b1 = timestampComponent(player, store.lastBackupModified(player.getUUID(), profile, 1), ChatFormatting.DARK_AQUA);
        Component b2 = timestampComponent(player, store.lastBackupModified(player.getUUID(), profile, 2), ChatFormatting.DARK_AQUA);

        MutableComponent base = infoLine(player, "command.tquickswap.menu.snapshot.line",
            colored(profile.displayName(), ChatFormatting.GRAY), primary, b1, b2).copy();

        if (canRestore) {
            base = base
                .append(Component.literal("  "))
                .append(restoreButton(player, profile, 1))
                .append(Component.literal(" "))
                .append(restoreButton(player, profile, 2));
        }
        return base;
    }

    private static Component restoreButton(ServerPlayer p, ProfileType profile, int slot) {
        String cmd = "/swap restore " + profile.commandKey() + " " + slot;
        return LangHelper.tr(p, "command.tquickswap.menu.snapshot.button", slot)
            .setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    LangHelper.tr(p, "command.tquickswap.menu.button_hint", cmd))));
    }

    private static Component boolWord(ServerPlayer p, boolean value) {
        return LangHelper.tr(p, value ? "message.tquickswap.enabled" : "message.tquickswap.disabled");
    }

    private static MutableComponent stateLabel(ServerPlayer p, boolean value) {
        return LangHelper.tr(p, value ? "message.tquickswap.state.on" : "message.tquickswap.state.off");
    }

    private static Component colored(Component component, ChatFormatting color) {
        return component.copy().withStyle(color);
    }

    private static Component literal(String value) {
        return Component.literal(value).withStyle(ChatFormatting.AQUA);
    }

    private static Component timestampComponent(ServerPlayer p, Optional<Instant> instant, ChatFormatting color) {
        MutableComponent base = instant.map(i -> Component.literal(fmtInstant(i))).orElseGet(() -> LangHelper.tr(p, "message.tquickswap.never"));
        return base.withStyle(color);
    }

    private static String fmtInstant(java.time.Instant i) {
        return java.time.ZonedDateTime.ofInstant(i, java.time.ZoneId.systemDefault())
            .toLocalDateTime().toString();
    }
}
