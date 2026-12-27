package me.totemsmp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TotemData {
    public final String id;
    public final TotemType type;
    public UUID owner;
    // Har crack kisne kiya (order me). "" = mob/fall wagairah
    public final List<String> cracks = new ArrayList<>();

    public TotemData(String id, TotemType type, UUID owner) {
        this.id = id;
        this.type = type;
        this.owner = owner;
    }

    // Sabse zyada crack karne wala. Tie ho to jo us number tak pehle pahuncha.
    public UUID topCracker() {
        Map<String, Integer> count = new HashMap<>();
        String best = null;
        int bestCount = 0;
        for (String who : cracks) {
            if (who.isEmpty()) continue;
            int n = count.merge(who, 1, Integer::sum);
            if (n > bestCount) {
                bestCount = n;
                best = who;
            }
        }
        return best == null ? null : UUID.fromString(best);
    }
}
