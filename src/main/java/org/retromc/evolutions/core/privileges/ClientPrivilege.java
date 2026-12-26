package org.retromc.evolutions.core.privileges;

public enum ClientPrivilege {
    // Staff related privileges
    FLY("Fly", false, "Allows flight and setting flight speed.", "evolutions.client.fly"),
    FULLBRIGHT("Fullbright", false, "Allows overriding client-side light levels.", "evolutions.client.fullbright"),
    XRAY("X-Ray", false, "Allows seeing blocks and ores through walls.", "evolutions.client.xray"),
    FREECAM("Freecam", false, "Allows client-side clipping through walls and flight.", "evolutions.client.freecam"),
    WORLD_EDIT("World Edit", false, "Allows client-side world edit features.", "evolutions.client.world_edit"),
    VANISH("Vanish", false, "Allows going invisible in-game.", "evolutions.client.vanish"),
    PLAYER_COLLISIONS("Player Collisions", false, "Allows disabling player collisions.", "evolutions.client.player_collisions"),
    TRACERS("Tracers", false, "Allows drawing lines to specific entities.", "evolutions.client.tracers"),
    CLIPBOARDTP("ClipboardTP", false, "Allows copying tppos clipboard commands automatically.", "evolutions.client.clipboardtp"),
    QUICK_PLAYER_TELEPORT("Quick Player Teleport", false, "Allows teleporting directly to random players.", "evolutions.client.quick_player_teleport"),
    LOGBLOCK_QUERY("LogBlock Query", false, "Allows bulk client-side log block highlighting.", "evolutions.client.logblock_query"),
    LOGBLOCK_GHOST_BLOCKS("LogBlock Ghost Blocks", false, "Allows creating client-side ghost blocks from log block.", "evolutions.client.logblock_ghost_blocks"),
    LOGBLOCK_ROLLBACK("LogBlock Rollback", false, "Allows client-side log block rollback features.", "evolutions.client.logblock_rollback"),
    LMBD_EVIDENCE_UPLOAD("LMBD Evidence Upload", false, "Allows uploading evidence directly to the LMBD system.", "evolutions.client.lmbd.evidence_upload"),
    GRIEF_ALERT_HANDLER("Grief Alert Handler", false, "Allows querying, teleporting, and updating grief alerts.", "evolutions.client.grief_alert_handler"),
    STAFF_TELEPORT("Staff Teleport", false, "Allows teleporting to any specific coordinates.", "evolutions.client.staff_teleport"),
    GLOBAL_STAFF_CHAT("Global Staff Chat", false, "Allows sending and receiving staff chat over Global Communications.", "evolutions.client.global_staff_chat"),
    WORLD_DOWNLOAD("World Download", false, "Allows saving the server world the client loads to a singleplayer save.", "evolutions.client.world_download"),

    // Developer related privileges
    DEVELOPER("Developer", false, "Allows access to debug feature.", "evolutions.client.developer"),

    // Special rank privileges
    TIME_CONTROL("Time Control", false, "Allows overriding client-side world time.", "evolutions.client.time_control"),
    WEATHER_CONTROL("Weather Control", false, "Allows overriding client-side weather.", "evolutions.client.weather_control"),
    CHAT_COLOR("Chat Color", false, "Allows real-time chat input coloring.", "evolutions.client.chat_color"),
    CHAT_COLOR_RAINBOW("Rainbow Chat", false, "Allows sending rainbow (&r) chat messages.", "evolutions.client.chat_color.rainbow"),
    SIGN_COLOR("Sign Color", false, "Allows real-time sign input coloring.", "evolutions.client.sign_color"),
    SIGN_COLOR_RAINBOW("Rainbow Signs", false, "Allows rainbow (&r) text on signs.", "evolutions.client.sign_color.rainbow"),
    CLIENT_WORLD_EDIT("Client World Edit", false, "Allows making client-side world edit changes.", "evolutions.client.client_world_edit"),
    LOGBLOCK_TOOL("LogBlock Tool", false, "Allows single client-side log block highlighting.", "evolutions.client.logblock_tool"),

    // All player privileges (all enabled by default)
    PLAYER_LIST("Player Tab List", false, "Allows viewing the list of players online.", "evolutions.client.player_list"),
    PLAYER_LIST_COUNTRY("Player List Countries", false, "Allows viewing country flags on the tab list.", "evolutions.client.player_list.country"),
    VOIP_CONNECT("VOIP Connect", false, "Allows connecting to the VOIP relay. This requires ECC2-RMC.", "evolutions.client.voip.connect"),
    VOIP_TALK("VOIP Talk", false, "Allows transmitting voice audio. This requires ECC2-RMC.", "evolutions.client.voip.talk"),
    VOIP_DJ("VOIP DJ", false, "Allows broadcasting an audio file over VOIP. This requires ECC2-RMC.", "evolutions.client.voip.dj"),
    QUICK_MINE("Quick Mine", true, "Allows faster mining by skipping the 'block hit delay'.", "evolutions.client.quick_mine"),
    PAINTING_SELECTOR("Painting Selector", false, "Allows choosing which painting is placed instead of a random one.", "evolutions.client.painting_selector"),

    // Always Enabled (don't edit this)
    ALWAYS_ENABLED("Always Enabled", true, "This privilege is always enabled and cannot be disabled.", "evolutions.client.always_enabled");

    private final String displayName;
    private final boolean defaultEnabled;
    private final String description;
    private final String permissionNode;

    ClientPrivilege(String displayName, boolean defaultEnabled, String description, String permissionNode) {
        this.displayName = displayName;
        this.defaultEnabled = defaultEnabled;
        this.description = description;
        this.permissionNode = permissionNode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isDefaultEnabled() {
        return defaultEnabled;
    }

    public String getDescription() {
        return description;
    }

    public String getPermissionNode() {
        return permissionNode;
    }
}
