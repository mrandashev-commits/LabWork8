package kz.attractor.java.ui;

import kz.attractor.java.Canvas;

public class HistogramPrinter {
    public void printDailyHistogram(String title, double[] dailyValues, String unitLabel) {

        Canvas canvas = new Canvas(100,50);
        canvas.drawBorder("#");
        canvas.printTextLine(5,3,title);

        double maxValue = 0;
        for (double value : dailyValues) {
            if (value > maxValue) {
                maxValue = value;
            }
        }

        int maxBarHeight = 40;
        for (int i = 0; i < dailyValues.length; i++) {
            int barHeight = 0;
            if (maxValue > 0) {
                long rounded = Math.round(dailyValues[i] / maxValue * maxBarHeight);
                barHeight = Long.valueOf(rounded).intValue();

            }

            for (int j = 0; j < barHeight; j++) {
                int x = (i + 2) * 3;
                int y = canvas.getHeight() - j - 2;
                canvas.setPixel(x, y, "*");
            }
        }

        System.out.println(canvas);
        System.out.println("Единица измерения: " + unitLabel);

    }
}

