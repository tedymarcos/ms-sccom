package br.com.testcase.sccon.mapper;

import br.com.testcase.sccon.model.Person;
import br.com.testcase.sccon.model.PersonRequest;
import br.com.testcase.sccon.model.response.PersonResponse;
import org.springframework.stereotype.Component;

@Component
public class PersonMapper {

    public PersonResponse toResponse(Person person) {
        if (person == null) return null;
        return new PersonResponse(
                person.getId(),
                person.getNome(),
                person.getDataNascimento(),
                person.getDataAdmissao()
        );
    }

    public Person toPerson(PersonRequest personRequest) {
        return new Person(null, personRequest.nome(), personRequest.dataNascimento(), personRequest.dataAdmissao());
    }
}
