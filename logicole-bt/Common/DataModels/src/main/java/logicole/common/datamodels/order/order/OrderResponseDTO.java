package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.response.CommunicationResponse;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderResponseDTO {
    public OrderDTO order;
    public List<String> fundingExceptions = new ArrayList<>();
    public List<String> exceptions = new ArrayList<>();
    public CommunicationResponse communicationResponse;
}
