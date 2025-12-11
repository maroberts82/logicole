package logicole.servers.finance.business;

import logicole.common.datamodels.finance.EFundingSourceContinuationStatus;
import logicole.common.datamodels.finance.FundingSourceContinuation;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.RequestData;
import logicole.servers.finance.dao.FundingSourceContinuationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class FundingSourceContinuationManager extends BaseManager {
    @Inject
    private FundingSourceContinuationDao fundingSourceContinuationDao;
    @Inject
    private RequestData requestData;

    public FundingSourceContinuation createFundingSourceContinuation(
            String type,
            FundingSourceContinuation fsc) {
        FundingSourceContinuation activeFundingSourceContinuation = getActiveFundingSourceContinuation();
        if (activeFundingSourceContinuation != null) {
            throw new FatalProcessingException("Create Funding Source Continuation failed.  An ACTIVE Funding Source Continuation already exists.");
        }
        FundingSourceContinuation fundingSourceContinuation = new FundingSourceContinuation();
        fundingSourceContinuation.authorizationId = fsc.authorizationId;
        fundingSourceContinuation.endDate = fsc.endDate;
        fundingSourceContinuation.status = EFundingSourceContinuationStatus.ACTIVE.toString();
        fundingSourceContinuation.type = type;
        fundingSourceContinuation.createdBy = requestData.getCurrentUserRef().fullName;
        fundingSourceContinuation.createdDate = new Date();
        return fundingSourceContinuationDao.insert(fundingSourceContinuation);
    }

    public FundingSourceContinuation extendFundingSourceContinuation(
            String type,
            String priorFundingSourceContinuationId,
            FundingSourceContinuation fundingSourceContinuation) {

        FundingSourceContinuation activeFundingSourceContinuation = getActiveFundingSourceContinuation();
        if (!activeFundingSourceContinuation.getId().equals(priorFundingSourceContinuationId)) {
            throw new FatalProcessingException("Extend Funding Source Continuation failed.  Different ACTIVE Funding Source Continuation found.");
        }
        FundingSourceContinuation FundingSourceContinuation = new FundingSourceContinuation();
        FundingSourceContinuation.authorizationId = fundingSourceContinuation.authorizationId;
        FundingSourceContinuation.endDate = fundingSourceContinuation.endDate;
        FundingSourceContinuation.status = EFundingSourceContinuationStatus.ACTIVE.toString();
        FundingSourceContinuation.type = type;
        FundingSourceContinuation.createdBy = requestData.getCurrentUserRef().fullName;
        FundingSourceContinuation.createdDate = new Date();
        FundingSourceContinuation newFundingSourceContinuation = fundingSourceContinuationDao.insert(FundingSourceContinuation);

        clearFundingSourceContinuation(activeFundingSourceContinuation);

        return newFundingSourceContinuation;
    }

    public FundingSourceContinuation clearFundingSourceContinuation(FundingSourceContinuation fsc) {
        FundingSourceContinuation fundingSourceContinuation = fundingSourceContinuationDao.findById(fsc.getId());

        if (fundingSourceContinuation == null) {
            throw new FatalProcessingException("Clear Funding Source Continuation failed.  Funding Source Continuation not found.");
        }

        fundingSourceContinuation.status = EFundingSourceContinuationStatus.INACTIVE.toString();
        return fundingSourceContinuationDao.update(fundingSourceContinuation);
    }

    public FundingSourceContinuation getActiveFundingSourceContinuation() {
        return fundingSourceContinuationDao.getActiveFundingSourceContinuation();
    }

    public List<FundingSourceContinuation> getFundingSourceContinuations() {
        List<FundingSourceContinuation> fundingSourceContinuations = fundingSourceContinuationDao.findAll();
        return fundingSourceContinuations;
    }

    public FundingSourceContinuation updateFundingSourceContinuation(FundingSourceContinuation fsr) {
        FundingSourceContinuation fundingSourceContinuation = fundingSourceContinuationDao.findById(fsr.getId());

        if (fundingSourceContinuation == null) {
            throw new FatalProcessingException(
                    "Update Funding Source Continuation failed.  Funding Source Continuation not found.");
        }
        if (fsr.endDate.equals(fundingSourceContinuation.endDate) ||
                fsr.endDate.after(fundingSourceContinuation.endDate)) {
            fundingSourceContinuation.endDate = fsr.endDate;
        } else {
            throw new FatalProcessingException(
                    "Update Funding Source Continuation failed.  New EndDate cannot be less than old EndDate.");
        }

        fundingSourceContinuation.status = fsr.status;
        return fundingSourceContinuationDao.update(fundingSourceContinuation);
    }

}