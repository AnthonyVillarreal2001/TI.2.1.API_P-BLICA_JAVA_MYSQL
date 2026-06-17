package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PaisDAO {
    public boolean guardar(Pais pais){
        String sql = "INSERT INTO pais(nombre, capital, region, poblacion, moneda) VALUES(?,?,?,?,?)";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, pais.getNombre());
            ps.setString(2, pais.getCapital());
            ps.setString(3, pais.getRegion());
            ps.setLong(4, pais.getPoblacion());
            ps.setString(5, pais.getMoneda());
            
            ps.executeUpdate();
            return true;
        } catch(Exception e){
            System.out.println("Error al guardar: " + e.getMessage());
        }
        return false;
    }

    public List<Pais> leerTodos() {
        List<Pais> lista = new ArrayList<>();
        String sql = "SELECT * FROM pais";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Pais p = new Pais();
                p.setId(rs.getInt("id"));
                p.setNombre(rs.getString("nombre"));
                p.setCapital(rs.getString("capital"));
                p.setRegion(rs.getString("region"));
                p.setPoblacion(rs.getLong("poblacion"));
                p.setMoneda(rs.getString("moneda"));
                lista.add(p);
            }
        } catch (Exception e) {
            System.out.println("Error al leer todos: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Pais pais) {
        String sql = "UPDATE pais SET nombre=?, capital=?, region=?, poblacion=?, moneda=? WHERE id=?";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, pais.getNombre());
            ps.setString(2, pais.getCapital());
            ps.setString(3, pais.getRegion());
            ps.setLong(4, pais.getPoblacion());
            ps.setString(5, pais.getMoneda());
            ps.setInt(6, pais.getId());
            
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error al actualizar: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM pais WHERE id=?";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error al eliminar: " + e.getMessage());
        }
        return false;
    }

    public List<Pais> buscarPorRegion(String region) {
        List<Pais> lista = new ArrayList<>();
        String sql = "SELECT * FROM pais WHERE region = ?";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setString(1, region);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pais p = new Pais();
                    p.setId(rs.getInt("id"));
                    p.setNombre(rs.getString("nombre"));
                    p.setCapital(rs.getString("capital"));
                    p.setRegion(rs.getString("region"));
                    p.setPoblacion(rs.getLong("poblacion"));
                    p.setMoneda(rs.getString("moneda"));
                    lista.add(p);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al buscar por región: " + e.getMessage());
        }
        return lista;
    }
}