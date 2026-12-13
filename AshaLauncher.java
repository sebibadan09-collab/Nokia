import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.io.*;
import javax.microedition.io.file.*;
import javax.microedition.media.*;
import javax.microedition.media.control.*;
import java.io.*;
import java.util.Enumeration;

public class AshaLauncher extends MIDlet implements CommandListener {
    private Display display;
    private CalcCanvas calcCanvas;
    private List meniuSecret;
    
    private String BASE_URL = "http://alians." + "pythonanywhere." + "com";
    private String SERVER_URL = BASE_URL + "/ask?q=";
    private String VISION_URL = BASE_URL + "/vision";

    private Command cmdDeschide = new Command("Deschide", Command.OK, 1);
    private Command cmdTrimite = new Command("Trimite", Command.OK, 1);
    private Command cmdPoza = new Command("Fa Poza", Command.OK, 1);
    private Command cmdAnalizeaza = new Command("Trimite AI", Command.OK, 1);
    private Command cmdInapoiMeniu = new Command("Inapoi", Command.BACK, 2);

    private TextBox gptInput;
    private Form gptOutput;

    private List listaFisiere;
    private Form continutFisier;
    private String caleCurenta = "ROOT";

    private Form cameraForm;
    private Player player;
    private VideoControl videoControl;

    public void startApp() {
        display = Display.getDisplay(this);
        calcCanvas = new CalcCanvas(this);
        
        meniuSecret = new List("Meniu Secret", List.IMPLICIT);
        meniuSecret.append("1. ChatGPT AI", null);
        meniuSecret.append("2. Analizeaza Poza AI", null);
        meniuSecret.append("3. Scripturi SD Card", null);
        meniuSecret.append("4. Camera Foto", null);
        meniuSecret.append("5. Blocheaza (Calculator)", null);
        meniuSecret.addCommand(cmdDeschide);
        meniuSecret.setCommandListener(this);

        display.setCurrent(calcCanvas);
    }

    public void pauseApp() {}
    public void destroyApp(boolean unconditional) {
        inchideCamera();
    }

    public void deschideMeniuSecret() {
        display.setCurrent(meniuSecret);
    }
    public void commandAction(Command c, Displayable d) {
        if (d == meniuSecret) {
            int idx = meniuSecret.getSelectedIndex();
            if (idx == 0) deschideChatGPT();
            else if (idx == 1) deschideCamera(true);
            else if (idx == 2) deschideSDCard("ROOT");
            else if (idx == 3) deschideCamera(false);
            else if (idx == 4) display.setCurrent(calcCanvas);
        } 
        else if (d == gptInput) {
            if (c == cmdTrimite) {
                trimiteLaGPT(gptInput.getString());
            } else if (c == cmdInapoiMeniu) {
                display.setCurrent(meniuSecret);
            }
        } 
        else if (d == gptOutput) {
            if (c == cmdInapoiMeniu) {
                display.setCurrent(meniuSecret);
            }
        } 
        else if (d == listaFisiere) {
            if (c == cmdInapoiMeniu) {
                display.setCurrent(meniuSecret);
            } else {
                int sel = listaFisiere.getSelectedIndex();
                if (sel >= 0) {
                    String selectat = listaFisiere.getString(sel);
                    if (selectat.endsWith("/")) {
                        if (caleCurenta.equals("ROOT")) {
                            deschideSDCard("file:///" + selectat);
                        } else {
                            deschideSDCard(caleCurenta + selectat);
                        }
                    } else {
                        citesteFisierSD(caleCurenta + selectat);
                    }
                }
            }
        } 
        else if (d == continutFisier) {
            if (c == cmdInapoiMeniu) {
                display.setCurrent(listaFisiere);
            }
        } 
        else if (d == cameraForm) {
            if (c == cmdPoza) {
                captureazaPoza();
            } else if (c == cmdAnalizeaza) {
                captureazaSiAnalizeaza();
            } else if (c == cmdInapoiMeniu) {
                inchideCamera();
                display.setCurrent(meniuSecret);
            }
        }
    }
    private void deschideChatGPT() {
        gptInput = new TextBox("Intreaba AI", "", 250, TextBox.ANY);
        gptInput.addCommand(cmdTrimite);
        gptInput.addCommand(cmdInapoiMeniu);
        gptInput.setCommandListener(this);
        display.setCurrent(gptInput);
    }

