package cl.duoc.depotcontrol.dao;

import cl.duoc.depotcontrol.model.Cliente;
import cl.duoc.depotcontrol.model.Propietario;

import java.util.List;

/**
 * Contrato de acceso a datos de los propietarios (navieras y clientes).
 * <p>
 * Las navieras vienen cargadas desde el script (SON CONVENIOS ANTERIORMENTE PACTADOS, YA EN BASE DE DATOS), desde la aplicación solo se
 * registran clientes nuevos. El CRUD completo es sobre los contenedores.
 */
public interface PropietarioDAO {

    /** Todos los propietarios: primero las navieras y luego los clientes, ordenados por nombre. */
    List<Propietario> obtenerTodos();

    /** Guarda un cliente nuevo, la base de datos le asigna el ID. */
    void insertarCliente(Cliente cliente);
}
