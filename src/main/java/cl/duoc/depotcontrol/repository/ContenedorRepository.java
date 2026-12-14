package cl.duoc.depotcontrol.repository;

import cl.duoc.depotcontrol.dao.ContenedorDAO;
import cl.duoc.depotcontrol.model.Contenedor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Centraliza las operaciones sobre los contenedores.
 * <p>
 * Los controladores solo hablan con el Repository. El Repository recibe por el
 * constructor la interfaz {@link ContenedorDAO} (no una clase concreta), delega
 * en ella el almacenamiento y mantiene en memoria la colección actualizada.
 */
public class ContenedorRepository {

    private final ContenedorDAO dao;
    private final List<Contenedor> contenedores = new ArrayList<>();

    public ContenedorRepository(ContenedorDAO dao) {
        this.dao = dao;
    }

    /** Lee todos los contenedores desde la base de datos y reemplaza la colección. */
    public List<Contenedor> cargarTodos() {
        List<Contenedor> leidos = dao.obtenerTodos();
        contenedores.clear();
        contenedores.addAll(leidos);
        return listar();
    }

    /** Vista de solo lectura de la colección: nadie la modifica sin pasar por aquí. */
    public List<Contenedor> listar() {
        return Collections.unmodifiableList(contenedores);
    }

    public void guardar(Contenedor contenedor) {
        dao.insertar(contenedor);
        contenedores.add(contenedor);
    }

    public void actualizar(Contenedor contenedor) {
        dao.actualizar(contenedor);
        contenedores.replaceAll(existente -> existente.getId() == contenedor.getId() ? contenedor : existente);
    }

    public void eliminar(Contenedor contenedor) {
        dao.eliminar(contenedor.getId());
        contenedores.removeIf(existente -> existente.getId() == contenedor.getId());
    }
}
