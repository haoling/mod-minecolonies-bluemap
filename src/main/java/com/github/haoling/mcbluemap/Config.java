package com.github.haoling.mcbluemap;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue INTERVAL_SECONDS;
    public static final ModConfigSpec.BooleanValue SHOW_BUILDINGS;
    public static final ModConfigSpec.BooleanValue SHOW_CLAIMS;
    public static final ModConfigSpec.BooleanValue SHOW_LIMIT;
    public static final ModConfigSpec.BooleanValue SHOW_CITIZEN_NAMES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        INTERVAL_SECONDS = b.comment("地図を更新する間隔（秒）。")
                .defineInRange("intervalSeconds", 30, 5, 3600);
        SHOW_BUILDINGS = b.comment("建物の枠を、種類ごとの色で網掛けする。").define("showBuildings", true);
        SHOW_CLAIMS = b.comment("いま領地になっているチャンクの範囲を表示する。").define("showClaims", true);
        SHOW_LIMIT = b.comment("村が広がれる限界の円（市庁舎から maxColonySize チャンク）を表示する。")
                .define("showLimit", true);
        SHOW_CITIZEN_NAMES = b.comment("建物の詳細に、住人・従業員の名前を出す。false なら人数だけ。")
                .define("showCitizenNames", true);
        SPEC = b.build();
    }

    private Config() {}
}
