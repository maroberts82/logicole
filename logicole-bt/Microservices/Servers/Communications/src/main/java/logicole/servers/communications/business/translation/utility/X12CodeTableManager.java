package logicole.servers.communications.business.translation.utility;

import logicole.common.datamodels.communications.x12.X12CodeValueRecord;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.X12CodeValueCommunicationsDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Arrays;
import java.util.Objects;

@ApplicationScoped
public class X12CodeTableManager extends BaseManager {
    @Inject
    private X12CodeValueCommunicationsDao x12CodeValueCommunicationsDao;

    public boolean isCodeLengthValid(String code, int minLength, int maxLength) {
        boolean codeLengthIsValid = false;
        if (!StringUtil.isBlankOrNull(code) && (code.length() >= minLength && code.length() <= maxLength)) {
            codeLengthIsValid = true;
        }
        return codeLengthIsValid;
    }

    // This is the mongo version
    public boolean isCodeValid(String fieldName, String code, int minLength, int maxLength) {
        boolean codeIsValid = false;

        if (isCodeLengthValid(code, minLength, maxLength)) {
            X12CodeValueRecord codeValueRecord = x12CodeValueCommunicationsDao.getX12CodeValueByFieldNameAndCode(fieldName, code);
            codeIsValid = (Objects.nonNull(codeValueRecord) && codeValueRecord.code.equalsIgnoreCase(code));
        }

        return codeIsValid;
    }

    // This is the new array table version
    public boolean isCodeValid(String code, int minLength, int maxLength, String[] codeTable) {
        boolean codeIsValid = false;

        if (isCodeLengthValid(code, minLength, maxLength)) {
            codeIsValid = Arrays.stream(codeTable).anyMatch(c -> code.equalsIgnoreCase(c));
        }

        return codeIsValid;
    }
}