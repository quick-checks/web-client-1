package com.michalrys.wc.task.graph;

import com.michalrys.wc.task.dto.HourlyData;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class TemperatureGraphGenerator {
    private static final DateTimeFormatter API_DATE_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter HOUR_MIN = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter MONTH_DAY = DateTimeFormatter.ofPattern("MM/dd");

    private TemperatureGraphGenerator() {
    }

    public static void generateHourlyTemperatureChart(List<HourlyData> data, Path outputFile) throws IOException {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Hourly data cannot be null or empty.");
        }

        Files.createDirectories(outputFile.getParent());

        int width = 1200;
        int height = 600;

        int left = 80;
        int right = 30;
        int top = 40;
        int bottom = 80;

        double minT = Double.POSITIVE_INFINITY;
        double maxT = Double.NEGATIVE_INFINITY;

        for (HourlyData d : data) {
            Double temperature = d.temperature();
            if (temperature == null) {
                continue;
            }
            minT = Math.min(minT, temperature);
            maxT = Math.max(maxT, temperature);
        }

        if (!Double.isFinite(minT) || !Double.isFinite(maxT)) {
            throw new IllegalArgumentException("No numeric temperature values found in hourly data.");
        }

        double padding = Math.max(0.5, (maxT - minT) * 0.10);
        double yMin = minT - padding;
        double yMax = maxT + padding;

        int plotW = width - left - right;
        int plotH = height - top - bottom;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            // crisp lines / text
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // background
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);

            // title
            g.setColor(Color.BLACK);
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            g.drawString("Kraków - Hourly Temperature", left, 25);

            // axes
            int x0 = left;
            int y0 = top + plotH;
            int x1 = left + plotW;
            int y1 = top;

            g.setStroke(new BasicStroke(2f));
            g.drawLine(x0, y0, x1, y0); // X axis
            g.drawLine(x0, y0, x0, y1); // Y axis

            // Y grid + labels (5 ticks)
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setStroke(new BasicStroke(1f));


            int yTicks = 5;
            for (int i = 0; i <= yTicks; i++) {
                double v = yMin + (i * (yMax - yMin) / yTicks);
                int y = y0 - (int) Math.round((v - yMin) / (yMax - yMin) * plotH);

                // light grid line
                g.setColor(new Color(220, 220, 220));
                g.drawLine(x0, y, x1, y);

                // label
                g.setColor(Color.BLACK);
                String label = String.format("%.1f°C", v);
                g.drawString(label, 10, y + 5);
            }

            // Build line path
            int n = data.size();
            Path2D path = new Path2D.Double();

            for (int i = 0; i < n; i++) {
                HourlyData d = data.get(i);
                if (d.temperature() == null) continue;

                double t = d.temperature();
                double xNorm = (n == 1) ? 0.0 : (double) i / (double) (n - 1);
                double yNorm = (t - yMin) / (yMax - yMin);

                double x = x0 + xNorm * plotW;
                double y = y0 - yNorm * plotH;

                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }

            // Draw line
            g.setColor(new Color(30, 90, 200));
            g.setStroke(new BasicStroke(3f));
            g.draw(path);

            // Draw points
            g.setStroke(new BasicStroke(1f));
            for (int i = 0; i < n; i++) {
                HourlyData d = data.get(i);
                if (d.temperature() == null) continue;

                double t = d.temperature();
                double xNorm = (n == 1) ? 0.0 : (double) i / (double) (n - 1);
                double yNorm = (t - yMin) / (yMax - yMin);

                int x = (int) Math.round(x0 + xNorm * plotW);
                int y = (int) Math.round(y0 - yNorm * plotH);

                g.setColor(Color.WHITE);
                g.fillOval(x - 4, y - 4, 8, 8);
                g.setColor(new Color(30, 90, 200));
                g.drawOval(x - 4, y - 4, 8, 8);
            }

            // X labels: every 2 hours (or at least first/last)
            g.setColor(Color.BLACK);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));

            int step = Math.max(1, n / 12); // keeps labels readable
            for (int i = 0; i < n; i += step) {
                String timeLabel = safeTimeLabel(data.get(i).date());
                int x = x0 + (int) Math.round(((n == 1) ? 0.0 : (double) i / (double) (n - 1)) * plotW);
                g.drawLine(x, y0, x, y0 + 6);
                g.drawString(timeLabel, x - 14, y0 + 25);

                // print also date
                String dateLabel = safeDateLabel(data.get(i).date());
                g.drawString(dateLabel, x - 14, y0 + 25 + 15);
            }

            // Always label the last point if it wasn't labeled
            if ((n - 1) % step != 0) {
                int i = n - 1;
                String timeLabel = safeTimeLabel(data.get(i).date());
                int x = x0 + (int) Math.round(((n == 1) ? 0.0 : (double) i / (double) (n - 1)) * plotW);
                g.drawLine(x, y0, x, y0 + 6);
                g.drawString(timeLabel, x - 14, y0 + 25);

                // print also date
                String dateLabel = safeDateLabel(data.get(i).date());
                g.drawString(dateLabel, x - 14, y0 + 25 + 15);
            }

        } finally {
            g.dispose();
        }

        ImageIO.write(img, "png", outputFile.toFile());
    }

    private static String safeTimeLabel(String isoDateTime) {
        try {
            LocalDateTime dt = LocalDateTime.parse(isoDateTime, API_DATE_TIME);
            return HOUR_MIN.format(dt);
        } catch (Exception e) {
            // fall back if format differs
            return isoDateTime;
        }
    }

    private static String safeDateLabel(String isoDateTime) {
        try {
            LocalDateTime dt = LocalDateTime.parse(isoDateTime, API_DATE_TIME);
            return MONTH_DAY.format(dt);
        } catch (Exception e) {
            // fall back if format differs
            return isoDateTime;
        }
    }
}
