package logicole.common.servers.persistence.query;

public class Sort {
        private static final String NATURAL = "$natural";
        private final String field;
        private final int order;

        protected Sort(String field, int order) {
            this.field = field;
            this.order = order;
        }

        public static Sort ascending(String field) {
            return new Sort(field, 1);
        }

        public static Sort descending(String field) {
            return new Sort(field, -1);
        }

        public static Sort naturalAscending() {
            return new Sort("$natural", 1);
        }

        public static Sort naturalDescending() {
            return new Sort("$natural", -1);
        }

        public int getOrder() {
            return this.order;
        }

        public String getField() {
            return this.field;
        }

}
