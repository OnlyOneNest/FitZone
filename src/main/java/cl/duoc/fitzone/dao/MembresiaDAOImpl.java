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

        // Consulta relacional que une membresía con socio y sus tablas hijas de detalle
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
                // 1. Reconstruir objeto Socio desde la fila actual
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

                // 2. Instanciar la subclase correspondiente según el tipo (Polimorfismo)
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
            // Iniciar transacción manual para asegurar integridad entre las 3 tablas
            conn.setAutoCommit(false);

            // 1. Obtener ID del socio existente o registrarlo si es nuevo
            int idSocio = obtenerOInsertarSocio(conn, m.getSocio());

            // 2. Insertar membresía principal y capturar su ID autogenerado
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

            // 3. Insertar detalle específico según el tipo de plan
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

            // Confirmar todos los cambios en la base de datos
            conn.commit();
        } catch (SQLException e) {
            // Revertir cambios si ocurre cualquier error intermedio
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

            // 1. Actualizar datos personales del socio
            String sqlSocio = "UPDATE socio SET rut = ?, nombre = ?, apellido = ?, telefono = ? WHERE id_socio = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlSocio)) {
                ps.setString(1, m.getSocio().getRut());
                ps.setString(2, m.getSocio().getNombre());
                ps.setString(3, m.getSocio().getApellido());
                ps.setString(4, m.getSocio().getTelefono());
                ps.setInt(5, m.getSocio().getIdSocio());
                ps.executeUpdate();
            }

            // 2. Actualizar condiciones generales de la membresía
            String sqlMem = "UPDATE membresia SET estado = ?, meses = ?, precio_base = ? WHERE id_membresia = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlMem)) {
                ps.setString(1, m.getEstado());
                ps.setInt(2, m.getMeses());
                ps.setDouble(3, m.getPrecioBase());
                ps.setInt(4, m.getIdMembresia());
                ps.executeUpdate();
            }

            // 3. Actualizar atributos propios del plan seleccionado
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
        String sqlGetSocio = "SELECT id_socio FROM membresia WHERE id_membresia = ?";
        String sqlDelMusc  = "DELETE FROM detalle_musculacion WHERE id_membresia = ?";
        String sqlDelGrup  = "DELETE FROM detalle_grupal WHERE id_membresia = ?";
        String sqlDelMem   = "DELETE FROM membresia WHERE id_membresia = ?";
        String sqlCountMem = "SELECT COUNT(*) FROM membresia WHERE id_socio = ?";
        String sqlDelSocio = "DELETE FROM socio WHERE id_socio = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);

            // 1. Respaldar el id_socio asociado antes de eliminar la membresía
            int idSocio = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlGetSocio)) {
                ps.setInt(1, idMembresia);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idSocio = rs.getInt("id_socio");
                    }
                }
            }

            // 2. Eliminar registros hijos primero (integridad referencial) y luego la membresía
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
                    throw new PersistenciaException("No se encontró la membresía.", null);
                }
            }

            // 3. Eliminar al socio solo si ya no tiene otras membresías asociadas
            if (idSocio > 0) {
                int restantes = 0;
                try (PreparedStatement psCount = conn.prepareStatement(sqlCountMem)) {
                    psCount.setInt(1, idSocio);
                    try (ResultSet rs = psCount.executeQuery()) {
                        if (rs.next()) restantes = rs.getInt(1);
                    }
                }
                if (restantes == 0) {
                    try (PreparedStatement psDelSocio = conn.prepareStatement(sqlDelSocio)) {
                        psDelSocio.setInt(1, idSocio);
                        psDelSocio.executeUpdate();
                    }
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
        // Verifica duplicados de código antes de registrar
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
        // 1. Buscar si el socio ya existe por RUT para evitar duplicados
        String sqlBuscar = "SELECT id_socio FROM socio WHERE rut = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlBuscar)) {
            ps.setString(1, s.getRut());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_socio");
                }
            }
        }

        // 2. Si no existe, crear nuevo registro y retornar su ID generado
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