package modelo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.HttpURLConnection;

public class ConsumoAPI {
    // Tu API Key extraída directamente de tu captura
    private static final String API_KEY = "rc_live_04f42158059d4e169fd2284e01e5ac26"; 

    public static String obtenerDatos() {
        StringBuilder resultado = new StringBuilder();
        try {
            // Ajustamos la URL exacta de la v5 para traer todos los países
            URL url = new URL("https://api.restcountries.com/countries/v5");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            
            // Enviamos el Bearer Token que te dio la plataforma
            con.setRequestProperty("Authorization", "Bearer " + API_KEY);
            con.setRequestProperty("Accept", "application/json");

            int status = con.getResponseCode();
            if (status != 200) {
                System.out.println("Error HTTP: " + status);
                return null;
            }
            
            BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream()));
            String linea;
            while((linea = br.readLine()) != null){
                resultado.append(linea);
            }
            br.close();
        } catch(Exception e){
            System.out.println("Error de conexión: " + e.getMessage());
            e.printStackTrace();
        }
        return resultado.toString();
    }

    public static String obtenerPaisPorNombre(String nombre) {
        StringBuilder resultado = new StringBuilder();
        try {
            // Actividad 1: Consultar país por nombre (usando v5 con query string)
            String nombreCodificado = java.net.URLEncoder.encode(nombre, "UTF-8");
            URL url = new URL("https://api.restcountries.com/countries/v5?q=" + nombreCodificado);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Authorization", "Bearer " + API_KEY);
            con.setRequestProperty("Accept", "application/json");

            int status = con.getResponseCode();
            if (status != 200) {
                System.out.println("Error HTTP al buscar país: " + status);
                return null;
            }
            
            BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream()));
            String linea;
            while((linea = br.readLine()) != null){
                resultado.append(linea);
            }
            br.close();
        } catch(Exception e){
            System.out.println("Error de conexión al buscar país: " + e.getMessage());
            e.printStackTrace();
        }
        return resultado.toString();
    }
}