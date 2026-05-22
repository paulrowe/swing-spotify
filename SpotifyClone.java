import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;
import java.util.*;
import javax.swing.Timer;

/**
 * SpotifyClone — a Java Swing recreation of the Spotify desktop client.
 *
 * Pure GUI: no audio playback. Everything (icons, album art, controls,
 * scrollbars) is custom-painted with Graphics2D for a clean, modern look.
 *
 *   Compile:  javac SpotifyClone.java
 *   Run:      java SpotifyClone
 */
public class SpotifyClone {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try { UIManager.put("ToolTip.background", Theme.ELEV2); } catch (Exception ignored) {}
            new AppFrame().setVisible(true);
        });
    }
}

/* ====================================================================== */
/*  THEME — colors and fonts                                              */
/* ====================================================================== */
final class Theme {
    static final Color BLACK     = new Color(0, 0, 0);
    static final Color BASE      = new Color(18, 18, 18);     // #121212 main surface
    static final Color ELEV1     = new Color(24, 24, 24);     // #181818 cards / sidebar
    static final Color ELEV2     = new Color(42, 42, 42);     // #2a2a2a hover
    static final Color ELEV3     = new Color(60, 60, 60);     // pressed / scrollbar hover
    static final Color GREEN     = new Color(30, 215, 96);    // #1ED760
    static final Color GREEN_DK  = new Color(29, 185, 84);    // #1DB954
    static final Color WHITE     = new Color(255, 255, 255);
    static final Color SUBTEXT   = new Color(179, 179, 179);  // #B3B3B3
    static final Color FAINT     = new Color(122, 122, 122);
    static final Color FIELD     = new Color(36, 36, 36);

    private static String family = null;
    static String family() {
        if (family == null) {
            String[] prefs = {"Gotham", "Montserrat", "Helvetica Neue", "Segoe UI",
                              "SF Pro Text", "Liberation Sans", "DejaVu Sans", "Arial"};
            Set<String> have = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            family = Font.SANS_SERIF;
            for (String p : prefs) if (have.contains(p)) { family = p; break; }
        }
        return family;
    }
    static Font font(int style, float size) {
        return new Font(family(), style, 12).deriveFont(style, size);
    }
}