    private void trimiteLaGPT(final String intrebare) {
        gptOutput = new Form("Raspuns AI");
        gptOutput.append("Se incarca raspunsul...");
        gptOutput.addCommand(cmdInapoiMeniu);
        gptOutput.setCommandListener(this);
        display.setCurrent(gptOutput);

        new Thread(new Runnable() {
            public void run() {
                HttpConnection hc = null;
                InputStream is = null;
                try {
                    String url = SERVER_URL + encodeURL(intrebare);
                    hc = (HttpConnection) Connector.open(url);
                    is = hc.openInputStream();
                    StringBuffer sb = new StringBuffer();
                    int ch;
                    while ((ch = is.read()) != -1) {
                        sb.append((char) ch);
                    }
                    gptOutput.deleteAll();
                    gptOutput.append(sb.toString());
                } catch (Exception e) {
                    gptOutput.deleteAll();
                    gptOutput.append("Eroare conexiune: " + e.getMessage());
                } finally {
                    try { if (is != null) is.close(); if (hc != null) hc.close(); } catch (Exception ex) {}
                }
            }
        }).start();
    }

    private String encodeURL(String s) {
        StringBuffer out = new StringBuffer();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ') out.append("%20");
            else if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) out.append(c);
            else out.append("%20");
        }
        return out.toString();
    }

    private void deschideSDCard(final String cale) {
        caleCurenta = cale;
        listaFisiere = new List(cale.equals("ROOT") ? "Alege Memoria" : "Fisiere", List.IMPLICIT);
        listaFisiere.addCommand(cmdDeschide);
        listaFisiere.addCommand(cmdInapoiMeniu);
        listaFisiere.setCommandListener(this);
        display.setCurrent(listaFisiere);

        new Thread(new Runnable() {
            public void run() {
                try {
                    if (cale.equals("ROOT")) {
                        Enumeration roots = FileSystemRegistry.listRoots();
                        if (roots != null) {
                            while (roots.hasMoreElements()) {
                                listaFisiere.append((String) roots.nextElement(), null);
                            }
                        }
                        listaFisiere.append("E:/", null);
                    } else {
                        FileConnection fc = (FileConnection) Connector.open(cale, Connector.READ);
                        Enumeration lista = fc.list();
                        while (lista.hasMoreElements()) {
                            listaFisiere.append((String) lista.nextElement(), null);
                        }
                        fc.close();
                    }
                } catch (Exception e) {
                    listaFisiere.append("Eroare acces: " + e.getMessage(), null);
                }
            }
        }).start();
    }
    private void citesteFisierSD(final String caleFisier) {
        continutFisier = new Form("Continut Fisier");
        continutFisier.append("Se citeste...");
        continutFisier.addCommand(cmdInapoiMeniu);
        continutFisier.setCommandListener(this);
        display.setCurrent(continutFisier);

        new Thread(new Runnable() {
            public void run() {
                try {
                    FileConnection fc = (FileConnection) Connector.open(caleFisier, Connector.READ);
                    InputStream is = fc.openInputStream();
                    StringBuffer sb = new StringBuffer();
                    int ch;
                    int count = 0;
                    while ((ch = is.read()) != -1 && count < 1500) {
                        sb.append((char) ch);
                        count++;
                    }
                    is.close();
                    fc.close();
                    continutFisier.deleteAll();
                    continutFisier.append(sb.toString());
                } catch (Exception e) {
                    continutFisier.deleteAll();
                    continutFisier.append("Nu pot citi fisierul.");
                }
            }
        }).start();
    }

    private void deschideCamera(boolean pentruAI) {
        cameraForm = new Form(pentruAI ? "Camera AI" : "Camera Nokia");
        if (pentruAI) {
            cameraForm.addCommand(cmdAnalizeaza);
        } else {
            cameraForm.addCommand(cmdPoza);
        }
        cameraForm.addCommand(cmdInapoiMeniu);
        cameraForm.setCommandListener(this);
        display.setCurrent(cameraForm);

        try {
            player = Manager.createPlayer("capture://image");
            player.realize();
            videoControl = (VideoControl) player.getControl("VideoControl");
            if (videoControl != null) {
                Item videoItem = (Item) videoControl.initDisplayMode(VideoControl.USE_GUI_PRIMITIVE, null);
                cameraForm.append(videoItem);
                videoControl.setVisible(true);
            }
            player.start();
        } catch (Exception e) {
            cameraForm.append("Camera indisponibila: " + e.getMessage());
        }
    }

    private void captureazaSiAnalizeaza() {
        new Thread(new Runnable() {
            public void run() {
                HttpConnection hc = null;
                OutputStream os = null;
                InputStream is = null;
                try {
                    if (videoControl != null) {
                        byte[] imgData = videoControl.getSnapshot("encoding=jpeg&width=640&height=480");
                        inchideCamera();
                        
                        gptOutput = new Form("Analiza Poza AI");
                        gptOutput.append("Se trimite poza la AI...");
                        gptOutput.addCommand(cmdInapoiMeniu);
                        gptOutput.setCommandListener(AshaLauncher.this);
                        display.setCurrent(gptOutput);

                        hc = (HttpConnection) Connector.open(VISION_URL);
                        hc.setRequestMethod(HttpConnection.POST);
                        hc.setRequestProperty("Content-Type", "image/jpeg");
                        os = hc.openOutputStream();
                        os.write(imgData);
                        os.close();

                        is = hc.openInputStream();
                        StringBuffer sb = new StringBuffer();
                        int ch;
                        while ((ch = is.read()) != -1) {
                            sb.append((char) ch);
                        }
                        gptOutput.deleteAll();
                        gptOutput.append(sb.toString());
                    }
                } catch (Exception e) {
                    gptOutput = new Form("Eroare Camera AI");
                    gptOutput.append("Eroare: " + e.getMessage());
                    gptOutput.addCommand(cmdInapoiMeniu);
                    gptOutput.setCommandListener(AshaLauncher.this);
                    display.setCurrent(gptOutput);
                } finally {
                    try { if (is != null) is.close(); if (os != null) os.close(); if (hc != null) hc.close(); } catch (Exception ex) {}
                }
            }
        }).start();
    }

    private void captureazaPoza() {
        new Thread(new Runnable() {
            public void run() {
                try {
                    if (videoControl != null) {
                        byte[] imgData = videoControl.getSnapshot(null);
                        String folderSalvare = caleCurenta.equals("ROOT") ? "file:///E:/" : caleCurenta;
                        String numePoza = folderSalvare + "Poza_" + System.currentTimeMillis() + ".jpg";
                        FileConnection fc = (FileConnection) Connector.open(numePoza, Connector.READ_WRITE);
                        if (!fc.exists()) fc.create();
                        OutputStream os = fc.openOutputStream();
                        os.write(imgData);
                        os.close();
                        fc.close();
                        Alert a = new Alert("Salvat", "Poza salvata!", null, AlertType.INFO);
                        a.setTimeout(1500);
                        display.setCurrent(a, cameraForm);
                    }
                } catch (Exception e) {
                    Alert a = new Alert("Eroare", "Eroare salvare poza.", null, AlertType.ERROR);
                    display.setCurrent(a, cameraForm);
                }
            }
        }).start();
    }

    private void inchideCamera() {
        try {
            if (player != null) {
                player.stop();
                player.close();
                player = null;
            }
        } catch (Exception e) {}
    }
}
