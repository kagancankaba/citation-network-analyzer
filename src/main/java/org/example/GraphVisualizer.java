//200201049 Kagan Can Kaba
package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GraphVisualizer extends JFrame {

    public GraphVisualizer(Article centerArticle, List<Article> references, List<Article> citingArticles,
                           int hIndex, String hCoreStr, double hMedian, Map<String, Integer> citationCounts) {

        setTitle("Makale Graf Gorunumu - " + centerArticle.getId());
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        GraphPanel panel = new GraphPanel(centerArticle, references, citingArticles,
                hIndex, hCoreStr, hMedian, citationCounts);
        add(panel);

        setVisible(true);
    }

    static class GraphPanel extends JPanel {
        private final Article centerNode;
        private final List<Article> outNodes;
        private final List<Article> inNodes;

        // h-index core median
        private final int hIndex;
        private final String hCoreStr;
        private final double hMedian;
        private final Map<String, Integer> citationCounts;

        // nodelarin yerlerini tutan liste
        private final List<NodeArea> drawnNodes = new ArrayList<>();

        // cursorin uzerinde oldugu makale
        private Article hoveredArticle = null;
        private int mouseX = 0;
        private int mouseY = 0;

        public GraphPanel(Article center, List<Article> out, List<Article> in,
                          int hIndex, String hCoreStr, double hMedian, Map<String, Integer> citationCounts) {
            this.centerNode = center;
            this.outNodes = out;
            this.inNodes = in;
            this.hIndex = hIndex;
            this.hCoreStr = hCoreStr;
            this.hMedian = hMedian;
            this.citationCounts = citationCounts;

            setBackground(Color.WHITE);

            // Mouse hareketleri
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    mouseX = e.getX();
                    mouseY = e.getY();
                    checkHover(); // imlec nodeun uzerinde mi
                    repaint();    // pencereyi guncelle
                }
            });
        }

        // imlec hangi nodeun uzerinde bulan metot
        private void checkHover() {
            hoveredArticle = null;
            for (int i = drawnNodes.size() - 1; i >= 0; i--) {
                NodeArea node = drawnNodes.get(i);
                // Mesafe hesabi
                double dist = Math.sqrt(Math.pow(mouseX - node.x, 2) + Math.pow(mouseY - node.y, 2));
                if (dist <= node.radius) {
                    hoveredArticle = node.article;
                    break;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            drawnNodes.clear();

            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int centerY = height / 2;

            g2d.setColor(Color.LIGHT_GRAY);

            if (outNodes != null) {
                int radius = Math.min(width, height) / 3;
                double angleStep = Math.PI / (outNodes.size() + 1);
                for (int i = 0; i < outNodes.size(); i++) {
                    double angle = Math.PI + (angleStep * (i + 1));
                    int x = centerX + (int) (radius * Math.cos(angle));
                    int y = centerY + (int) (radius * Math.sin(angle));
                    g2d.drawLine(centerX, centerY, x, y);
                }
            }

            if (inNodes != null) {
                int radius = Math.min(width, height) / 3;
                double angleStep = Math.PI / (inNodes.size() + 1);
                for (int i = 0; i < inNodes.size(); i++) {
                    double angle = (angleStep * (i + 1));
                    int x = centerX + (int) (radius * Math.cos(angle));
                    int y = centerY + (int) (radius * Math.sin(angle));
                    g2d.drawLine(x, y, centerX, centerY);
                }
            }

            //nodelarin cizimi
            drawNode(g2d, centerX, centerY, 30, Color.ORANGE, centerNode);

            //giden referanslar
            if (outNodes != null) {
                int radius = Math.min(width, height) / 3;
                double angleStep = Math.PI / (outNodes.size() + 1);
                for (int i = 0; i < outNodes.size(); i++) {
                    double angle = Math.PI + (angleStep * (i + 1));
                    int x = centerX + (int) (radius * Math.cos(angle));
                    int y = centerY + (int) (radius * Math.sin(angle));
                    drawNode(g2d, x, y, 15, new Color(100, 149, 237), outNodes.get(i));
                }
            }

            //gelen referanslar
            if (inNodes != null) {
                int radius = Math.min(width, height) / 3;
                double angleStep = Math.PI / (inNodes.size() + 1);
                for (int i = 0; i < inNodes.size(); i++) {
                    double angle = (angleStep * (i + 1));
                    int x = centerX + (int) (radius * Math.cos(angle));
                    int y = centerY + (int) (radius * Math.sin(angle));
                    drawNode(g2d, x, y, 15, new Color(60, 179, 113), inNodes.get(i));
                }
            }

            drawStatsBox(g2d);

            if (hoveredArticle != null) {
                drawTooltip(g2d);
            }
        }

        private void drawNode(Graphics2D g2, int x, int y, int r, Color color, Article article) {
            g2.setColor(color);
            g2.fillOval(x - r, y - r, 2 * r, 2 * r);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1));
            g2.drawOval(x - r, y - r, 2 * r, 2 * r);

            drawnNodes.add(new NodeArea(x, y, r, article));
        }

        // imlec nodeun uzerinde gelince cikacak box
        private void drawTooltip(Graphics2D g2) {

            String idVal = (hoveredArticle.getId() != null) ? hoveredArticle.getId() : "Bilinmiyor";
            String id = "id: " + idVal;

            String authorVal = "Bilinmiyor";
            if (hoveredArticle.getAuthors() != null && !hoveredArticle.getAuthors().isEmpty()) {
                authorVal = hoveredArticle.getAuthors().get(0);
            }
            String author = "author: " + authorVal;

            String titleVal = (hoveredArticle.getTitle() != null) ? hoveredArticle.getTitle() : "Başlıksız";
            if (titleVal.length() > 40) {
                titleVal = titleVal.substring(0, 40) + "...";
            }
            String title = "title: " + titleVal;

            String year = "year: " + hoveredArticle.getYear();

            int citCount = 0;
            if (citationCounts != null) {
                citCount = citationCounts.getOrDefault(hoveredArticle.getId(), 0);
            }
            String citation = "citation: " + citCount;

            int boxW = 300;
            int boxH = 100;
            int x = mouseX + 15;
            int y = mouseY + 15;

            if (x + boxW > getWidth()) x = mouseX - boxW - 5;
            if (y + boxH > getHeight()) y = mouseY - boxH - 5;

            g2.setColor(Color.WHITE);
            g2.fillRect(x, y, boxW, boxH);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1));
            g2.drawRect(x, y, boxW, boxH);

            // Yazıları Yaz
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            int textX = x + 10;
            int textY = y + 20;
            int lineHeight = 18;

            g2.drawString(id, textX, textY);
            g2.drawString(author, textX, textY + lineHeight);
            g2.drawString(title, textX, textY + lineHeight * 2);
            g2.drawString(year, textX, textY + lineHeight * 3);
            g2.drawString(citation, textX, textY + lineHeight * 4);
        }

        private void drawStatsBox(Graphics2D g2) {
            int boxX = 20;
            int boxY = 20;
            int boxW = 350;
            int boxH = 160;

            g2.setColor(new Color(240, 248, 255, 230));
            g2.fillRect(boxX, boxY, boxW, boxH);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(boxX, boxY, boxW, boxH);

            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.drawString("ANALIZ SONUCLARI", boxX + 10, boxY + 25);

            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("H-Index : " + hIndex, boxX + 10, boxY + 50);
            g2.drawString("H-Median: " + hMedian, boxX + 10, boxY + 70);
            g2.drawString("H-Core  : " + hCoreStr, boxX + 10, boxY + 90);

            g2.setStroke(new BasicStroke(1));
            g2.drawLine(boxX + 10, boxY + 105, boxX + boxW - 10, boxY + 105);

            g2.setColor(Color.ORANGE); g2.fillOval(boxX + 10, boxY + 115, 10, 10);
            g2.setColor(Color.BLACK); g2.drawString("Secilen Makale", boxX + 25, boxY + 125);

            g2.setColor(new Color(100, 149, 237)); g2.fillOval(boxX + 10, boxY + 130, 10, 10);
            g2.setColor(Color.BLACK); g2.drawString("Referans Verdikleri (Giden)", boxX + 25, boxY + 140);

            g2.setColor(new Color(60, 179, 113)); g2.fillOval(boxX + 10, boxY + 145, 10, 10);
            g2.setColor(Color.BLACK); g2.drawString("Atif Yapanlar (Gelen)", boxX + 25, boxY + 155);
        }

        private static class NodeArea {
            int x, y, radius;
            Article article;

            public NodeArea(int x, int y, int radius, Article article) {
                this.x = x;
                this.y = y;
                this.radius = radius;
                this.article = article;
            }
        }
    }
}