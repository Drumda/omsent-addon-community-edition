package com.omsent.addon.modules;

import com.omsent.addon.NModule;
import meteordevelopment.meteorclient.settings.*;

public class TpBotV2 extends NModule {
  private static final TpBotV2 INSTANCE = new TpBotV2();

  public static TpBotV2 getInstance() { return INSTANCE; }

  public TpBotV2() {
    super("TpBotV2", "new update!");
  }

  private final SettingGroup sgGeneral = settings.getDefaultGroup();

  // 韩家慧你先merge我的更改 这个功能你不要动 我后面会给他写完的

  private final Setting<Double> speed = sgGeneral.add(new DoubleSetting.Builder()
    .name("Speed")
    .description("?")
    .defaultValue(1.0)
    .min(0.1)
    .max(60.0)
    .sliderRange(0.1, 60.0)
    .build()
  );
}
