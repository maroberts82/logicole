package logicole.servers.communications.business.translation.datamodel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

// REVIEW NOTE: THIS IS ONLY USED FOR TESTING PURPOSES AND WILL BE REMOVED ONCE ALL
// TRANSLATOR WORK IS COMPLETED.
public abstract class UdfRecordSerializer {

    public String serializeToJson() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
        
        String json;
        try {
            json = mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            json = "ERROR Serializing " + this.getClass().getName() + " Record: " + e.getMessage();
		}
        return json;
    }

}