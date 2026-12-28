# MineColonies BlueMap Map

MineColonies の村を、BlueMap の俯瞰図に重ねて表示する NeoForge 1.21.1 の mod です（サーバー専用）。

- 建物の枠を、種類ごとの色で網掛けします。クリックすると、名前・レベル・住人や従業員が出ます。
- いま領地になっているチャンクの範囲を、青い縁で出します。
- 村が広がれる限界（市庁舎から `maxColonySize` チャンクの円）を、赤い線で出します。
- 表示は、BlueMap の画面で、種類ごとに切り替えられます（村の建物・村の領地・村の限界範囲）。

設定は `config/mcbluemap-server.toml` にあります（更新間隔、表示する項目、住人の名前を出すか）。

必要なもの: MineColonies、BlueMap。ライセンスは MIT です。

ビルドには、`libs/` に MineColonies・Structurize・BlockUI・Domum Ornamentum の jar が要ります。
