package dao.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import dao.DBConnection;
import dao.interfaces.UsuarioDAO;
import entities.Usuario;
import utils.PasswordUtils;

public class UsuarioDAOMySQL implements UsuarioDAO {
    private final Connection conn;

    public UsuarioDAOMySQL() throws SQLException {
        conn = DBConnection.getInstance().getConnection();
    }

    @Override
    public boolean login(String dni, String password) {
        Usuario usuario = findByDni(dni);
        return usuario != null && PasswordUtils.verifyPassword(password, usuario.getPassword());
    }

    @Override
    public int insert(Usuario u) {
        String sql = "INSERT INTO usuario (dni, password, nombre, rol) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, u.getDni());
            pst.setString(2, u.getPassword());
            pst.setString(3, u.getNombre());
            pst.setString(4, u.getRol());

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
            System.out.println("Error insertando usuario: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int update(Usuario u) {
        String sql = "UPDATE usuario SET password = ?, nombre = ?, rol = ?, dni = ? WHERE id = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, u.getPassword());
            pst.setString(2, u.getNombre());
            pst.setString(3, u.getRol());
            pst.setString(4, u.getDni());
            pst.setInt(5, u.getId());
            return pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error actualizando usuario: " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int delete(Usuario u) {
        String sql = "DELETE FROM usuario WHERE dni = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, u.getDni());
            return pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al eliminar usuario con DNI " + u.getDni() + ": " + e.getMessage());
            return 0;
        }
    }

    @Override
    public ArrayList<Usuario> findall() {
        ArrayList<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT id, dni, password, nombre, rol FROM usuario";

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet resul = ps.executeQuery()) {
            while (resul.next()) {
                usuarios.add(mapUsuario(resul));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener todos los usuarios: " + e.getMessage());
        }

        return usuarios;
    }

    @Override
    public Usuario findByNombre(String nombre) {
        String sql = "SELECT id, dni, password, nombre, rol FROM usuario WHERE nombre = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet resul = ps.executeQuery()) {
                if (resul.next()) {
                    return mapUsuario(resul);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar usuario por nombre: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Usuario findByDni(String dni) {
        String sql = "SELECT id, dni, password, nombre, rol FROM usuario WHERE dni = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet resul = ps.executeQuery()) {
                if (resul.next()) {
                    return mapUsuario(resul);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar usuario por dni: " + e.getMessage());
        }
        return null;
    }

    private Usuario mapUsuario(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setDni(rs.getString("dni"));
        usuario.setNombre(rs.getString("nombre"));
        usuario.setPassword(rs.getString("password"));
        usuario.setRol(rs.getString("rol"));
        return usuario;
    }
}
