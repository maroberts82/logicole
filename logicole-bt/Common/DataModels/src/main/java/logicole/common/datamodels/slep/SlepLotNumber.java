package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.*;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.constants.DateAndTime;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.*;
import java.util.stream.Collectors;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(value = {"currentProjectId", "previousProjectId", "searchLotNum", "searchNdc", "updatedBy", "lotStatusHistory"})
public class SlepLotNumber extends PersistedEntity implements Comparable<SlepLotNumber> {

	public String lotNum;
	public String ndc;
	@JsonProperty("manufacturer")
	public String manufacturerName;
	public String comment;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_PATTERN_MDY)
	@JsonProperty("origExpDate")
	public Date originalExpDate;
	@JsonProperty("expDate")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_PATTERN_MDY)
	public Date currentExpDate;
	@JsonProperty("createdDate")
	public Date addedDate;
	@JsonProperty("createdBy")
	public String addedByUserName;
	public String addedDodaacId;
	public Date approvedDate;
	@JsonProperty("approvedBy")
	public String approvedByUserName;

	@BsonIgnore
	private String recentProjectId;
	public String currentProjectId;
	public String previousProjectId;

	@BsonIgnore
	public List<String> action = null;
	
	public String searchLotNum;
	public String searchNdc;
	public Date updatedDate;
	public String updatedBy;
	
	@JsonUnwrapped
	public SlepCatalogRef slepCatalogRef;
	@JsonUnwrapped
	public LotStatus lotStatusRef;
	public List<LotStatusHistory> lotStatusHistory;
	
	//TODO: are these annotations necessary?
	@BsonIgnore
	@JsonIgnore
	public static SlepLotNumber getSlepLotNumber(SlepLotNumber another) {
        SlepLotNumber lot = new SlepLotNumber();
        return getSlepLotNumber(lot, another);
	}
	
	@BsonIgnore
	@JsonIgnore
	public static SlepLotNumber getSlepLotNumber( SlepLotNumber lot, SlepLotNumber another) {
        lot.setId(another.getId());
        
        lot.lotNum = another.lotNum;
        lot.searchLotNum = another.searchLotNum;
        lot.manufacturerName = another.manufacturerName;
        lot.ndc = another.ndc;
        lot.searchNdc = another.searchNdc;
        lot.addedByUserName = another.addedByUserName;
        lot.addedDodaacId = another.addedDodaacId;
        lot.approvedByUserName = another.approvedByUserName;
        lot.comment = another.comment;
        lot.currentProjectId = another.currentProjectId;
        lot.previousProjectId = another.previousProjectId;
        lot.updatedBy = another.updatedBy;
        
        lot.originalExpDate = DateUtil.copyDate(another.originalExpDate);
        lot.currentExpDate = DateUtil.copyDate(another.currentExpDate);
        lot.addedDate = DateUtil.copyDate(another.addedDate);
        lot.approvedDate = DateUtil.copyDate(another.approvedDate);
        lot.updatedDate = DateUtil.copyDate(another.updatedDate);
        
        lot.slepCatalogRef = SlepCatalogRef.getCatalogRefDO(another.slepCatalogRef);
        lot.lotStatusRef = LotStatus.getLotStatus(another.lotStatusRef);
        
        if (another.lotStatusHistory!=null) {
            lot.lotStatusHistory = another.lotStatusHistory.stream()
                    .map(LotStatusHistory::getLotStatusHistoryDO)
                    .collect( Collectors.toList() );
        }
        
        return lot;
    }
    
    public void updateLotStatus(Integer lotStatusCd, String lotStatusTx) {
        updateLotStatus( lotStatusCd, lotStatusTx, new Date() );
    }
    
    public void updateLotStatus(Integer lotStatusCd, String lotStatusTx, Date statusDate) {
        LotStatus status = new LotStatus(lotStatusCd, lotStatusTx);
        updateLotStatus(status, statusDate);
    }
    
    public void updateLotStatus(LotStatus newLotStatus, Date statusDate) {
        this.lotStatusRef = newLotStatus;
        
        LotStatusHistory history = new LotStatusHistory(newLotStatus, statusDate);
        
        if (lotStatusHistory==null) {
            lotStatusHistory = new ArrayList<>(1);
        }
        
        lotStatusHistory.add(history);
    }
    
    public String getRecentProjectId() {
        
        /*
         * Object is deserialized twice, without this check
         * the value will always be null upon the second round
         */
        if ( !StringUtil.isEmptyOrNull(recentProjectId) ) {
            return recentProjectId;
        }
        
        if ( currentProjectId != null && !currentProjectId.isEmpty()) {
            recentProjectId = currentProjectId;
        } else {
            recentProjectId = previousProjectId;
        }
        
        return recentProjectId;
    }

	

	@Override
	public int compareTo(SlepLotNumber o) {
		int nsnCompare = this.slepCatalogRef.nsn
				.compareToIgnoreCase(
						 o.slepCatalogRef.nsn );
		
		if (nsnCompare!=0) {
			return nsnCompare;
		}
		
		return  this.lotNum
				.compareToIgnoreCase(
						 o.lotNum );
	}
}
