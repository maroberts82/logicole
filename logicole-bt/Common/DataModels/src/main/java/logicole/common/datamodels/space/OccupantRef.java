package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OccupantRef extends ReferenceObject{
    public String customerId;
    public String departmentId;
    public String siteDodaac;
	public String customerName;
	public String departmentName;
	public String meprsCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        OccupantRef that = (OccupantRef) o;
        return Objects.equals(customerId, that.customerId) && Objects.equals(departmentId, that.departmentId) && Objects.equals(siteDodaac, that.siteDodaac) && Objects.equals(customerName, that.customerName) && Objects.equals(departmentName, that.departmentName) && Objects.equals(meprsCode, that.meprsCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), customerId, departmentId, siteDodaac, customerName, departmentName, meprsCode);
    }
}
