package cl.duoc.depotcontrol.repository;

import cl.duoc.depotcontrol.dao.PropietarioDAO;
import cl.duoc.depotcontrol.model.Cliente;
import cl.duoc.depotcontrol.model.Propietario;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Centraliza las operaciones sobre los propietarios (navieras y clientes).
 * Recibe la interfaz {@link PropietarioDAO} por el constructor.
 */
public class PropietarioRepository {

    private final PropietarioDAO dao;
    private final List<Propietario> propietarios = new ArrayList<>();

    public PropietarioRepository(PropietarioDAO dao) {
        this.dao = dao;
    }

    public List<Propietario> cargarTodos() {
        List<Propietario> leidos = dao.obtenerTodos();
        propietarios.clear();
        propietarios.addAll(leidos);
        return listar();
    }

    public List<Propietario> listar() {
        return Collections.unmodifiableList(propietarios);
    }

    /** Registra un cliente nuevo y mantiene la colección ordenada por nombre. */
    public void guardarCliente(Cliente cliente) {
        dao.insertarCliente(cliente);
        propietarios.add(cliente);
        propietarios.sort(Comparator.comparing(Propietario::getNombre, String.CASE_INSENSITIVE_ORDER));
    }
}
