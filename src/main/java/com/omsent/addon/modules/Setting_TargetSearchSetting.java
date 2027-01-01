package com.omsent.addon.modules;

import java.util.List;

import com.omsent.addon.NModule_Setting;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.utils.entity.SortPriority;

public class Setting_TargetSearchSetting extends NModule_Setting {
    public Setting_TargetSearchSetting() {
        super("Target setting", "?                                                                                                                                                                                                                                                                         \u200b");
    }

    private static final com.omsent.addon.modules.Setting_TargetSearchSetting INSTANCE = new com.omsent.addon.modules.Setting_TargetSearchSetting();
    public com.omsent.addon.modules.Setting_TargetSearchSetting getInstance() { return INSTANCE; }

    private final SettingGroup description = settings.createGroup("This setting only applies to modules from version 0.2.3 onwards! Modules from earlier versions won't be affected!");
    private final SettingGroup description2 = settings.createGroup("Please figure out for yourself which one is the new version module!");
    private final SettingGroup sg = settings.getDefaultGroup();


    public final Setting<Boolean> tk = sg.add(new BoolSetting.Builder()
        .name("Team kill")
        .description("That's so stupid!")
        .defaultValue(false)
        .build()
    );

    public final Setting<Boolean> forceCaughtAnyException = sg.add(new BoolSetting.Builder()
        .name("Force caught any exception")
        .description("?")
        .defaultValue(false)
        .build()
    );

    public final Setting<Boolean> unifySetting = sg.add(new BoolSetting.Builder()
        .name("Unify setting")
        .description("?")
        .defaultValue(false)
        .build()
    );

    public final Setting<Double> unifySetting_Range = sg.add(new DoubleSetting.Builder()
        .name("Unify range")
        .description("?")
        .defaultValue(6)
        .min(0.001)
        .sliderRange(1, 1024)
        .visible(unifySetting::get)
        .build()
    );

    public final Setting<SortPriority> unifySetting_SortPriority = sg.add(new EnumSetting.Builder<SortPriority>()
        .name("Sort priority")
        .description("?")
        .defaultValue(SortPriority.LowestDistance)
        .visible(unifySetting::get)
        .build()
    );

    public final Setting<Boolean> regarding = sg.add(new BoolSetting.Builder()
        .name("Regarding")
        .description("?")
        .defaultValue(false)
        .build()
    );

    public final Setting<List<String>> regardingNames = sg.add(new StringListSetting.Builder()
        .name("Regarding names")
        .description("?")
        .defaultValue(List.of("Unknown"))
        .visible(regarding::get)
        .build()
    );

    public final Setting<Boolean> priorityOnly = sg.add(new BoolSetting.Builder()
        .name("Priority only")
        .description("?")
        .defaultValue(true)
        .visible(regarding::get)
        .build()
    );

}
