package co.sena.cimm.adso.donacionSpring.exception;

public class DonanteNoAptoException extends RuntimeException {

    public DonanteNoAptoException(String motivo) {
        super("Donante no apto para donar: " + motivo);
    }
}
