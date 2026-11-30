package pl.pojo.tester.internal.tester;


import pl.pojo.tester.api.ClassAndFieldPredicatePair;
import pl.pojo.tester.internal.field.AbstractFieldValueChanger;
import pl.pojo.tester.internal.utils.FieldUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ToStringTester extends AbstractTester {

    public ToStringTester() {
        super();
    }

    public ToStringTester(final AbstractFieldValueChanger abstractFieldValueChanger) {
        super(abstractFieldValueChanger);
    }

    @Override
    public void test(final ClassAndFieldPredicatePair baseClassAndFieldPredicatePair,
                     final ClassAndFieldPredicatePair... classAndFieldPredicatePairs) {
        final Class<?> testedClass = baseClassAndFieldPredicatePair.getClazz();
        final Object instance = objectGenerator.createNewInstance(testedClass);

        final List<Field> includedFields = getIncludedFields(baseClassAndFieldPredicatePair);
        final Set<String> secrets = getSecretFields();
        final List<Field> shown = includedFields.stream()
                                                .filter(field -> !secrets.contains(field.getName()))
                                                .collect(Collectors.toList());
        shouldContainValues(instance, shown);

        final List<Field> excludedFields = getExcludedFields(baseClassAndFieldPredicatePair);
        shouldNotContainValues(instance, excludedFields);

        if (!secrets.isEmpty()) {
            shouldNotContainSecretValues(instance, includedFields, excludedFields, secrets);
        }
    }

    private List<Field> getIncludedFields(final ClassAndFieldPredicatePair classAndFieldPredicatePair) {
        final Class<?> testedClass = classAndFieldPredicatePair.getClazz();
        return FieldUtils.getFields(testedClass, classAndFieldPredicatePair.getFieldsPredicate());
    }

    private List<Field> getExcludedFields(final ClassAndFieldPredicatePair classAndFieldPredicatePair) {
        final List<Field> includedFields = getIncludedFields(classAndFieldPredicatePair);
        final List<String> included = includedFields.stream()
                                                    .map(Field::getName)
                                                    .collect(Collectors.toList());
        return FieldUtils.getAllFieldsExcluding(classAndFieldPredicatePair.getClazz(), included);
    }

    private void shouldContainValues(final Object instance, final List<Field> fields) {
        fields.forEach(assertThatToStringContainsValue(instance));
    }

    private void shouldNotContainValues(final Object instance, final List<Field> fields) {
        fields.forEach(assertThatToStringDoesNotContainValue(instance));
    }

    private void shouldNotContainSecretValues(final Object instance,
                                              final List<Field> included,
                                              final List<Field> excluded,
                                              final Set<String> secrets) {
        final List<Field> all = new java.util.ArrayList<>(included);
        all.addAll(excluded);
        all.stream()
           .filter(field -> secrets.contains(field.getName()))
           .forEach(field -> {
               final Object value = FieldUtils.getValue(instance, field);
               testAssertions.assertThatToStringMethodFor(instance)
                             .doesNotContainValue(field.getName(), value);
           });
    }

    private Consumer<Field> assertThatToStringContainsValue(final Object instance) {
        return field -> {
            final String fieldName = field.getName();
            final Object value = FieldUtils.getValue(instance, field);
            testAssertions.assertThatToStringMethodFor(instance)
                          .contains(fieldName, value);
        };
    }

    private Consumer<Field> assertThatToStringDoesNotContainValue(final Object instance) {
        return field -> {
            final String fieldName = field.getName();
            final Object value = FieldUtils.getValue(instance, field);
            testAssertions.assertThatToStringMethodFor(instance)
                          .doestNotContain(fieldName, value);
        };
    }

}
