package logicole.common.datamodels.space;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssociatedRecordsWithRoom <T extends Object>{
	public String roomId;
	public List<T> associatedRecords;
}
