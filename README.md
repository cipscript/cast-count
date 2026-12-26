# Cast Count

RuneLite plugin that places a small cast count in the bottom-left corner of each supported spell icon. The count updates from carried runes as inventory or rune pouch contents change.

<img src="images/spellbook-overlay.jpg" alt="Spellbook icons with gold and red cast counts in their bottom-left corners" width="360">

## Configure

In the plugin settings, choose **Inventory and rune pouch** (default), **Inventory only**, or **Rune pouch only**. Counts are warm gold by default, with a black outline for readability. Positive counts at or below the **Low cast threshold** turn red; the default is 150, and setting it to 0 disables the warning. You can change the normal count color.

The catalog includes rune-cost spells from the standard, ancient, lunar, and Arceuus spellbooks. Combination runes, sunfire runes, and aether runes contribute to the rune types they supply. Rune pouch contents count only while a rune pouch is in the inventory. Rune-free teleports have no count because runes do not limit them.

The number describes the rune limit. Spells with zero available casts show no count. It does not account for equipped staves, Magic level, cooldowns, or other required items such as unpowered orbs. Counts of 1,000 or more are shortened to fit the icon (for example, `1.2k`).

## Build and test

```text
.\gradlew.bat test
.\gradlew.bat run
```

The build output is `build/libs/cast-count-1.0.0.jar`. The `run` task starts a RuneLite developer client with the plugin loaded. Java 11 is required.

Rune costs were checked against the [OSRS Wiki list of spells](https://oldschool.runescape.wiki/w/List_of_spells). The catalog is in `src/main/resources/spells.csv` for straightforward updates when spells change.
