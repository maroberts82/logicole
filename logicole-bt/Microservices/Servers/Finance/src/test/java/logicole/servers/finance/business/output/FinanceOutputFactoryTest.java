package logicole.servers.finance.business.output;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.output.FinanceOutput;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.servers.finance.business.FinanceAdminManager;
import logicole.servers.finance.business.processor.ProcessorTestBase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class FinanceOutputFactoryTest extends ProcessorTestBase {

    @InjectMocks
    private FinanceOutputFactory factory;
    @Mock
    private FinanceAdminManager financeAdminManager;

    @Before
    public void setup() {
        super.setup();
    }

    @Test
    public void buildObligationTest() {

        RequestGroup requestGroup = new RequestGroup();
        BuyerRef buyerRef = new BuyerRef();
        requestGroup.buyerRef = buyerRef;

        FundingParentChild nodes = new FundingParentChild();
        nodes.parent = new FundingNode();
        nodes.child = new FundingNodeChild();

        FundingNodeRef fundingNodeRef = new FundingNodeRef();
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        FinancialSystemRef financialSystemRef = new FinancialSystemRef();
        financialSystemRef.name = "SMAS";
        fundingSourceRef.financialSystemRef = financialSystemRef;
        fundingNodeRef.fundingSourceRefs.add(fundingSourceRef);
        requestGroup.fundingNodeRef = fundingNodeRef;

        FinanceItem item = new FinanceItem();
        String documentNumber = "externalCoordinationId";
        item.documentNumber = documentNumber;
        Catalog catalog = new Catalog();
        SellerRef sellerRef = new SellerRef();
        sellerRef.sellerType = "";
        catalog.sellerRef = sellerRef;
        catalog.itemRef.enterpriseProductIdentifier = documentNumber;
        catalog.sellerPackageUnit = "";
        //customerItemSourcing.commodityClass.commodityClassName = "Comm Class";
        catalog.price = new MonetaryValue(0);
        item.catalog = catalog;
        Integer quantity = 5;
        item.quantity = quantity;
        item.item = new Item();

        CommodityCode commodityCode = new CommodityCode();
        commodityCode.code = "CCTest";
        List<CommodityCode> ccList = new ArrayList<>();
        ccList.add(commodityCode);

        boolean isDebit = true;
        boolean isUpdate = false;
        FinanceOutput financeOutput = new FinanceOutput();

        //doReturn(ccList).when(financeAdminManager).getCommodityByFinancialSystemType(anyString(), anyString());

        factory.buildObligation(requestGroup, item, nodes, isDebit, isUpdate, financeOutput);

        Assert.assertEquals(buyerRef, financeOutput.obligation.buyerRef);
        Assert.assertEquals(documentNumber, financeOutput.obligation.documentIdentifier);
        Assert.assertEquals(fundingSourceRef, financeOutput.obligation.fundingSourceRef);
        Assert.assertEquals(isDebit, financeOutput.obligation.isDebit);
        Assert.assertEquals(quantity, financeOutput.obligation.quantity);
        //Assert.assertEquals(commodityCode.code, financeOutput.obligation.commodityCode);
    }

    @Test
    public void buildCommitmentTest() {
        RequestGroup requestGroup = new RequestGroup();
        BuyerRef buyerRef = new BuyerRef();
        requestGroup.buyerRef = buyerRef;

        FundingParentChild nodes = new FundingParentChild();

        FundingNodeRef fundingNodeRef = new FundingNodeRef();
        requestGroup.fundingNodeRef = fundingNodeRef;
        List<FundingSourceRef> fundingSourceRefs = new ArrayList<>();
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingSourceRefs.add(fundingSourceRef);

        OrderInformationRef orderRef = new OrderInformationRef();
        requestGroup.orderInformationRef = orderRef;

        FinanceItem item = new FinanceItem();
        String documentNumber = "externalCoordinationId";
        item.documentNumber = documentNumber;
        Catalog catalog = new Catalog();
        item.catalog = catalog;
        Integer quantity = 5;
        item.quantity = quantity;

        boolean isDebit = true;
        boolean isUpdate = false;

        FinanceOutput financeOutput = new FinanceOutput();
        factory.buildCommitment(requestGroup, item, nodes, isDebit, isUpdate, financeOutput);

        Assert.assertEquals(buyerRef, financeOutput.commitment.buyerRef);
        Assert.assertEquals(documentNumber, financeOutput.commitment.externalCoordinationId);
        Assert.assertEquals(fundingSourceRef, financeOutput.commitment.fundingSourceRef);
        Assert.assertEquals(isDebit, financeOutput.commitment.isDebit);
        Assert.assertEquals(isUpdate, financeOutput.commitment.isUpdate);
        Assert.assertEquals(catalog, financeOutput.commitment.catalog);
        Assert.assertEquals(quantity, financeOutput.commitment.quantity);
        Assert.assertEquals(orderRef, financeOutput.commitment.orderInformationRef);
    }

    @Test
    public void buildCreditTest() {
        RequestGroup requestGroup = new RequestGroup();
        BuyerRef buyerRef = new BuyerRef();
        requestGroup.buyerRef = buyerRef;

        FundingNodeRef fundingNodeRef = new FundingNodeRef();
        requestGroup.fundingNodeRef = fundingNodeRef;
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingNodeRef.fundingSourceRefs.add(fundingSourceRef);

        OrderInformationRef orderRef = new OrderInformationRef();
        requestGroup.orderInformationRef = orderRef;

        FinanceItem item = new FinanceItem();
        String documentNumber = "externalCoordinationId";
        item.documentNumber = documentNumber;
        Catalog catalog = new Catalog();
        item.catalog = catalog;
        Integer quantity = 5;
        item.quantity = quantity;

        boolean isDebit = true;
        boolean isUpdate = false;

        FinanceOutput financeOutput = new FinanceOutput();
        factory.buildCredit(requestGroup, item, isDebit, isUpdate,financeOutput);

        Assert.assertEquals(buyerRef, financeOutput.credit.buyerRef);
        Assert.assertEquals(documentNumber, financeOutput.credit.externalCoordinationId);
        Assert.assertEquals(fundingSourceRef, financeOutput.credit.fundingSourceRef);
        Assert.assertEquals(isDebit, financeOutput.credit.isDebit);
        Assert.assertEquals(isUpdate, financeOutput.credit.isUpdate);
        Assert.assertEquals(catalog, financeOutput.credit.catalog);
        Assert.assertEquals(quantity, financeOutput.credit.quantity);
        Assert.assertEquals(orderRef, financeOutput.credit.orderInformationRef);
    }

    @Test
    public void buildNSaleTest() {
        RequestGroup requestGroup = new RequestGroup();
        BuyerRef buyerRef = new BuyerRef();
        requestGroup.buyerRef = buyerRef;

        FundingNodeRef fundingNodeRef = new FundingNodeRef();
        requestGroup.fundingNodeRef = fundingNodeRef;
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingNodeRef.fundingSourceRefs.add(fundingSourceRef);

        OrderInformationRef orderRef = new OrderInformationRef();
        requestGroup.orderInformationRef = orderRef;

        FinanceItem item = new FinanceItem();
        String documentNumber = "externalCoordinationId";
        item.documentNumber = documentNumber;
        Catalog catalog = new Catalog();
        item.catalog = catalog;
        Integer quantity = 5;
        item.quantity = quantity;

        boolean isDebit = true;
        boolean isUpdate = false;

        FinanceOutput financeOutput = new FinanceOutput();

        factory.buildNSale(requestGroup, item, isDebit, isUpdate, financeOutput);

        Assert.assertEquals(buyerRef, financeOutput.nSale.buyerRef);
        Assert.assertEquals(documentNumber, financeOutput.nSale.externalCoordinationId);
        Assert.assertEquals(fundingSourceRef, financeOutput.nSale.fundingSourceRef);
        Assert.assertEquals(isDebit, financeOutput.nSale.isDebit);
        Assert.assertEquals(isUpdate, financeOutput.nSale.isUpdate);
        Assert.assertEquals(catalog, financeOutput.nSale.catalog);
        Assert.assertEquals(quantity, financeOutput.nSale.quantity);
        Assert.assertEquals(orderRef, financeOutput.nSale.OrderInformationRef);
    }

    @Test
    public void buildRSaleTest() {
        RequestGroup requestGroup = new RequestGroup();
        BuyerRef buyerRef = new BuyerRef();
        requestGroup.buyerRef = buyerRef;

        FundingNodeRef fundingNodeRef = new FundingNodeRef();
        requestGroup.fundingNodeRef = fundingNodeRef;
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingNodeRef.fundingSourceRefs.add(fundingSourceRef);

        OrderInformationRef orderRef = new OrderInformationRef();
        requestGroup.orderInformationRef = orderRef;

        FinanceItem item = new FinanceItem();
        String documentNumber = "externalCoordinationId";
        item.documentNumber = documentNumber;
        Catalog catalog = new Catalog();
        item.catalog = catalog;
        Integer quantity = 5;
        item.quantity = quantity;

        boolean isDebit = true;
        boolean isUpdate = false;

        FinanceOutput financeOutput = new FinanceOutput();

        factory.buildRSale(requestGroup, item, isDebit, isUpdate, financeOutput);

        Assert.assertEquals(buyerRef, financeOutput.rSale.buyerRef);
        Assert.assertEquals(documentNumber, financeOutput.rSale.externalCoordinationId);
        Assert.assertEquals(fundingSourceRef, financeOutput.rSale.fundingSourceRef);
        Assert.assertEquals(isDebit, financeOutput.rSale.isDebit);
        Assert.assertEquals(isUpdate, financeOutput.rSale.isUpdate);
        Assert.assertEquals(catalog, financeOutput.rSale.catalog);
        Assert.assertEquals(quantity, financeOutput.rSale.quantity);
        Assert.assertEquals(orderRef, financeOutput.rSale.orderInformationRef);
    }

    @Test
    public void buildExpenseTest() {
        RequestGroup requestGroup = new RequestGroup();
        BuyerRef buyerRef = new BuyerRef();
        requestGroup.buyerRef = buyerRef;

        FundingNodeRef fundingNodeRef = new FundingNodeRef();
        requestGroup.fundingNodeRef = fundingNodeRef;
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingNodeRef.fundingSourceRefs.add(fundingSourceRef);

        OrderInformationRef orderRef = new OrderInformationRef();
        requestGroup.orderInformationRef = orderRef;

        FinanceItem item = new FinanceItem();
        String documentNumber = "externalCoordinationId";
        item.documentNumber = documentNumber;
        Catalog catalog = new Catalog();
        item.catalog = catalog;
        Integer quantity = 5;
        item.quantity = quantity;

        boolean isDebit = true;
        boolean isUpdate = false;

        FinanceOutput financeOutput = new FinanceOutput();

        factory.buildExpense(requestGroup, item, isDebit, isUpdate, financeOutput);

        Assert.assertEquals(buyerRef, financeOutput.expense.buyerRef);
        Assert.assertEquals(documentNumber, financeOutput.expense.externalCoordinationId);
        Assert.assertEquals(fundingSourceRef, financeOutput.expense.fundingSourceRef);
        Assert.assertEquals(isDebit, financeOutput.expense.isDebit);
        Assert.assertEquals(isUpdate, financeOutput.expense.isUpdate);
        Assert.assertEquals(catalog, financeOutput.expense.catalog);
        Assert.assertEquals(quantity, financeOutput.expense.quantity);
        Assert.assertEquals(orderRef, financeOutput.expense.orderInformationRef);
    }

    @Test
    public void buildSurchargeTest() {
        RequestGroup requestGroup = new RequestGroup();
        BuyerRef buyerRef = new BuyerRef();
        requestGroup.buyerRef = buyerRef;

        FundingNodeRef fundingNodeRef = new FundingNodeRef();
        requestGroup.fundingNodeRef = fundingNodeRef;
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingNodeRef.fundingSourceRefs.add(fundingSourceRef);

        OrderInformationRef orderRef = new OrderInformationRef();
        requestGroup.orderInformationRef = orderRef;

        FinanceItem item = new FinanceItem();
        String documentNumber = "externalCoordinationId";
        item.documentNumber = documentNumber;
        Catalog catalog = new Catalog();
        item.catalog = catalog;
        Integer quantity = 5;
        item.quantity = quantity;

        boolean isDebit = true;
        boolean isUpdate = false;

        FinanceOutput financeOutput = new FinanceOutput();

        factory.buildSurcharge(requestGroup, item, isDebit, isUpdate, financeOutput);

        Assert.assertEquals(buyerRef, financeOutput.surcharge.buyerRef);
        Assert.assertEquals(documentNumber, financeOutput.surcharge.externalCoordinationId);
        Assert.assertEquals(fundingSourceRef, financeOutput.surcharge.fundingSourceRef);
        Assert.assertEquals(isDebit, financeOutput.surcharge.isDebit);
        Assert.assertEquals(isUpdate, financeOutput.surcharge.isUpdate);
        Assert.assertEquals(catalog, financeOutput.surcharge.catalog);
        Assert.assertEquals(quantity, financeOutput.surcharge.quantity);
        Assert.assertEquals(orderRef, financeOutput.surcharge.orderInformationRef);
    }
}
