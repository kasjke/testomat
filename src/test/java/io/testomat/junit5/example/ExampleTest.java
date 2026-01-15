package io.testomat.junit5.example;

import io.testomat.junit5.TestomatExtension;
import io.testomat.junit5.annotation.TestId;
import io.testomat.junit5.annotation.Title;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestomatExtension.class)
public class ExampleTest {

    @Test
    @TestId("e55f62b102")
    @Title("Simple passing test2")
    void testPassing() {
        assert true;
    }

    @Test
    @TestId("5edd0b162")
    @Title("Test with custom title2")
    void testWithCustomTitle() {
        assert true;
    }

    @Test
    @TestId("72def7fc2")
    void testFailing() {
        throw new AssertionError("This test intentionally fails");
    }

    @Test
    @TestId("4b6a34072")
    void testWithoutAnnotations() {
        assert true;
    }
}
