package pe.utp.puntadaexacta.service;
public class NoEncontradoException extends RuntimeException {
    public NoEncontradoException(String recurso) { super(recurso + " no encontrado"); }
}