/* ====================================================================== */
/*  ICONS — every glyph drawn as vector art                               */
/* ====================================================================== */
final class Icons {
    /** Paint a named icon inside an s x s box at the given graphics origin. */
    static void paint(Graphics2D g, String name, double s, Color color) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(color);
        switch (name) {
            case "home": case "home-fill": {
                Path2D house = new Path2D.Double();
                house.moveTo(.08*s, .46*s);
                house.lineTo(.5*s, .07*s);
                house.lineTo(.92*s, .46*s);
                house.lineTo(.92*s, .93*s);
                house.lineTo(.08*s, .93*s);
                house.closePath();
                Path2D door = new Path2D.Double();
                door.append(new RoundRectangle2D.Double(.40*s, .60*s, .20*s, .33*s, .05*s, .05*s), false);
                if (name.equals("home-fill")) {
                    Area a = new Area(house); a.subtract(new Area(door));
                    g.fill(a);
                } else {
                    g.setStroke(new BasicStroke((float)(.085*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(house); g.draw(door);
                }
                break;
            }
            case "search": case "search-fill": {
                double cx = .42*s, cy = .42*s, r = .30*s;
                float sw = (float)(name.equals("search-fill") ? .11*s : .085*s);
                g.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Ellipse2D.Double(cx-r, cy-r, 2*r, 2*r));
                g.draw(new Line2D.Double(cx+r*.72, cy+r*.72, .93*s, .93*s));
                break;
            }
            case "library": case "library-fill": {
                boolean fill = name.equals("library-fill");
                g.setStroke(new BasicStroke((float)(.085*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                RoundRectangle2D b1 = new RoundRectangle2D.Double(.16*s, .22*s, .14*s, .64*s, .05*s, .05*s);
                RoundRectangle2D b2 = new RoundRectangle2D.Double(.38*s, .22*s, .14*s, .64*s, .05*s, .05*s);
                Path2D b3 = new Path2D.Double();
                b3.moveTo(.62*s, .30*s); b3.lineTo(.74*s, .27*s);
                b3.lineTo(.90*s, .83*s); b3.lineTo(.78*s, .86*s); b3.closePath();
                if (fill) { g.fill(b1); g.fill(b2); g.fill(b3); }
                else      { g.draw(b1); g.draw(b2); g.draw(b3); }
                break;
            }
            case "play": {
                Path2D t = new Path2D.Double();
                t.moveTo(.22*s, .12*s); t.lineTo(.22*s, .88*s); t.lineTo(.90*s, .50*s); t.closePath();
                g.fill(t);
                break;
            }
            case "pause": {
                g.fill(new RoundRectangle2D.Double(.24*s, .14*s, .19*s, .72*s, .06*s, .06*s));
                g.fill(new RoundRectangle2D.Double(.57*s, .14*s, .19*s, .72*s, .06*s, .06*s));
                break;
            }
            case "next": case "prev": {
                Path2D tri = new Path2D.Double();
                if (name.equals("next")) {
                    tri.moveTo(.14*s, .16*s); tri.lineTo(.14*s, .84*s); tri.lineTo(.66*s, .50*s); tri.closePath();
                    g.fill(tri);
                    g.fill(new RoundRectangle2D.Double(.70*s, .16*s, .14*s, .68*s, .05*s, .05*s));
                } else {
                    tri.moveTo(.86*s, .16*s); tri.lineTo(.86*s, .84*s); tri.lineTo(.34*s, .50*s); tri.closePath();
                    g.fill(tri);
                    g.fill(new RoundRectangle2D.Double(.16*s, .16*s, .14*s, .68*s, .05*s, .05*s));
                }
                break;
            }
            case "shuffle": {
                g.setStroke(new BasicStroke((float)(.10*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D a = new Path2D.Double();
                a.moveTo(.06*s,.30*s); a.lineTo(.26*s,.30*s); a.lineTo(.72*s,.72*s); a.lineTo(.92*s,.72*s);
                Path2D b = new Path2D.Double();
                b.moveTo(.06*s,.72*s); b.lineTo(.26*s,.72*s); b.lineTo(.46*s,.54*s);
                Path2D c = new Path2D.Double();
                c.moveTo(.58*s,.42*s); c.lineTo(.72*s,.30*s); c.lineTo(.92*s,.30*s);
                g.draw(a); g.draw(b); g.draw(c);
                arrowHead(g, .92*s, .30*s, s);
                arrowHead(g, .92*s, .72*s, s);
                break;
            }
            case "repeat": {
                g.setStroke(new BasicStroke((float)(.10*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D p = new Path2D.Double();
                p.moveTo(.30*s,.20*s); p.lineTo(.70*s,.20*s);
                p.curveTo(.86*s,.20*s,.86*s,.20*s,.86*s,.40*s);
                p.lineTo(.86*s,.56*s);
                Path2D q = new Path2D.Double();
                q.moveTo(.70*s,.80*s); q.lineTo(.30*s,.80*s);
                q.curveTo(.14*s,.80*s,.14*s,.80*s,.14*s,.60*s);
                q.lineTo(.14*s,.44*s);
                g.draw(p); g.draw(q);
                Path2D h1 = new Path2D.Double();
                h1.moveTo(.72*s,.06*s); h1.lineTo(.90*s,.20*s); h1.lineTo(.72*s,.34*s);
                g.fill(closed(h1));
                Path2D h2 = new Path2D.Double();
                h2.moveTo(.28*s,.66*s); h2.lineTo(.10*s,.80*s); h2.lineTo(.28*s,.94*s);
                g.fill(closed(h2));
                break;
            }
            case "heart": case "heart-fill": {
                Path2D h = heartPath(s);
                if (name.equals("heart-fill")) g.fill(h);
                else { g.setStroke(new BasicStroke((float)(.10*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(h); }
                break;
            }
            case "volume": case "volume-mute": {
                Area spk = new Area(new Rectangle2D.Double(.06*s,.37*s,.16*s,.26*s));
                Path2D cone = new Path2D.Double();
                cone.moveTo(.20*s,.37*s); cone.lineTo(.20*s,.63*s);
                cone.lineTo(.46*s,.86*s); cone.lineTo(.46*s,.14*s); cone.closePath();
                spk.add(new Area(cone));
                g.fill(spk);
                g.setStroke(new BasicStroke((float)(.085*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (name.equals("volume-mute")) {
                    g.draw(new Line2D.Double(.58*s,.36*s,.92*s,.64*s));
                    g.draw(new Line2D.Double(.92*s,.36*s,.58*s,.64*s));
                } else {
                    g.draw(new Arc2D.Double(.30*s,.30*s,.40*s,.40*s,-55,110,Arc2D.OPEN));
                    g.draw(new Arc2D.Double(.22*s,.16*s,.66*s,.68*s,-50,100,Arc2D.OPEN));
                }
                break;
            }
            case "plus": {
                g.setStroke(new BasicStroke((float)(.12*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(.5*s,.16*s,.5*s,.84*s));
                g.draw(new Line2D.Double(.16*s,.5*s,.84*s,.5*s));
                break;
            }
            case "queue": {
                g.setStroke(new BasicStroke((float)(.11*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(.10*s,.26*s,.74*s,.26*s));
                g.draw(new Line2D.Double(.10*s,.50*s,.74*s,.50*s));
                g.draw(new Line2D.Double(.10*s,.74*s,.50*s,.74*s));
                Path2D tri = new Path2D.Double();
                tri.moveTo(.66*s,.62*s); tri.lineTo(.66*s,.92*s); tri.lineTo(.92*s,.77*s); tri.closePath();
                g.fill(tri);
                break;
            }
            case "devices": {
                g.setStroke(new BasicStroke((float)(.09*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new RoundRectangle2D.Double(.10*s,.16*s,.62*s,.46*s,.07*s,.07*s));
                g.draw(new Line2D.Double(.30*s,.74*s,.52*s,.74*s));
                g.draw(new Line2D.Double(.41*s,.62*s,.41*s,.74*s));
                g.fill(new RoundRectangle2D.Double(.62*s,.52*s,.30*s,.40*s,.06*s,.06*s));
                break;
            }
            case "expand": {
                g.setStroke(new BasicStroke((float)(.11*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double m = .14*s, n = .40*s;
                g.draw(new Path2D.Double(){{ moveTo(n,m); lineTo(m,m); lineTo(m,n); }});
                g.draw(new Path2D.Double(){{ moveTo(s-n,m); lineTo(s-m,m); lineTo(s-m,n); }});
                g.draw(new Path2D.Double(){{ moveTo(m,s-n); lineTo(m,s-m); lineTo(n,s-m); }});
                g.draw(new Path2D.Double(){{ moveTo(s-m,s-n); lineTo(s-m,s-m); lineTo(s-n,s-m); }});
                break;
            }
            case "chevron-left": case "chevron-right": {
                g.setStroke(new BasicStroke((float)(.13*s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D p = new Path2D.Double();
                if (name.endsWith("left")) { p.moveTo(.62*s,.18*s); p.lineTo(.34*s,.50*s); p.lineTo(.62*s,.82*s); }
                else                       { p.moveTo(.40*s,.18*s); p.lineTo(.68*s,.50*s); p.lineTo(.40*s,.82*s); }
                g.draw(p);
                break;
            }
            case "note": {
                g.fill(new Ellipse2D.Double(.16*s,.62*s,.26*s,.22*s));
                g.fill(new Rectangle2D.Double(.39*s,.22*s,.085*s,.50*s));
                Path2D flag = new Path2D.Double();
                flag.moveTo(.475*s,.22*s); flag.lineTo(.78*s,.30*s);
                flag.lineTo(.78*s,.46*s); flag.lineTo(.475*s,.38*s); flag.closePath();
                g.fill(flag);
                break;
            }
        }
    }

    private static Path2D closed(Path2D p) { p.closePath(); return p; }

    private static void arrowHead(Graphics2D g, double x, double y, double s) {
        double a = .09*s;
        Path2D h = new Path2D.Double();
        h.moveTo(x-a, y-a); h.lineTo(x+a*.6, y); h.lineTo(x-a, y+a); h.closePath();
        g.fill(h);
    }

    static Path2D heartPath(double s) {
        Path2D h = new Path2D.Double();
        h.moveTo(.50*s, .87*s);
        h.curveTo(.50*s,.70*s, .06*s,.56*s, .06*s,.32*s);
        h.curveTo(.06*s,.13*s, .30*s,.07*s, .43*s,.21*s);
        h.curveTo(.47*s,.25*s, .50*s,.29*s, .50*s,.33*s);
        h.curveTo(.50*s,.29*s, .53*s,.25*s, .57*s,.21*s);
        h.curveTo(.70*s,.07*s, .94*s,.13*s, .94*s,.32*s);
        h.curveTo(.94*s,.56*s, .50*s,.70*s, .50*s,.87*s);
        h.closePath();
        return h;
    }
}

/* ====================================================================== */
/*  DATA MODEL                                                            */
/* ====================================================================== */
class Track {
    String title, artist; Color c1, c2;
    Track(String t, String a, Color c1, Color c2) { title=t; artist=a; this.c1=c1; this.c2=c2; }
}
class Tile {
    String name, sub, kind; Color c1, c2; boolean circle;
    Tile(String n, String s, String k, Color c1, Color c2) {
        name=n; sub=s; kind=k; this.c1=c1; this.c2=c2; circle=k.equals("Artist");
    }
}

/* ====================================================================== */
/*  SHARED PAINT HELPERS                                                  */
/* ====================================================================== */
final class Paints {
    /** Mask the 4 corners of a w x h component so it appears round-cornered. */
    static void roundCorners(Graphics2D g, int w, int h, int arc, Color behind) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Area a = new Area(new Rectangle(0, 0, w, h));
        a.subtract(new Area(new RoundRectangle2D.Float(0, 0, w, h, arc, arc)));
        g.setColor(behind);
        g.fill(a);
    }
    /** Green circular play button with soft shadow. */
    static void playButton(Graphics2D g, int cx, int cy, int d, float alpha, boolean pause) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, Math.max(0f, alpha))));
        g.setColor(new Color(0, 0, 0, 90));
        g.fill(new Ellipse2D.Double(cx-d/2.0+2, cy-d/2.0+5, d, d));
        g.setColor(Theme.GREEN);
        g.fill(new Ellipse2D.Double(cx-d/2.0, cy-d/2.0, d, d));
        Graphics2D ic = (Graphics2D) g.create();
        ic.translate(cx-d*0.28, cy-d*0.28);
        Icons.paint(ic, pause ? "pause" : "play", d*0.56, Theme.BLACK);
        ic.dispose();
        g.setComposite(old);
    }
}

/* ====================================================================== */
/*  GENERIC WIDGETS                                                       */
/* ====================================================================== */

/** Panel that paints a filled rounded-rectangle background. */
class RoundedPanel extends JPanel {
    int arc; Color bg;
    RoundedPanel(int arc, Color bg) { this.arc = arc; this.bg = bg; setOpaque(false); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
        g2.dispose();
        super.paintComponent(g);
    }
}

/** Rounded surface that also masks child components into rounded corners. */
class Surface extends JPanel {
    int arc;
    Surface(int arc, Color bg) { this.arc = arc; setBackground(bg); setOpaque(false); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
        g2.dispose();
        super.paintComponent(g);
    }
    @Override public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Paints.roundCorners(g2, getWidth(), getHeight(), arc, Theme.BLACK);
        g2.dispose();
    }
}

/** Square button that draws a vector icon, with hover scale + color shift. */
class IconButton extends JComponent {
    private String icon; private final double frac;
    private Color color = Theme.SUBTEXT, hoverColor = Theme.WHITE;
    private boolean hover, pressed, circleBg = false;
    private Color circleColor = Theme.WHITE;
    private Runnable action;
    private float scale = 1f;

    IconButton(String icon, int size, double frac) {
        this.icon = icon; this.frac = frac;
        setPreferredSize(new Dimension(size, size));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; pressed = false; repaint(); }
            public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            public void mouseReleased(MouseEvent e) {
                pressed = false; repaint();
                if (action != null && contains(e.getPoint())) action.run();
            }
        });
    }
    IconButton onClick(Runnable r) { action = r; return this; }
    IconButton colors(Color base, Color hov) { color = base; hoverColor = hov; repaint(); return this; }
    IconButton circle(Color c) { circleBg = true; circleColor = c; return this; }
    void setIcon(String i) { icon = i; repaint(); }
    String getIconName() { return icon; }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (circleBg) {
            g2.setColor(circleColor);
            float s = hover ? 1.06f : 1f;
            double d = Math.min(w, h) * s;
            g2.fill(new Ellipse2D.Double((w-d)/2, (h-d)/2, d, d));
        }
        double s = Math.min(w, h) * frac;
        double extra = hover && !circleBg ? 1.10 : 1.0;
        s *= extra;
        Graphics2D ig = (Graphics2D) g2.create();
        ig.translate((w - s) / 2, (h - s) / 2);
        Color c = circleBg ? Theme.BLACK : (pressed ? Theme.FAINT : hover ? hoverColor : color);
        Icons.paint(ig, icon, s, c);
        ig.dispose();
        g2.dispose();
    }
}

/** Pill-shaped text button. */
class PillButton extends JComponent {
    private final String text; private boolean hover;
    private Color fg, bg; private Runnable action; private final boolean filled;
    PillButton(String text, boolean filled) {
        this.text = text; this.filled = filled;
        fg = filled ? Theme.BLACK : Theme.SUBTEXT;
        bg = filled ? Theme.WHITE : null;
        setFont(Theme.font(Font.BOLD, 14f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        FontMetrics fm = getFontMetrics(getFont());
        int w = fm.stringWidth(text) + (filled ? 64 : 36);
        setPreferredSize(new Dimension(w, filled ? 48 : 40));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            public void mouseReleased(MouseEvent e){ if (action != null) action.run(); }
        });
    }
    PillButton onClick(Runnable r) { action = r; return this; }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        double scale = hover ? 1.04 : 1.0;
        int sw = (int)(w*scale), sh = (int)(h*scale);
        int ox = (w-sw)/2, oy = (h-sh)/2;
        if (filled) {
            g2.setColor(hover ? Theme.WHITE : new Color(245,245,245));
            g2.fill(new RoundRectangle2D.Float(ox, oy, sw, sh, sh, sh));
        }
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        Color tc = filled ? Theme.BLACK : (hover ? Theme.WHITE : Theme.SUBTEXT);
        g2.setColor(tc);
        int tx = (w - fm.stringWidth(text)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
        g2.dispose();
    }
}

/** A thin draggable track bar used for the seek bar and the volume slider. */
class TrackBar extends JComponent {
    private double value;             // 0..1
    private boolean hover, dragging;
    private java.util.function.DoubleConsumer onChange;
    private Color fillColor = Theme.WHITE;

    TrackBar(double initial) {
        value = initial;
        setPreferredSize(new Dimension(120, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter ma = new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            public void mousePressed(MouseEvent e) { dragging = true; apply(e); }
            public void mouseReleased(MouseEvent e){ dragging = false; repaint(); }
            public void mouseDragged(MouseEvent e) { apply(e); }
        };
        addMouseListener(ma); addMouseMotionListener(ma);
    }
    TrackBar onChange(java.util.function.DoubleConsumer c) { onChange = c; return this; }
    void setValue(double v) { value = Math.max(0, Math.min(1, v)); repaint(); }
    double getValue() { return value; }
    private void apply(MouseEvent e) {
        int pad = 8;
        double v = (e.getX() - pad) / (double)(getWidth() - 2*pad);
        value = Math.max(0, Math.min(1, v));
        if (onChange != null) onChange.accept(value);
        repaint();
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int pad = 8, w = getWidth() - 2*pad, h = getHeight();
        int trackH = 4, ty = (h - trackH) / 2;
        boolean active = hover || dragging;
        g2.setColor(new Color(80, 80, 80));
        g2.fill(new RoundRectangle2D.Float(pad, ty, w, trackH, trackH, trackH));
        int fw = (int) Math.round(w * value);
        g2.setColor(active ? Theme.GREEN : fillColor);
        g2.fill(new RoundRectangle2D.Float(pad, ty, fw, trackH, trackH, trackH));
        if (active) {
            int knob = 12;
            g2.setColor(Theme.WHITE);
            g2.fill(new Ellipse2D.Float(pad + fw - knob/2f, (h-knob)/2f, knob, knob));
        }
        g2.dispose();
    }
}

/** FlowLayout that reports a correct preferred size so rows wrap inside scrollpanes. */
class WrapLayout extends FlowLayout {
    WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }
    @Override public Dimension preferredLayoutSize(Container t) { return layoutSize(t, true); }
    @Override public Dimension minimumLayoutSize(Container t) {
        Dimension d = layoutSize(t, false); d.width -= (getHgap() + 1); return d;
    }
    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            Container c = target;
            while (c.getSize().width == 0 && c.getParent() != null) c = c.getParent();
            int targetW = c.getSize().width;
            if (targetW == 0) targetW = Integer.MAX_VALUE;
            int hgap = getHgap(), vgap = getVgap();
            Insets in = target.getInsets();
            int maxW = targetW - (in.left + in.right + hgap * 2);
            Dimension dim = new Dimension(0, 0);
            int rowW = 0, rowH = 0;
            for (Component m : target.getComponents()) {
                if (!m.isVisible()) continue;
                Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                if (rowW + d.width > maxW && rowW > 0) {
                    dim.width = Math.max(dim.width, rowW);
                    dim.height += rowH + vgap;
                    rowW = 0; rowH = 0;
                }
                if (rowW != 0) rowW += hgap;
                rowW += d.width;
                rowH = Math.max(rowH, d.height);
            }
            dim.width = Math.max(dim.width, rowW);
            dim.height += rowH;
            dim.width += in.left + in.right + hgap * 2;
            dim.height += in.top + in.bottom + vgap * 2;
            return dim;
        }
    }
}

/** Slim Spotify-style scrollbar. */
class SlimScrollBarUI extends BasicScrollBarUI {
    @Override protected void configureScrollBarColors() {}
    @Override protected JButton createDecreaseButton(int o) { return zero(); }
    @Override protected JButton createIncreaseButton(int o) { return zero(); }
    private JButton zero() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }
    @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}
    @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean active = isThumbRollover() || isDragging;
        g2.setColor(active ? new Color(120,120,120) : new Color(89,89,89));
        int inset = 3;
        g2.fillRoundRect(r.x+inset, r.y+inset, r.width-2*inset, r.height-2*inset, 8, 8);
        g2.dispose();
    }
    private boolean isDragging;
}

/* ====================================================================== */
/*  TEXT HELPERS                                                          */
/* ====================================================================== */
final class Txt {
    static String ellipsize(FontMetrics fm, String s, int maxW) {
        if (s == null) return "";
        if (fm.stringWidth(s) <= maxW) return s;
        String e = "\u2026";
        while (s.length() > 0 && fm.stringWidth(s + e) > maxW) s = s.substring(0, s.length() - 1);
        return s + e;
    }
    static List<String> wrap(FontMetrics fm, String s, int maxW, int maxLines) {
        List<String> lines = new ArrayList<>();
        String[] words = s.split(" ");
        StringBuilder cur = new StringBuilder();
        for (String w : words) {
            String test = cur.length() == 0 ? w : cur + " " + w;
            if (fm.stringWidth(test) > maxW && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(w);
                if (lines.size() == maxLines - 1) break;
            } else cur = new StringBuilder(test);
        }
        if (lines.size() < maxLines) lines.add(cur.toString());
        else {
            String last = lines.get(maxLines - 1);
            StringBuilder rest = new StringBuilder(last);
            for (String w : words) {} // remaining merged
            lines.set(maxLines - 1, ellipsize(fm, last + " \u2026", maxW));
        }
        while (lines.size() > maxLines) lines.remove(lines.size() - 1);
        return lines;
    }
}

/* ====================================================================== */
/*  ALBUM CARD  (used in home content sections)                           */
/* ====================================================================== */
class AlbumCard extends JComponent {
    private final Tile tile;
    private float hover = 0f;             // 0..1 animated
    private Timer anim;
    private boolean over;

    AlbumCard(Tile t, java.util.function.Consumer<Track> onPlay) {
        this.tile = t;
        setPreferredSize(new Dimension(184, 262));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(t.name);
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { over = true; startAnim(); }
            public void mouseExited(MouseEvent e)  { over = false; startAnim(); }
            public void mouseReleased(MouseEvent e) {
                if (contains(e.getPoint()) && onPlay != null)
                    onPlay.accept(new Track(t.name, t.kind.equals("Artist") ? "Artist" : t.sub, t.c1, t.c2));
            }
        });
    }
    private void startAnim() {
        if (anim != null && anim.isRunning()) return;
        anim = new Timer(16, e -> {
            float target = over ? 1f : 0f;
            hover += (target - hover) * 0.25f;
            if (Math.abs(target - hover) < 0.02f) { hover = target; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        anim.start();
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        Color bg = mix(Theme.ELEV1, Theme.ELEV2, hover);
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));

        int pad = 16, art = w - 2 * pad;
        Shape clip;
        if (tile.circle) clip = new Ellipse2D.Float(pad, pad, art, art);
        else             clip = new RoundRectangle2D.Float(pad, pad, art, art, 8, 8);
        Graphics2D ag = (Graphics2D) g2.create();
        ag.setClip(clip);
        ag.setPaint(new GradientPaint(pad, pad, tile.c1, pad + art, pad + art, tile.c2));
        ag.fillRect(pad, pad, art, art);
        // faint icon centred in the art
        double ic = art * 0.36;
        Graphics2D ng = (Graphics2D) ag.create();
        ng.translate(pad + (art - ic) / 2, pad + (art - ic) / 2);
        Icons.paint(ng, tile.circle ? "note" : "note", ic, new Color(255, 255, 255, 60));
        ng.dispose();
        ag.dispose();

        int tx = pad, ty = pad + art + 24;
        g2.setFont(Theme.font(Font.BOLD, 15.5f));
        g2.setColor(Theme.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(Txt.ellipsize(fm, tile.name, w - 2 * pad), tx, ty);

        g2.setFont(Theme.font(Font.PLAIN, 13f));
        g2.setColor(Theme.SUBTEXT);
        FontMetrics fm2 = g2.getFontMetrics();
        List<String> sub = Txt.wrap(fm2, tile.sub, w - 2 * pad, 2);
        int sy = ty + 22;
        for (String line : sub) { g2.drawString(line, tx, sy); sy += 18; }
        g2.dispose();
    }
    @Override public void paint(Graphics g) {
        super.paint(g);
        if (hover > 0.02f) {
            Graphics2D g2 = (Graphics2D) g.create();
            int pad = 16, art = getWidth() - 2 * pad;
            int d = 48;
            int cx = pad + art - 26;
            int cy = pad + art - 26 + (int) ((1 - hover) * 16);
            Paints.playButton(g2, cx, cy, d, hover, false);
            g2.dispose();
        }
    }
    static Color mix(Color a, Color b, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
            (int) (a.getRed()   + (b.getRed()   - a.getRed())   * t),
            (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            (int) (a.getBlue()  + (b.getBlue()  - a.getBlue())  * t));
    }
}

/* ====================================================================== */
/*  QUICK TILE  (the wide tiles at the top of Home)                       */
/* ====================================================================== */
class QuickTile extends JComponent {
    private final Tile tile;
    private float hover = 0f; private boolean over; private Timer anim;

    QuickTile(Tile t, java.util.function.Consumer<Track> onPlay) {
        this.tile = t;
        setPreferredSize(new Dimension(280, 64));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { over = true; anim(); }
            public void mouseExited(MouseEvent e)  { over = false; anim(); }
            public void mouseReleased(MouseEvent e) {
                if (contains(e.getPoint()) && onPlay != null)
                    onPlay.accept(new Track(t.name, "Playlist", t.c1, t.c2));
            }
        });
    }
    private void anim() {
        if (anim != null && anim.isRunning()) return;
        anim = new Timer(16, e -> {
            float tg = over ? 1f : 0f;
            hover += (tg - hover) * 0.3f;
            if (Math.abs(tg - hover) < 0.02f) { hover = tg; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        anim.start();
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), arc = 6;
        int a = (int) (28 + 42 * hover);
        g2.setColor(new Color(255, 255, 255, a));
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
        // left art square with only the left corners rounded
        Area artClip = new Area(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
        artClip.intersect(new Area(new Rectangle(0, 0, h, h)));
        Graphics2D ag = (Graphics2D) g2.create();
        ag.setClip(artClip);
        ag.setPaint(new GradientPaint(0, 0, tile.c1, h, h, tile.c2));
        ag.fillRect(0, 0, h, h);
        Graphics2D ng = (Graphics2D) ag.create();
        double ic = h * 0.34;
        ng.translate((h - ic) / 2, (h - ic) / 2);
        Icons.paint(ng, "note", ic, new Color(255, 255, 255, 70));
        ng.dispose();
        ag.dispose();

        g2.setFont(Theme.font(Font.BOLD, 14.5f));
        g2.setColor(Theme.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int textX = h + 14;
        g2.drawString(Txt.ellipsize(fm, tile.name, w - textX - 56),
                      textX, h / 2 + fm.getAscent() / 2 - 2);
        g2.dispose();
    }
    @Override public void paint(Graphics g) {
        super.paint(g);
        if (hover > 0.02f) {
            Graphics2D g2 = (Graphics2D) g.create();
            int d = 40, cx = getWidth() - 32, cy = getHeight() / 2 + (int) ((1 - hover) * 8);
            Paints.playButton(g2, cx, cy, d, hover, false);
            g2.dispose();
        }
    }
}

/* ====================================================================== */
/*  GENRE TILE  (search page)                                             */
/* ====================================================================== */
class GenreTile extends JComponent {
    private final String name; private final Color color;
    private boolean over;
    GenreTile(String name, Color color) {
        this.name = name; this.color = color;
        setPreferredSize(new Dimension(204, 110));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { over = true; repaint(); }
            public void mouseExited(MouseEvent e)  { over = false; repaint(); }
        });
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        double sc = over ? 1.03 : 1.0;
        int sw = (int) (w * sc), sh = (int) (h * sc);
        int ox = (w - sw) / 2, oy = (h - sh) / 2;
        RoundRectangle2D rr = new RoundRectangle2D.Float(ox, oy, sw, sh, 10, 10);
        g2.setColor(color);
        g2.fill(rr);
        g2.setClip(rr);
        // tilted thumbnail poking from the bottom-right corner
        Graphics2D tg = (Graphics2D) g2.create();
        tg.translate(ox + sw - 30, oy + sh - 22);
        tg.rotate(Math.toRadians(25));
        tg.setColor(new Color(0, 0, 0, 70));
        tg.fill(new RoundRectangle2D.Float(2, 4, 64, 64, 4, 4));
        tg.setPaint(new GradientPaint(0, 0, color.brighter(), 64, 64, color.darker().darker()));
        tg.fill(new RoundRectangle2D.Float(0, 0, 64, 64, 4, 4));
        tg.dispose();
        g2.setFont(Theme.font(Font.BOLD, 16f));
        g2.setColor(Theme.WHITE);
        g2.drawString(name, ox + 16, oy + 30);
        g2.dispose();
    }
}

/* ====================================================================== */
/*  SIDEBAR PIECES                                                        */
/* ====================================================================== */
class NavItem extends JComponent {
    private final String label, icon;
    private boolean selected, hover;
    NavItem(String icon, String label, boolean selected, Runnable onClick) {
        this.icon = icon; this.label = label; this.selected = selected;
        setPreferredSize(new Dimension(220, 44));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            public void mouseReleased(MouseEvent e) { if (onClick != null) onClick.run(); }
        });
    }
    void setSelected(boolean s) { selected = s; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int h = getHeight();
        Color c = selected ? Theme.WHITE : hover ? Theme.WHITE : Theme.SUBTEXT;
        Graphics2D ig = (Graphics2D) g2.create();
        ig.translate(14, (h - 24) / 2);
        Icons.paint(ig, selected ? icon + "-fill" : icon, 24, c);
        ig.dispose();
        g2.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 15f).deriveFont(Font.BOLD));
        g2.setColor(c);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, 50, h / 2 + fm.getAscent() / 2 - 2);
        g2.dispose();
    }
}

class LibraryRow extends JComponent {
    private final Tile tile; private boolean hover; private boolean selected;
    LibraryRow(Tile t, java.util.function.Consumer<Track> onPlay) {
        this.tile = t;
        setPreferredSize(new Dimension(240, 62));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            public void mouseReleased(MouseEvent e) {
                if (contains(e.getPoint()) && onPlay != null)
                    onPlay.accept(new Track(tile.name,
                        tile.kind.equals("Artist") ? "Artist" : tile.sub, tile.c1, tile.c2));
            }
        });
    }
    void setSelected(boolean s) { selected = s; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (hover || selected) {
            g2.setColor(selected ? Theme.ELEV3 : Theme.ELEV2);
            g2.fill(new RoundRectangle2D.Float(4, 4, w - 8, h - 8, 8, 8));
        }
        int s = 48, x = 12, y = (h - s) / 2;
        Shape clip = tile.circle ? new Ellipse2D.Float(x, y, s, s)
                                 : new RoundRectangle2D.Float(x, y, s, s, 6, 6);
        Graphics2D ag = (Graphics2D) g2.create();
        ag.setClip(clip);
        ag.setPaint(new GradientPaint(x, y, tile.c1, x + s, y + s, tile.c2));
        ag.fillRect(x, y, s, s);
        if (tile.name.equals("Liked Songs")) {
            Graphics2D hg = (Graphics2D) ag.create();
            hg.translate(x + s * 0.28, y + s * 0.28);
            Icons.paint(hg, "heart-fill", s * 0.44, Theme.WHITE);
            hg.dispose();
        } else {
            Graphics2D ng = (Graphics2D) ag.create();
            double ic = s * 0.4;
            ng.translate(x + (s - ic) / 2, y + (s - ic) / 2);
            Icons.paint(ng, "note", ic, new Color(255, 255, 255, 70));
            ng.dispose();
        }
        ag.dispose();

        int tx = x + s + 12;
        g2.setFont(Theme.font(Font.BOLD, 14.5f));
        g2.setColor(tile.name.equals("Liked Songs") || selected ? Theme.WHITE : Theme.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(Txt.ellipsize(fm, tile.name, w - tx - 14), tx, h / 2 - 2);
        g2.setFont(Theme.font(Font.PLAIN, 12.5f));
        g2.setColor(Theme.SUBTEXT);
        FontMetrics fm2 = g2.getFontMetrics();
        g2.drawString(Txt.ellipsize(fm2, tile.sub, w - tx - 14), tx, h / 2 + 16);
        g2.dispose();
    }
}

class Chip extends JComponent {
    private final String text; private boolean hover, selected;
    private final Runnable onClick;
    Chip(String text, Runnable onClick) {
        this.text = text; this.onClick = onClick;
        setFont(Theme.font(Font.PLAIN, 13f));
        FontMetrics fm = getFontMetrics(getFont());
        setPreferredSize(new Dimension(fm.stringWidth(text) + 28, 32));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            public void mouseReleased(MouseEvent e) { if (onClick != null) onClick.run(); }
        });
    }
    void setSelected(boolean s) { selected = s; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setColor(selected ? Theme.WHITE : hover ? Theme.ELEV3 : Theme.ELEV2);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        g2.setFont(getFont());
        g2.setColor(selected ? Theme.BLACK : Theme.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (w - fm.stringWidth(text)) / 2, h / 2 + fm.getAscent() / 2 - 1);
        g2.dispose();
    }
}

class Sidebar extends JPanel {
    private final List<NavItem> navItems = new ArrayList<>();
    Sidebar(java.util.function.Consumer<Track> onPlay, Runnable goHome, Runnable goSearch) {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        setPreferredSize(new Dimension(296, 100));

        // ---- nav box -------------------------------------------------
        Surface nav = new Surface(10, Theme.ELEV1);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        NavItem home = new NavItem("home", "Home", true, null);
        NavItem search = new NavItem("search", "Search", false, null);
        home.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) { select(0); goHome.run(); }
        });
        search.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) { select(1); goSearch.run(); }
        });
        navItems.add(home); navItems.add(search);
        nav.add(home); nav.add(search);
        add(nav, BorderLayout.NORTH);

