package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmisIdRef extends ReferenceObject {
    public String dmisId;
    public String facilityName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DmisIdRef dmisIdRef = (DmisIdRef) o;
        return Objects.equals(dmisId, dmisIdRef.dmisId) && Objects.equals(facilityName, dmisIdRef.facilityName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), dmisId, facilityName);
    }
}