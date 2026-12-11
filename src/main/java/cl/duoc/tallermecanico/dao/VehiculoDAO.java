package cl.duoc.tallermecanico.dao;

import cl.duoc.tallermecanico.model.Vehiculo;
import java.util.List;

public interface VehiculoDAO {

    List<Vehiculo> obtenerTodos() throws PersistenciaException;

    void insertar(Vehiculo vehiculo) throws PersistenciaException;

    void actualizar(Vehiculo vehiculo) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