        // ---- library box --------------------------------------------
        Surface lib = new Surface(10, Theme.ELEV1);
        lib.setLayout(new BorderLayout());
        lib.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        JPanel titleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleBox.setOpaque(false);
        IconButton libIcon = new IconButton("library", 26, 0.92);
        JLabel libLabel = new JLabel("Your Library");
        libLabel.setFont(Theme.font(Font.BOLD, 15f));
        libLabel.setForeground(Theme.SUBTEXT);
        titleBox.add(libIcon); titleBox.add(libLabel);
        header.add(titleBox, BorderLayout.WEST);
        JPanel headerBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        headerBtns.setOpaque(false);
        headerBtns.add(new IconButton("plus", 32, 0.5));
        headerBtns.add(new IconButton("expand", 32, 0.5));
        header.add(headerBtns, BorderLayout.EAST);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        chips.setOpaque(false);
        chips.setBorder(BorderFactory.createEmptyBorder(0, 6, 6, 6));
        List<Chip> chipList = new ArrayList<>();
        String[] chipNames = {"Playlists", "Albums", "Artists"};
        for (String cn : chipNames) {
            Chip c = new Chip(cn, null);
            c.addMouseListener(new MouseAdapter() {
                public void mouseReleased(MouseEvent e) {
                    for (Chip x : chipList) x.setSelected(x == c && !isSel(c));
                }
                private boolean wasSel;
                boolean isSel(Chip c) { return false; }
            });
            chipList.add(c); chips.add(c);
        }
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        header.setAlignmentX(0); chips.setAlignmentX(0);
        top.add(header); top.add(chips);
        lib.add(top, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(2, 2, 8, 2));
        for (Tile t : Data.library()) list.add(new LibraryRow(t, onPlay));
        JScrollPane sp = new JScrollPane(list);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getVerticalScrollBar().setUnitIncrement(24);
        lib.add(sp, BorderLayout.CENTER);

