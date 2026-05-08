/**
 *
 *  @author Miaz Hubert s33124
 *
 */

package zad1;

import java.util.Currency;
import java.util.Locale;

public class Service {
    private String country;
    private String currencyCode;
    private String countryID;

    public Service(String kraj) {
        this.country = kraj;
        for (Locale locale : Locale.getAvailableLocales()) {
            if (kraj.equalsIgnoreCase(locale.getDisplayCountry(Locale.ENGLISH))) {
                this.countryID = locale.getCountry(); // Pobiera kod ISO (np. "PL")
                try {
                    this.currencyCode = Currency.getInstance(locale).getCurrencyCode();
                } catch (Exception e) {
                    this.currencyCode = null;
                }
                break; // Znaleźliśmy, wychodzimy z pętli
            }
        }
    }


    public String getWeather(String miasto){
        String apiKey = "312c80b6240a9dcf347bc570c3deb0f7";
        String location = (this.countryID != null) ? miasto +"," + this.countryID: miasto;
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + location + "&appid=" + apiKey;
        url = url.replace(" ", "%20");

        try{
            java.net.URI uri = java.net.URI.create(url);
            java.io.InputStream inputStream = uri.toURL().openStream();
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(inputStream));

            return reader.lines().collect(java.util.stream.Collectors.joining(System.lineSeparator()));
        }catch(Exception e){
            System.err.println("Zapytanie odrzucone: ");
            e.printStackTrace();
            return null;
        }
    }

    public Double getRateFor(String kod_waluty){
        String url = "https://api.exchangerate-api.com/v4/latest/" + kod_waluty;

        try{
            java.net.URI uri = java.net.URI.create(url);
            java.io.InputStream inputStream = uri.toURL().openStream();
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(inputStream));

            String json = reader.lines().collect(java.util.stream.Collectors.joining(System.lineSeparator()));
            com.google.gson.JsonObject jsonObject = new com.google.gson.Gson().fromJson(json, com.google.gson.JsonObject.class);
            com.google.gson.JsonObject rates = jsonObject.getAsJsonObject("rates");
            Double rate = rates.get(this.currencyCode).getAsDouble();
            return rate;

        }catch(Exception e){
            System.err.println("Zapytanie odrzucone: ");
            e.printStackTrace();
            return null;
        }
    }

    public Double getNBPRate(){
        if ("PLN".equals(this.currencyCode)){
            return 1.0;
        }

        String[] tables = {"a", "b"};
        for (String table : tables) {
            String url = "http://api.nbp.pl/api/exchangerates/rates/" + table + "/" + this.currencyCode + "/?format=json";
            try{
                java.net.URI uri = java.net.URI.create(url);
                java.io.InputStream inputStream = uri.toURL().openStream();
                java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(inputStream));
                String json = reader.lines().collect(java.util.stream.Collectors.joining(System.lineSeparator()));
                com.google.gson.JsonObject jsonObject = new com.google.gson.Gson().fromJson(json, com.google.gson.JsonObject.class);
                double rate = jsonObject.getAsJsonArray("rates").get(0).getAsJsonObject().get("mid").getAsDouble();
                return rate;
            }catch(Exception e){

            }
        }
        return null;
    }

    public String getCurrencyCode() {
        return this.currencyCode;
    }
}
