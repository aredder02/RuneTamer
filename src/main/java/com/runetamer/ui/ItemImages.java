package com.runetamer.ui;

import java.awt.image.BufferedImage;

/**
 * Gives the pictures of OSRS items.
 */
public interface ItemImages
{
	/**
	 * The picture of an item. It may still be empty at first and be filled in later.
	 */
	BufferedImage get(int itemId, int quantity);
}
