package com.runetamer.ui;

import com.runetamer.model.PlayerSave;
import com.runetamer.service.SpriteService;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.util.Filepath;

/**
 * Shows the card of a run, and lets the player copy or save it as a picture.
 */
@Slf4j
class RunCardDialog extends JDialog
{
	@RequiredArgsConstructor
	private static final class ImageSelection implements Transferable
	{
		private final Image image;

		@Override
		public DataFlavor[] getTransferDataFlavors()
		{
			return new DataFlavor[]{DataFlavor.imageFlavor};
		}

		@Override
		public boolean isDataFlavorSupported(DataFlavor flavor)
		{
			return DataFlavor.imageFlavor.equals(flavor);
		}

		@Override
		public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException
		{
			if (!isDataFlavorSupported(flavor))
			{
				throw new UnsupportedFlavorException(flavor);
			}
			return image;
		}
	}

	private final JLabel status = ShopWindow.lbl("", ShopWindow.TEXT_MUTED, 13f, Font.PLAIN);

	RunCardDialog(Component parent, PlayerSave save, String name, SpriteService spriteService)
	{
		super(WindowOwner.of(parent), "Run Card - " + name);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		RunCardPainter[] painter = new RunCardPainter[1];
		JComponent card = new JComponent()
		{
			@Override
			protected void paintComponent(Graphics g)
			{
				painter[0].paint((Graphics2D) g);
			}
		};
		painter[0] = new RunCardPainter(save, name, status.getFont(), spriteService, card::repaint);
		card.setPreferredSize(new Dimension(RunCardPainter.WIDTH, RunCardPainter.HEIGHT));

		JButton copy = new JButton("Copy image");
		copy.setFocusable(false);
		copy.addActionListener(e -> copy(painter[0].createImage()));
		JButton export = new JButton("Save as PNG...");
		export.setFocusable(false);
		export.addActionListener(e -> save(painter[0].createImage(), name));

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		buttons.setBackground(ShopWindow.BG_DARK);
		buttons.add(copy);
		buttons.add(export);
		buttons.add(status);
		JPanel root = new JPanel(new BorderLayout(0, 8));
		root.setBackground(ShopWindow.BG_DARK);
		root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		root.add(card, BorderLayout.CENTER);
		root.add(buttons, BorderLayout.SOUTH);
		setContentPane(root);
		pack();
		setResizable(false);
		setLocationRelativeTo(WindowOwner.near(parent));
	}

	private void copy(BufferedImage image)
	{
		try
		{
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageSelection(image), null);
			status.setText("Copied. Paste it anywhere.");
		}
		catch (IllegalStateException e)
		{
			status.setText("Another program is using the clipboard. Try again.");
		}
	}

	private void save(BufferedImage image, String name)
	{
		List<Filepath> chosen = new Filepath.Chooser()
			.setIsSave()
			.setAcceptsFiles()
			.setDialogTitle("Save run card")
			.addExtensionFilter("PNG image", "png")
			.setDefaultExtension("png")
			.setFileName(name.replaceAll("[^A-Za-z0-9 _-]", "").trim() + ".png")
			.showDialog(this);
		if (chosen == null || chosen.isEmpty())
		{
			return;
		}
		try (OutputStream out = chosen.get(0).openOutputStream())
		{
			ImageIO.write(image, "png", out);
			status.setText("Saved as " + chosen.get(0).getFileName() + ".");
		}
		catch (IOException e)
		{
			log.debug("Failed to save the run card", e);
			status.setText("The picture could not be saved there.");
		}
	}
}
