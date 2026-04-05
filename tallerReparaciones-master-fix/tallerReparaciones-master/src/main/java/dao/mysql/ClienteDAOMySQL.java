package dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import dao.DBConnection;
import dao.interfaces.ClienteDAO;
import entities.Cliente;

public class ClienteDAOMySQL implements ClienteDAO {
    private final Connection conn;

    public ClienteDAOMySQL() throws SQLException {
        conn = DBConnection.getInstance().getConnection();
    }

    @Override
    public int insert(Cliente c) {
        String sql = "INSERT INTO cliente (nombre, email, dni, telefono) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, c.getNombre());
            pst.setString(2, c.getEmail());
            pst.setString(3, c.getDni());
            pst.setString(4, c.getTelefono());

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
            System.out.println("Error insertando cliente: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int update(Cliente c) {
        String sql = "UPDATE cliente SET nombre = ?, email = ?, telefono = ? WHERE id = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, c.getNombre());
            pst.setString(2, c.getEmail());
            pst.setString(3, c.getTelefono());
            pst.setInt(4, c.getId());
            return pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("No se pudo actualizar el cliente con id " + c.getId() + ": " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int delete(Cliente c) {
        String sqlDelete = "DELETE FROM cliente WHERE dni = ?";
        try (PreparedStatement pst = conn.prepareStatement(sqlDelete)) {
            pst.setString(1, c.getDni());
            return pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al eliminar cliente con dni " + c.getDni() + ": " + e.getMessage());
            return 0;
        }
    }

    @Override
    public ArrayList<Cliente> findall() {
        ArrayList<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, email, dni, telefono FROM cliente";

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet resul = ps.executeQuery()) {
            while (resul.next()) {
                lista.add(mapCliente(resul));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener todos los clientes: " + e.getMessage());
        }

        return lista;
    }

    @Override
    public Cliente findByDni(String dni) {
        String sql = "SELECT id, nombre, email, dni, telefono FROM cliente WHERE dni = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet resul = ps.executeQuery()) {
                if (resul.next()) {
                    return mapCliente(resul);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar cliente por DNI: " + e.getMessage());
        }

        return null;
    }

    private Cliente mapCliente(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(rs.getInt("id"));
        cliente.setDni(rs.getString("dni"));
        cliente.setNombre(rs.getString("nombre"));
        cliente.setEmail(rs.getString("email"));
        cliente.setTelefono(rs.getString("telefono"));
        return cliente;
    }
}
