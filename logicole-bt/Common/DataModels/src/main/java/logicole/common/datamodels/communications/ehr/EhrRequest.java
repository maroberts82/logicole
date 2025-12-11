package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.user.CurrentUserBtRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrRequest {
    public String requestId;
    public EEhrRequestType requestType;
    public List<String> argumentList = new ArrayList<>();
    public CurrentUserBtRef currentUserBtRef;

    @JsonIgnore
    @BsonIgnore
    public String getCurrentUserPkiDn(){
        if (currentUserBtRef != null){
            return currentUserBtRef.pkiDn;
        }else{
            return "None";
        }
    }
}
