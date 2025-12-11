package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class AuthoritativeAssemblageProductRef extends ReferenceObject {

    public Integer externalReferenceNumber;
    public String productIdentifier;
    public Integer allowanceQuantity;

    public AuthoritativeAssemblageProductRef(){}

    public AuthoritativeAssemblageProductRef(String id, Integer externalReferenceNumber, String productIdentifier, Integer allowanceQuantity) {
        this.id = id;
        this.externalReferenceNumber = externalReferenceNumber;
        this.productIdentifier = productIdentifier;
        this.allowanceQuantity = allowanceQuantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AuthoritativeAssemblageProductRef that = (AuthoritativeAssemblageProductRef) o;
        return Objects.equals(externalReferenceNumber, that.externalReferenceNumber) && Objects.equals(productIdentifier, that.productIdentifier) && Objects.equals(allowanceQuantity, that.allowanceQuantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), externalReferenceNumber, productIdentifier, allowanceQuantity);
    }
}
