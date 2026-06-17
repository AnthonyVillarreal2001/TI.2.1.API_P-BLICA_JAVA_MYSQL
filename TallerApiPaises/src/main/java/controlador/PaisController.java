package controlador;

import com.google.gson.*;
import modelo.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class PaisController {
    private PaisDAO dao = new PaisDAO();

    public void importarPaises(){
        try {
            String json = ConsumoAPI.obtenerDatos();
            if (json == null || json.isEmpty()) {
                System.out.println("No se recibieron datos de la API.");
                return;
            }
            
            JsonElement elementoRaiz = JsonParser.parseString(json);
            JsonArray array = null;

            // Navegar la estructura exacta: raiz -> data -> objects
            if (elementoRaiz.isJsonObject()) {
                JsonObject objetoRaiz = elementoRaiz.getAsJsonObject();
                if (objetoRaiz.has("data") && objetoRaiz.get("data").isJsonObject()) {
                    JsonObject dataObj = objetoRaiz.getAsJsonObject("data");
                    if (dataObj.has("objects") && dataObj.get("objects").isJsonArray()) {
                        array = dataObj.getAsJsonArray("objects");
                    }
                }
            }

            if (array == null) {
                System.out.println("No se pudo encontrar el arreglo 'data.objects' en el JSON.");
                return;
            }

            System.out.println("Procesando " + array.size() + " países desde la API v5...");

            for(JsonElement e : array){
                JsonObject obj = e.getAsJsonObject();

                // 1. Mapeo del Nombre Común (viene dentro de names -> common)
                String nombre = "Desconocido";
                if (obj.has("names") && obj.get("names").isJsonObject()) {
                    JsonObject namesObj = obj.getAsJsonObject("names");
                    if (namesObj.has("common")) {
                        nombre = namesObj.get("common").getAsString();
                    }
                }

                // 2. Mapeo de la Región
                String region = obj.has("region") ? obj.get("region").getAsString() : "N/A";

                // 3. Mapeo de la Población
                long poblacion = obj.has("population") ? obj.get("population").getAsLong() : 0;

                // 4. Mapeo de la Capital (viene en un array 'capitals' -> objeto -> 'name')
                String capital = "N/A";
                if (obj.has("capitals") && obj.get("capitals").isJsonArray()) {
                    JsonArray capsArray = obj.getAsJsonArray("capitals");
                    if (capsArray.size() > 0 && capsArray.get(0).isJsonObject()) {
                        JsonObject firstCap = capsArray.get(0).getAsJsonObject();
                        if (firstCap.has("name")) {
                            capital = firstCap.get("name").getAsString();
                        }
                    }
                }

                // 5. Mapeo de las Monedas (viene en un array 'currencies' -> objeto -> 'name')
                String moneda = "N/A";
                if (obj.has("currencies") && obj.get("currencies").isJsonArray()) {
                    JsonArray currArray = obj.getAsJsonArray("currencies");
                    if (currArray.size() > 0 && currArray.get(0).isJsonObject()) {
                        JsonObject firstCurr = currArray.get(0).getAsJsonObject();
                        if (firstCurr.has("name")) {
                            moneda = firstCurr.get("name").getAsString();
                        }
                    }
                }

                // Guardar el objeto mapeado en la base de datos MySQL
                Pais pais = new Pais(nombre, capital, region, poblacion, moneda);
                dao.guardar(pais);
            }
            
            System.out.println("¡Importación y persistencia completadas exitosamente!");

        } catch(Exception ex) {
            System.out.println("Error crítico durante el análisis: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // --- Nuevos métodos para Actividad 1, 2, 4 y 5 ---

    public Pais buscarPaisPorNombreAPI(String nombre) {
        String json = ConsumoAPI.obtenerPaisPorNombre(nombre);
        if (json == null || json.isEmpty()) {
            return null;
        }
        
        try {
            // v5 retorna raiz -> data -> objects (arreglo)
            JsonElement elementoRaiz = JsonParser.parseString(json);
            if (elementoRaiz.isJsonObject()) {
                JsonObject objetoRaiz = elementoRaiz.getAsJsonObject();
                if (objetoRaiz.has("data") && objetoRaiz.get("data").isJsonObject()) {
                    JsonObject dataObj = objetoRaiz.getAsJsonObject("data");
                    if (dataObj.has("objects") && dataObj.get("objects").isJsonArray()) {
                        JsonArray array = dataObj.getAsJsonArray("objects");
                        if (array.size() > 0) {
                            JsonObject obj = array.get(0).getAsJsonObject();
                            
                            // 1. Mapeo del Nombre Común
                            String nombreComun = "Desconocido";
                            if (obj.has("names") && obj.get("names").isJsonObject()) {
                                JsonObject namesObj = obj.getAsJsonObject("names");
                                if (namesObj.has("common")) {
                                    nombreComun = namesObj.get("common").getAsString();
                                }
                            }
                            
                            // 2. Mapeo de la Región
                            String region = obj.has("region") ? obj.get("region").getAsString() : "N/A";
                            
                            // 3. Mapeo de la Población
                            long poblacion = obj.has("population") ? obj.get("population").getAsLong() : 0;
                            
                            // 4. Mapeo de la Capital
                            String capital = "N/A";
                            if (obj.has("capitals") && obj.get("capitals").isJsonArray()) {
                                JsonArray capsArray = obj.getAsJsonArray("capitals");
                                if (capsArray.size() > 0 && capsArray.get(0).isJsonObject()) {
                                    JsonObject firstCap = capsArray.get(0).getAsJsonObject();
                                    if (firstCap.has("name")) {
                                        capital = firstCap.get("name").getAsString();
                                    }
                                }
                            }
                            
                            // 5. Mapeo de la Moneda
                            String moneda = "N/A";
                            if (obj.has("currencies") && obj.get("currencies").isJsonArray()) {
                                JsonArray currArray = obj.getAsJsonArray("currencies");
                                if (currArray.size() > 0 && currArray.get(0).isJsonObject()) {
                                    JsonObject firstCurr = currArray.get(0).getAsJsonObject();
                                    if (firstCurr.has("name")) {
                                        moneda = firstCurr.get("name").getAsString();
                                    }
                                }
                            }
                            
                            return new Pais(nombreComun, capital, region, poblacion, moneda);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            System.out.println("Error al parsear el país: " + ex.getMessage());
        }
        return null;
    }

    public List<Pais> listarPaises() {
        return dao.leerTodos();
    }

    public boolean crearPais(Pais p) {
        return dao.guardar(p);
    }

    public boolean actualizarPais(Pais p) {
        return dao.actualizar(p);
    }

    public boolean eliminarPais(int id) {
        return dao.eliminar(id);
    }

    public List<Pais> listarPorRegion(String region) {
        return dao.buscarPorRegion(region);
    }

    public String generarReporteEstadistico() {
        List<Pais> todos = dao.leerTodos();
        if (todos.isEmpty()) {
            return "No hay países registrados para generar estadísticas.";
        }

        Map<String, Integer> conteoPorRegion = new HashMap<>();
        Pais masPoblado = todos.get(0);

        for (Pais p : todos) {
            // Contar por región
            String reg = p.getRegion();
            conteoPorRegion.put(reg, conteoPorRegion.getOrDefault(reg, 0) + 1);

            // Más poblado
            if (p.getPoblacion() > masPoblado.getPoblacion()) {
                masPoblado = p;
            }
        }

        // Región con más países
        String regionMasPaises = "";
        int maxPaises = 0;
        StringBuilder desgloseRegiones = new StringBuilder();

        for (Map.Entry<String, Integer> entry : conteoPorRegion.entrySet()) {
            desgloseRegiones.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            if (entry.getValue() > maxPaises) {
                maxPaises = entry.getValue();
                regionMasPaises = entry.getKey();
            }
        }

        return "REPORTE ESTADÍSTICO\n\n"
             + "1. Número de países por región:\n" + desgloseRegiones.toString()
             + "\n2. País más poblado:\n" + masPoblado.getNombre() + " (" + masPoblado.getPoblacion() + " hab.)\n"
             + "\n3. Región con más países:\n" + regionMasPaises + " (" + maxPaises + " países)";
    }
}