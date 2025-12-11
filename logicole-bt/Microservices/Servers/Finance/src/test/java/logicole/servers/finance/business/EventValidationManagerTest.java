package logicole.servers.finance.business;

import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.request.CommonFinanceRequest;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationRef;
import logicole.common.datamodels.finance.validation.IEventValidator;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.product.Product;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.CdiUtil;
import logicole.servers.finance.dao.FinanceValidationGroupDao;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class EventValidationManagerTest {

    @Mock
    private CdiUtil cdiUtil;
    @Mock
    private DecisionManager decisionManager;
    @Mock
    private FinanceValidationGroupDao financeValidationGroupDao;
    @Mock
    private FinanceAdminManager financeAdminManager;
    @Mock
    private ILogger logger;
    @Mock
    private FundingNodeManager fundingNodeManager;

    @InjectMocks
    @Spy
    private EventValidationManager spy;

    private CommonFinanceRequest request;

    @Before
    public void setup() {
        request = new CommonFinanceRequest();
        buildRequest();
    }

    private FundingParentChild getFinancialSystemRef(String parentId, String childId, String financialSystemName) {
        FundingParentChild fpc = new FundingParentChild();
        fpc.parent = new FundingNode();
        fpc.parent.setId(parentId);
        fpc.child = new FundingNodeChild();
        fpc.child.id = childId;
        return fpc;
    }

    private void buildRequest() {
        request.eventType = EBusinessEventType.NEW_ORDER;
        request.sourceType = "DPV";
        List<RequestGroup> requestGroups = new ArrayList<>();
        request.requestGroups = requestGroups;
        RequestGroup group = buildRequestGroup();
        requestGroups.add(group);

        Integer quantity = 2;
        String docnum = "docnum";
        Integer linenumber = 1;

        List<FinanceItem> items = buildFinanceItems(quantity, docnum, linenumber);
        group.items = items;

        request.financialSystem = new FinancialSystem();
        String fsName = "GFEBS";
        request.financialSystem.name = fsName;
    }

    private RequestGroup buildRequestGroup() {
        RequestGroup group = new RequestGroup();
        group.orderInformationRef = new OrderInformationRef();
        group.fundingNodeRef = new FundingNodeRef();
        group.buyerRef = new BuyerRef();
        return group;
    }

    private List<FinanceItem> buildFinanceItems(Integer quantity, String docnum, Integer linenumber) {
        List<FinanceItem> items = new ArrayList<>();
        FinanceItem item1 = new FinanceItem();
        items.add(item1);
        item1.quantity = quantity;
        item1.catalog = new Catalog();
        item1.documentNumber = docnum;
        item1.lineNumber = linenumber;
        item1.product = new Product();
        return items;
    }

    @Test
    public void getEventValidatorsTest() {

        String eventGroupId = ObjectId.get().toHexString();

        FinanceValidationGroup validationGroup = new FinanceValidationGroup();
        List<FinanceValidationRef> validationRefs = new ArrayList<>();
        validationGroup.validationItems = validationRefs;
        FinanceValidationRef ref1 = new FinanceValidationRef();
        validationRefs.add(ref1);
        String name = "name";
        ref1.processorName = name;

        when(financeValidationGroupDao.findById(eventGroupId)).thenReturn(validationGroup);

        IEventValidator validator = mock(IEventValidator.class);

        when(cdiUtil.getNamedClass(name, IEventValidator.class)).thenReturn(validator);


        spy.getEventValidators(eventGroupId);

        verify(financeValidationGroupDao).findById(eventGroupId);
        verify(cdiUtil).getNamedClass(ref1.processorName, IEventValidator.class);
    }
}
