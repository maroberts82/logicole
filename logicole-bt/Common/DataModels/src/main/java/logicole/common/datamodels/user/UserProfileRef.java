package logicole.common.datamodels.user;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class UserProfileRef extends ReferenceObject {
    public String fullName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        UserProfileRef that = (UserProfileRef) o;
        return Objects.equals(fullName, that.fullName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fullName);
    }
}
