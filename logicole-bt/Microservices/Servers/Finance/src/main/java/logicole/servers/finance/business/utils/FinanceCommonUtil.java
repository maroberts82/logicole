package logicole.servers.finance.business.utils;

import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.general.Configuration;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.servers.finance.business.FundingNodeManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Year;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.Scanner;

@ApplicationScoped
public class FinanceCommonUtil {
    @Inject
    ConfigurationDao configurationDao;
    @Inject
    FundingNodeManager fundingNodeManager;

    public String getCurrentFiscalYear() {
        Year fy = getCurrentFiscalYearAsYear();
        return fy.toString();
    }

    public String getPreviousFiscalYear() {
        Year fy = getCurrentFiscalYearAsYear();
        fy = fy.minusYears(1l);
        return fy.toString();
    }

    Year getCurrentFiscalYearAsYear() {
        Year fy;
        LocalDate today = LocalDate.now();
        int year = getDateConfig("overrideCurrentYear", today.getYear());
        int month = getDateConfig("overrideCurrentMonth", today.getMonthValue());
        int day = getDateConfig("overrideCurrentDay", today.getDayOfMonth());
        today = LocalDate.of(year, month, day);
        LocalDate beginFY = LocalDate.of(today.getYear(), 10, 1);
        if (today.isBefore(beginFY)) {
            fy = Year.of(today.getYear());
        } else {
            fy = Year.of(today.getYear() + 1);
        }
        return fy;
    }

    int getDateConfig(String name, int defaultVal) {
        Configuration configuration = configurationDao.getConfigurationByName(name);
        int retVal;
        if (configuration == null) {
            retVal = defaultVal;
        } else {
            String configurationValue = configuration.value;
            if (isInteger(configurationValue.trim(), 10)) {
                retVal = Integer.parseInt(configurationValue);
            } else
                retVal = defaultVal;
        }
        return retVal;
    }

    public boolean isInteger(String s, int radix) {
        if (s == null) {
            return false;
        }
        Scanner sc = new Scanner(s.trim());
        if(!sc.hasNextInt(radix)) return false;
        sc.nextInt(radix);
        return !sc.hasNext();
    }

    public String getEndFiscalYear(int newStart, Integer duration) {
        String retval = null;
        if (duration > 0) {
            int endfy = newStart - 1 + duration;
            retval = Integer.toString(endfy);
        }
        return retval;
    }

    public Date getExpiredDate(String endFiscalYear, FinancialSystem financialSystem) {
        Date expireDate = null;
        if (endFiscalYear != null) {
            int endFyYear = Integer.parseInt(endFiscalYear);
            int endFyMonth = financialSystem.endFiscalYearMonth - 1;
            int endFyDay = financialSystem.endFiscalYearDay;

            Calendar cal = Calendar.getInstance();
            cal.set(endFyYear, endFyMonth, endFyDay, 0, 0, 0);
            expireDate = cal.getTime();
        }
        return expireDate;
    }

    public Date getClosedDate(String endFiscalYear, FinancialSystem financialSystem) {
        Date closedDate = null;
        if (endFiscalYear != null) {
            int endFyYear = Integer.parseInt(endFiscalYear);
            int endFyMonth = financialSystem.endFiscalYearMonth - 1;
            int endFyDay = financialSystem.endFiscalYearDay;
            int yearsToClose = financialSystem.yearsDurationUntilClose;

            Calendar cal = Calendar.getInstance();
            cal.set(endFyYear + yearsToClose, endFyMonth, endFyDay, 0, 0, 0);
            closedDate = cal.getTime();
        }
        return closedDate;
    }

    public Date getBeginDate(String startFiscalYear, FinancialSystem financialSystem) {
        int startFyYear = Integer.parseInt(startFiscalYear);
        int startFyMonth = financialSystem.startFiscalYearMonth;
        int startFyDay = financialSystem.startFiscalYearDay;

        LocalTime midnight = LocalTime.MIDNIGHT;
        LocalDate fyDate = LocalDate.of(startFyYear - 1, startFyMonth, startFyDay);
        LocalDateTime fyDateTime = LocalDateTime.of(fyDate, midnight);
        return Date.from(fyDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public Date getEndDate(String startFiscalYear, FinancialSystem financialSystem, int duration) {
        if (duration == 0) {
            return null;
        }

        int endFyYear = Integer.parseInt(startFiscalYear) + duration - 1;
        int endFyMonth = financialSystem.endFiscalYearMonth;
        int endFyDay = financialSystem.endFiscalYearDay;

        LocalTime midnight = LocalTime.MIDNIGHT;
        LocalDate fyDate = LocalDate.of(endFyYear, endFyMonth, endFyDay);
        LocalDateTime fyDateTime = LocalDateTime.of(fyDate, midnight);
        return Date.from(fyDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public FundingNodeConfig getFundingNodeConfig(FundingSource fundingSource) {
        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(
                fundingSource.financialSystemRef.id, fundingSource.type, fundingSource.subType);
        if (config == null) {
            throw new FatalProcessingException(String.format("Config not found for Funding source type: %s, subType: %s",
                    fundingSource.type, fundingSource.subType));
        }
        return config;
    }

}
