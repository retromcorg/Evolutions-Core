package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

public class QuestDataEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "QUEST_DATA";

    public int coins;
    public int dailyStreak;
    public long lastDailyCompletion;
    public boolean[] last7Days;
    public List<QuestEntry> dailyQuests = new ArrayList<>();
    public List<QuestEntry> weeklyQuests = new ArrayList<>();

    @Override
    public int getProtocol() {
        return PROTOCOL;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        data.addProperty("coins", coins);
        data.addProperty("dailyStreak", dailyStreak);
        data.addProperty("lastDailyCompletion", lastDailyCompletion);

        JsonArray daysArray = new JsonArray();
        if (last7Days != null) {
            for (boolean day : last7Days) {
                daysArray.add(day);
            }
        }
        data.add("last7Days", daysArray);

        data.add("dailyQuests", questListToJson(dailyQuests));
        data.add("weeklyQuests", questListToJson(weeklyQuests));

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        coins = data.has("coins") ? data.get("coins").getAsInt() : 0;
        dailyStreak = data.has("dailyStreak") ? data.get("dailyStreak").getAsInt() : 0;
        lastDailyCompletion = data.has("lastDailyCompletion") ? data.get("lastDailyCompletion").getAsLong() : 0L;

        if (data.has("last7Days")) {
            JsonArray a = data.getAsJsonArray("last7Days");
            last7Days = new boolean[a.size()];
            for (int i = 0; i < a.size(); i++) last7Days[i] = a.get(i).getAsBoolean();
        } else {
            last7Days = new boolean[7];
        }

        dailyQuests = parseList(data.has("dailyQuests") ? data.getAsJsonArray("dailyQuests") : new JsonArray());
        weeklyQuests = parseList(data.has("weeklyQuests") ? data.getAsJsonArray("weeklyQuests") : new JsonArray());
    }

    private JsonArray questListToJson(List<QuestEntry> quests) {
        JsonArray arr = new JsonArray();
        if (quests == null) return arr;
        for (QuestEntry q : quests) {
            JsonObject o = new JsonObject();
            o.addProperty("id", q.id);
            o.addProperty("name", q.name);
            o.addProperty("description", q.description);
            o.addProperty("difficulty", q.difficulty);
            o.addProperty("questTypeName", q.questTypeName);
            o.addProperty("category", q.category);
            o.addProperty("rewardCoins", q.rewardCoins);
            o.addProperty("progress", q.progress);
            o.addProperty("targetAmount", q.targetAmount);
            o.addProperty("completed", q.completed);
            if (q.material != null) o.addProperty("material", q.material);
            if (q.creatureType != null) o.addProperty("creatureType", q.creatureType);
            arr.add(o);
        }
        return arr;
    }

    private List<QuestEntry> parseList(JsonArray arr) {
        List<QuestEntry> list = new ArrayList<>();
        for (int i = 0; i < arr.size(); i++) {
            JsonObject o = arr.get(i).getAsJsonObject();
            QuestEntry q = new QuestEntry();
            q.id = str(o, "id");
            q.name = str(o, "name");
            q.description = str(o, "description");
            q.difficulty = str(o, "difficulty");
            q.questTypeName = str(o, "questTypeName");
            q.category = str(o, "category");
            q.rewardCoins = o.has("rewardCoins") ? o.get("rewardCoins").getAsInt() : 0;
            q.progress = o.has("progress") ? o.get("progress").getAsInt() : 0;
            q.targetAmount = o.has("targetAmount") ? o.get("targetAmount").getAsInt() : 0;
            q.completed = o.has("completed") && o.get("completed").getAsBoolean();
            q.material = o.has("material") ? o.get("material").getAsString() : null;
            q.creatureType = o.has("creatureType") ? o.get("creatureType").getAsString() : null;
            list.add(q);
        }
        return list;
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) ? o.get(k).getAsString() : "";
    }

    public static class QuestEntry {
        public String id, name, description, difficulty, questTypeName, category;
        public String material;
        public String creatureType;
        public int rewardCoins, progress, targetAmount;
        public boolean completed;

        public int getProgressPercent() {
            if (targetAmount <= 0) return 100;
            return Math.min(100, (progress * 100) / targetAmount);
        }

        public String getDifficultyColor() {
            if ("EASY".equalsIgnoreCase(difficulty)) return "\u00a7a";
            if ("MEDIUM".equalsIgnoreCase(difficulty)) return "\u00a7e";
            if ("HARD".equalsIgnoreCase(difficulty)) return "\u00a7c";
            return "\u00a7f";
        }
    }
}
