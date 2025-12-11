package logicole.common.datamodels.slep;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.general.util.DateUtil;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class LotStatusHistory extends LotStatus {

	public Date lotStatusDate;
	
	public LotStatusHistory() { }
	
	public LotStatusHistory(LotStatus status, Date lotStatusDate) {
		this(status.statusCode, status.statusDescription, lotStatusDate);
	}
	
	public LotStatusHistory(Integer statusCode, String statusDescription, Date lotStatusDate) {
		this.statusCode = statusCode;
		this.statusDescription = statusDescription;
		this.lotStatusDate = lotStatusDate;
	}
	
	public static LotStatusHistory getLotStatusHistoryDO(LotStatusHistory another) {
		if (another==null) {
			return null;
		}
		
		LotStatusHistory historyDO = new LotStatusHistory();
		
		historyDO.statusCode = another.statusCode;
		historyDO.statusDescription = another.statusDescription;
		historyDO.lotStatusDate = DateUtil.copyDate(another.lotStatusDate);
		
		return historyDO;
	}
}
