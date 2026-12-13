package cl.estadiasur.estadiasur.exception;
//si la base de datos falla,el error es un SQLEXCEPTION, no es bueno que la interfaz sepa de sql
//los dao capturan el sqlexception y lanzan esta propia con un mensaje claro
//se implementa mejora de un error en la evaluacion anterior
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}