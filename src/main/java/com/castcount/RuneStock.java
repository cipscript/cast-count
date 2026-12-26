package com.castcount;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

final class RuneStock
{
    private final Map<RuneType, Integer> quantities = new EnumMap<>(RuneType.class);
    private final EnumSet<RuneType> unlimited = EnumSet.noneOf(RuneType.class);

    void add(int itemId, int quantity)
    {
        RuneType rune = RuneType.fromItemId(itemId);
        if (rune != null && quantity > 0)
        {
            quantities.merge(rune, quantity, Integer::sum);
        }
    }

    void addUnlimited(RuneType rune)
    {
        if (rune != null)
        {
            unlimited.add(rune);
        }
    }

    long available(RuneType required)
    {
        for (RuneType rune : unlimited)
        {
            if (rune.supplies(required))
            {
                return Long.MAX_VALUE;
            }
        }
        long total = 0;
        for (Map.Entry<RuneType, Integer> entry : quantities.entrySet())
        {
            if (entry.getKey().supplies(required))
            {
                total += entry.getValue();
            }
        }
        return total;
    }

    long casts(Map<RuneType, Integer> cost)
    {
        if (cost.isEmpty())
        {
            return 0;
        }
        long casts = Long.MAX_VALUE;
        for (Map.Entry<RuneType, Integer> entry : cost.entrySet())
        {
            long available = available(entry.getKey());
            if (available != Long.MAX_VALUE)
            {
                casts = Math.min(casts, available / entry.getValue());
            }
        }
        return casts;
    }
}