        add(lib, BorderLayout.CENTER);
    }
    void select(int i) {
        for (int k = 0; k < navItems.size(); k++) navItems.get(k).setSelected(k == i);
    }
}

/* ====================================================================== */
/*  TOP BAR                                                               */
/* ====================================================================== */
class TopBar extends JPanel {
    private float scrim = 0f;
    private Color tint = new Color(40, 40, 48);
    TopBar(Runnable goSearch) {
        super(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(100, 64));
        setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 22));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(new IconButton("chevron-left", 32, 0.6).circle(new Color(0, 0, 0, 130)));
        left.add(new IconButton("chevron-right", 32, 0.6).circle(new Color(0, 0, 0, 130)));
        add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        PillButton premium = new PillButton("Explore Premium", true);
        JLabel install = new JLabel("Install App");
        install.setFont(Theme.font(Font.BOLD, 13f));
        install.setForeground(Theme.SUBTEXT);
        install.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Avatar avatar = new Avatar("P");
        right.add(premium);
        right.add(install);
        right.add(avatar);
        add(right, BorderLayout.EAST);
    }
    void setScrim(float s) { scrim = Math.max(0, Math.min(1, s)); repaint(); }
    void setTint(Color c) { tint = c; }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int a = (int) (scrim * 235);
        g2.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), a));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}

