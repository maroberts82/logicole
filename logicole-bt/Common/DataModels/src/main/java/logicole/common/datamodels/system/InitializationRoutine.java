package logicole.common.datamodels.system;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonCreator;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InitializationRoutine extends PersistedEntity implements IReferencedData {
    public String identifier;
    public String name;
    public String description;

    @BsonIgnore
    @JsonIgnore
    public Function<InitializationRoutineRef, InitializationRoutineResult> function = null;

    public InitializationRoutineResult.EStatus currentStatus;
    public List<InitializationRoutine.Run> runHistory = new ArrayList<>();

    @BsonCreator
    public InitializationRoutine(){
    }

    public InitializationRoutine(String identifier, String name, String description, Function<InitializationRoutineRef, InitializationRoutineResult> function) {
        this.identifier = identifier;
        this.name = name;
        this.description = description;
        this.function = function;
    }

    @Override
    @JsonIgnore
    @BsonIgnore
    public InitializationRoutineRef getRef() {
        InitializationRoutineRef ref = new InitializationRoutineRef();
        ref.id = getId();
        ref.name = name;
        ref.currentStatus = currentStatus;
        ref.identifier = identifier;
        ref.description = description;
        return ref;
    }

    public static class Run{
        public Date startDate;
        public Date endDate;
        public InitializationRoutineResult result;

        public Run(){
            startDate = new Date();
            result = new InitializationRoutineResult();
        }
    }
}
