package co.sena.cimm.adso.donacionSpring.exception;

public class ConsentimientoNoFirmadoException extends RuntimeException {

    public ConsentimientoNoFirmadoException() {
        super("El donante no tiene consentimiento firmado registrado");
    }

    public ConsentimientoNoFirmadoException(String mensaje) {
        super(mensaje);
    }
}
