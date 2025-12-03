package com.sakila.reports;

import com.sakila.data.DataConnection;
import com.sakila.models.Actor;

import java.io.FileWriter;
import java.sql.*;
import java.util.*;

/**
 * Servicio de reportes para Sakila.
 * - No usa librerías externas.
 * - Usa consultas directas para estadísticas.
 * - Exporta CSV y JSON básicos.
 */
public class ReportService {

    // -------------------------
    // DTOs internos para reportes
    // -------------------------
    public static class FilmInventoryStat {
        public int filmId;
        public String title;
        public int inventoryCount;

        public FilmInventoryStat(int filmId, String title, int inventoryCount) {
            this.filmId = filmId;
            this.title = title;
            this.inventoryCount = inventoryCount;
        }
    }

    public static class ActorCountStat {
        public int actorId;
        public String name;
        public int filmCount;

        public ActorCountStat(int actorId, String name, int filmCount) {
            this.actorId = actorId;
            this.name = name;
            this.filmCount = filmCount;
        }
    }

    public static class RentalsByStore {
        public int storeId;
        public int rentalCount;

        public RentalsByStore(int storeId, int rentalCount) {
            this.storeId = storeId;
            this.rentalCount = rentalCount;
        }
    }

    // -------------------------
    // Reportes SQL
    // -------------------------