class Avatar extends JComponent {
    private final String initial; private boolean hover;
    Avatar(String initial) {
        this.initial = initial;
        setPreferredSize(new Dimension(36, 36));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Profile");
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
        });
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int d = Math.min(getWidth(), getHeight());
        int pad = 3;
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fill(new Ellipse2D.Float(0, 0, d, d));
        g2.setColor(hover ? new Color(95, 80, 130) : new Color(80, 65, 110));
        g2.fill(new Ellipse2D.Float(pad, pad, d - 2 * pad, d - 2 * pad));
        g2.setFont(Theme.font(Font.BOLD, 15f));
        g2.setColor(Theme.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initial, (d - fm.stringWidth(initial)) / 2, d / 2 + fm.getAscent() / 2 - 1);
        g2.dispose();
    }
}

/* ====================================================================== */
/*  GRADIENT-BACKED CONTENT PANEL                                         */
/* ====================================================================== */
class GradientContent extends JPanel {
    private final Color tint;
    GradientContent(Color tint) { this.tint = tint; setOpaque(false); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth(), fade = 360;
        g2.setColor(Theme.BASE);
        g2.fillRect(0, 0, w, getHeight());
        g2.setPaint(new GradientPaint(0, 0, tint, 0, fade, Theme.BASE));
        g2.fillRect(0, 0, w, fade);
        g2.dispose();
        super.paintComponent(g);
    }
}

/* ====================================================================== */
/*  HOME VIEW                                                             */
/* ====================================================================== */
class HomeView extends JLayeredPane {
    static final Color TINT = new Color(43, 47, 64);
    private final JScrollPane scroll;
    private final TopBar topBar;

    HomeView(java.util.function.Consumer<Track> onPlay, Runnable goSearch) {
        GradientContent content = new GradientContent(TINT);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(78, 24, 36, 24));

        JLabel greeting = new JLabel(greetingText());
        greeting.setFont(Theme.font(Font.BOLD, 31f));
        greeting.setForeground(Theme.WHITE);
        greeting.setAlignmentX(LEFT_ALIGNMENT);
        content.add(greeting);
        content.add(Box.createVerticalStrut(20));

        // quick tiles
        JPanel grid = new JPanel(new GridLayout(2, 3, 10, 10));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 148));
        for (Tile t : Data.quickTiles()) grid.add(new QuickTile(t, onPlay));
        content.add(grid);
        content.add(Box.createVerticalStrut(34));

        String[][] sections = {
            {"Made For You"},
            {"Recently played"},
            {"Popular albums"},
            {"Charts and more"}
        };
        List<List<Tile>> data = Data.homeSections();
        for (int i = 0; i < sections.length; i++) {
            content.add(buildSection(sections[i][0], data.get(i), onPlay));
            content.add(Box.createVerticalStrut(14));
        }

        scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(28);

        topBar = new TopBar(goSearch);
        topBar.setTint(TINT);
        scroll.getViewport().addChangeListener(e -> {
            int y = scroll.getViewport().getViewPosition().y;
            topBar.setScrim(Math.min(1f, y / 180f));
        });

        add(scroll, JLayeredPane.DEFAULT_LAYER);
        add(topBar, JLayeredPane.PALETTE_LAYER);
        setLayout(null);
    }
    @Override public void doLayout() {
        int w = getWidth(), h = getHeight();
        scroll.setBounds(0, 0, w, h);
        topBar.setBounds(0, 0, w, 64);
    }
    private JComponent buildSection(String title, List<Tile> tiles,
                                    java.util.function.Consumer<Track> onPlay) {
        JPanel section = new JPanel();
        section.setOpaque(false);
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setAlignmentX(LEFT_ALIGNMENT);
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setAlignmentX(LEFT_ALIGNMENT);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        head.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 2));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(Font.BOLD, 23f));
        t.setForeground(Theme.WHITE);
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        HoverLabel showAll = new HoverLabel("Show all");
        head.add(t, BorderLayout.WEST);
        head.add(showAll, BorderLayout.EAST);
        section.add(head);

        JPanel strip = new JPanel(new WrapLayout(FlowLayout.LEFT, 4, 8));
        strip.setOpaque(false);
        strip.setAlignmentX(LEFT_ALIGNMENT);
        for (Tile tile : tiles) strip.add(new AlbumCard(tile, onPlay));
        section.add(strip);
        return section;
    }
    private String greetingText() {
        int h = java.time.LocalTime.now().getHour();
        if (h < 12) return "Good morning";
        if (h < 18) return "Good afternoon";
        return "Good evening";
    }
}

