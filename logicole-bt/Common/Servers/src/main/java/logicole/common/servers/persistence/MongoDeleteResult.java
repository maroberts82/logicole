package logicole.common.servers.persistence;

import com.mongodb.client.result.DeleteResult;

public class MongoDeleteResult extends DeleteResult {

    private long deletedCount = 0;

    public MongoDeleteResult() {
        super();
    }

    @Override
    public boolean wasAcknowledged() {
        return false;
    }

    @Override
    public long getDeletedCount() {
        return this.deletedCount;
    }

    @Override
    public String toString() {
        return super.toString();
    }

    public void setDeletedCount(long deletedCount) {
        this.deletedCount = deletedCount;
    }

}