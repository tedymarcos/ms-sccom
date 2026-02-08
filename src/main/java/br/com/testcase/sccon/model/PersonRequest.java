package br.com.testcase.sccon.model;

import java.time.LocalDate;

public record PersonRequest(String nome,
                            LocalDate dataNascimento,
                            LocalDate dataAdmissao) {
}
