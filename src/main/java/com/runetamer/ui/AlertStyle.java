package com.runetamer.ui;

import com.runetamer.model.GameSound;
import java.awt.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The look and the sound of each kind of alert.
 */
@Getter
@RequiredArgsConstructor
public enum AlertStyle
{
	BOSS_TOKEN(new Color(255, 160, 40), new Color(255, 220, 160), GameSound.TOKEN_ALERT),
	ELITE(new Color(235, 45, 50), new Color(255, 165, 160), GameSound.ELITE_ALERT),
	RADIANT(new Color(255, 125, 215), new Color(255, 235, 170), GameSound.RADIANT_ALERT),
	ROAMER(new Color(85, 190, 255), new Color(200, 235, 255), GameSound.ROAMER_ALERT),
	GILDED_ORB(new Color(245, 195, 60), new Color(255, 240, 170), GameSound.RARE_ORB_ALERT),
	THIRD_AGE_ORB(new Color(205, 210, 225), new Color(255, 255, 255), GameSound.RARE_ORB_ALERT),
	STORAGE(new Color(100, 210, 110), new Color(205, 250, 205), null);

	private final Color color;
	/** The color while the banner blinks. */
	private final Color brightColor;
	/** Null if the alert is silent. */
	private final GameSound sound;

	/**
	 * The color for a tag in the chat.
	 */
	public String getChatColor()
	{
		return String.format("%06x", color.getRGB() & 0xFFFFFF);
	}
}