class HoverLabel extends JLabel {
    HoverLabel(String text) {
        super(text);
        setFont(Theme.font(Font.BOLD, 13f));
        setForeground(Theme.SUBTEXT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { setForeground(Theme.WHITE); }
            public void mouseExited(MouseEvent e)  { setForeground(Theme.SUBTEXT); }
        });
    }
}

/* ====================================================================== */
/*  SEARCH VIEW                                                           */
/* ====================================================================== */
class SearchView extends JLayeredPane {
    static final Color TINT = new Color(33, 33, 38);
    private final JScrollPane scroll;
    private final TopBar topBar;
    private final JPanel browsePanel;
    private final JPanel resultsPanel;
    private final JPanel resultsGrid;
    private final JLabel resultsTitle;
    private final JLabel noResults;
    private final java.util.function.Consumer<Track> onPlay;
    private final List<Tile> corpus;

    SearchView(java.util.function.Consumer<Track> onPlay, Runnable goHome) {
        this.onPlay = onPlay;

        GradientContent content = new GradientContent(TINT);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(82, 24, 36, 24));

        // ---- Browse all (default) ----
        browsePanel = new JPanel();
        browsePanel.setOpaque(false);
        browsePanel.setLayout(new BoxLayout(browsePanel, BoxLayout.Y_AXIS));
        browsePanel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel browse = new JLabel("Browse all");
        browse.setFont(Theme.font(Font.BOLD, 25f));
        browse.setForeground(Theme.WHITE);
        browse.setAlignmentX(LEFT_ALIGNMENT);
        browsePanel.add(browse);
        browsePanel.add(Box.createVerticalStrut(18));

        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 18, 18));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        for (Object[] gz : Data.genres()) grid.add(new GenreTile((String) gz[0], (Color) gz[1]));
        browsePanel.add(grid);
        content.add(browsePanel);

        // ---- Results (hidden until the user types) ----
        resultsPanel = new JPanel();
        resultsPanel.setOpaque(false);
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setAlignmentX(LEFT_ALIGNMENT);
        resultsTitle = new JLabel("Top results");
        resultsTitle.setFont(Theme.font(Font.BOLD, 25f));
        resultsTitle.setForeground(Theme.WHITE);
        resultsTitle.setAlignmentX(LEFT_ALIGNMENT);
        resultsPanel.add(resultsTitle);
        resultsPanel.add(Box.createVerticalStrut(18));
        resultsGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 4, 8));
        resultsGrid.setOpaque(false);
        resultsGrid.setAlignmentX(LEFT_ALIGNMENT);
        resultsPanel.add(resultsGrid);
        noResults = new JLabel("No matches. Try a different search.");
        noResults.setFont(Theme.font(Font.PLAIN, 14f));
        noResults.setForeground(Theme.SUBTEXT);
        noResults.setAlignmentX(LEFT_ALIGNMENT);
        noResults.setBorder(BorderFactory.createEmptyBorder(8, 2, 0, 0));
        noResults.setVisible(false);
        resultsPanel.add(noResults);
        resultsPanel.setVisible(false);
        content.add(resultsPanel);

        // ---- searchable corpus (dedup by name) ----
        Map<String, Tile> seen = new LinkedHashMap<>();
        for (List<Tile> row : Data.homeSections())
            for (Tile t : row) seen.putIfAbsent(t.name, t);
        for (Tile t : Data.library())    seen.putIfAbsent(t.name, t);
        for (Tile t : Data.quickTiles()) seen.putIfAbsent(t.name, t);
        corpus = new ArrayList<>(seen.values());

        scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(28);

        topBar = new TopBar(goHome);
        topBar.setTint(TINT);
        // search field overlapping the top bar
        SearchField field = new SearchField(this::applyFilter);
        JPanel fieldHolder = new JPanel(null);
        fieldHolder.setOpaque(false);
        topBar.add(fieldHolder, BorderLayout.CENTER);
        fieldHolder.add(field);
        topBar.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                field.setBounds(120, 12, 360, 40);
            }
        });
        scroll.getViewport().addChangeListener(e -> {
            int y = scroll.getViewport().getViewPosition().y;
            topBar.setScrim(Math.min(1f, y / 160f));
        });

        add(scroll, JLayeredPane.DEFAULT_LAYER);
        add(topBar, JLayeredPane.PALETTE_LAYER);
        setLayout(null);
    }
    @Override public void doLayout() {
        int w = getWidth(), h = getHeight();
        scroll.setBounds(0, 0, w, h);
        topBar.setBounds(0, 0, w, 64);
    }
    private void applyFilter(String raw) {
        String q = raw == null ? "" : raw.trim().toLowerCase();
        resultsGrid.removeAll();
        if (q.isEmpty()) {
            browsePanel.setVisible(true);
            resultsPanel.setVisible(false);
        } else {
            int matches = 0;
            for (Tile t : corpus) {
                if (matchesQuery(t, q)) {
                    resultsGrid.add(new AlbumCard(t, onPlay));
                    matches++;
                }
            }
            resultsTitle.setText(matches == 0 ? "No results for \"" + raw.trim() + "\""
                                              : "Results for \"" + raw.trim() + "\"");
            noResults.setVisible(matches == 0);
            browsePanel.setVisible(false);
            resultsPanel.setVisible(true);
            scroll.getVerticalScrollBar().setValue(0);
        }
        resultsPanel.revalidate();
        resultsPanel.repaint();
    }
    private static boolean matchesQuery(Tile t, String q) {
        return (t.name != null && t.name.toLowerCase().contains(q))
            || (t.sub  != null && t.sub.toLowerCase().contains(q))
            || (t.kind != null && t.kind.toLowerCase().contains(q));
    }
}

class SearchField extends JPanel {
    SearchField() { this(null); }
    SearchField(java.util.function.Consumer<String> onQuery) {
        super(new BorderLayout());
        setOpaque(false);
        JTextField tf = new JTextField();
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createEmptyBorder(0, 44, 0, 16));
        tf.setForeground(Theme.WHITE);
        tf.setCaretColor(Theme.WHITE);
        tf.setFont(Theme.font(Font.PLAIN, 14f));
        tf.setText("");
        Placeholder.install(tf, "What do you want to play?");
        if (onQuery != null) {
            tf.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e)  { onQuery.accept(tf.getText()); }
                public void removeUpdate(javax.swing.event.DocumentEvent e)  { onQuery.accept(tf.getText()); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { onQuery.accept(tf.getText()); }
            });
        }
        add(tf, BorderLayout.CENTER);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setColor(Theme.FIELD);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        g2.setColor(new Color(70, 70, 70));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(new RoundRectangle2D.Float(0.7f, 0.7f, w - 1.4f, h - 1.4f, h, h));
        Graphics2D ig = (Graphics2D) g2.create();
        ig.translate(14, (h - 22) / 2);
        Icons.paint(ig, "search", 22, Theme.WHITE);
        ig.dispose();
        g2.dispose();
        super.paintComponent(g);
    }
}

class Placeholder {
    static void install(JTextField tf, String text) {
        tf.putClientProperty("ph", text);
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { tf.repaint(); }
            public void focusLost(FocusEvent e)   { tf.repaint(); }
        });
        tf.setUI(new javax.swing.plaf.basic.BasicTextFieldUI() {
            @Override protected void paintSafely(Graphics g) {
                super.paintSafely(g);
                if (tf.getText().isEmpty() && !tf.hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.FAINT);
                    g2.setFont(tf.getFont());
                    Insets in = tf.getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(text, in.left, tf.getHeight() / 2 + fm.getAscent() / 2 - 1);
                    g2.dispose();
                }
            }
        });
    }
}

/* ====================================================================== */
/*  PLAYER BAR                                                            */
/* ====================================================================== */
class PlayerBar extends JPanel {
    private final JPanel left, center, right;
    private final ArtMini art;
    private final JLabel titleLbl, artistLbl, elapsedLbl, totalLbl;
    private final IconButton playBtn, heartBtn, shuffleBtn, repeatBtn, volBtn;
    private final TrackBar seek, volume;
    private final Timer ticker;

    private boolean playing = false, shuffleOn = false, repeatOn = false, liked = false;
    private int elapsed = 0, total = 213;

