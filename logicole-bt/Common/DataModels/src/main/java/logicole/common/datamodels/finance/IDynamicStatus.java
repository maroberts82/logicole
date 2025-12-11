package logicole.common.datamodels.finance;

import logicole.common.general.exception.ApplicationException;

import java.util.Date;

public interface IDynamicStatus {
    Date getClosedDate();
    Date getExpiredDate();
    Date getRetiredDate();
    void setStatus(EFundingStatus status);

    default void setStatus() {
        Date currentDate = new Date();
        if (getClosedDate() != null && currentDate.after(getClosedDate())) {
            setStatus(EFundingStatus.CLOSED);
        } else if (getExpiredDate() != null && currentDate.after(getExpiredDate())) {
            setStatus(EFundingStatus.EXPIRED);
        } else if (getRetiredDate() != null) {
            setStatus(EFundingStatus.RETIRED);
        } else {
            setStatus(EFundingStatus.ACTIVE);
        }
    }
    default void validateActiveStatus() {
        if (!isActiveStatus()){
            throw new ApplicationException("Edits only allowed when ACTIVE.");
        }
    }

    default boolean isActiveStatus() {
        Date now = new Date();
        Date closed = getClosedDate();
        Date expired = getExpiredDate();
        Date retired = getRetiredDate();
        return (closed == null && expired == null && retired == null)
                ||
                ((closed != null && closed.after(now))
                || (expired != null && expired.after(now))
                || retired != null);
    }
}
