/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.shared.engine.utils.mapgeneration;

// Source - https://stackoverflow.com/a/17489575
// Posted by Richard Tingle, modified by community. See post 'Timeline' for change history
// Retrieved 2026-11-24, License - CC BY-SA 3.0

/* Some random image writer help function I found to be able to proof check my map generation */

/* NOTE: Has been modified somewhat by me ( Hannah ) for adaptation to our project */

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImageWriter {
  // just convenience methods for debug

  public static void greyWriteImage(int[][] data) {
    // this takes and array of doubles between 0 and 1 and generates a grey scale image from them

    BufferedImage image =
        new BufferedImage(data.length, data[0].length, BufferedImage.TYPE_INT_RGB);

    for (int y = 0; y < data[0].length; y++) {
      for (int x = 0; x < data.length; x++) {
        if (data[x][y] > 1) {
          data[x][y] = 1;
        }
        if (data[x][y] < 0) {
          data[x][y] = 0;
        }
        Color col = new Color((float) data[x][y], (float) data[x][y], (float) data[x][y]);
        image.setRGB(x, y, col.getRGB());
      }
    }

    try {
      // retrieve image
      File outputfile = new File("saved.png");
      outputfile.createNewFile();

      ImageIO.write(image, "png", outputfile);
    } catch (IOException e) {
      // o no!
    }
  }

  public static void main(String[] args) {
    double seed = 51515;
    float scale = 1.5f;
    double compactFactor = 0.25;
    double distanceTaper = 7;
    double scaleFactor = 0.14;

    int[][] result =
        LayerGenerator.generateSimplexNoiseMap(
            seed, scale, scaleFactor, compactFactor, distanceTaper);

    greyWriteImage(result);
  }
}
