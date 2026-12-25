package lobby;

/** 牌面总目：种类与名称对应的画法。海岛地图取自 Atlas，不在此列。 */
final class Face {
    static void draw(Ink k, String kind, String name) {
        switch (kind) {
            case "方向" -> Sign.way(k, k.h / 2.0, Board.text(name), Board.side(name));
            case "站名" -> Sign.station(k, name); case "线路图" -> Sign.route(k, name); case "站背" -> Sign.rear(k, name); case "道口" -> Sign.cross(k); case "旗" -> Sign.flag(k, name);
            case "圆章" -> Sign.hang(k, name); case "街区" -> Place.gate(k, name); case "街区背" -> Place.rearBoards(k, name); case "门楣" -> Place.lintel(k, name); case "徽记" -> Place.crest(k);
            case "厅室" -> Place.room(k, name); case "门号" -> Place.portal(k, Integer.parseInt(name)); case "名次" -> Place.medal(k, Integer.parseInt(name)); case "段号" -> Place.slice(k, Integer.parseInt(name));
            case "招牌" -> Shop.draw(k, name); case "海报" -> Poster.draw(k, name); case "壁画" -> Mural.draw(k, name); default -> throw new IllegalArgumentException(kind);
        }
    }
}
