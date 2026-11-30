package pl.pojo.tester.example;

import org.junit.jupiter.api.Test;

import static pl.pojo.tester.api.assertion.Assertions.assertPojoMethodsFor;

class OrderTest {

    @Test
    void orderIsAWellFormedPojo() {
        assertPojoMethodsFor(Order.class).areWellImplemented();
    }

    public static class Order {
        private String id;
        private int quantity;

        public String getId() {
            return id;
        }

        public void setId(final String id) {
            this.id = id;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(final int quantity) {
            this.quantity = quantity;
        }

        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || getClass() != other.getClass()) {
                return false;
            }
            final Order order = (Order) other;
            if (quantity != order.quantity) {
                return false;
            }
            return id == null ? order.id == null : id.equals(order.id);
        }

        @Override
        public int hashCode() {
            int result = id == null ? 0 : id.hashCode();
            result = 31 * result + quantity;
            return result;
        }

        @Override
        public String toString() {
            return "id=" + id + ", quantity=" + quantity;
        }
    }
}
