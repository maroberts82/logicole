package logicole.servers.system.datamodel;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.util.string.StringUtil;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.List;

public class DeploymentHistory extends PersistedEntity implements Comparable<DeploymentHistory> {
    public String releaseTag;
    public String name;
    public String deploymentType;
    public String component;
    public String dataChangeId;
    public List<Issues> issues;

    @BsonIgnore
    @JsonIgnore
    public int majorVersion;

    @BsonIgnore
    @JsonIgnore
    public int minorVersion;

    @BsonIgnore
    @JsonIgnore
    public int fixVersion;

    public void setNumericNameValues() {
        if (StringUtil.stringContainsNumericChars(this.name)) {
            String[] versionInfo = this.name.split("\\.");
            if (versionInfo.length > 2) {
                this.majorVersion = Integer.parseInt(versionInfo[0]);
                this.minorVersion = Integer.parseInt(versionInfo[1]);
                this.fixVersion  = Integer.parseInt(versionInfo[2]);
            }
        }
    }


    @Override
    public int compareTo(DeploymentHistory o) {
        int compared = 0;
        if (this.majorVersion > o.majorVersion) {
            compared = 1;
        } else if (this.majorVersion < o.majorVersion) {
            compared = -1;
        } else if (this.minorVersion > o.minorVersion) {
            compared = 1;
        } else if (this.minorVersion < o.minorVersion) {
            compared = -1;
        } else if (this.fixVersion > o.fixVersion) {
            compared = 1;
        } else if (this.fixVersion < o.fixVersion) {
            compared = -1;
        }
        return compared;
    }
}
