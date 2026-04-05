package dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import dao.DBConnection;
import dao.interfaces.ReparacionDAO;
import entities.Reparacion;

public class ReparacionDAOMySQL implements ReparacionDAO {
    private final Connection conn;

    public ReparacionDAOMySQL() throws SQLException {
        conn = DBConnection.getInstance().getConnection();
    }

    @Override
    public int insert(Reparacion r) {
        String sql = "INSERT INTO reparacion (descripcion, fecha_entrada, coste, vehiculo_id, usuario_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, r.getDescripcion());
            pst.setInt(2, r.getFecha_entrada());
            pst.setDouble(3, r.getCoste());
            pst.setInt(4, r.getVehiculo_id());
            pst.setInt(5, r.getUsuario_id());

            int filas = pst.executeUpdate();
            if (filas == 0) {
                return 0;
            }

            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return filas;
        } catch (SQLException e) {
            System.out.println("Error insertando reparacion: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int update(Reparacion r) {
        String sql = "UPDATE reparacion SET descripcion = ?, fecha_entrada = ?, coste = ?, vehiculo_id = ?, usuario_id = ? WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, r.getDescripcion());
            pst.setInt(2, r.getFecha_entrada());
            pst.setDouble(3, r.getCoste());
            pst.setInt(4, r.getVehiculo_id());
            pst.setInt(5, r.getUsuario_id());
            pst.setInt(6, r.getId());
            return pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al actualizar reparacion: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int delete(Reparacion r) {
        String sqlDelete = "DELETE FROM reparacion WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(sqlDelete)) {
            pst.setInt(1, r.getId());
            return pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al eliminar reparacion: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public ArrayList<Reparacion> findall() {
        ArrayList<Reparacion> lista = new ArrayList<>();
        String sql = "SELECT id, vehiculo_id, usuario_id, descripcion, fecha_entrada, coste FROM reparacion";

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet resul = ps.executeQuery()) {
            while (resul.next()) {
                lista.add(mapReparacion(resul));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener reparaciones: " + e.getMessage());
        }

        return lista;
    }

    @Override
    public ArrayList<Reparacion> findByUsuario_id(int id) {
        ArrayList<Reparacion> lista = new ArrayList<>();
        String sql = "SELECT id, vehiculo_id, usuario_id, descripcion, fecha_entrada, coste FROM reparacion WHERE usuario_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet resul = ps.executeQuery()) {
                while (resul.next()) {
                    lista.add(mapReparacion(resul));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener reparaciones por usuario: " + e.getMessage());
        }

        return lista;
    }

    @Override
    public Reparacion findById(int idReparacion) {
        String sql = "SELECT id, vehiculo_id, usuario_id, descripcion, fecha_entrada, coste FROM reparacion WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReparacion);
            try (ResultSet resul = ps.executeQuery()) {
                if (resul.next()) {
                    return mapReparacion(resul);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar reparacion por id: " + e.getMessage());
        }

        return null;
    }

    private Reparacion mapReparacion(ResultSet rs) throws SQLException {
        Reparacion reparacion = new Reparacion();
        reparacion.setId(rs.getInt("id"));
        reparacion.setVehiculo_id(rs.getInt("vehiculo_id"));
        reparacion.setUsuario_id(rs.getInt("usuario_id"));
        reparacion.setDescripcion(rs.getString("descripcion"));
        reparacion.setFecha_entrada(rs.getInt("fecha_entrada"));
        reparacion.setCoste(rs.getDouble("coste"));
        return reparacion;
    }
}
