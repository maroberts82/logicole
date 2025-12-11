package logicole.gateway.services.finance;

import logicole.apis.finance.IFinanceProcessingMicroserviceApi;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.output.Obligations;
import logicole.common.datamodels.finance.response.CommonFinanceResponse;
import logicole.common.datamodels.finance.response.ResponseGroup;
import logicole.common.datamodels.finance.response.ResponseItem;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.organization.OrganizationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@ApplicationScoped
public class FinanceOutputService extends BaseGatewayService<IFinanceProcessingMicroserviceApi> {

    @Inject
    OrganizationService organizationService;

    public FinanceOutputService() {
        super("FinanceOutputService");
    }

    public List<Obligations> getObligations(CommonFinanceResponse response, FinancialSystemRef financialSystemRef) throws ParseException {
        List<Obligations> obligationsList = new ArrayList<>();
        List<String> buyerIds = new ArrayList<String>();

        for (ResponseGroup responseGroup : response.responseGroups) {
            Obligations obligations = new Obligations();
            OrganizationRef organizationRef = responseGroup.currentNodeRef;
            Organization organization = organizationService.getOrganization(organizationRef.id);
            obligationsList.add(obligations);
            obligations.batchIdentifier = "1";
            obligations.financialSystemRef = financialSystemRef;
            obligations.milServiceId = organization.milServiceId;
            obligations.supplementalAddress = organization.milServiceId;
            obligations.managedByNodeRef = organization.getRef();

            String fiscalYearString = responseGroup.fundingNodeRef.fiscalYear;
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy", Locale.ENGLISH);
            obligations.fiscalYear = formatter.parse(fiscalYearString);

            for (ResponseItem responseItem : responseGroup.responseItems) {
                if (responseItem.financeOutput.obligation != null) {
                    obligations.obligations.add(responseItem.financeOutput.obligation);
                    if (!buyerIds.contains(responseItem.financeOutput.obligation.buyerRef.currentNodeRef.id)) {
                        buyerIds.add(responseItem.financeOutput.obligation.buyerRef.currentNodeRef.id);
                    }
                }
            }
            obligations.includedBuyerIds = String.join(",", buyerIds);
        }
        return obligationsList;
    }
//
//    public Expenses getExpenses(CommonFinanceResponse response, FinancialSystemRef financialSystemRef) {
//        Expenses expenses = new Expenses();
//
//        for (ResponseGroup responseGroup : response.responseGroups){
//            for (ResponseItem responseItem: responseGroup.responseItems) {
//                if (responseItem.financeOutput.expense != null) {
//                    expenses.expenses.add(responseItem.financeOutput.expense);
//                }
//            }
//        }
//        return expenses;
//    }
}

