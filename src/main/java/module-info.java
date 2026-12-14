/**
 * Descriptor del módulo DepotControl.
 *
 * MODUlos que la aplicación necesita para compilar y ejecutarse.
 * exports: paquete publico del modulo, javafx necesita acceder a App para iniciarla.
 */
module cl.duoc.depotcontrol {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    // Driver JDBC de MySQL: no trae descriptor propio, su nombre sale del jar (mysql-connector-j)
    requires mysql.connector.j;

    exports cl.duoc.depotcontrol;
}
