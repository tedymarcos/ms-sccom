package br.com.testcase.sccon.service;

import br.com.testcase.sccon.exception.PersonAlreadyExistsException;
import br.com.testcase.sccon.exception.PersonNotFoundException;
import br.com.testcase.sccon.mapper.PersonMapper;
import br.com.testcase.sccon.model.Person;
import br.com.testcase.sccon.model.response.PersonResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class PersonService {

    private final Map<Long, Person> personMap = new ConcurrentHashMap<>();
    private final PersonMapper mapper = new PersonMapper();
    private final AtomicLong idGenerator = new AtomicLong(3);


    @PostConstruct
    public void init() {
        personMap.put(1L, new Person(1L, "José da Silva", LocalDate.of(2000, 4, 6), LocalDate.of(2020, 5, 10)));
        personMap.put(2L, new Person(2L, "Ana Souza", LocalDate.of(1995, 8, 15), LocalDate.of(2018, 3, 20)));
        personMap.put(3L, new Person(3L, "Carlos Pereira", LocalDate.of(1988, 12, 1), LocalDate.of(2010, 7, 5)));
    }

    public List<Person> listAll() {
        return personMap.values().stream()
                .sorted(Comparator.comparing(Person::getNome))
                .collect(Collectors.toList());
    }

    public PersonResponse findById(Long id) {
        var person = personMap.get(id);
        if (person == null) {
            throw new PersonNotFoundException(id);
        }

        return mapper.toResponse(person);
    }

    public double calculateSalary(Long id, String output) {
        var p = findById(id);

        final double salarioMinimo = 1302.00;
        final double salarioBase = 1558.00;
        int anos = Period.between(p.getDataAdmissao(), LocalDate.now()).getYears();
        double salario = salarioBase;
        for (int i = 0; i < anos; i++) {
            salario += salario * 0.18 + 500.0;
        }
        salario = Math.ceil(salario * 100.0) / 100.0; // arredonda para cima

        switch (output) {
            case "full":
                return salario;
            case "min":
                double qtdMin = Math.ceil((salario / salarioMinimo) * 100.0) / 100.0;
                return qtdMin;
            default:
                throw new IllegalArgumentException("Formato inválido para parâmetro 'output'. Use: full ou min.");
        }
    }

    public long calculateAge(Long id, String output) {
        var p = findById(id);
        LocalDate now = LocalDate.now();
        switch (output) {
            case "days":
                return ChronoUnit.DAYS.between(p.getDataNascimento(), now);
            case "months":
                return ChronoUnit.MONTHS.between(p.getDataNascimento(), now);
            case "years":
                return ChronoUnit.YEARS.between(p.getDataNascimento(), now);
            default:
                throw new IllegalArgumentException("Formato inválido para parâmetro 'output'. Use: days, months ou years.");
        }
    }

    public PersonResponse addPerson(Person person) {
        if (person.getId() == null) {
            person.setId(idGenerator.incrementAndGet());
        } else if (personMap.containsKey(person.getId())) {
            throw new PersonAlreadyExistsException(person.getId());
        }
        personMap.put(person.getId(), person);
        return mapper.toResponse(person);
    }

    public void deletePerson(Long id) {
        if (!personMap.containsKey(id)) throw new NoSuchElementException();
        personMap.remove(id);
    }

    public PersonResponse updatePerson(Long id, Person updated) {
        if (!personMap.containsKey(id))
            throw new PersonNotFoundException(id);
        updated.setId(id);
        personMap.put(id, updated);
        return mapper.toResponse(updated);
    }

    public PersonResponse patchPerson(Long id, Map<String, Object> updates) {
        Person person = personMap.get(id);
        if (person == null) {
            throw new PersonNotFoundException(id);
        }
        updates.forEach((key, value) -> {
            switch (key) {
                case "nome":
                    person.setNome((String) value);
                    break;
                case "dataNascimento":
                    person.setDataNascimento(LocalDate.parse((String) value));
                    break;
                case "dataAdmissao":
                    person.setDataAdmissao(LocalDate.parse((String) value));
                    break;
                default:
                    throw new IllegalArgumentException("Campo inválido para atualização: " + key);
            }
        });
        return mapper.toResponse(person);
    }
}
