package com.castcount;

public enum RuneSource
{
    BOTH("Inventory and rune pouch"),
    INVENTORY("Inventory only"),
    POUCH("Rune pouch only");

    private final String label;

    RuneSource(String label)
    {
        this.label = label;
    }

    @Override
    public String toString()
    {
        return label;
    }
}
