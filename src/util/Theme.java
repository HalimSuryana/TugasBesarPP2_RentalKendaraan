package util;

import java.awt.Color;
import java.awt.Font;

/** Satu tempat untuk semua warna dan font agar tampilan konsisten di seluruh form. */
public final class Theme {

    private Theme() { }

    public static final Color NAVY      = new Color(0x14, 0x21, 0x3D);
    public static final Color NAVY_SOFT = new Color(0x2A, 0x3A, 0x63);
    public static final Color AMBER     = new Color(0xF4, 0xA3, 0x00);
    public static final Color CREAM     = new Color(0xFA, 0xF8, 0xF4);
    public static final Color WHITE     = Color.WHITE;
    public static final Color BORDER    = new Color(0xE3, 0xDF, 0xD5);
    public static final Color TEXT      = new Color(0x14, 0x21, 0x3D);
    public static final Color TEXT_MUTED = new Color(0x6B, 0x6A, 0x66);
    public static final Color SIDEBAR_TEXT = new Color(0xC9, 0xD0, 0xE0);
    public static final Color DANGER    = new Color(0xB3, 0x3A, 0x2A);

    public static final Font FONT_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
}
