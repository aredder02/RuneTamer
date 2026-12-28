package com.runetamer.ui;

import com.runetamer.model.PlayerSave;
import com.runetamer.service.SpriteService;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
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

	private final JLabel status = Ui.label("", Ui.TEXT_MUTED, 13f, Font.PLAIN);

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

		JPanel buttons = Ui.panel(new FlowLayout(FlowLayout.LEFT, 8, 0), Ui.BG_DARK);
		buttons.add(Ui.button("Copy image", () -> copy(painter[0].createImage())));
		buttons.add(Ui.button("Save as PNG...", () -> save(painter[0].createImage(), name)));
		buttons.add(status);
		JPanel root = Ui.stack(8, null, card, buttons);
		root.setBorder(Ui.padding(8));
		Ui.open(this, parent, root);
		setResizable(false);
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
