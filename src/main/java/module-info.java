/**
 * Descriptor del módulo DepotControl.
 *
 * MODUlos que la aplicación necesita para compilar y ejecutarse.
 * exports: paquete publico del modulo, javafx necesita acceder a App para iniciarla.
 */
module cl.duoc.depotcontrol {
    requires javafx.controls;
    requires javafx.fxml;

    exports cl.duoc.depotcontrol;
}
