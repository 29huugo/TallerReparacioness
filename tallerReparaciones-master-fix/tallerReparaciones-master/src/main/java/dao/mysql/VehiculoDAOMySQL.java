package dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dao.DBConnection;
import dao.interfaces.VehiculoDAO;
import entities.Vehiculo;

public class VehiculoDAOMySQL implements VehiculoDAO {
    private final Connection conn;

    public VehiculoDAOMySQL() throws SQLException {
        conn = DBConnection.getInstance().getConnection();
    }

    @Override
    public int insert(Vehiculo v) {
        String sql = "INSERT INTO vehiculo (matricula, marca, modelo, cliente_id) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, v.getMatricula());
            pst.setString(2, v.getMarca());
            pst.setString(3, v.getModelo());
            pst.setInt(4, v.getCliente_id());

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
            System.out.println("Error insertando vehiculo: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int update(Vehiculo v) {
        String sql = "UPDATE vehiculo SET marca = ?, modelo = ?, cliente_id = ? WHERE matricula = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, v.getMarca());
            pst.setString(2, v.getModelo());
            pst.setInt(3, v.getCliente_id());
            pst.setString(4, v.getMatricula());
            return pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error actualizando vehiculo: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public List<Vehiculo> findall() {
        ArrayList<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT id, matricula, marca, modelo, cliente_id FROM vehiculo";

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet resul = ps.executeQuery()) {
            while (resul.next()) {
                lista.add(mapVehiculo(resul));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener todos los vehiculos: " + e.getMessage());
        }

        return lista;
    }

    @Override
    public Vehiculo findByMatricula(String matricula) {
        String sql = "SELECT id, matricula, marca, modelo, cliente_id FROM vehiculo WHERE matricula = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricula);
            try (ResultSet resul = ps.executeQuery()) {
                if (resul.next()) {
                    return mapVehiculo(resul);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar vehiculo por matricula: " + e.getMessage());
        }

        return null;
    }

    private Vehiculo mapVehiculo(ResultSet rs) throws SQLException {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(rs.getInt("id"));
        vehiculo.setMatricula(rs.getString("matricula"));
        vehiculo.setMarca(rs.getString("marca"));
        vehiculo.setModelo(rs.getString("modelo"));
        vehiculo.setCliente_id(rs.getInt("cliente_id"));
        return vehiculo;
    }
}
