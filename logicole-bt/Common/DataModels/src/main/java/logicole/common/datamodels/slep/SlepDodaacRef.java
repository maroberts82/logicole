package logicole.common.datamodels.slep;


import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.ref.ReferenceObject;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepDodaacRef extends ReferenceObject{
	public String dodaacId;

	public SlepDodaacRef() { }

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		if (!super.equals(o)) return false;
		SlepDodaacRef that = (SlepDodaacRef) o;
		return Objects.equals(dodaacId, that.dodaacId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), dodaacId);
	}
}
