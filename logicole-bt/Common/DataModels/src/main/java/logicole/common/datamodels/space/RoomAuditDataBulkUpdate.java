package logicole.common.datamodels.space;

import java.util.Date;
import java.util.List;

import logicole.common.general.annotations.LcJsonFormatDate;

public class RoomAuditDataBulkUpdate {
    
	public List<String> roomIds ;
	public String lastAuditBy;
    @LcJsonFormatDate
	public Date lastAuditDate;
}
