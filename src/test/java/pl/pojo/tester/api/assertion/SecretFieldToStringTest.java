package pl.pojo.tester.api.assertion;

import org.junit.jupiter.api.Test;
import pl.pojo.tester.internal.assertion.AbstractAssertionError;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static pl.pojo.tester.api.assertion.Assertions.assertPojoMethodsFor;

class SecretFieldToStringTest {

    @Test
    void Should_Fail_When_Secret_Value_Appears() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(LeaksSecret.class)
                .testing(Method.TO_STRING)
                .treatingAsSecret("password")
                .areWellImplemented());

        assertThat(result).isInstanceOf(AbstractAssertionError.class);
    }

    @Test
    void Should_Pass_When_Secret_Value_Is_Absent() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(HidesSecret.class)
                .testing(Method.TO_STRING)
                .treatingAsSecret("password")
                .areWellImplemented());

        assertThat(result).isNull();
    }

    @Test
    void Should_Pass_When_No_Secret_Is_Declared() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(LeaksSecret.class)
                .testing(Method.TO_STRING)
                .areWellImplemented());

        assertThat(result).isNull();
    }

    static class LeaksSecret {
        private final String name = "Ada";
        private final String password = "s3cret-value";

        @Override
        public String toString() {
            return "LeaksSecret{name=" + name + ", password=" + password + "}";
        }
    }

    static class HidesSecret {
        private final String name = "Ada";
        private final String password = "s3cret-value";

        @Override
        public String toString() {
            return "HidesSecret{name=" + name + "}";
        }
    }
}
