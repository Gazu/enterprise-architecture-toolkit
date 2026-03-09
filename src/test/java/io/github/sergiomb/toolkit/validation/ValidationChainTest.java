package io.github.sergiomb.toolkit.validation;

import io.github.sergiomb.toolkit.validation.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidationChainTest {

    @Test
    void shouldAccumulateNestedValidationErrors() {
        CreateUserRequest request = new CreateUserRequest(new Person("", null), List.of(new Contact(null)));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                ValidationChain.ofRequired(request)
                        .within(CreateUserRequest::person, "person", person -> person
                                .notBlank(Person::name, "name")
                                .notBlank(Person::email, "email"))
                        .withinEach(CreateUserRequest::contacts, "contacts", contact -> contact
                                .notBlank(Contact::type, "type"))
                        .validate());

        assertEquals(3, exception.getErrors().size());
    }

    record CreateUserRequest(Person person, List<Contact> contacts) {}
    record Person(String name, String email) {}
    record Contact(String type) {}
}
