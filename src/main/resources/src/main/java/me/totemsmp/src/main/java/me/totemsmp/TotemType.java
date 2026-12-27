package me.totemsmp;

public enum TotemType {
    DEBT("Debt Totem", 7001, Group.SPECIAL),
    REVENGE("Revenge Totem", 7002, Group.SPECIAL),
    SECRET("Secret Totem", 7003, Group.SPECIAL),
    CLONE("Clone Totem", 7004, Group.SPECIAL),
    LAST_BREATH("Last Breath Totem", 7005, Group.SPECIAL),
    GAMBLE("Gamble Totem", 7006, Group.SPECIAL),
    MIRROR("Mirror Totem", 7007, Group.SPECIAL),
    THIEF("Thief Totem", 7008, Group.SPECIAL),
    PHANTOM("Phantom Totem", 7009, Group.SPECIAL),
    SPEED("Speed Totem", 7010, Group.COMMON),
    HEART("Heart Totem", 7011, Group.COMMON),
    GOD("God Totem", 7012, Group.GOD);

    public enum Group { SPECIAL, COMMON, GOD }

    public final String title;
    public final int modelData;
    public final Group group;

    TotemType(String title, int modelData, Group group) {
        this.title = title;
        this.modelData = modelData;
        this.group = group;
    }

    public int maxCracks() {
        return group == Group.GOD ? 11 : 7;
    }
}
