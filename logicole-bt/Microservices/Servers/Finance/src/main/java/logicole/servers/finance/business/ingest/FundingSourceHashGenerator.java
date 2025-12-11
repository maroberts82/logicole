package logicole.servers.finance.business.ingest;

import logicole.common.datamodels.finance.ERefDataCollectionNames;
import logicole.common.datamodels.finance.FundingSourceFieldConfig;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceFieldName;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.finance.business.FinanceReferenceDataManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Objects;
import java.util.Optional;

@ApplicationScoped
public class FundingSourceHashGenerator  {

    @Inject
    FinanceReferenceDataManager financeReferenceDataManager;

    public int generateWBS(FundingSource fundingSource) {
        UniqueHash hash = new UniqueHash();
        hash.fundedProgram = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.FUNDED_PROGRAM);
        hash.projectIdentifier = fundingSource.sloa.projectIdentifier;
        hash.fund = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.FUND_ID);
        hash.functionalArea = fundingSource.sloa.functionalArea;
        hash.startFiscalYear = fundingSource.startFiscalYear;
        return hash.hashCode();
    }

    public Integer generateManual(FundingSource fundingSource) {
        int retVal = 0;
        if (!StringUtil.isEmptyOrNull(fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.FUNDED_PROGRAM))) {
            throw new ApplicationException("Manually creating a funded program is disabled");
        }
        UniqueHashManual hash = new UniqueHashManual();
        hash.mainAccountCode = fundingSource.sloa.mainAccountCode;
        hash.mainAccountTypeCode = fundingSource.sloa.mainAccountType;
        if (isFieldRequired("functionalArea", fundingSource.financialSystemRef.id)) {
            String functionalArea = fundingSource.sloa.functionalArea;
            if (functionalArea == null || functionalArea.trim().length() < 6) {
                throw new ApplicationException("Functional area code must be at least six characters long");
            } else {
                hash.functionalAreaOneToSix = functionalArea.substring(0, 6);
            }
        }
        if (isFieldRequired("accountingClassificationCode", fundingSource.financialSystemRef.id)) {
            hash.accountingClassificationCode = fundingSource.getFinancialSystemField("accountingClassificationCode");
        }
        if (isFieldRequired("costCenter", fundingSource.financialSystemRef.id)) {
            hash.costCenter = fundingSource.getFinancialSystemField("costCenter");
        }
        if (isFieldRequired("fundIdentifier", fundingSource.financialSystemRef.id)) {
            hash.fundIdentification = fundingSource.fundIdentification;
        }
        hash.startFiscalYear = fundingSource.startFiscalYear;
        hash.owningOrgId = fundingSource.owningOrg.id;
        retVal = hash.hashCode();

        return retVal;
    }

    boolean isFieldRequired(String fieldName, String financialSystemId) {
        FinancialSystem financialSystem = (FinancialSystem) financeReferenceDataManager.getReferenceDataItemById(financialSystemId, ERefDataCollectionNames.FINANCIAL_SYSTEM.displayText);
        Optional<FundingSourceFieldConfig> optional = financialSystem.fields.stream().filter(field -> field.name.equals(fieldName)).findFirst();
        boolean isRequired = false;
        if (optional.isPresent()) {
            FundingSourceFieldConfig fieldConfig = optional.get();
            isRequired = fieldConfig.isRequired;
        }
        return isRequired;
    }


    public int generateHash(FundingSource fundingSource) {
        Hash hash = new Hash();
        hash.wbsElement = fundingSource.sloa.projectIdentifier;
        hash.shortDescription = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.PROJECT_DESCRIPTION);
        hash.fundsCenter = fundingSource.sloa.fundingCenter;
        hash.responsibleCostCenter = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.RESPONSIBLE_COST_CENTER);
        hash.requestingCostCenterNonOUID = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.COST_CENTER_NON_OUID);
        hash.requestingCostCenter = fundingSource.sloa.costCenter;
        hash.bpn = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.BUSINESS_PARTNER_NUMBER);
        hash.reqCostCenterDescription = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.COST_CENTER_DESCRIPTION);
        hash.reqCostCenterCountry  = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.COST_CENTER_COUNTRY);
        hash.reqCostCenterName3 = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.COST_CENTER_NAME3);
        hash.reqCostCenterName4 = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.COST_CENTER_NAME4);
        hash.reqCostCenterPostalCode = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.COST_CENTER_POSTAL_CODE);
        return hash.hashCode();
    }

    class UniqueHash {
        public String fundedProgram;
        public String projectIdentifier;
        public String fund;
        public String functionalArea;
        public String startFiscalYear;

        @Override
        public int hashCode() {
            return Objects.hash(fundedProgram, projectIdentifier, fund, functionalArea, startFiscalYear);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            UniqueHash hash = (UniqueHash) o;
            return Objects.equals(fundedProgram, hash.fundedProgram) &&
                    Objects.equals(projectIdentifier, hash.projectIdentifier) &&
                    Objects.equals(fund, hash.fund) &&
                    Objects.equals(functionalArea, hash.functionalArea) &&
                    Objects.equals(startFiscalYear, hash.startFiscalYear);
        }
    }

    class UniqueHashManual {
        public String mainAccountCode;
        public String mainAccountTypeCode;
        public String functionalAreaOneToSix;
        public String startFiscalYear;
        public String accountingClassificationCode;
        public String fundIdentification;
        public String costCenter;
        public String owningOrgId;

        @Override
        public int hashCode() {
            return Objects.hash(mainAccountCode, mainAccountTypeCode, functionalAreaOneToSix, startFiscalYear, accountingClassificationCode, fundIdentification, costCenter, owningOrgId);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            UniqueHashManual hash = (UniqueHashManual) o;
            return Objects.equals(mainAccountCode, hash.mainAccountCode) &&
                    Objects.equals(mainAccountTypeCode, hash.mainAccountTypeCode) &&
                    Objects.equals(functionalAreaOneToSix, hash.functionalAreaOneToSix) &&
                    Objects.equals(accountingClassificationCode, hash.accountingClassificationCode) &&
                    Objects.equals(functionalAreaOneToSix, hash.functionalAreaOneToSix) &&
                    Objects.equals(fundIdentification, hash.fundIdentification) &&
                    Objects.equals(costCenter, hash.costCenter) &&
                    Objects.equals(startFiscalYear, hash.startFiscalYear) &&
                    Objects.equals(owningOrgId, hash.owningOrgId);
        }
    }

    class Hash {
        public String wbsElement;
        public String shortDescription;
        public String fundsCenter;
        public String responsibleCostCenter;

        public String requestingCostCenterNonOUID;
        public String requestingCostCenter;
        public String bpn;

        public String reqCostCenterDescription;
        public String reqCostCenterCountry;
        public String reqCostCenterName3;
        public String reqCostCenterName4;
        public String reqCostCenterPostalCode;

        @Override
        public int hashCode() {
            return Objects.hash(wbsElement, shortDescription, fundsCenter, responsibleCostCenter,
                    requestingCostCenterNonOUID, requestingCostCenter, bpn, reqCostCenterDescription,
                    reqCostCenterCountry, reqCostCenterName3, reqCostCenterName4, reqCostCenterPostalCode);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Hash)) return false;
            Hash hash = (Hash) o;
            return Objects.equals(wbsElement, hash.wbsElement)
                    && Objects.equals(shortDescription, hash.shortDescription)
                    && Objects.equals(fundsCenter, hash.fundsCenter)
                    && Objects.equals(responsibleCostCenter, hash.responsibleCostCenter)
                    && Objects.equals(requestingCostCenterNonOUID, hash.requestingCostCenterNonOUID)
                    && Objects.equals(requestingCostCenter, hash.requestingCostCenter)
                    && Objects.equals(bpn, hash.bpn)
                    && Objects.equals(reqCostCenterDescription, hash.reqCostCenterDescription)
                    && Objects.equals(reqCostCenterCountry, hash.reqCostCenterCountry)
                    && Objects.equals(reqCostCenterName3, hash.reqCostCenterName3)
                    && Objects.equals(reqCostCenterName4, hash.reqCostCenterName4)
                    && Objects.equals(reqCostCenterPostalCode, hash.reqCostCenterPostalCode);
        }
    }
}
