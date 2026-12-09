package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.conexion.ConexionBD;
import cl.duoc.aulalab.model.Institucion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstitucionMySQLDAO implements InstitucionDAO {

    private static final String SQL_SELECT =
            "SELECT codigo, nombre, correo FROM institucion ORDER BY codigo";

    private static final String SQL_EXISTE =
            "SELECT COUNT(*) FROM institucion WHERE codigo = ?";

    private static final String SQL_INSERT =
            "INSERT INTO institucion (codigo, nombre, correo) VALUES (?, ?, ?)";

    @Override
    public List<Institucion> obtenerTodas() throws PersistenciaException {
        List<Institucion> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Institucion(rs.getString("codigo"), rs.getString("nombre"),
                        rs.getString("correo")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de instituciones de la base de datos.", e);
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el código de la institución.", e);
        }
    }

    @Override
    public void insertar(Institucion institucion) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            ps.setString(1, institucion.getCodigo());
            ps.setString(2, institucion.getNombre());
            ps.setString(3, institucion.getCorreo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La institución no se registró en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la institución en la base de datos.", e);
        }
    }
}
