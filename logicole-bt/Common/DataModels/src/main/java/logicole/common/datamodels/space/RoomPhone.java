package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.space.lookupdata.EPhoneClass;

import java.util.Comparator;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class RoomPhone implements Comparable<RoomPhone> {
	public String phoneExtension;
	public EPhoneClass phoneClass;
	public String jackId;

    private static final Comparator<String> NULL_FRIST_COMPARATOR = Comparator.nullsFirst(Comparator.naturalOrder());
	private static final Comparator<RoomPhone> NATURAL_ORDER_COMPARATOR = Comparator
			.comparing((RoomPhone rp) -> rp.phoneExtension, NULL_FRIST_COMPARATOR)
			.thenComparing(rp -> rp.jackId, NULL_FRIST_COMPARATOR);

	@Override
	public int compareTo(RoomPhone o) {
        return NATURAL_ORDER_COMPARATOR.compare(this, o);
	}
}
