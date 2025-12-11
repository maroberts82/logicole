package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingReviewMapping extends PersistedEntity{
	public String assetReviewDescription;
	public String title;

}
