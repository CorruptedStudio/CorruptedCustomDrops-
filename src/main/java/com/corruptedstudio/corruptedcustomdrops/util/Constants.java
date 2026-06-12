package com.corruptedstudio.corruptedcustomdrops.util;

public final class Constants {

    // Plugin paths
    public static final String DATA_FOLDER = "plugins/CorruptedCustomDrops";
    public static final String MOBS_FOLDER = "mobs";
    public static final String BLOCKS_FOLDER = "blocks";
    public static final String CONFIG_FILE = "config.yml";
    public static final String README_FILE = "README.md";

    // NBT & Metadata
    public static final String DROP_ID_KEY = "CCD_DropID";
    public static final String DROP_SOURCE_KEY = "CCD_Source";
    public static final String ITEM_IDENTITY_KEY = "CCD_ItemIdentity";

    // GUI Constants
    public static final int GUI_SIZE = 54;
    public static final int ROWS = 6;
    public static final int COLS = 9;

    // Permissions
    public static final String PERM_ADMIN = "ccd.admin";
    public static final String PERM_GUI = "ccd.gui";
    public static final String PERM_RELOAD = "ccd.reload";

    // Command aliases
    public static final String CMD_MAIN = "ccd";
    public static final String CMD_ADD_MOB = "add";
    public static final String CMD_EDIT_MOB = "edit";
    public static final String CMD_REMOVE_MOB = "remove";
    public static final String CMD_GUI = "gui";
    public static final String CMD_RELOAD = "reload";
    public static final String CMD_MOB = "mob";
    public static final String CMD_BLOCK = "block";

    // Error messages
    public static final String NO_PERMISSION = "&cYou do not have permission to execute this command.";
    public static final String INVALID_ENTITY = "&cInvalid entity type: %s";
    public static final String INVALID_BLOCK = "&cInvalid block material: %s";
    public static final String CONFIG_NOT_FOUND = "&cConfiguration not found for: %s";
    public static final String FILE_READ_ERROR = "&cError reading file: %s";
    public static final String FILE_WRITE_ERROR = "&cError writing file: %s";

    // Success messages
    public static final String CONFIG_CREATED = "&aConfiguration created for: %s";
    public static final String CONFIG_SAVED = "&aConfiguration saved: %s";
    public static final String CONFIG_DELETED = "&aConfiguration deleted: %s";
    public static final String CONFIGS_RELOADED = "&aAll configurations reloaded.";
    public static final String RELOAD_ERROR = "&cError reloading: %s";

    private Constants() {
        // Utility class, no instantiation
    }
}
