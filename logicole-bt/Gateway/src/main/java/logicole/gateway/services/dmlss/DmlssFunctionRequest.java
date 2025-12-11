package logicole.gateway.services.dmlss;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class DmlssFunctionRequest {
    public final EDmlssFunctionDefinition dmlssFunctionDefinition;
    public final RecurringFunction recurringFunction;

    public DmlssFunction.Transaction transaction;

    @JsonIgnore
    @BsonIgnore
    public List<CompletableFuture<DmlssServerFunctionRequest>> futures = new ArrayList<>();

    DmlssFunctionRequest(EDmlssFunctionDefinition dmlssFunctionDefinition, RecurringFunction recurringFunction) {
        this.dmlssFunctionDefinition = dmlssFunctionDefinition;
        this.recurringFunction = recurringFunction;
    }
}
