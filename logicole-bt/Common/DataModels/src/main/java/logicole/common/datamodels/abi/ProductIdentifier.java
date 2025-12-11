package logicole.common.datamodels.abi;

import java.io.Serializable;
import java.util.Objects;

public class ProductIdentifier implements Serializable {
    private static final long serialVersionUID = 1L;

    public String identifier;
    public String identifierType;

    public ProductIdentifier() {
    }

    public ProductIdentifier(ProductIdentifier source) {
        this.identifier = source.identifier;
        this.identifierType = source.identifierType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductIdentifier that = (ProductIdentifier) o;
        return Objects.equals(identifier, that.identifier) &&
                Objects.equals(identifierType, that.identifierType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(identifier, identifierType);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(100);
        sb.append("{ ");
        sb.append("identifier='");
        sb.append(identifier);
        sb.append("', identifierType='");
        sb.append(identifierType);
        sb.append("' }");
        return sb.toString();
    }
}
