package logicole.common.servers.persistence;

import com.mongodb.client.result.UpdateResult;
import org.bson.BsonValue;

public class MongoUpdateResult extends UpdateResult {

    private long modifiedCount = 0;
    private long matchedCount = 0;

    @Override
    public boolean wasAcknowledged() {
        return false;
    }

    @Override
    public long getMatchedCount() {
        return this.matchedCount;
    }

    @Override
    public boolean isModifiedCountAvailable() {
        return true;
    }

    @Override
    public long getModifiedCount() {
        return this.modifiedCount;
    }

    @Override
    public BsonValue getUpsertedId() {
        return null;
    }

    public void setModifiedCount(long modifiedCount) {
        this.modifiedCount = modifiedCount;
    }

    public void setMatchedCount(long matchedCount) {
        this.matchedCount = matchedCount;
    }

}