    PlayerBar() {
        super(null);
        setBackground(Theme.BLACK);
        setPreferredSize(new Dimension(100, 90));
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0, 0, 0)));

        /* ---- left : now playing ------------------------------------ */
        left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.setOpaque(false);
        art = new ArtMini();
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        titleLbl = new JLabel("Blinding Lights");
        titleLbl.setFont(Theme.font(Font.BOLD, 14f));
        titleLbl.setForeground(Theme.WHITE);
        artistLbl = new JLabel("The Weeknd");
        artistLbl.setFont(Theme.font(Font.PLAIN, 11.5f));
        artistLbl.setForeground(Theme.SUBTEXT);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        artistLbl.setAlignmentX(LEFT_ALIGNMENT);
        info.add(Box.createVerticalGlue());
        info.add(titleLbl);
        info.add(Box.createVerticalStrut(3));
        info.add(artistLbl);
        info.add(Box.createVerticalGlue());
        heartBtn = new IconButton("heart", 32, 0.62);
        heartBtn.colors(Theme.SUBTEXT, Theme.WHITE);
        heartBtn.onClick(() -> {
            liked = !liked;
            heartBtn.setIcon(liked ? "heart-fill" : "heart");
            heartBtn.colors(liked ? Theme.GREEN : Theme.SUBTEXT,
                            liked ? Theme.GREEN : Theme.WHITE);
        });
        left.add(art);
        left.add(info);
        left.add(heartBtn);
        add(left);

        /* ---- center : controls + seek ------------------------------ */
        center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        controls.setOpaque(false);
        controls.setAlignmentX(CENTER_ALIGNMENT);
        shuffleBtn = new IconButton("shuffle", 32, 0.66);
        shuffleBtn.colors(Theme.SUBTEXT, Theme.WHITE);
        shuffleBtn.onClick(() -> {
            shuffleOn = !shuffleOn;
            shuffleBtn.colors(shuffleOn ? Theme.GREEN : Theme.SUBTEXT,
                              shuffleOn ? Theme.GREEN : Theme.WHITE);
        });
        IconButton prev = new IconButton("prev", 32, 0.62);
        prev.colors(Theme.SUBTEXT, Theme.WHITE);
        prev.onClick(() -> { elapsed = 0; refreshSeek(); });
        playBtn = new IconButton("play", 38, 0.44);
        playBtn.circle(Theme.WHITE);
        playBtn.onClick(this::togglePlay);
        IconButton next = new IconButton("next", 32, 0.62);
        next.colors(Theme.SUBTEXT, Theme.WHITE);
        next.onClick(() -> { elapsed = 0; refreshSeek(); });
        repeatBtn = new IconButton("repeat", 32, 0.66);
        repeatBtn.colors(Theme.SUBTEXT, Theme.WHITE);
        repeatBtn.onClick(() -> {
            repeatOn = !repeatOn;
            repeatBtn.colors(repeatOn ? Theme.GREEN : Theme.SUBTEXT,
                             repeatOn ? Theme.GREEN : Theme.WHITE);
        });
        controls.add(shuffleBtn);
        controls.add(prev);
        controls.add(playBtn);
        controls.add(next);
        controls.add(repeatBtn);

        JPanel seekRow = new JPanel(new BorderLayout(10, 0));
        seekRow.setOpaque(false);
        seekRow.setAlignmentX(CENTER_ALIGNMENT);
        elapsedLbl = timeLabel("0:00");
        totalLbl = timeLabel(fmt(total));
        seek = new TrackBar(0);
        seek.onChange(v -> { elapsed = (int) (v * total); elapsedLbl.setText(fmt(elapsed)); });
        seekRow.add(elapsedLbl, BorderLayout.WEST);
        seekRow.add(seek, BorderLayout.CENTER);
        seekRow.add(totalLbl, BorderLayout.EAST);

        center.add(Box.createVerticalGlue());
        center.add(controls);
        center.add(Box.createVerticalStrut(4));
        center.add(seekRow);
        center.add(Box.createVerticalGlue());
        add(center);

        /* ---- right : volume + extras ------------------------------- */
        right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        IconButton queue = new IconButton("queue", 30, 0.62);
        queue.colors(Theme.SUBTEXT, Theme.WHITE);
        IconButton devices = new IconButton("devices", 30, 0.62);
        devices.colors(Theme.SUBTEXT, Theme.WHITE);
        volBtn = new IconButton("volume", 28, 0.62);
        volBtn.colors(Theme.SUBTEXT, Theme.WHITE);
        volume = new TrackBar(0.66);
        volume.setPreferredSize(new Dimension(96, 14));
        volume.onChange(v -> volBtn.setIcon(v < 0.01 ? "volume-mute" : "volume"));
        IconButton expand = new IconButton("expand", 30, 0.58);
        expand.colors(Theme.SUBTEXT, Theme.WHITE);
        right.add(queue);
        right.add(devices);
        right.add(volBtn);
        right.add(volume);
        right.add(expand);
        add(right);

        ticker = new Timer(1000, e -> {
            if (!playing) return;
            elapsed++;
            if (elapsed >= total) elapsed = 0;
            refreshSeek();
        });
        ticker.start();
        refreshSeek();
    }

    private JLabel timeLabel(String s) {
        JLabel l = new JLabel(s);
        l.setFont(Theme.font(Font.PLAIN, 11f));
        l.setForeground(Theme.SUBTEXT);
        l.setPreferredSize(new Dimension(40, 18));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }
    private void refreshSeek() {
        seek.setValue(total == 0 ? 0 : elapsed / (double) total);
        elapsedLbl.setText(fmt(elapsed));
        totalLbl.setText(fmt(total));
    }
    private static String fmt(int s) { return s / 60 + ":" + String.format("%02d", s % 60); }

    void togglePlay() {
        playing = !playing;
        playBtn.setIcon(playing ? "pause" : "play");
    }
    void play(Track t) {
        titleLbl.setText(t.title);
        artistLbl.setText(t.artist);
        art.setColors(t.c1, t.c2);
        elapsed = 0;
        total = 165 + new Random(t.title.hashCode()).nextInt(115);
        playing = true;
        playBtn.setIcon("pause");
        liked = false;
        heartBtn.setIcon("heart");
        heartBtn.colors(Theme.SUBTEXT, Theme.WHITE);
        refreshSeek();
        left.revalidate();
        left.repaint();
    }

    @Override public void doLayout() {
        int w = getWidth(), h = getHeight();
        int leftW = Math.max(260, Math.min(380, (int) (w * 0.30)));
        int rightW = 286;
        int centerW = Math.min(742, w - leftW - rightW - 24);
        if (centerW < 280) centerW = Math.max(220, w - leftW - rightW - 24);

        Dimension ld = left.getPreferredSize();
        left.setBounds(8, (h - 64) / 2, leftW, 64);

        int cx = (w - centerW) / 2;
        center.setBounds(cx, (h - 72) / 2, centerW, 72);

        right.setBounds(w - rightW - 12, (h - 56) / 2, rightW, 56);
    }
}

/** 56x56 album thumbnail inside the player bar. */
class ArtMini extends JComponent {
    private Color c1 = new Color(60, 70, 110), c2 = new Color(20, 24, 40);
    ArtMini() { setPreferredSize(new Dimension(56, 56)); }
    void setColors(Color a, Color b) { c1 = a; c2 = b; repaint(); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int s = Math.min(getWidth(), getHeight());
        RoundRectangle2D rr = new RoundRectangle2D.Float(0, 0, s, s, 6, 6);
        g2.setClip(rr);
        g2.setPaint(new GradientPaint(0, 0, c1, s, s, c2));
        g2.fillRect(0, 0, s, s);
        Graphics2D ng = (Graphics2D) g2.create();
        double ic = s * 0.36;
        ng.translate((s - ic) / 2, (s - ic) / 2);
        Icons.paint(ng, "note", ic, new Color(255, 255, 255, 75));
        ng.dispose();
        g2.dispose();
    }
}

/* ====================================================================== */
/*  DATA                                                                  */
/* ====================================================================== */
final class Data {
    private static Color c(int r, int g, int b) { return new Color(r, g, b); }

    static List<Tile> quickTiles() {
        return Arrays.asList(
            new Tile("Liked Songs", "Playlist", "Playlist", c(80, 56, 196), c(33, 33, 120)),
            new Tile("Daily Mix 1", "Playlist", "Playlist", c(214, 96, 60), c(60, 24, 16)),
            new Tile("Discover Weekly", "Playlist", "Playlist", c(40, 120, 130), c(15, 40, 48)),
            new Tile("Release Radar", "Playlist", "Playlist", c(176, 60, 132), c(54, 18, 44)),
            new Tile("Chill Hits", "Playlist", "Playlist", c(60, 130, 90), c(18, 44, 30)),
            new Tile("This Is Drake", "Playlist", "Playlist", c(96, 96, 110), c(28, 28, 36))
        );
    }

