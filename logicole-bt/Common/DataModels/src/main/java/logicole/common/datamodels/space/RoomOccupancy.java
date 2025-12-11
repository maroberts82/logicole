package logicole.common.datamodels.space;

import java.util.Comparator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class RoomOccupancy implements Comparable<RoomOccupancy>  {
    public Boolean isPrimary;
    public Double sharedSpace;          // Shared %
    public OccupantRef occupantRef;
    
    private static final Comparator<String> NULL_FRIST_COMPARATOR = Comparator.nullsFirst(Comparator.naturalOrder());
    private static final Comparator<RoomOccupancy> NATURAL_ORDER_COMPARATOR = Comparator
			.comparing((RoomOccupancy ro) -> ro.occupantRef.customerId, NULL_FRIST_COMPARATOR )
			.thenComparing(ro -> ro.occupantRef.siteDodaac, NULL_FRIST_COMPARATOR);
			
	@Override
	public int compareTo(RoomOccupancy o) {
        return NATURAL_ORDER_COMPARATOR.compare(this, o);
	}
}
