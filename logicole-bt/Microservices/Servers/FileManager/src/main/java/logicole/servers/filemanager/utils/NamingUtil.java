package logicole.servers.filemanager.utils;

import logicole.common.datamodels.filemanager.FileSequence;
import logicole.servers.filemanager.dao.FileSequenceDao;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class NamingUtil {

    private static final int POSITIONS = 3;

    @Inject
    private FileSequenceDao fileSequenceDao;

    public String[] generateUniqueFilePath() {

        FileSequence fileSequence = fileSequenceDao.getNextSequence();
        Integer value;
        if (fileSequence.sequence == null) {
            value = 0;
        } else {
            value = fileSequence.sequence;
        }

        String padded = StringUtils.leftPad(Long.toString(value),12,'0');

        List<String> list = new ArrayList<>();

        for (int i = 0; i < padded.length(); i+=POSITIONS) {
            list.add(padded.substring(i, i + POSITIONS));
        }

        String[] retVal = new String[2];

        int listSize = list.size();
        List<String> pathList = list.subList(0, listSize -1);
        String fileName = list.get(listSize -1);
        retVal[0] = String.join(File.separator, pathList);
        retVal[1] = fileName;

        return retVal;
    }

}