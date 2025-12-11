package logicole.servers.finance.business.output;

import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.output.Commitment;
import logicole.common.datamodels.finance.output.Credit;
import logicole.common.datamodels.finance.output.Expense;
import logicole.common.datamodels.finance.output.FinanceOutput;
import logicole.common.datamodels.finance.output.NSale;
import logicole.common.datamodels.finance.output.Obligation;
import logicole.common.datamodels.finance.output.RSale;
import logicole.common.datamodels.finance.output.Surcharge;
import logicole.common.datamodels.finance.request.RequestGroup;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FinanceOutputFactory {

    public void buildObligation(RequestGroup requestGroup, FinanceItem item, FundingParentChild fpc,
                                      boolean isDebit, boolean isUpdate, FinanceOutput financeOutput) {
        Obligation ob = new Obligation();
        //TODO: lookup not needed once the ref is on the Catalog.commodityCodeRef
        //ob.commodityClassName = item.customerItemSourcing.commodityClass.commodityType;

        ob.fundingNodeRef = fpc.parent.getRef();
        ob.fundingNodeChildName = fpc.child.name;
//        ob.fundingSourceRef = requestGroup.fundingNodeRef.fundingSourceRefs.get(0);
        ob.buyerRef = requestGroup.buyerRef;
        if (item.catalog != null) {
            ob.enterpriseProductIdentifier = item.catalog.itemRef.enterpriseProductIdentifier;
            ob.packageUnit = item.catalog.sellerPackageUnit;
            if (item.catalog.sellerRef != null) {
                ob.sellerType = item.catalog.sellerRef.sellerType;
            }
        }
        ob.documentIdentifier = item.documentNumber;
        ob.isDebit = isDebit;
        ob.totalAmount = item.amount.multiply(item.quantity);
        ob.quantity = item.quantity;
        //ob.longItemDescription = item.customerItemSourcing.item.longItemDescription;

        financeOutput.obligation = ob;
    }

    public void buildCommitment(RequestGroup requestGroup, FinanceItem item, FundingParentChild fpc,
                                      boolean isDebit, boolean isUpdate, FinanceOutput financeOutput) {
        Commitment commitment = new Commitment();
        commitment.fundingNodes = fpc;
        commitment.buyerRef = requestGroup.buyerRef;
        commitment.externalCoordinationId = item.documentNumber;
//        commitment.fundingSourceRef = requestGroup.fundingNodeRef.fundingSourceRefs.get(0);
        commitment.isDebit = isDebit;
        commitment.isUpdate = isUpdate;
        commitment.catalog = item.catalog;
        commitment.orderInformationRef = requestGroup.orderInformationRef;
        commitment.quantity = item.quantity;

        financeOutput.commitment =  commitment;
    }

    public void buildCredit(RequestGroup requestGroup, FinanceItem item, boolean isDebit, boolean isUpdate, FinanceOutput financeOutput) {
        Credit credit = new Credit();
        credit.buyerRef = requestGroup.buyerRef;
        credit.externalCoordinationId = item.documentNumber;
//        credit.fundingSourceRef = requestGroup.fundingNodeRef.fundingSourceRefs.get(0);
        credit.isDebit = isDebit;
        credit.isUpdate = isUpdate;
        credit.catalog = item.catalog;
        credit.orderInformationRef = requestGroup.orderInformationRef;
        credit.quantity = item.quantity;

        financeOutput.credit = credit;
    }

    public void buildNSale(RequestGroup requestGroup, FinanceItem item, boolean isDebit, boolean isUpdate, FinanceOutput financeOutput) {
        NSale nSale = new NSale();
        nSale.buyerRef = requestGroup.buyerRef;
        nSale.externalCoordinationId = item.documentNumber;
//        nSale.fundingSourceRef = requestGroup.fundingNodeRef.fundingSourceRefs.get(0);
        nSale.isDebit = isDebit;
        nSale.isUpdate = isUpdate;
        nSale.catalog = item.catalog;
        nSale.OrderInformationRef = requestGroup.orderInformationRef;
        nSale.quantity = item.quantity;

        financeOutput.nSale = nSale;
    }

    public void buildRSale(RequestGroup requestGroup, FinanceItem item, boolean isDebit, boolean isUpdate, FinanceOutput financeOutput) {
        RSale rSale = new RSale();
        rSale.buyerRef = requestGroup.buyerRef;
        rSale.externalCoordinationId = item.documentNumber;
//        rSale.fundingSourceRef = requestGroup.fundingNodeRef.fundingSourceRefs.get(0);
        rSale.isDebit = isDebit;
        rSale.isUpdate = isUpdate;
        rSale.catalog = item.catalog;
        rSale.orderInformationRef = requestGroup.orderInformationRef;
        rSale.quantity = item.quantity;

        financeOutput.rSale = rSale;
    }

    public void buildExpense(RequestGroup requestGroup, FinanceItem item, boolean isDebit, boolean isUpdate, FinanceOutput financeOutput) {
        Expense expense = new Expense();
        expense.buyerRef = requestGroup.buyerRef;
        expense.externalCoordinationId = item.documentNumber;
//        expense.fundingSourceRef = requestGroup.fundingNodeRef.fundingSourceRefs.get(0);
        expense.isDebit = isDebit;
        expense.isUpdate = isUpdate;
        expense.catalog = item.catalog;
        expense.orderInformationRef = requestGroup.orderInformationRef;
        expense.quantity = item.quantity;

        financeOutput.expense = expense;
    }

    public void buildSurcharge(RequestGroup requestGroup, FinanceItem item, boolean isDebit, boolean isUpdate, FinanceOutput financeOutput) {
        Surcharge surcharge = new Surcharge();
        surcharge.buyerRef = requestGroup.buyerRef;
        surcharge.externalCoordinationId = item.documentNumber;
//        surcharge.fundingSourceRef = requestGroup.fundingNodeRef.fundingSourceRefs.get(0);
        surcharge.isDebit = isDebit;
        surcharge.isUpdate = isUpdate;
        surcharge.catalog = item.catalog;
        surcharge.orderInformationRef = requestGroup.orderInformationRef;
        surcharge.quantity = item.quantity;

        financeOutput.surcharge = surcharge;
    }
}
