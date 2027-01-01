package com.signpost.core;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** Draws a line graph as an SVG file, which opens in any browser and on GitHub. */
public class Charts {
    private static final String[] COLOURS = {"#1f6fb2", "#d1495b", "#2a9d6f"};
    private static final int W = 760, H = 440, LEFT = 90, RIGHT = 30, TOP = 84, BOTTOM = 62;

    /** One line of the graph: values[i] belongs to labels[i]. */
    public record Series(String name, double[] values) { }

    /**
     * @param log true for a log scale, where each grid line is 10 times the one below it
     */
    public static void write(Path file, String title, String xTitle, String yTitle,
                             String[] labels, boolean log, List<Series> series) throws IOException {
        double max = 0, min = Double.MAX_VALUE;
        for (Series s : series)
            for (double v : s.values()) {
                max = Math.max(max, v);
                min = Math.min(min, v);
            }
        double low = log ? Math.floor(Math.log10(min)) : 0;
        double step = log ? 1 : niceStep(max);
        double high = log ? Math.max(low + 1, Math.ceil(Math.log10(max))) : Math.ceil(max / step) * step;

        StringBuilder svg = new StringBuilder(String.format(
                "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 %d %d\" font-family=\"Arial, sans-serif\" font-size=\"13\" fill=\"#13242e\">%n"
                        + "<rect width=\"%d\" height=\"%d\" fill=\"white\"/>%n", W, H, W, H));
        text(svg, LEFT, 28, "start", 17, title);

        for (double t = low; t <= high + step / 1000; t += step) {          // grid lines
            double y = y(t, low, high);
            svg.append(line(LEFT, y, W - RIGHT, y, "#d9e2e7", 1));
            text(svg, LEFT - 10, y + 4, "end", 12, number(log ? Math.pow(10, t) : t));
        }
        for (int i = 0; i < labels.length; i++) text(svg, x(i, labels.length), H - BOTTOM + 20, "middle", 12, labels[i]);
        text(svg, (LEFT + W - RIGHT) / 2.0, H - 14, "middle", 13, xTitle);
        svg.append(String.format(Locale.ROOT, "<g transform=\"translate(20 %d) rotate(-90)\">", (TOP + H - BOTTOM) / 2));
        text(svg, 0, 0, "middle", 13, yTitle + (log ? " (log scale)" : ""));
        svg.append("</g>\n");

        int legend = LEFT;
        for (int s = 0; s < series.size(); s++) {
            double[] v = series.get(s).values();
            StringBuilder points = new StringBuilder();
            StringBuilder dots = new StringBuilder();
            for (int i = 0; i < v.length; i++) {
                double x = x(i, labels.length), y = y(log ? Math.log10(v[i]) : v[i], low, high);
                points.append(String.format(Locale.ROOT, "%.1f,%.1f ", x, y));
                dots.append(String.format(Locale.ROOT, "<circle cx=\"%.1f\" cy=\"%.1f\" r=\"4\" fill=\"%s\"/>%n", x, y, COLOURS[s]));
            }
            svg.append(String.format("<polyline points=\"%s\" fill=\"none\" stroke=\"%s\" stroke-width=\"2.5\"/>%n", points, COLOURS[s])).append(dots);
            svg.append(line(legend, 53, legend + 22, 53, COLOURS[s], 3));
            text(svg, legend + 28, 57, "start", 13, series.get(s).name());
            legend += 60 + series.get(s).name().length() * 7;
        }
        Files.writeString(file, svg.append("</svg>\n"));
    }

    private static double x(int i, int count) {
        return LEFT + 30 + i * (W - LEFT - RIGHT - 60.0) / Math.max(1, count - 1);
    }

    private static double y(double value, double low, double high) {
        return H - BOTTOM - (value - low) / (high - low) * (H - TOP - BOTTOM);
    }

    /** A step of 1, 2 or 5 times a power of 10 that gives about 5 grid lines. */
    private static double niceStep(double max) {
        double power = Math.pow(10, Math.floor(Math.log10(max / 5)));
        for (int k : new int[]{1, 2, 5}) if (max / (k * power) <= 6) return k * power;
        return 10 * power;
    }

    private static String number(double v) {
        if (v >= 1000) return String.format(Locale.ROOT, "%,.0f", v);
        return new BigDecimal(v).round(new MathContext(3)).stripTrailingZeros().toPlainString();
    }

    private static String line(double x1, double y1, double x2, double y2, String colour, double width) {
        return String.format(Locale.ROOT, "<line x1=\"%.1f\" y1=\"%.1f\" x2=\"%.1f\" y2=\"%.1f\" stroke=\"%s\" stroke-width=\"%.1f\"/>%n",
                x1, y1, x2, y2, colour, width);
    }

    private static void text(StringBuilder svg, double x, double y, String anchor, int size, String text) {
        svg.append(String.format(Locale.ROOT, "<text x=\"%.1f\" y=\"%.1f\" text-anchor=\"%s\" font-size=\"%d\">%s</text>%n", x, y, anchor, size, text));
    }
}
