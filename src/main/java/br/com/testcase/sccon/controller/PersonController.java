package br.com.testcase.sccon.controller;

import br.com.testcase.sccon.mapper.PersonMapper;
import br.com.testcase.sccon.model.Person;
import br.com.testcase.sccon.model.PersonRequest;
import br.com.testcase.sccon.model.response.PersonResponse;
import br.com.testcase.sccon.service.PersonService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/person")
public class PersonController {

    private final PersonService service;
    private final PersonMapper mapper;

    public PersonController(PersonService service, PersonMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<PersonResponse>> list() {
        List<PersonResponse> response = service.listAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<PersonResponse> add(@RequestBody PersonRequest personRequest) {
        var person = mapper.toPerson(personRequest);
        var createdPerson = service.addPerson(person);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPerson);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deletePerson(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponse> update(@PathVariable Long id, @RequestBody Person person) {
        var updatedPerson = service.updatePerson(id, person);
        return ResponseEntity.ok(updatedPerson);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PersonResponse> patchPerson(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        var updated = service.patchPerson(id, updates);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonResponse> getById(@PathVariable Long id) {
        var person = service.findById(id);
        return ResponseEntity.ok(person);
    }

    @GetMapping("/{id}/age")
    public long getAge(@PathVariable Long id, @RequestParam String output) {
        return service.calculateAge(id, output);
    }

    @GetMapping("/{id}/salary")
    public ResponseEntity<Double> getSalary(@PathVariable Long id, @RequestParam String output) {
        double result = service.calculateSalary(id, output);
        return ResponseEntity.ok(result);
    }

}
