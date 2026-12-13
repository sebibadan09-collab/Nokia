import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

public class AshaLauncher extends MIDlet {
    private Display display;
    private CalcCanvas canvas;

    public void startApp() {
        display = Display.getDisplay(this);
        canvas = new CalcCanvas(this);
        display.setCurrent(canvas);
    }

    public void pauseApp() {}
    public void destroyApp(boolean unconditional) {}

    public void deschideMeniuSecret() {
        Alert info = new Alert("Acces Permis", "Bun venit in Meniul Secret!", null, AlertType.INFO);
        info.setTimeout(2000);
        display.setCurrent(info, canvas);
    }
}

class CalcCanvas extends Canvas {
    private AshaLauncher midlet;
    private String ecran = "";
    private String secventaTaste = "";
    private final String[] butoane = {
        "7", "8", "9", "/",
        "4", "5", "6", "*",
        "1", "2", "3", "-",
        "C", "0", "=", "+"
    };

    public CalcCanvas(AshaLauncher midlet) {
        this.midlet = midlet;
        setFullScreenMode(true);
    }

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();

        g.setColor(0x003399);
        g.fillRect(0, 0, w, h);

        g.setColor(0x001A4D);
        g.fillRect(10, 15, w - 20, 45);
        g.setColor(0xFFFFFF);
        g.drawRect(10, 15, w - 20, 45);
        g.drawString(ecran, w - 18, 30, Graphics.TOP | Graphics.RIGHT);

        int btnW = (w - 20) / 4;
        int btnH = (h - 75) / 4;
        for (int i = 0; i < 16; i++) {
            int col = i % 4;
            int row = i / 4;
            int x = 10 + col * btnW;
            int y = 70 + row * btnH;

            g.setColor(0x0055CC);
            g.fillRect(x + 2, y + 2, btnW - 4, btnH - 4);
            g.setColor(0xFFFFFF);
            g.drawRect(x + 2, y + 2, btnW - 4, btnH - 4);
            g.drawString(butoane[i], x + btnW / 2, y + btnH / 2 - 6, Graphics.TOP | Graphics.HCENTER);
        }
    }

    protected void pointerPressed(int x, int y) {
        int w = getWidth();
        int h = getHeight();
        int btnW = (w - 20) / 4;
        int btnH = (h - 75) / 4;

        if (y > 70) {
            int col = (x - 10) / btnW;
            int row = (y - 70) / btnH;
            int index = row * 4 + col;

            if (index >= 0 && index < 16) {
                proceseazaApasare(butoane[index]);
            }
        }
    }

    private void proceseazaApasare(String tasta) {
        secventaTaste += tasta;
        if (secventaTaste.endsWith("147=")) {
            secventaTaste = "";
            ecran = "";
            midlet.deschideMeniuSecret();
            repaint();
            return;
        }

        if (tasta.equals("C")) {
            ecran = "";
            secventaTaste = "";
        } else if (tasta.equals("=")) {
            ecran = calculeazaSimplu(ecran);
        } else {
            ecran += tasta;
        }
        repaint();
    }

    private String calculeazaSimplu(String expr) {
        try {
            if (expr.indexOf('+') > 0) {
                int p = expr.indexOf('+');
                return String.valueOf(Integer.parseInt(expr.substring(0, p)) + Integer.parseInt(expr.substring(p + 1)));
            } else if (expr.indexOf('-') > 0) {
                int p = expr.indexOf('-');
                return String.valueOf(Integer.parseInt(expr.substring(0, p)) - Integer.parseInt(expr.substring(p + 1)));
            } else if (expr.indexOf('*') > 0) {
                int p = expr.indexOf('*');
                return String.valueOf(Integer.parseInt(expr.substring(0, p)) * Integer.parseInt(expr.substring(p + 1)));
            } else if (expr.indexOf('/') > 0) {
                int p = expr.indexOf('/');
                return String.valueOf(Integer.parseInt(expr.substring(0, p)) / Integer.parseInt(expr.substring(p + 1)));
            }
        } catch (Exception e) {
            return "Eroare";
        }
        return expr;
    }

    protected void keyPressed(int keyCode) {
    }
}
