package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.conexion.ConexionBD;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReservaMySQLDAO implements ReservaDAO {

    private static final int ID_TIPO_QUIMICA = 1;
    private static final int ID_TIPO_ROBOTICA = 2;

    private static final String SQL_SELECT =
            "SELECT r.codigo, t.descripcion AS tipo, r.descripcion, r.sesiones, r.estado, " +
                    "r.participantes, r.nivel, r.kit, r.modalidad, " +
                    "i.codigo AS codigo_institucion, i.nombre AS nombre_institucion, " +
                    "i.correo AS correo_institucion " +
                    "FROM reserva_taller r " +
                    "JOIN tipo_taller t ON t.id_tipo = r.id_tipo " +
                    "JOIN institucion i ON i.codigo = r.codigo_institucion " +
                    "ORDER BY r.codigo";

    private static final String SQL_EXISTE =
            "SELECT COUNT(*) FROM reserva_taller WHERE codigo = ?";

    private static final String SQL_CONTAR_ACTIVAS =
            "SELECT COUNT(*) FROM reserva_taller r " +
                    "JOIN tipo_taller t ON t.id_tipo = r.id_tipo " +
                    "WHERE t.descripcion = ? AND r.estado <> ? AND r.codigo <> ?";

    private static final String SQL_INSERT =
            "INSERT INTO reserva_taller (codigo, id_tipo, descripcion, sesiones, estado, " +
                    "codigo_institucion, participantes, nivel, kit, modalidad) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE reserva_taller SET descripcion = ?, sesiones = ?, estado = ?, " +
                    "codigo_institucion = ?, participantes = ?, nivel = ?, kit = ?, modalidad = ? " +
                    "WHERE codigo = ?";

    private static final String SQL_DELETE = "DELETE FROM reserva_taller WHERE codigo = ?";

    @Override
    public List<ReservaTaller> obtenerTodas() throws PersistenciaException {
        List<ReservaTaller> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Institucion institucion = new Institucion(rs.getString("codigo_institucion"),
                        rs.getString("nombre_institucion"), rs.getString("correo_institucion"));
                ReservaTaller r;
                if (TallerQuimica.TIPO.equals(rs.getString("tipo"))) {
                    r = new TallerQuimica(rs.getString("codigo"), rs.getString("descripcion"),
                            rs.getInt("sesiones"), institucion,
                            rs.getInt("participantes"), rs.getString("nivel"));
                } else {
                    r = new TallerRobotica(rs.getString("codigo"), rs.getString("descripcion"),
                            rs.getInt("sesiones"), institucion,
                            rs.getString("kit"), rs.getString("modalidad"));
                }
                r.setEstado(rs.getString("estado"));
                lista.add(r);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de solicitudes de la base de datos.", e);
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
            throw new PersistenciaException("No se pudo verificar el código de la solicitud.", e);
        }
    }

    @Override
    public int contarActivas(String tipo, String codigoExcluido) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_ACTIVAS)) {
            ps.setString(1, tipo);
            ps.setString(2, ReservaTaller.ESTADO_FINALIZADA);
            ps.setString(3, codigoExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar las solicitudes activas.", e);
        }
    }

    @Override
    public void insertar(ReservaTaller reserva) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            ps.setString(1, reserva.getCodigo());
            ps.setInt(2, reserva instanceof TallerQuimica ? ID_TIPO_QUIMICA : ID_TIPO_ROBOTICA);
            asignarDatos(ps, reserva, 3);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La solicitud no se registró en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la solicitud en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(ReservaTaller reserva) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            asignarDatos(ps, reserva, 1);
            ps.setString(9, reserva.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la solicitud " + reserva.getCodigo()
                        + " para actualizarla.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la solicitud en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la solicitud " + codigo + " para eliminarla.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la solicitud de la base de datos.", e);
        }
    }

    // Asigna descripcion, sesiones, estado, codigo_institucion, participantes, nivel, kit y
    // modalidad empezando en la posición 'i'. Lo comparten insertar y actualizar.
    private void asignarDatos(PreparedStatement ps, ReservaTaller r, int i) throws SQLException {
        ps.setString(i, r.getDescripcion());
        ps.setInt(i + 1, r.getSesiones());
        ps.setString(i + 2, r.getEstado());
        ps.setString(i + 3, r.getInstitucion().getCodigo());
        if (r instanceof TallerQuimica q) {
            ps.setInt(i + 4, q.getParticipantes());
            ps.setString(i + 5, q.getNivel());
            ps.setNull(i + 6, Types.VARCHAR);
            ps.setNull(i + 7, Types.VARCHAR);
        } else if (r instanceof TallerRobotica t) {
            ps.setNull(i + 4, Types.INTEGER);
            ps.setNull(i + 5, Types.VARCHAR);
            ps.setString(i + 6, t.getKit());
            ps.setString(i + 7, t.getModalidad());
        }
    }
}
