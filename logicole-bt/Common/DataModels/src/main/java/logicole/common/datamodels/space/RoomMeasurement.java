package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class RoomMeasurement {
	public Double size;
	public EMeasurementUnit sizeUnit;

	public Double perimeter;
	public EMeasurementUnit perimeterUnit;

	public Double ceilingHeight;
	public EMeasurementUnit ceilingHeightUnit;

	public Double length;
	public EMeasurementUnit lengthUnit;

	public Double width;
	public EMeasurementUnit widthUnit;

	public Double exteriorGrossArea;
	public EMeasurementUnit exteriorGrossAreaUnit;

	public Double usableHeight;
	public EMeasurementUnit usableHeightUnit;

	public Double interiorGrossArea;
	public EMeasurementUnit interiorGrossAreaUnit;

	public Double netArea;
	public EMeasurementUnit netAreaUnit;
}
