package com.runegotchi;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class Satchel
{
    private final EnumMap<SkillingFind, Integer> items = new EnumMap<>(SkillingFind.class);

    public int count(SkillingFind find)
    {
        return items.getOrDefault(find, 0);
    }

    public void add(SkillingFind find, int amount)
    {
        if (find == null || amount <= 0)
        {
            return;
        }

        items.merge(find, amount, Integer::sum);
    }

    public boolean consume(SkillingFind find)
    {
        int count = count(find);
        if (count <= 0)
        {
            return false;
        }

        if (count == 1)
        {
            items.remove(find);
        }
        else
        {
            items.put(find, count - 1);
        }

        return true;
    }

    public Map<SkillingFind, Integer> asMap()
    {
        return Collections.unmodifiableMap(items);
    }
}
