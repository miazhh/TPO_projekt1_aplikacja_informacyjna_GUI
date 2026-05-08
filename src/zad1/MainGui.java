package zad1;

import javax.swing.*;

public class MainGui extends JFrame{
    private JPanel mainPanel;
    private JTextField adressBar;
    private JButton pokażWikiButton;
    private JButton pobierzDaneButton;
    private JList list1;
    private JPanel webPanel;
    private javafx.embed.swing.JFXPanel jfxPanel;

    private Service service;
    public MainGui(Service service){
        this.service = service;
        setContentPane(mainPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setVisible(true);

        pobierzDaneButton.addActionListener(e -> {
            String input = adressBar.getText().trim();
            String[] parts = input.split(",");
            if(parts.length < 2){
                JOptionPane.showMessageDialog(MainGui.this, "Podaj miasto i kraj w formacie: miasto,kraj");
                return;
            }
            String miasto = parts[0];
            String kraj = parts[1];

            this.service = new Service(kraj);


            String pogoda = this.service.getWeather(miasto);
            Double kursUSD = this.service.getRateFor("USD");
            Double kursNBP = this.service.getNBPRate();

            String formatowanaPogoda = "";
            if (pogoda != null) {
                try{
                    com.google.gson.JsonObject jsonObject = new com.google.gson.Gson().fromJson(pogoda, com.google.gson.JsonObject.class);

                    String opis = jsonObject.getAsJsonArray("weather").get(0).getAsJsonObject().get("description").getAsString();
                    double temCelsiusz = jsonObject.getAsJsonObject("main").get("temp").getAsDouble() - 273.15;
                    String temperatura = String.format("%.1f", temCelsiusz);
                    formatowanaPogoda = opis + ", " + temperatura + "°C";
                }catch(Exception e1){
                    formatowanaPogoda = "Błąd";
                }

            }

            String[] wyniki = {
                    "Miasto: " + miasto,
                    "Kurs USD->"+ this.service.getCurrencyCode()+": " + kursUSD,
                    "Kurs NBP: "+ this.service.getCurrencyCode()+"->PLN: " + kursNBP,
                    "Pogoda: " + formatowanaPogoda
            };
            list1.setListData(wyniki);
            pack();
        });

        pokażWikiButton.addActionListener(e -> {
            String input = adressBar.getText().trim();
            String[] parts = input.split(",");
            if(parts.length < 2){
                JOptionPane.showMessageDialog(MainGui.this, "Podaj miasto i kraj w formacie: miasto,kraj");
                return;
            }
            String miasto = parts[0];

            if(jfxPanel == null){
                jfxPanel = new javafx.embed.swing.JFXPanel();
                webPanel.setLayout(new java.awt.BorderLayout());
                webPanel.add(jfxPanel, java.awt.BorderLayout.CENTER);

            }

            javafx.application.Platform.runLater(() -> {
                javafx.scene.web.WebView webView = new javafx.scene.web.WebView();
                String url = "https://en.wikipedia.org/wiki/" + miasto.replace(" ","_");
                webView.getEngine().load(url);
                javafx.scene.Scene scene = new javafx.scene.Scene(webView);
                jfxPanel.setScene(scene);

                javax.swing.SwingUtilities.invokeLater(()->{
                    webPanel.revalidate();
                    webPanel.repaint();
                    pack();
                });
            });
        });

    }
}
