package logicole.servers.communications.business.X12;

import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ETimeFormat;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;

import javax.inject.Inject;
import java.util.Date;
import java.util.Objects;

@ApplicationScoped
public class X12DateProcessor extends BaseManager {
    @Inject
    private DateUtil dateUtil;

    public String getTwoDigitX12DateValue() {
        Date currentDate = dateUtil.getCurrentUTCDate();
        return EDateFormat.X12_2DIGIT.format(currentDate);
    }

    public String getSixDigitX12DateValue() {
        Date currentDate = dateUtil.getCurrentUTCDate();
        return EDateFormat.X12_6DIGIT.format(currentDate);
    }

    public String getEightDigitX12DateValue() {
        Date currentDate = dateUtil.getCurrentUTCDate();
        return getEightDigitX12DateValue(currentDate);
    }

    public String getEightDigitX12DateValue(Date date) {
        String eightDigitDateValue = "";

        if (Objects.nonNull(date)) {
            eightDigitDateValue = EDateFormat.X12_8DIGIT.format(date);
        }

        return eightDigitDateValue;
    }

    public String getFourDigitX12TimeFormat() {
        return ETimeFormat.X12_4DIGIT.format(dateUtil.getCurrentUTCTimestamp());
    }
}
