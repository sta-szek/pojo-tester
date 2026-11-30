package pl.pojo.tester.api.assertion;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static pl.pojo.tester.api.assertion.Assertions.assertPojoMethodsFor;

class PrefabValuesTest {

    @Test
    void Should_Use_The_Two_Given_Values_For_A_Type_It_Cannot_Build() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(Holder.class)
                .testing(Method.EQUALS)
                .withPrefab(Node.class, new Leaf("a"), new Leaf("b"))
                .areWellImplemented());

        assertThat(result).isNull();
    }

    abstract static class Node {
        abstract String name();
    }

    static final class Leaf extends Node {
        private final String name;

        Leaf(final String name) {
            this.name = name;
        }

        @Override
        String name() {
            return name;
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof Leaf && name.equals(((Leaf) other).name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    static final class Holder {
        private Node node;

        @Override
        public boolean equals(final Object other) {
            return other instanceof Holder && java.util.Objects.equals(node, ((Holder) other).node);
        }

        @Override
        public int hashCode() {
            return node == null ? 0 : node.hashCode();
        }
    }
}
