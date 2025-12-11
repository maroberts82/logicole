package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.user.UserProfileRef;

import java.util.Objects;

public class CustodianRef extends ReferenceObject {
    public String title;
    public String firstName;
    public String lastName;
    public UserProfileRef profileRef;
    public String email;
    public String phoneNumber;
    public String building;
    public String room;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CustodianRef that = (CustodianRef) o;
        return Objects.equals(title, that.title) && Objects.equals(firstName, that.firstName) && Objects.equals(lastName, that.lastName) && Objects.equals(profileRef, that.profileRef) && Objects.equals(email, that.email) && Objects.equals(phoneNumber, that.phoneNumber) && Objects.equals(building, that.building) && Objects.equals(room, that.room);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), title, firstName, lastName, profileRef, email, phoneNumber, building, room);
    }
}
