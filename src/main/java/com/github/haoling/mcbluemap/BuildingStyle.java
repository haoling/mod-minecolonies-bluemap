package com.github.haoling.mcbluemap;

import java.util.Map;

/** 建物の種類ごとの日本語名と色。分からない種類は、登録名のまま、紫で出す。 */
final class BuildingStyle {
    record Style(String name, int rgb) {}

    private static final int GOLD = 0xE0B020;
    private static final int BLUE = 0x3C78D8;
    private static final int GREEN = 0x3FA84A;
    private static final int BROWN = 0x9A6A3A;
    private static final int ORANGE = 0xF09030;
    private static final int RED = 0xD04040;
    private static final int PURPLE = 0x9060C0;

    private static final Map<String, Style> STYLES = Map.ofEntries(
            Map.entry("townhall", new Style("市庁舎", GOLD)),
            Map.entry("residence", new Style("住居", BLUE)),
            Map.entry("tavern", new Style("酒場", BLUE)),
            Map.entry("builder", new Style("建築士", ORANGE)),
            Map.entry("warehouse", new Style("倉庫", ORANGE)),
            Map.entry("deliveryman", new Style("運搬人", ORANGE)),
            Map.entry("postbox", new Style("郵便受け", ORANGE)),
            Map.entry("stash", new Style("隠し倉庫", ORANGE)),
            Map.entry("farmer", new Style("農場小屋", GREEN)),
            Map.entry("fisherman", new Style("漁師", GREEN)),
            Map.entry("cook", new Style("料理人", GREEN)),
            Map.entry("kitchen", new Style("厨房", GREEN)),
            Map.entry("baker", new Style("パン屋", GREEN)),
            Map.entry("chickenherder", new Style("養鶏", GREEN)),
            Map.entry("cowboy", new Style("牛飼い", GREEN)),
            Map.entry("shepherd", new Style("羊飼い", GREEN)),
            Map.entry("swineherder", new Style("豚飼い", GREEN)),
            Map.entry("rabbithutch", new Style("ウサギ小屋", GREEN)),
            Map.entry("beekeeper", new Style("養蜂", GREEN)),
            Map.entry("composter", new Style("堆肥係", GREEN)),
            Map.entry("plantation", new Style("プランテーション", GREEN)),
            Map.entry("florist", new Style("花屋", GREEN)),
            Map.entry("lumberjack", new Style("伐採所", BROWN)),
            Map.entry("miner", new Style("鉱夫", BROWN)),
            Map.entry("simplequarry", new Style("採石場(小)", BROWN)),
            Map.entry("mediumquarry", new Style("採石場(中)", BROWN)),
            Map.entry("largequarry", new Style("採石場(大)", BROWN)),
            Map.entry("smeltery", new Style("精錬所", BROWN)),
            Map.entry("stonesmeltery", new Style("石の精錬所", BROWN)),
            Map.entry("sawmill", new Style("製材所", BROWN)),
            Map.entry("blacksmith", new Style("鍛冶屋", BROWN)),
            Map.entry("stonemason", new Style("石工", BROWN)),
            Map.entry("crusher", new Style("粉砕所", BROWN)),
            Map.entry("sifter", new Style("ふるい", BROWN)),
            Map.entry("glassblower", new Style("ガラス職人", BROWN)),
            Map.entry("dyer", new Style("染色屋", BROWN)),
            Map.entry("fletcher", new Style("矢師", BROWN)),
            Map.entry("mechanic", new Style("機械工", BROWN)),
            Map.entry("concretemixer", new Style("コンクリート工", BROWN)),
            Map.entry("guardtower", new Style("見張り塔", RED)),
            Map.entry("barrackstower", new Style("兵舎の塔", RED)),
            Map.entry("barracks", new Style("兵舎", RED)),
            Map.entry("archery", new Style("射撃場", RED)),
            Map.entry("combatacademy", new Style("戦闘訓練所", RED)),
            Map.entry("gatehouse", new Style("門番小屋", RED)),
            Map.entry("hospital", new Style("病院", PURPLE)),
            Map.entry("library", new Style("図書館", PURPLE)),
            Map.entry("school", new Style("学校", PURPLE)),
            Map.entry("university", new Style("大学", PURPLE)),
            Map.entry("enchanter", new Style("エンチャンター", PURPLE)),
            Map.entry("alchemist", new Style("錬金術師", PURPLE)),
            Map.entry("graveyard", new Style("墓地", PURPLE)),
            Map.entry("mysticalsite", new Style("神秘の場所", PURPLE)),
            Map.entry("netherworker", new Style("ネザー労働者", PURPLE)),
            Map.entry("stable", new Style("厩舎", PURPLE)));

    static Style of(String path) {
        Style s = STYLES.get(path);
        return s != null ? s : new Style(path, PURPLE);
    }

    private BuildingStyle() {}
}
