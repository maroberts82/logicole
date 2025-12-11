package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.PersistedEntity;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class SlepProjectStatus extends PersistedEntity {

        public Integer statusCode;
        public String statusDescription;
}
