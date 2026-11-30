package pl.pojo.tester.internal.tester;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.pojo.tester.api.ClassAndFieldPredicatePair;
import pl.pojo.tester.internal.field.AbstractFieldValueChanger;

import java.io.Serializable;

public class SerializableTester extends AbstractTester {

    private static final Logger LOGGER = LoggerFactory.getLogger(SerializableTester.class);

    public SerializableTester() {
        super();
    }

    public SerializableTester(final AbstractFieldValueChanger abstractFieldValueChanger) {
        super(abstractFieldValueChanger);
    }

    @Override
    public void test(final ClassAndFieldPredicatePair baseClassAndFieldPredicatePair,
                     final ClassAndFieldPredicatePair... classAndFieldPredicatePairs) {
        final Class<?> testedClass = baseClassAndFieldPredicatePair.getClazz();
        if (!Serializable.class.isAssignableFrom(testedClass)) {
            LOGGER.info("Class {} does not implement Serializable. Skipping the round-trip.", testedClass);
            return;
        }
        final Object instance = objectGenerator.createNewInstance(testedClass);
        final Object restored = testAssertions.assertThatSerializable(instance)
                                              .readBack();
        testAssertions.assertThatEqualsMethodFor(instance)
                      .isEqualTo(restored);
        testAssertions.assertThatHashCodeMethodFor(instance)
                      .returnsSameValueFor(restored);
    }
}
