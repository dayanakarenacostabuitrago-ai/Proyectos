package co.sena.cimm.adso.donacionSpring.exception;

/**
 * @deprecated Usar ResourceNotFoundException
 */
@Deprecated
public class ResourceNotFound extends ResourceNotFoundException {
    public ResourceNotFound(String mensaje) {
        super(mensaje);
    }
}
