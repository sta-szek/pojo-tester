package pl.pojo.tester.internal.assertion.serializable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class SerializableAssertions {

    private final Object objectUnderAssert;

    public SerializableAssertions(final Object objectUnderAssert) {
        this.objectUnderAssert = objectUnderAssert;
    }

    public Object readBack() {
        if (objectUnderAssert == null) {
            throw new IllegalArgumentException("objectUnderAssert must not be null");
        }
        try {
            return deserialize(serialize(objectUnderAssert));
        } catch (final IOException | ClassNotFoundException cause) {
            throw new SerializableAssertionError(objectUnderAssert.getClass(), cause);
        }
    }

    private byte[] serialize(final Object instance) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(instance);
        }
        return bytes.toByteArray();
    }

    private Object deserialize(final byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }
}
