package logicole.common.datamodels.slep;

import java.util.Date;

import org.bson.codecs.pojo.annotations.BsonIgnore;
import org.bson.codecs.pojo.annotations.BsonProperty;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

public class InventoryLotNumber implements Comparable<InventoryLotNumber>{
    @JsonIgnore
    @BsonProperty("id")
        public String id;  // lot number document id
        public String nsn;
        public String lotNum;
        public Integer ohQuantity;
        public String comment;
        public Date updatedDate;
        public String updatedBy;

        @JsonInclude(value=JsonInclude.Include.NON_EMPTY)
        @BsonIgnore
        public SlepLotNumber lotNumberInfo;

        @JsonInclude(value=JsonInclude.Include.NON_EMPTY)
        @BsonIgnore
        public String unitOfIssueCode;
        @JsonInclude(value=JsonInclude.Include.NON_EMPTY)
        @BsonIgnore
        public Integer unitOfIssueQty;

        public InventoryLotNumber() { }

        public InventoryLotNumber(String id, String nsn, String lotNum, Integer ohQuantity, String comment, String updatedBy, Date updatedDate) {
                this.id = id;
                this.nsn = nsn;
                this.lotNum = lotNum;

                this.ohQuantity = ohQuantity;
                this.comment = comment;

                this.updatedBy = updatedBy;
                this.updatedDate = updatedDate;
        }

		
		@Override
		public int compareTo(InventoryLotNumber o) {
			if ( this.lotNumberInfo == null || o.lotNumberInfo == null )
				return 0;
			
			return this.lotNumberInfo.compareTo(o.lotNumberInfo);
		}
}