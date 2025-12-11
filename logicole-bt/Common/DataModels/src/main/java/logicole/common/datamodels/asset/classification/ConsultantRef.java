package logicole.common.datamodels.asset.classification;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.user.UserProfileRef;

import java.util.Objects;

public class ConsultantRef extends ReferenceObject {
    public String email;
    public String firstName;
    public String lastName;
    public String phoneNumber;
    public UserProfileRef userProfileRef;

    public ConsultantRef() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ConsultantRef that = (ConsultantRef) o;
        return Objects.equals(email, that.email) && Objects.equals(firstName, that.firstName) && Objects.equals(lastName, that.lastName) && Objects.equals(phoneNumber, that.phoneNumber) && Objects.equals(userProfileRef, that.userProfileRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), email, firstName, lastName, phoneNumber, userProfileRef);
    }
}
