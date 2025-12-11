package logicole.servers.filemanager.dao;

import logicole.common.datamodels.filemanager.FileSequence;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FileSequenceDao extends BaseFileManagerDao<FileSequence> {
    private static final String COLLECTION_NAME = "FileSequence";
    public FileSequenceDao() {
        super(FileSequence.class, COLLECTION_NAME);
    }

    public List<FileSequence> getFileManagerData() {
        return super.findAll();
    }

    public List<FileSequence> findByHash(Integer hash) {
        Query<FileSequence> query = getQuery();
        query.field("fileHash").equal(hash);

        return query.asList();
    }

    public FileSequence getNextSequence() {

        List<FileSequence> list = findAll();
        FileSequence seq = list.get(0);

        UpdateOperations<FileSequence> ops = getDatabaseOperation();
        ops.inc("sequence");
        FileSequence fsdo = findOneAndUpdate(seq.getId(), ops);
        if (fsdo == null) {
            fsdo = new FileSequence();
            this.insert(fsdo);
        }
        return fsdo;
    }
}