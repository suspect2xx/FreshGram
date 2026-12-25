package app.exteraless.appearance;

import org.telegram.messenger.FreshGramConfig;

import java.util.Arrays;
import java.util.List;

import tw.nekomimi.nekogram.config.ConfigItem;

public final class AppearanceConfig {
    private AppearanceConfig() {}

    public static final ConfigItem lrclibAllowed = new ConfigItem("lrclibAllowed", ConfigItem.configTypeBool, true);

    public static final ConfigItem playerCoverStyle = new ConfigItem("playerCoverStyle", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerCoverSize = new ConfigItem("playerCoverSize", ConfigItem.configTypeInt, 100);
    public static final ConfigItem playerCoverRadius = new ConfigItem("playerCoverRadius", ConfigItem.configTypeInt, 24);
    public static final ConfigItem playerDiscSpin = new ConfigItem("playerDiscSpin", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerCoverSwipe = new ConfigItem("playerCoverSwipe", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerCoverExtend = new ConfigItem("playerCoverExtend", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerTitleAlign = new ConfigItem("playerTitleAlign", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerTitleSize = new ConfigItem("playerTitleSize", ConfigItem.configTypeInt, 1);
    public static final ConfigItem playerTitleAbove = new ConfigItem("playerTitleAbove", ConfigItem.configTypeBool, false);
    public static final ConfigItem playerOrder = new ConfigItem("playerOrder", ConfigItem.configTypeString, "");
    public static final ConfigItem playerWavy = new ConfigItem("playerWavy", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerControlsSize = new ConfigItem("playerControlsSize", ConfigItem.configTypeInt, 1);
    public static final ConfigItem playerShowModes = new ConfigItem("playerShowModes", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerShowActions = new ConfigItem("playerShowActions", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerShowLike = new ConfigItem("playerShowLike", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerShowSource = new ConfigItem("playerShowSource", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerActionsStyle = new ConfigItem("playerActionsStyle", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerColors = new ConfigItem("playerColors", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerBackground = new ConfigItem("playerBackground", ConfigItem.configTypeInt, 0);

    public static final ConfigItem playerMiniCover = new ConfigItem("playerMiniCover", ConfigItem.configTypeInt, 2);
    public static final ConfigItem playerMiniShape = new ConfigItem("playerMiniShape", ConfigItem.configTypeInt, 2);
    public static final ConfigItem playerMiniProgress = new ConfigItem("playerMiniProgress", ConfigItem.configTypeInt, 2);
    public static final ConfigItem playerMiniColors = new ConfigItem("playerMiniColors", ConfigItem.configTypeInt, 0);
    public static final ConfigItem playerMiniCompact = new ConfigItem("playerMiniCompact", ConfigItem.configTypeBool, false);
    public static final ConfigItem playerMiniArtist = new ConfigItem("playerMiniArtist", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerMiniPrevious = new ConfigItem("playerMiniPrevious", ConfigItem.configTypeBool, false);
    public static final ConfigItem playerMiniNext = new ConfigItem("playerMiniNext", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerMiniClose = new ConfigItem("playerMiniClose", ConfigItem.configTypeBool, true);
    public static final ConfigItem playerMiniTop = new ConfigItem("playerMiniTop", ConfigItem.configTypeBool, false);

    public static void ensureLoaded() {
    }

    public static boolean md3Player() {
        return FreshGramConfig.md3Player.get();
    }

    public static boolean md3MiniPlayer() {
        return false;
    }

    public static List<ConfigItem> playerStyleItems() {
        return Arrays.asList(
                playerCoverStyle, playerCoverSize, playerCoverRadius, playerDiscSpin,
                playerCoverSwipe, playerCoverExtend, playerTitleAlign, playerTitleSize,
                playerTitleAbove, playerOrder, playerWavy, playerControlsSize,
                playerShowModes, playerShowActions, playerShowLike, playerShowSource,
                playerActionsStyle, playerColors, playerBackground,
                playerMiniCover, playerMiniShape, playerMiniProgress, playerMiniColors,
                playerMiniCompact, playerMiniArtist, playerMiniPrevious, playerMiniNext,
                playerMiniClose, playerMiniTop
        );
    }
}