    /**
     * Cuenta cuántas unidades en inventario tiene cada película.
     */
    public List<FilmInventoryStat> filmsInventoryCount() {
        String sql = """
                SELECT f.film_id, f.title, COUNT(i.inventory_id) AS inv_count
                FROM film f
                LEFT JOIN inventory i ON f.film_id = i.film_id
                GROUP BY f.film_id, f.title
                ORDER BY inv_count DESC, f.title;
                """;

        List<FilmInventoryStat> result = new ArrayList<>();
        try (Connection con = DataConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new FilmInventoryStat(
                        rs.getInt("film_id"),
                        rs.getString("title"),
                        rs.getInt("inv_count")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Top N de actores por cantidad de películas en las que aparecen.
     */
    public List<ActorCountStat> topActorsByFilmCount(int topN) {
        String sql = """
                SELECT a.actor_id, CONCAT(a.first_name, ' ', a.last_name) AS name,
                       COUNT(fa.film_id) AS film_count
                FROM actor a
                LEFT JOIN film_actor fa ON a.actor_id = fa.actor_id
                GROUP BY a.actor_id, a.first_name, a.last_name
                ORDER BY film_count DESC, name
                LIMIT ?
                """;

        List<ActorCountStat> list = new ArrayList<>();
        try (Connection con = DataConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, topN);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ActorCountStat(
                            rs.getInt("actor_id"),
                            rs.getString("name"),
                            rs.getInt("film_count")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Cantidad de rentas por tienda.
     */
    public List<RentalsByStore> rentalsCountByStore() {
        String sql = """
                SELECT store_id, COUNT(rental_id) AS rentals
                FROM rental
                GROUP BY store_id
                ORDER BY rentals DESC
                """;

        List<RentalsByStore> list = new ArrayList<>();
        try (Connection con = DataConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new RentalsByStore(
                        rs.getInt("store_id"),
                        rs.getInt("rentals")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // -------------------------
    // Export helpers (CSV / JSON)
    // -------------------------

    /**
     * Exporta una lista de filas (String[]) a CSV.
     * path: ruta completa del archivo (ej: "reports/films_inventory.csv")
     * header: fila de cabecera (puede ser null)
     */
    public boolean exportToCSV(String path, String[] header, List<String[]> rows) {
        try (FileWriter fw = new FileWriter(path)) {
            if (header != null) fw.append(String.join(",", escapeCsv(header))).append("\n");
            for (String[] r : rows) {
                fw.append(String.join(",", escapeCsv(r))).append("\n");
            }
            fw.flush();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Escapa comillas y comas simples para CSV */
    private String[] escapeCsv(String[] row) {
        String[] out = new String[row.length];
        for (int i = 0; i < row.length; i++) {
            String cell = row[i] == null ? "" : row[i];
            if (cell.contains(",") || cell.contains("\"") || cell.contains("\n")) {
                cell = cell.replace("\"", "\"\"");
                cell = "\"" + cell + "\"";
            }
            out[i] = cell;
        }
        return out;
    }

    /**
     * Exporta una lista de mapas (cada mapa = fila) a JSON simple.
     * No depende de librerías: construye la cadena JSON manualmente.
     */
    public boolean exportToJson(String path, List<Map<String, Object>> rows) {
        try (FileWriter fw = new FileWriter(path)) {
            fw.append(listOfMapsToJson(rows));
            fw.flush();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Construye un array JSON desde una lista de mapas */
    private String listOfMapsToJson(List<Map<String, Object>> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            sb.append("  {");
            int j = 0;
            for (Map.Entry<String, Object> e : row.entrySet()) {
                sb.append("\"").append(escapeJson(e.getKey())).append("\":");
                sb.append(valueToJson(e.getValue()));
                if (++j < row.size()) sb.append(",");
            }
            sb.append("}");
            if (i < rows.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]\n");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String valueToJson(Object v) {
        if (v == null) return "null";
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        // default: treat as string
        return "\"" + escapeJson(v.toString()) + "\"";
    }

    // -------------------------
    // Métodos de conveniencia: exportar reportes concretos
    // -------------------------

    /**
     * Exporta el reporte de films-inventory a CSV.
     * Devuelve true si se escribió correctamente.
     */
    public boolean exportFilmsInventoryCsv(String path) {
        List<FilmInventoryStat> stats = filmsInventoryCount();
        List<String[]> rows = new ArrayList<>();
        for (FilmInventoryStat s : stats) {
            rows.add(new String[] { String.valueOf(s.filmId), s.title, String.valueOf(s.inventoryCount) });
        }
        String[] header = new String[] { "film_id", "title", "inventory_count" };
        return exportToCSV(path, header, rows);
    }

    /**
     * Exporta top N actores a JSON.
     */
    public boolean exportTopActorsJson(String path, int topN) {
        List<ActorCountStat> top = topActorsByFilmCount(topN);
        List<Map<String,Object>> rows = new ArrayList<>();
        for (ActorCountStat a : top) {
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("actor_id", a.actorId);
            m.put("name", a.name);
            m.put("film_count", a.filmCount);
            rows.add(m);
        }
        return exportToJson(path, rows);
    }

    /**
     * Exporta rentas por tienda a CSV.
     */
    public boolean exportRentalsByStoreCsv(String path) {
        List<RentalsByStore> stats = rentalsCountByStore();
        List<String[]> rows = new ArrayList<>();
        for (RentalsByStore r : stats) {
            rows.add(new String[] { String.valueOf(r.storeId), String.valueOf(r.rentalCount) });
        }
        String[] header = new String[] { "store_id", "rental_count" };
        return exportToCSV(path, header, rows);
    }

    // -------------------------
    // Ejemplo de uso / Main para probar
    // -------------------------
    public static void main(String[] args) {
        ReportService rs = new ReportService();

        // 1) Export films-inventory
        boolean ok1 = rs.exportFilmsInventoryCsv("reports/films_inventory.csv");
        System.out.println("films_inventory.csv -> " + ok1);

        // 2) Export top 10 actors JSON
        boolean ok2 = rs.exportTopActorsJson("reports/top_actors.json", 10);
        System.out.println("top_actors.json -> " + ok2);

        // 3) Export rentals by store CSV
        boolean ok3 = rs.exportRentalsByStoreCsv("reports/rentals_by_store.csv");
        System.out.println("rentals_by_store.csv -> " + ok3);
    }
}

