package br.com.testcase.sccon.exception;

public class PersonAlreadyExistsException extends RuntimeException {

    public PersonAlreadyExistsException(Long id) {
        super("Pessoa já existe com id: " + id);
    }
}
