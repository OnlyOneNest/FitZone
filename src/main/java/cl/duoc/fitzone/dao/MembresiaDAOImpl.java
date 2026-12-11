package cl.duoc.fitzone.dao;

import cl.duoc.fitzone.conexion.ConexionDB;
import cl.duoc.fitzone.exception.PersistenciaException;
import cl.duoc.fitzone.model.Membresia;
import cl.duoc.fitzone.model.PlanGrupal;
import cl.duoc.fitzone.model.PlanMusculacion;
import cl.duoc.fitzone.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class MembresiaDAOImpl implements MembresiaDAO {

    @Override
    public ArrayList<Membresia> listarTodas() throws PersistenciaException {
        ArrayList<Membresia> lista = new ArrayList<>();
        String sql = "SELECT m.id_membresia, m.codigo, m.tipo, m.estado, m.meses, m.precio_base, " +
                "s.id_socio, s.rut, s.nombre, s.apellido, s.telefono, " +
                "dm.acceso_24_7, dm.evaluacion_fisica, " +
                "dg.disciplina, dg.clases_semanales " +
                "FROM membresia m " +
                "INNER JOIN socio s ON m.id_socio = s.id_socio " +
                "LEFT JOIN detalle_musculacion dm ON m.id_membresia = dm.id_membresia " +
                "LEFT JOIN detalle_grupal dg ON m.id_membresia = dg.id_membresia " +
                "ORDER BY m.id_membresia ASC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Socio socio = new Socio(
                        rs.getInt("id_socio"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("telefono")
                );

                int id = rs.getInt("id_membresia");
                String codigo = rs.getString("codigo");
                String estado = rs.getString("estado");
                int meses = rs.getInt("meses");
                double precio = rs.getDouble("precio_base");
                String tipo = rs.getString("tipo");

                if ("MUSCULACION".equals(tipo)) {
                    lista.add(new PlanMusculacion(
                            id, codigo, socio, estado, meses, precio,
                            rs.getBoolean("acceso_24_7"),
                            rs.getBoolean("evaluacion_fisica")
                    ));
                } else {
                    lista.add(new PlanGrupal(
                            id, codigo, socio, estado, meses, precio,
                            rs.getString("disciplina"),
                            rs.getInt("clases_semanales")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar membresías: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void registrar(Membresia m) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);

            int idSocio = obtenerOInsertarSocio(conn, m.getSocio());

            String sqlMem = "INSERT INTO membresia (codigo, id_socio, tipo, estado, meses, precio_base) VALUES (?, ?, ?, ?, ?, ?)";
            int idMembresia = 0;

            try (PreparedStatement ps = conn.prepareStatement(sqlMem, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, m.getCodigo());
                ps.setInt(2, idSocio);
                ps.setString(3, m.getTipoNombre());
                ps.setString(4, m.getEstado());
                ps.setInt(5, m.getMeses());
                ps.setDouble(6, m.getPrecioBase());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        idMembresia = keys.getInt(1);
                    }
                }
            }

            if (m instanceof PlanMusculacion) {
                PlanMusculacion pm = (PlanMusculacion) m;
                String sqlDet = "INSERT INTO detalle_musculacion (id_membresia, acceso_24_7, evaluacion_fisica) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                    ps.setInt(1, idMembresia);
                    ps.setBoolean(2, pm.isAcceso247());
                    ps.setBoolean(3, pm.isEvaluacionFisica());
                    ps.executeUpdate();
                }
            } else if (m instanceof PlanGrupal) {
                PlanGrupal pg = (PlanGrupal) m;
                String sqlDet = "INSERT INTO detalle_grupal (id_membresia, disciplina, clases_semanales) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                    ps.setInt(1, idMembresia);
                    ps.setString(2, pg.getDisciplina());
                    ps.setInt(3, pg.getClasesSemanales());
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
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public void actualizar(Membresia m) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);

            String sqlSocio = "UPDATE socio SET rut = ?, nombre = ?, apellido = ?, telefono = ? WHERE id_socio = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlSocio)) {
                ps.setString(1, m.getSocio().getRut());
                ps.setString(2, m.getSocio().getNombre());
                ps.setString(3, m.getSocio().getApellido());
                ps.setString(4, m.getSocio().getTelefono());
                ps.setInt(5, m.getSocio().getIdSocio());
                ps.executeUpdate();
            }

            String sqlMem = "UPDATE membresia SET estado = ?, meses = ?, precio_base = ? WHERE id_membresia = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlMem)) {
                ps.setString(1, m.getEstado());
                ps.setInt(2, m.getMeses());
                ps.setDouble(3, m.getPrecioBase());
                ps.setInt(4, m.getIdMembresia());
                ps.executeUpdate();
            }

            if (m instanceof PlanMusculacion) {
                PlanMusculacion pm = (PlanMusculacion) m;
                String sqlDet = "UPDATE detalle_musculacion SET acceso_24_7 = ?, evaluacion_fisica = ? WHERE id_membresia = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                    ps.setBoolean(1, pm.isAcceso247());
                    ps.setBoolean(2, pm.isEvaluacionFisica());
                    ps.setInt(3, m.getIdMembresia());
                    ps.executeUpdate();
                }
            } else if (m instanceof PlanGrupal) {
                PlanGrupal pg = (PlanGrupal) m;
                String sqlDet = "UPDATE detalle_grupal SET disciplina = ?, clases_semanales = ? WHERE id_membresia = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                    ps.setString(1, pg.getDisciplina());
                    ps.setInt(2, pg.getClasesSemanales());
                    ps.setInt(3, m.getIdMembresia());
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Error al actualizar membresía: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public void eliminar(int idMembresia) throws PersistenciaException {
        String sqlDelMusc = "DELETE FROM detalle_musculacion WHERE id_membresia = ?";
        String sqlDelGrup = "DELETE FROM detalle_grupal WHERE id_membresia = ?";
        String sqlDelMem  = "DELETE FROM membresia WHERE id_membresia = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sqlDelMusc)) {
                ps1.setInt(1, idMembresia);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement(sqlDelGrup)) {
                ps2.setInt(1, idMembresia);
                ps2.executeUpdate();
            }

            try (PreparedStatement ps3 = conn.prepareStatement(sqlDelMem)) {
                ps3.setInt(1, idMembresia);
                if (ps3.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró la membresía con ID " + idMembresia, null);
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Error al eliminar membresía: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM membresia WHERE codigo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar código: " + e.getMessage(), e);
        }
    }

    private int obtenerOInsertarSocio(Connection conn, Socio s) throws SQLException {
        String sqlBuscar = "SELECT id_socio FROM socio WHERE rut = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlBuscar)) {
            ps.setString(1, s.getRut());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_socio");
                }
            }
        }

        String sqlInsert = "INSERT INTO socio (rut, nombre, apellido, telefono) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getRut());
            ps.setString(2, s.getNombre());
            ps.setString(3, s.getApellido());
            ps.setString(4, s.getTelefono());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo registrar ni recuperar el socio.");
    }
}