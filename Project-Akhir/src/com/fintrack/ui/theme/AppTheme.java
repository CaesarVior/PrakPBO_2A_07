package com.fintrack.ui.theme;

import com.fintrack.model.Category;

import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.text.NumberFormat;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * SRP: Centralizes visual design tokens using Swing PLAF UIResource types.
 */
public final class AppTheme {
    public static final ColorUIResource BG_APP = new ColorUIResource(244, 246, 251);
    public static final ColorUIResource BG_SIDEBAR = new ColorUIResource(15, 23, 42);
    public static final ColorUIResource BG_SIDEBAR_HOVER = new ColorUIResource(30, 41, 59);
    public static final ColorUIResource BG_SIDEBAR_ACTIVE = new ColorUIResource(51, 65, 85);
    public static final ColorUIResource BG_CARD = new ColorUIResource(255, 255, 255);
    public static final ColorUIResource BORDER_SUBTLE = new ColorUIResource(226, 232, 240);

    public static final ColorUIResource TEXT_PRIMARY = new ColorUIResource(15, 23, 42);
    public static final ColorUIResource TEXT_SECONDARY = new ColorUIResource(100, 116, 139);
    public static final ColorUIResource TEXT_ON_DARK = new ColorUIResource(248, 250, 252);
    public static final ColorUIResource TEXT_MUTED_DARK = new ColorUIResource(148, 163, 184);

    public static final ColorUIResource PRIMARY = new ColorUIResource(79, 70, 229);
    public static final ColorUIResource PRIMARY_HOVER = new ColorUIResource(67, 56, 202);
    public static final ColorUIResource PRIMARY_SOFT = new ColorUIResource(238, 242, 255);

    public static final ColorUIResource SUCCESS = new ColorUIResource(16, 185, 129);
    public static final ColorUIResource SUCCESS_SOFT = new ColorUIResource(209, 250, 229);
    public static final ColorUIResource DANGER = new ColorUIResource(239, 68, 68);
    public static final ColorUIResource DANGER_SOFT = new ColorUIResource(254, 226, 226);
    public static final ColorUIResource WARNING = new ColorUIResource(245, 158, 11);
    public static final ColorUIResource WARNING_SOFT = new ColorUIResource(254, 243, 199);

    public static final FontUIResource FONT_BRAND = new FontUIResource("Segoe UI", FontUIResource.BOLD, 20);
    public static final FontUIResource FONT_H1 = new FontUIResource("Segoe UI", FontUIResource.BOLD, 22);
    public static final FontUIResource FONT_H2 = new FontUIResource("Segoe UI", FontUIResource.BOLD, 16);
    public static final FontUIResource FONT_KPI = new FontUIResource("Segoe UI", FontUIResource.BOLD, 22);
    public static final FontUIResource FONT_BODY = new FontUIResource("Segoe UI", FontUIResource.PLAIN, 13);
    public static final FontUIResource FONT_BODY_BOLD = new FontUIResource("Segoe UI", FontUIResource.BOLD, 13);
    public static final FontUIResource FONT_SMALL = new FontUIResource("Segoe UI", FontUIResource.PLAIN, 12);

    private static final NumberFormat IDR_FORMAT = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
    private static final Map<Category, ColorUIResource> CATEGORY_COLORS = new EnumMap<>(Category.class);

    static {
        IDR_FORMAT.setMaximumFractionDigits(0);
        CATEGORY_COLORS.put(Category.SALARY, new ColorUIResource(16, 185, 129));
        CATEGORY_COLORS.put(Category.FREELANCE, new ColorUIResource(59, 130, 246));
        CATEGORY_COLORS.put(Category.INVESTMENT, new ColorUIResource(139, 92, 246));
        CATEGORY_COLORS.put(Category.FOOD, new ColorUIResource(245, 158, 11));
        CATEGORY_COLORS.put(Category.TRANSPORT, new ColorUIResource(14, 165, 233));
        CATEGORY_COLORS.put(Category.HOUSING, new ColorUIResource(239, 68, 68));
        CATEGORY_COLORS.put(Category.ENTERTAINMENT, new ColorUIResource(236, 72, 153));
        CATEGORY_COLORS.put(Category.UTILITIES, new ColorUIResource(99, 102, 241));
        CATEGORY_COLORS.put(Category.EDUCATION, new ColorUIResource(20, 184, 166));
        CATEGORY_COLORS.put(Category.OTHER, new ColorUIResource(100, 116, 139));
    }

    private AppTheme() {
    }

    public static String formatIdr(double amount) {
        return IDR_FORMAT.format(amount);
    }

    public static ColorUIResource getCategoryColor(Category category) {
        return CATEGORY_COLORS.getOrDefault(category, TEXT_SECONDARY);
    }
}
