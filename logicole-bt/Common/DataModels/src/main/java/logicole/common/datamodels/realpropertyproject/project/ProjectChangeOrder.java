package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
    public class ProjectChangeOrder {
        @BsonProperty
        public String id;
        public String changeOrderNumber;
        public String changeOrderDescription;
        // TODO nesting here down to changeOrderFundingList.fundingInfo.expenseFundingNodeRef.fundingSourceRefs etc should be simplified
        // ProjectChangeOrder could be in a separate collection with a ref to the project. Additional nesting below here could be broken into separate collections as needed
        public List<ProjectChangeOrderFunding> changeOrderFundingList;
    }
