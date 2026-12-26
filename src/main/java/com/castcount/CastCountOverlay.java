package com.castcount;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Varbits;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class CastCountOverlay extends Overlay
{
    private static final int LAST_CHILD = InterfaceID.MagicSpellbook.TOOLTIP & 0xffff;
    private static final Color LOW_CAST_COLOR = new Color(0xFF5555);

    private final Client client;
    private final CastCountConfig config;
    private final RuneReader runeReader;

    @Inject
    CastCountOverlay(Client client, CastCountConfig config)
    {
        this.client = client;
        this.config = config;
        this.runeReader = new RuneReader(client);
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            return null;
        }
        Widget spellLayer = client.getWidget(InterfaceID.MagicSpellbook.SPELLLAYER);
        if (spellLayer == null || spellLayer.isHidden())
        {
            return null;
        }
        Rectangle visibleArea = spellLayer.getBounds();
        if (visibleArea == null || visibleArea.isEmpty())
        {
            return null;
        }

        int spellbook = client.getVarbitValue(Varbits.SPELLBOOK);
        RuneStock runes = runeReader.read(config.runeSource(), config.includeStaves());
        Font previousFont = graphics.getFont();
        Color previousColor = graphics.getColor();
        Shape previousClip = graphics.getClip();
        Font countFont = FontManager.getRunescapeSmallFont();
        graphics.setFont(countFont);
        graphics.clip(visibleArea);

        for (int child = 0; child <= LAST_CHILD; child++)
        {
            Widget icon = client.getWidget(InterfaceID.MAGIC_SPELLBOOK, child);
            if (icon == null || icon.isHidden())
            {
                continue;
            }
            Rectangle bounds = icon.getBounds();
            if (bounds == null || bounds.width < 16 || bounds.height < 16
                || bounds.width > 45 || bounds.height > 45 || !bounds.intersects(visibleArea))
            {
                continue;
            }
            SpellCatalog.Spell spell = SpellCatalog.spell(spellbook, icon.getName());
            if (spell == null || !spell.type().enabled(config))
            {
                continue;
            }
            long casts = runes.casts(spell.cost());
            if (casts == 0)
            {
                continue;
            }
            String text = casts == Long.MAX_VALUE
                ? (countFont.canDisplay('\u221e') ? "\u221e" : "inf") : formatCount(casts);
            int x = bounds.x + 1;
            int y = bounds.y + bounds.height - 2;
            graphics.setColor(Color.BLACK);
            graphics.drawString(text, x - 1, y);
            graphics.drawString(text, x + 1, y);
            graphics.drawString(text, x, y - 1);
            graphics.drawString(text, x, y + 1);
            graphics.setColor(casts != Long.MAX_VALUE && casts <= config.lowCastThreshold()
                ? LOW_CAST_COLOR : config.normalColor());
            graphics.drawString(text, x, y);
        }

        graphics.setFont(previousFont);
        graphics.setColor(previousColor);
        graphics.setClip(previousClip);
        return null;
    }

    private static String formatCount(long count)
    {
        if (count < 1_000)
        {
            return Long.toString(count);
        }
        if (count < 10_000)
        {
            return (count / 1_000) + "." + ((count % 1_000) / 100) + "k";
        }
        return (count / 1_000) + "k";
    }
}
