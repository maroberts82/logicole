package logicole.common.datamodels.slep;

import org.bson.codecs.pojo.annotations.BsonProperty;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AppUserProfileRef {
    @BsonProperty("id")
    @JsonProperty("appUserProfileRefId")
    public String id;
}
