package Tools;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.List;

public class Plot extends JPanel {

    private final List<City> cities;
    private int[] tour;
    private String iterationLabel = "";

    public Plot(List<City> cities) {
        this.cities = cities;
    }

    public void setTour(int[] tour) {
        this.tour = tour;
    }

    public void setIterationLabel(String label) {
        this.iterationLabel = label;
    }

    // ─── Static helpers ──────────────────────────────────────────────────────

    public static void show(String fileName) {
        List<City> cities = City.loadCities(fileName);
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Plot");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new Plot(cities));
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    public static void showTour(List<City> cities, int[] tour, String title) {
        SwingUtilities.invokeLater(() -> {
            Plot panel = new Plot(cities);
            panel.setTour(tour);

            JFrame frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(panel);
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /**
     * Render tour ra BufferedImage (off-screen).
     */
    public static BufferedImage renderFrame(List<City> cities, int[] tour,
                                            int w, int h,
                                            int iteration, double cost) {
        Plot panel = new Plot(cities);
        panel.setTour(tour);
        panel.setIterationLabel(String.format("Iteration: %d   Cost: %.2f", iteration, cost));
        panel.setSize(w, h);

        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        panel.paintComponent(g2);
        g2.dispose();
        return img;
    }

    /**
     * Lưu BufferedImage thành file PNG.
     *
     * @param img        ảnh cần lưu
     * @param outputPath đường dẫn, ví dụ "output/iter_005.png"
     */
    public static void saveImage(BufferedImage img, String outputPath) {
        try {
            File file = new File(outputPath);
            file.getParentFile().mkdirs();
            javax.imageio.ImageIO.write(img, "png", file);
            System.out.println("Saved: " + outputPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ─── paintComponent ──────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int W = getWidth();
        int H = getHeight();

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, W, H);

        double maxX = 0, maxY = 0;
        for (City c : cities) {
            maxX = Math.max(maxX, c.getX());
            maxY = Math.max(maxY, c.getY());
        }
        maxX *= 1.05;
        maxY *= 1.05;

        int marginLeft   = 55;
        int marginBottom = 35;
        int marginTop    = 50;
        int marginRight  = 20;

        double plotWidth  = W - marginLeft - marginRight;
        double plotHeight = H - marginTop  - marginBottom;

        int originX = marginLeft;
        int originY = H - marginBottom;

        double scaleX = plotWidth  / maxX;
        double scaleY = plotHeight / maxY;

        // Grid
        double gridStep = 150;
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(210, 210, 210));
        for (double x = gridStep; x <= maxX; x += gridStep) {
            int sx = (int)(originX + x * scaleX);
            g2.drawLine(sx, originY, sx, marginTop);
        }
        for (double y = gridStep; y <= maxY; y += gridStep) {
            int sy = (int)(originY - y * scaleY);
            g2.drawLine(originX, sy, originX + (int)plotWidth, sy);
        }

        // Axes
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(originX, originY, originX + (int)plotWidth, originY);
        g2.drawLine(originX, originY, originX, marginTop);

        // Axis labels
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.setColor(Color.BLACK);
        FontMetrics fm = g2.getFontMetrics();
        for (double x = gridStep; x <= maxX; x += gridStep) {
            int sx = (int)(originX + x * scaleX);
            String label = String.valueOf((int) x);
            g2.drawString(label, sx - fm.stringWidth(label) / 2, originY + 18);
        }
        for (double y = gridStep; y <= maxY; y += gridStep) {
            int sy = (int)(originY - y * scaleY);
            String label = String.valueOf((int) y);
            g2.drawString(label, originX - fm.stringWidth(label) - 6,
                    sy + fm.getAscent() / 2);
        }

        // Tour edges
        if (tour != null && tour.length > 1) {
            g2.setColor(new Color(0, 160, 0));
            g2.setStroke(new BasicStroke(1.8f));
            for (int i = 0; i < tour.length - 1; i++) {
                City a = cities.get(tour[i]);
                City b = cities.get(tour[i + 1]);
                g2.drawLine(
                        (int)(originX + a.getX() * scaleX), (int)(originY - a.getY() * scaleY),
                        (int)(originX + b.getX() * scaleX), (int)(originY - b.getY() * scaleY)
                );
            }
            City last  = cities.get(tour[tour.length - 1]);
            City first = cities.get(tour[0]);
            g2.drawLine(
                    (int)(originX + last.getX()  * scaleX), (int)(originY - last.getY()  * scaleY),
                    (int)(originX + first.getX() * scaleX), (int)(originY - first.getY() * scaleY)
            );
        }

        // City dots
        for (City c : cities) {
            int x = (int)(originX + c.getX() * scaleX);
            int y = (int)(originY - c.getY() * scaleY);
            g2.setColor(Color.RED);
            g2.fillOval(x - 5, y - 5, 10, 10);
            g2.setColor(new Color(180, 0, 0));
            g2.drawOval(x - 5, y - 5, 10, 10);
        }

        // Title
        g2.setFont(new Font("Times New Roman", Font.BOLD, 18));
        g2.setColor(Color.BLACK);
        String title = "TSP – ACO";
        g2.drawString(title, W / 2 - g2.getFontMetrics().stringWidth(title) / 2, 22);

        // Iteration label
        if (!iterationLabel.isEmpty()) {
            g2.setFont(new Font("Arial", Font.PLAIN, 13));
            g2.setColor(new Color(60, 60, 180));
            g2.drawString(iterationLabel,
                    W / 2 - g2.getFontMetrics().stringWidth(iterationLabel) / 2, 40);
        }
    }
}