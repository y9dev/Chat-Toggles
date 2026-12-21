package net.y9.chattogles.client.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import net.y9.chattogles.client.utils.Toggle;

import java.util.ArrayList;
import java.util.List;

@Config(name = "chattoggles")
public class TogglesConfig implements ConfigData {
    // Toggles are selected with the digit keys 1-9.
    public static final int MAX_TOGGLES = 9;

    public boolean isEnabled = true;

    @ConfigEntry.Gui.Tooltip
    public boolean isPreviewEnabled = true;

    @ConfigEntry.Gui.Tooltip
    public boolean shouldChat = false;

    public List<Toggle> toggles = new ArrayList<>(List.of(new Toggle("Default")));

    @Override
    public void validatePostLoad() {
        // Config GUI needs a mutable list; Gson may also hand us null or too many entries.
        if (toggles == null) {
            toggles = new ArrayList<>();
        } else {
            toggles = new ArrayList<>(toggles.subList(0, Math.min(toggles.size(), MAX_TOGGLES)));
        }
    }
}
