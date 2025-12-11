package logicole.servers.filemanager.business;

import logicole.common.datamodels.filemanager.FileManagerConfigQueryOptions;
import logicole.common.general.exception.NotFoundException;
import logicole.common.servers.business.BaseConfigurationManager;
import logicole.servers.filemanager.dao.ConfigurationDao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


class FileConfigurationManager extends BaseConfigurationManager {

    FileConfigurationManager(ConfigurationDao dao) {
        super(dao);
    }

    public Integer getMaxPostSize() {
        String rawValue = getValue(FileManagerConfigQueryOptions.MAX_POST_SIZE_IN_BYTES, "104857600");
        return new Integer(rawValue);
    }

    public List<String> getForbiddenFileExtensions() {
        ArrayList<String> forbiddenValues;
        String t = getValue(FileManagerConfigQueryOptions.FORBIDDEN_EXTENSIONS);
        if (t != null) {
            String[] values = t.split(",");
            forbiddenValues = new ArrayList<>(Arrays.asList(values));
        }  else {
            throw new NotFoundException(FileManagerConfigQueryOptions.FORBIDDEN_EXTENSIONS);
        }
        return forbiddenValues;
    }


    public String getFileRepoManagedPath() {
        return getValue(FileManagerConfigQueryOptions.FILE_REPO_MANAGED_PATH);
    }

    public String getFileRepoUnmanagedPath() {
        return getValue(FileManagerConfigQueryOptions.FILE_REPO_UNMANAGED_PATH);
    }

    public String getFileRepoSharedPath() {
        return getValue(FileManagerConfigQueryOptions.FILE_REPO_SHARED_PATH);
    }
}
