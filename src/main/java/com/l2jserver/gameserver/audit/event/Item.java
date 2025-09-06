package com.l2jserver.gameserver.audit.event;

import java.util.List;

public record Item(int objectId, long count) {

    public int getObjectId() {
        return objectId;
    }

    public long getCount() {
        return count;
    }

    public String toJson() {
        return String.format("{\"objectId\":%d,\"count\":%d}", objectId, count);
    }

    static String itemsToJson(List<Item> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            sb.append(items.get(i).toJson());
            if (i < items.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}