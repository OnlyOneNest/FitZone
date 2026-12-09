package cl.duoc.fitzone.dao;

import cl.duoc.fitzone.conexion.ConexionDB;
import cl.duoc.fitzone.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Implementación JDBC que ejecuta las consultas SQL contra MySQL
public class MembresiaDAOImpl implements MembresiaDAO {

    @Override
    public void registrarMembresia(Membresia m) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionDB.getConexion();
            conn.setAutoCommit(false);

            int idSocio = obtenerOCrearSocio(conn, m.getSocio());
            m.getSocio().setIdSocio(idSocio);

            String sqlMembresia = "INSERT INTO membresia (id_socio, id_tipo, fecha_inicio, fecha_termino, estado) VALUES (?, ?, ?, ?, ?)";
            int idMembresiaGenerado;
            try (PreparedStatement ps = conn.prepareStatement(sqlMembresia, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idSocio);
                ps.setInt(2, m.getIdTipo());
                ps.setDate(3, Date.valueOf(m.getFechaInicio()));
                ps.setDate(4, Date.valueOf(m.getFechaTermino()));
                ps.setString(5, m.getEstado());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idMembresiaGenerado = rs.getInt(1);
                        m.setIdMembresia(idMembresiaGenerado);
                    } else {
                        throw new SQLException("No se pudo obtener el ID de la membresía.");
                    }
                }
            }

            if (m instanceof MembresiaMusculacion musc) {
                String sqlDet = "INSERT INTO detalle_musculacion (id_membresia, acceso_maquinas, evaluacion_fisica) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                    ps.setInt(1, idMembresiaGenerado);
                    ps.setBoolean(2, musc.isAccesoMaquinas());
                    ps.setBoolean(3, musc.isEvaluacionFisica());
                    ps.executeUpdate();
                }
            } else if (m instanceof MembresiaGrupal grup) {
                String sqlDet = "INSERT INTO detalle_grupal (id_membresia, disciplina, clases_semanales) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                    ps.setInt(1, idMembresiaGenerado);
                    ps.setString(2, grup.getDisciplina());
                    ps.setInt(3, grup.getClasesSemanales());
                    ps.executeUpdate();
                }
            } else if (m instanceof MembresiaPersonalizada pers) {
                String sqlDet = "INSERT INTO detalle_personalizada (id_membresia, entrenador_asignado, sesiones_mensuales, plan_nutricional) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                    ps.setInt(1, idMembresiaGenerado);
                    ps.setString(2, pers.getEntrenadorAsignado());
                    ps.setInt(3, pers.getSesionesMensuales());
                    ps.setBoolean(4, pers.isPlanNutricional());
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Error al registrar membresía: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    private int obtenerOCrearSocio(Connection conn, Socio s) throws SQLException {
        String sqlBuscar = "SELECT id_socio FROM socio WHERE rut = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlBuscar)) {
            ps.setString(1, s.getRut());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_socio");
                }
            }
        }

        String sqlInsertar = "INSERT INTO socio (rut, nombre, apellido, correo, telefono) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsertar, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getRut());
            ps.setString(2, s.getNombre());
            ps.setString(3, s.getApellido());
            ps.setString(4, s.getCorreo());
            ps.setString(5, s.getTelefono());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo registrar ni encontrar al socio.");
    }

    @Override
    public List<Membresia> listarTodas() throws PersistenciaException {
        List<Membresia> lista = new ArrayList<>();
        String sql = """
                SELECT m.id_membresia, m.id_tipo, m.fecha_inicio, m.fecha_termino, m.estado,
                       s.id_socio, s.rut, s.nombre, s.apellido, s.correo, s.telefono,
                       dm.acceso_maquinas, dm.evaluacion_fisica,
                       dg.disciplina, dg.clases_semanales,
                       dp.entrenador_asignado, dp.sesiones_mensuales, dp.plan_nutricional
                FROM membresia m
                INNER JOIN socio s ON m.id_socio = s.id_socio
                LEFT JOIN detalle_musculacion dm ON m.id_membresia = dm.id_membresia
                LEFT JOIN detalle_grupal dg ON m.id_membresia = dg.id_membresia
                LEFT JOIN detalle_personalizada dp ON m.id_membresia = dp.id_membresia
                ORDER BY m.id_membresia DESC
                """;

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearMembresia(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar membresías: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Membresia buscarPorRut(String rut) throws PersistenciaException {
        String sql = """
                SELECT m.id_membresia, m.id_tipo, m.fecha_inicio, m.fecha_termino, m.estado,
                       s.id_socio, s.rut, s.nombre, s.apellido, s.correo, s.telefono,
                       dm.acceso_maquinas, dm.evaluacion_fisica,
                       dg.disciplina, dg.clases_semanales,
                       dp.entrenador_asignado, dp.sesiones_mensuales, dp.plan_nutricional
                FROM membresia m
                INNER JOIN socio s ON m.id_socio = s.id_socio
                LEFT JOIN detalle_musculacion dm ON m.id_membresia = dm.id_membresia
                LEFT JOIN detalle_grupal dg ON m.id_membresia = dg.id_membresia
                LEFT JOIN detalle_personalizada dp ON m.id_membresia = dp.id_membresia
                WHERE s.rut = ?
                ORDER BY m.id_membresia DESC
                LIMIT 1
                """;

        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearMembresia(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar membresía por RUT: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void renovarMembresia(Membresia m) throws PersistenciaException {
        String sql = "UPDATE membresia SET fecha_termino = ?, estado = ? WHERE id_membresia = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(m.getFechaTermino()));
            ps.setString(2, m.getEstado());
            ps.setInt(3, m.getIdMembresia());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al renovar membresía: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarMembresia(int idMembresia) throws PersistenciaException {
        String sql = "DELETE FROM membresia WHERE id_membresia = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMembresia);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar membresía: " + e.getMessage(), e);
        }
    }

    private Membresia mapearMembresia(ResultSet rs) throws SQLException {
        Socio socio = new Socio(
                rs.getInt("id_socio"),
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("correo"),
                rs.getString("telefono")
        );

        int idMembresia = rs.getInt("id_membresia");
        int idTipo = rs.getInt("id_tipo");
        LocalDate inicio = rs.getDate("fecha_inicio").toLocalDate();
        LocalDate termino = rs.getDate("fecha_termino").toLocalDate();
        String estado = rs.getString("estado");

        return switch (idTipo) {
            case 1 -> new MembresiaMusculacion(
                    idMembresia, socio, inicio, termino, estado,
                    rs.getBoolean("acceso_maquinas"),
                    rs.getBoolean("evaluacion_fisica")
            );
            case 2 -> new MembresiaGrupal(
                    idMembresia, socio, inicio, termino, estado,
                    rs.getString("disciplina"),
                    rs.getInt("clases_semanales")
            );
            case 3 -> new MembresiaPersonalizada(
                    idMembresia, socio, inicio, termino, estado,
                    rs.getString("entrenador_asignado"),
                    rs.getInt("sesiones_mensuales"),
                    rs.getBoolean("plan_nutricional")
            );
            default -> throw new SQLException("Tipo de membresía desconocido: " + idTipo);
        };
    }
}