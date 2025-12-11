package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.space.lookupdata.AttributeTypeRef;
import logicole.common.general.util.string.StringUtil;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class RoomAttribute implements Comparable<RoomAttribute> {
    public AttributeTypeRef attributeTypeRef;
    public String value;
    
	@Override
	public int compareTo(RoomAttribute o) {
		int compareVal = this.attributeTypeRef.name.compareToIgnoreCase(o.attributeTypeRef.name);
		if ( compareVal == 0 ) {
			compareVal = StringUtil.safeStringCompare(this.value, o.value);
		}
		
		return compareVal;
	}
}
