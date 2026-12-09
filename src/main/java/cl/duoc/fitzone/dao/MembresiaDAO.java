package cl.duoc.fitzone.dao;

import cl.duoc.fitzone.model.Membresia;
import java.util.List;


// Contrato CRUD que define las operaciones de base de datos para las membresías
public interface MembresiaDAO {
    void registrarMembresia(Membresia membresia) throws PersistenciaException;
    List<Membresia> listarTodas() throws PersistenciaException;
    Membresia buscarPorRut(String rut) throws PersistenciaException;
    void renovarMembresia(Membresia membresia) throws PersistenciaException;
    void eliminarMembresia(int idMembresia) throws PersistenciaException;
}