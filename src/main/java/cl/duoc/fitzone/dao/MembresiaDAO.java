package cl.duoc.fitzone.dao;

import cl.duoc.fitzone.exception.PersistenciaException;
import cl.duoc.fitzone.model.Membresia;
import java.util.ArrayList;

public interface MembresiaDAO {
    ArrayList<Membresia> listarTodas() throws PersistenciaException;
    void registrar(Membresia membresia) throws PersistenciaException;
    void actualizar(Membresia membresia) throws PersistenciaException;
    void eliminar(int idMembresia) throws PersistenciaException;
    boolean existeCodigo(String codigo) throws PersistenciaException;

    void registrarMembresia(Membresia membresia);
}