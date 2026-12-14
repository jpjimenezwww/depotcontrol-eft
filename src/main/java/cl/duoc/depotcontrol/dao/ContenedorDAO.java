package cl.duoc.depotcontrol.dao;

import cl.duoc.depotcontrol.model.Contenedor;

import java.util.List;

/**
 * Contrato de acceso a datos de los contenedores.
 * <p>
 * Dice QUE operaciones existen, no DONDE se guarda la información. La clase que
 * la implementa decide cómo hacerlo (aquí, MySQL). Si una operación falla, se
 * lanza {@link PersistenciaException}.
 */
public interface ContenedorDAO {

    /** Todos los contenedores, cada uno como objeto de su tipo real y con su propietario. */
    List<Contenedor> obtenerTodos();

    /** Guarda un contenedor nuevo; la base de datos le asigna el ID. */
    void insertar(Contenedor contenedor);

    /** Reemplaza los datos del contenedor que tiene el mismo ID. */
    void actualizar(Contenedor contenedor);

    /** Elimina el contenedor con ese ID (registra su salida del depot). */
    void eliminar(int id);
}
