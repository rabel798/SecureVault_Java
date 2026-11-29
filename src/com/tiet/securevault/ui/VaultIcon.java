package com.tiet.securevault.ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Small Swing icons drawn on a 24-unit grid, independent of installed fonts. */
final class VaultIcon implements Icon {
    enum Shape {
        LOCK, SEARCH, PLUS, GRID, STAR, STAR_FILLED, FOLDER, SCHOOL, BRIEFCASE, WALLET,
        LINK, COPY, EDIT, DELETE, USER, EYE, EYE_OFF, CHEVRON_DOWN
    }

    private final Shape shape;
    private final Color color;
    private final int size;

    VaultIcon(Shape shape, Color color, int size) {
        this.shape = shape;
        this.color = color;
        this.size = size;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(x, y);
        g.scale(size / 24.0, size / 24.0);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        switch (shape) {
            case LOCK -> {
                g.drawRoundRect(5, 10, 14, 11, 4, 4);
                g.drawArc(8, 3, 8, 10, 0, 180);
                g.drawLine(8, 8, 8, 10);
                g.drawLine(16, 8, 16, 10);
                g.drawLine(12, 14, 12, 17);
            }
            case CHEVRON_DOWN -> g.drawPolyline(new int[]{5, 12, 19}, new int[]{9, 16, 9}, 3);
            case SEARCH -> {
                g.drawOval(4, 4, 12, 12);
                g.drawLine(14, 14, 20, 20);
            }
            case PLUS -> {
                g.drawLine(5, 12, 19, 12);
                g.drawLine(12, 5, 12, 19);
            }
            case GRID -> {
                g.drawRoundRect(3, 3, 7, 7, 2, 2);
                g.drawRoundRect(14, 3, 7, 7, 2, 2);
                g.drawRoundRect(3, 14, 7, 7, 2, 2);
                g.drawRoundRect(14, 14, 7, 7, 2, 2);
            }
            case STAR, STAR_FILLED -> {
                int[] pointsX = {12, 15, 21, 17, 18, 12, 6, 7, 3, 9};
                int[] pointsY = {3, 9, 10, 14, 21, 18, 21, 14, 10, 9};
                g.drawPolygon(pointsX, pointsY, 10);
                if (shape == Shape.STAR_FILLED) {
                    g.fillPolygon(pointsX, pointsY, 10);
                }
            }
            case FOLDER -> g.drawPolygon(new int[]{3, 3, 9, 12, 21, 21},
                    new int[]{19, 6, 6, 9, 9, 19}, 6);
            case SCHOOL -> {
                g.drawPolygon(new int[]{2, 12, 22, 12}, new int[]{9, 4, 9, 14}, 4);
                g.drawPolyline(new int[]{6, 6, 12, 18, 18}, new int[]{11, 16, 19, 16, 11}, 5);
                g.drawLine(22, 9, 22, 16);
            }
            case BRIEFCASE -> {
                g.drawRoundRect(3, 7, 18, 13, 3, 3);
                g.drawPolyline(new int[]{8, 8, 16, 16}, new int[]{7, 4, 4, 7}, 4);
                g.drawLine(3, 12, 21, 12);
                g.drawLine(12, 11, 12, 14);
            }
            case WALLET -> {
                g.drawRoundRect(3, 5, 18, 14, 4, 4);
                g.drawRoundRect(13, 9, 8, 6, 3, 3);
                g.fillOval(16, 11, 2, 2);
            }
            case LINK -> {
                g.drawPolyline(new int[]{11, 4, 4, 19, 19}, new int[]{5, 5, 20, 20, 13}, 5);
                g.drawPolyline(new int[]{14, 20, 20}, new int[]{4, 4, 10}, 3);
                g.drawLine(12, 12, 20, 4);
            }
            case COPY -> {
                g.drawRoundRect(9, 8, 11, 13, 3, 3);
                g.drawPolyline(new int[]{15, 15, 4, 4, 7}, new int[]{5, 3, 3, 16, 16}, 5);
            }
            case EDIT -> {
                g.drawPolygon(new int[]{4, 5, 17, 21, 9}, new int[]{20, 15, 3, 7, 19}, 5);
                g.drawLine(14, 6, 18, 10);
            }
            case DELETE -> {
                g.drawLine(4, 6, 20, 6);
                g.drawPolyline(new int[]{6, 7, 17, 18}, new int[]{6, 21, 21, 6}, 4);
                g.drawPolyline(new int[]{9, 9, 15, 15}, new int[]{6, 3, 3, 6}, 4);
                g.drawLine(10, 10, 10, 17);
                g.drawLine(14, 10, 14, 17);
            }
            case USER -> {
                g.drawOval(8, 3, 8, 8);
                g.drawArc(4, 13, 16, 13, 0, 180);
            }
            case EYE, EYE_OFF -> {
                g.drawOval(3, 6, 18, 12);
                g.drawOval(9, 9, 6, 6);
                if (shape == Shape.EYE_OFF) {
                    g.drawLine(4, 4, 20, 20);
                }
            }
        }
        g.dispose();
    }
}
