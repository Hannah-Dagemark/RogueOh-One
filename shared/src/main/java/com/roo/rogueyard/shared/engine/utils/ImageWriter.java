package com.roo.rogueyard.shared.engine.utils;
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
    //just convenience methods for debug

    public static void greyWriteImage(int[][] data){
        //this takes and array of doubles between 0 and 1 and generates a grey scale image from them

        BufferedImage image = new BufferedImage(data.length,data[0].length, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < data[0].length; y++)
        {
            for (int x = 0; x < data.length; x++)
            {
                if (data[x][y]>1){
                    data[x][y]=1;
                }
                if (data[x][y]<0){
                    data[x][y]=0;
                }
                Color col=new Color((float)data[x][y],(float)data[x][y],(float)data[x][y]);
                image.setRGB(x, y, col.getRGB());
            }
        }

        try {
            // retrieve image
            File outputfile = new File("saved.png");
            outputfile.createNewFile();

            ImageIO.write(image, "png", outputfile);
        } catch (IOException e) {
            //o no!
        }
    }

    public static void main(String[] args){
        double seed = 51515;
        float scale = 1.5f;
        double compactFactor = 0.25;
        double distanceTaper = 7;
        double scaleFactor = 0.14;

        int[][] result = generateSimplexNoiseMap(seed, scale, scaleFactor, compactFactor, distanceTaper);

        ImageWriter.greyWriteImage(result);
    }

    /**
     * This method uses a SimplexNoise function to generate a 2-dimensional array of 0 or 1 integers using a given seed and various settings.
     * @param seed The seed which is used for and determines the Simplex Noise map. The function return is seed deterministic
     * @param scale determines the size of the map, where the width and height are '500 * scale' integers.
     * @param scaleFactor Scales the map in or out in sharpness. Lower values tends to mean less cohesion. Behaves similar to zooming in or out.
     * @param compactFactor value between *0* and *1*, lower values give tighter spaces, higher values result in more openness
     * @param distanceTaper increase for more aggressive generation of walls around the edges, creating a larger buffer between map edge and playable area.
     * @return a 2-dimensional array consisting of 500*scale by 500*scale 1 or 0 integers.
     */
    public static int[][] generateSimplexNoiseMap(double seed, float scale,  double scaleFactor, double compactFactor, double distanceTaper) {
        float[][] map = generateSimplexNoiseMapFloat(seed, scale, scaleFactor, distanceTaper);
        int width = map.length;
        int height = map[0].length;
        int[][] result = new int[width][height];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                result[i][j] = map[i][j] > compactFactor ? 1 : 0;
            }
        }
        return result;
    }

    /**
     * This method uses a SimplexNoise function to generate a 2-dimensional array of values between 0 and 1 using a given seed and various settings.
     * @param seed The seed which is used for and determines the Simplex Noise map. The function return is seed deterministic
     * @param scale determines the size of the map, where the width and height are '500 * scale' integers.
     * @param scaleFactor Scales the map in or out in sharpness. Lower values tends to mean less cohesion. Behaves similar to zooming in or out.
     * @param compactFactor value between *0* and *1*, lower values give tighter spaces, higher values result in more openness
     * @param distanceTaper increase for more aggressive generation of walls around the edges, creating a larger buffer between map edge and playable area.
     * @return a 2-dimensional array consisting of 500*scale by 500*scale floats between 0 and 1
     */
    public static float[][] generateSimplexNoiseMapFloat(double seed, float scale, double scaleFactor, double distanceTaper) {
        int width = Math.round(500*scale); // TODO: Clean up this mess
        int height = Math.round(500*scale);
        float[][] result = new float[width][height];
        for(int i=0;i<width;i++){
            for(int j=0;j<height;j++){
                double iF = ((double)i / width)-0.5;
                double jF = ((double)j / height)-0.5;
                double distanceSquared = Math.max(iF*iF + jF*jF - 0.05, 0);
                double x = (i/(width*scaleFactor));
                double y = (j/(height*scaleFactor));
                result[i][j] = (float) (SimplexNoise.noise(x, y, seed) + distanceSquared * distanceTaper);
            }
        }
        return result;
    }
}
