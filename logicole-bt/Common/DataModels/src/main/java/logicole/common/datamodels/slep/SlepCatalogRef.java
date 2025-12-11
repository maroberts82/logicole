package logicole.common.datamodels.slep;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import logicole.common.datamodels.ref.ReferenceObject;

@JsonIgnoreProperties(value= {"id"})
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepCatalogRef extends ReferenceObject{
	public String nsn;
	public String nomenclature;
    
	public static SlepCatalogRef getCatalogRefDO(SlepCatalogRef another) {
    	if (another==null) {
    		return null;
    	}
    	
    	SlepCatalogRef ref = new SlepCatalogRef();
    	
    	ref.id = another.id;
    	ref.nsn = another.nsn;
    	ref.nomenclature = another.nomenclature;
    	
    	return ref;
    }

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		if (!super.equals(o)) return false;
		SlepCatalogRef that = (SlepCatalogRef) o;
		return Objects.equals(nsn, that.nsn) && Objects.equals(nomenclature, that.nomenclature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), nsn, nomenclature);
	}

	@Override
	@JsonProperty("catalogId")
	public String getId() {
	    return super.getId();
	}
}