    static List<List<Tile>> homeSections() {
        List<List<Tile>> all = new ArrayList<>();
        // Made For You
        all.add(Arrays.asList(
            new Tile("Daily Mix 1", "Drake, Travis Scott, 21 Savage and more", "Playlist", c(232, 110, 70), c(70, 26, 16)),
            new Tile("Daily Mix 2", "The Weeknd, Dua Lipa, Doja Cat and more", "Playlist", c(70, 110, 200), c(20, 30, 64)),
            new Tile("Daily Mix 3", "Tame Impala, Glass Animals and more", "Playlist", c(150, 70, 170), c(44, 20, 52)),
            new Tile("Discover Weekly", "Your weekly mixtape of fresh music", "Playlist", c(46, 130, 134), c(14, 40, 42)),
            new Tile("Release Radar", "Catch all the latest music from artists you follow", "Playlist", c(190, 64, 140), c(56, 18, 42)),
            new Tile("On Repeat", "Songs you can't stop playing", "Playlist", c(120, 96, 210), c(34, 26, 64))
        ));
        // Recently played
        all.add(Arrays.asList(
            new Tile("Today's Top Hits", "Sabrina Carpenter is on top of the Hottest 50", "Playlist", c(40, 60, 150), c(14, 18, 48)),
            new Tile("RapCaviar", "New music from the biggest names in hip-hop", "Playlist", c(208, 70, 50), c(60, 20, 14)),
            new Tile("All Out 2010s", "The biggest songs of the 2010s", "Playlist", c(132, 78, 178), c(38, 22, 52)),
            new Tile("Rock Classics", "Rock legends and epic songs", "Playlist", c(176, 96, 40), c(50, 28, 12)),
            new Tile("Lo-Fi Beats", "Chill beats to relax and focus", "Playlist", c(54, 120, 110), c(16, 38, 34)),
            new Tile("Mood Booster", "Get happy with these feel-good songs", "Playlist", c(224, 130, 60), c(64, 36, 16))
        ));
        // Popular albums
        all.add(Arrays.asList(
            new Tile("After Hours", "The Weeknd", "Album", c(150, 24, 24), c(30, 8, 8)),
            new Tile("Midnights", "Taylor Swift", "Album", c(46, 62, 86), c(16, 22, 32)),
            new Tile("SOS", "SZA", "Album", c(70, 96, 128), c(22, 30, 42)),
            new Tile("Renaissance", "Beyonce", "Album", c(168, 138, 70), c(48, 38, 18)),
            new Tile("Un Verano Sin Ti", "Bad Bunny", "Album", c(212, 150, 44), c(60, 42, 12)),
            new Tile("Harry's House", "Harry Styles", "Album", c(140, 168, 180), c(40, 50, 54))
        ));
        // Charts and more
        all.add(Arrays.asList(
            new Tile("Top 50 - Global", "Your daily update of the most played tracks", "Playlist", c(40, 110, 70), c(12, 36, 22)),
            new Tile("Top 50 - USA", "Your daily update of the most played tracks", "Playlist", c(60, 90, 160), c(18, 28, 50)),
            new Tile("Viral 50 - Global", "Your daily update of the most viral tracks", "Playlist", c(180, 70, 90), c(52, 20, 26)),
            new Tile("Peaceful Piano", "Relax and indulge with beautiful piano pieces", "Playlist", c(96, 120, 150), c(28, 36, 46)),
            new Tile("Deep Focus", "Keep calm and focus with ambient music", "Playlist", c(54, 92, 108), c(16, 28, 34)),
            new Tile("Jazz Vibes", "The original chill instrumental beats playlist", "Playlist", c(150, 100, 60), c(44, 30, 18))
        ));
        return all;
    }

    static List<Tile> library() {
        return Arrays.asList(
            new Tile("Liked Songs", "Playlist \u2022 312 songs", "Playlist", c(80, 56, 196), c(40, 32, 120)),
            new Tile("Discover Weekly", "Playlist \u2022 Spotify", "Playlist", c(46, 130, 134), c(14, 40, 42)),
            new Tile("Release Radar", "Playlist \u2022 Spotify", "Playlist", c(190, 64, 140), c(56, 18, 42)),
            new Tile("The Weeknd", "Artist", "Artist", c(150, 30, 30), c(40, 10, 10)),
            new Tile("Daily Mix 1", "Playlist \u2022 Spotify", "Playlist", c(232, 110, 70), c(70, 26, 16)),
            new Tile("Lo-Fi Beats", "Playlist \u2022 Spotify", "Playlist", c(54, 120, 110), c(16, 38, 34)),
            new Tile("Taylor Swift", "Artist", "Artist", c(70, 86, 110), c(22, 28, 38)),
            new Tile("Rock Classics", "Playlist \u2022 Spotify", "Playlist", c(176, 96, 40), c(50, 28, 12)),
            new Tile("Midnights", "Album \u2022 Taylor Swift", "Album", c(46, 62, 86), c(16, 22, 32)),
            new Tile("RapCaviar", "Playlist \u2022 Spotify", "Playlist", c(208, 70, 50), c(60, 20, 14)),
            new Tile("Tame Impala", "Artist", "Artist", c(150, 70, 170), c(44, 20, 52)),
            new Tile("Peaceful Piano", "Playlist \u2022 Spotify", "Playlist", c(96, 120, 150), c(28, 36, 46)),
            new Tile("Chill Hits", "Playlist \u2022 Spotify", "Playlist", c(60, 130, 90), c(18, 44, 30)),
            new Tile("SOS", "Album \u2022 SZA", "Album", c(70, 96, 128), c(22, 30, 42))
        );
    }

    static List<Object[]> genres() {
        Object[][] g = {
            {"Pop",            c(216, 64, 99)},
            {"Hip-Hop",        c(56, 104, 158)},
            {"Rock",           c(225, 51, 0)},
            {"Latin",          c(225, 23, 70)},
            {"Podcasts",       c(35, 102, 86)},
            {"Made For You",   c(30, 50, 100)},
            {"Charts",         c(140, 25, 50)},
            {"New Releases",   c(216, 112, 32)},
            {"Discover",       c(74, 32, 150)},
            {"Mood",           c(140, 76, 0)},
            {"Workout",        c(120, 56, 144)},
            {"Chill",          c(0, 100, 80)},
            {"R&B",            c(186, 93, 7)},
            {"Indie",          c(72, 120, 48)},
            {"Dance/Electronic", c(213, 26, 50)},
            {"Jazz",           c(119, 119, 119)},
            {"Country",        c(13, 115, 236)},
            {"K-pop",          c(140, 25, 50)},
            {"Gaming",         c(232, 17, 91)},
            {"Sleep",          c(30, 50, 100)}
        };
        List<Object[]> out = new ArrayList<>();
        for (Object[] x : g) out.add(x);
        return out;
    }

    static Track defaultTrack() {
        return new Track("Blinding Lights", "The Weeknd", c(150, 24, 24), c(30, 8, 8));
    }
}

/* ====================================================================== */
/*  MAIN FRAME                                                            */
/* ====================================================================== */
class AppFrame extends JFrame {
    AppFrame() {
        super("Spotify");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1340, 884);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        setIconImage(makeIcon());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BLACK);
        setContentPane(root);

        PlayerBar player = new PlayerBar();
        root.add(player, BorderLayout.SOUTH);

        // central area : sidebar + main view
        JPanel body = new JPanel(new BorderLayout(8, 0));
        body.setBackground(Theme.BLACK);
        body.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        root.add(body, BorderLayout.CENTER);

        JPanel main = new JPanel(new CardLayout());
        main.setOpaque(false);

        java.util.function.Consumer<Track> onPlay = t -> { player.play(t); };

        CardLayout cl = (CardLayout) main.getLayout();
        Runnable goHome   = () -> cl.show(main, "home");
        Runnable goSearch = () -> cl.show(main, "search");

        Sidebar sidebar = new Sidebar(onPlay, goHome, goSearch);
        body.add(sidebar, BorderLayout.WEST);

        Surface homeWrap = new Surface(10, Theme.BASE);
        homeWrap.setLayout(new BorderLayout());
        homeWrap.add(new HomeView(onPlay, goSearch), BorderLayout.CENTER);

        Surface searchWrap = new Surface(10, Theme.BASE);
        searchWrap.setLayout(new BorderLayout());
        searchWrap.add(new SearchView(onPlay, goHome), BorderLayout.CENTER);

        main.add(homeWrap, "home");
        main.add(searchWrap, "search");
        body.add(main, BorderLayout.CENTER);

        // load a default track into the player (paused)
        Track def = Data.defaultTrack();
        player.play(def);
        player.togglePlay();   // start paused

        if ("search".equals(System.getProperty("view"))) goSearch.run();
    }

    private Image makeIcon() {
        int s = 64;
        java.awt.image.BufferedImage img =
            new java.awt.image.BufferedImage(s, s, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.GREEN);
        g.fillOval(0, 0, s, s);
        g.setColor(Theme.BLACK);
        g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            int y = 22 + i * 11;
            g.drawArc(14, y - 14, 36, 28 + i * 6, 20, 140);
        }
        g.dispose();
        return img;
    }
}
