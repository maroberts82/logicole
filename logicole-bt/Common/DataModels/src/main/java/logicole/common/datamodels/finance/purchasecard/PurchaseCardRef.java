package logicole.common.datamodels.finance.purchasecard;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.user.UserProfileRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

public class PurchaseCardRef extends ReferenceObject {
    public String name;
    public boolean isPrimary;
    public UserProfileRef userProfileRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PurchaseCardRef that = (PurchaseCardRef) o;
        return isPrimary == that.isPrimary && Objects.equals(name, that.name) && Objects.equals(userProfileRef, that.userProfileRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, isPrimary, userProfileRef);
    }
}
