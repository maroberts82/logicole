package logicole.servers.communications.business.pricelookup;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.communications.pricelookup.PriceLookupRequestDocument;
import logicole.common.datamodels.communications.pricelookup.PriceLookupRequestDocumentFactory;
import logicole.common.datamodels.general.Configuration;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.EntityGlobalLocationNumberManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.inbound.PurchaseOrderAcknowledgement;
import logicole.servers.communications.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@ApplicationScoped
public class PriceLookupManager extends BaseManager {

    private static final String ENVELOPE_TOP = "<s:Envelope xmlns:a=\"http://www.w3.org/2005/08/addressing\" xmlns:s=\"http://www.w3.org/2003/05/soap-envelope\"><s:Header><a:Action s:mustUnderstand=\"1\">https://dmmonline.dscp.dla.mil/WebServices/EntSec/PriceLookup/ServiceContracts/V20090810/GetVendorOrderPrices</a:Action><a:MessageID>urn:uuid:%s</a:MessageID><a:ReplyTo><a:Address>http://www.w3.org/2005/08/addressing/anonymous</a:Address></a:ReplyTo></s:Header><s:Body><GetVendorOrderPrices xmlns=\"https://dmmonline.dscp.dla.mil/WebServices/EntSec/PriceLookup/ServiceContracts/V20090810\"><request xmlns:d4p1=\"http://schemas.datacontract.org/2004/07/DscpMed.EntSec.PriceLookupSvc.PriceLookup.DataContracts.V20090810\" xmlns:i=\"http://www.w3.org/2001/XMLSchema-instance\">";
    private static final String ENVELOPE_BOTTOM = "</GetVendorOrderPrices></s:Body></s:Envelope>";
    private static final int DEFAULT_MAXIMUM_LINE_ITEMS_PER_REQUEST = 80;
    private static final String DEFAULT_CUSTOMER_QUALIFIER = "10";
    private static final String DEFAULT_CALLING_APPLICATION_NAME = "LOGICOLE";

    @Inject
    private ConfigurationDao communicationsConfigurationDao;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private XmlUtil xmlUtil;

    public List<String> buildSoapEnvelopes(LowLevelInboundTranslationResponse response) {
        AtomicInteger itemCount = new AtomicInteger(0);
        AtomicReference<List<PriceLookupRequestDocument>> plDocuments = new AtomicReference<>();
        List<PriceLookupRequestDocument> documentList = new ArrayList<>();
        plDocuments.set(documentList);
        AtomicReference<PriceLookupRequestDocument> plDocument = new AtomicReference<>();
        Integer maxLineItemsPerRequest = getPlwsMaximumItems();

        response.translationResults.stream().forEach(translationResult -> {
            PurchaseOrderAcknowledgement result = (PurchaseOrderAcknowledgement) translationResult;

            if ((Integer.parseInt(result.quantity) > 0 && !StringUtil.safeEqualsIgnoreCase(result.statusCode, "IB"))
                    || StringUtil.safeEqualsIgnoreCase(result.statusCode, "IB")) {
                PriceLookupRequestDocumentFactory factory = new PriceLookupRequestDocumentFactory();
                if (itemCount.getAndIncrement() % maxLineItemsPerRequest == 0) {
                    PriceLookupRequestDocument document = factory.createPriceLookupDocument();
                    document.OrderItems = new ArrayList<>();
                    plDocument.set(document);
                    plDocuments.get().add(plDocument.get());
                }

                PriceLookupRequestDocument.OrderItem orderItem = factory.createOrderItem();

                orderItem.activeItemPriceDate = DateUtil.getPlwsDateTimeString(dateUtil.getCurrentUTCDate());
                orderItem.callingApplicationName = getPlwsCallingApplicationName();
                if (!StringUtil.isBlankOrNull(result.contractLineItemNumber)) {
                    orderItem.contractLineItemNumber =
                            Integer.parseInt(result.contractLineItemNumber);
                }
                orderItem.contractNumber = result.contractNumber;
                if (!StringUtil.isBlankOrNull(result.receiverGLN)) {
                    orderItem.customerDodaac = entityGlobalLocationNumberManager
                            .getEntityGlobalLocationNumberByGln(result.receiverGLN).entityIdentifier;
                }
                orderItem.deliveryOrderNumber = result.callNumber;
                if (!StringUtil.isBlankOrNull(result.unitOfPurchasePrice)) {
                    orderItem.itemPriceAmount = new MonetaryValue(result.unitOfPurchasePrice).getBigDecimalVal();
                }
                orderItem.orderingCustomerId = result.customerReferenceNumber;
                orderItem.orderingCustomerQualifier = getPlwsOrderingCustomerQualifier();
                orderItem.orderId = result.documentNumber;
                orderItem.packCode = result.getAcknowledgmentUnitOfMeasure;
                orderItem.pricingAgreementNumber = result.dapaNumber;
                orderItem.productNumber = result.itemIdVendorNumber;
                orderItem.productNumberTypeCode = result.typeItemIdOriginalValue;
                orderItem.primeVendorCreditIndicator = StringUtil.isBlankOrNull(result.transactionTypeCode)
                                ? "N"
                                : "Y";

                plDocument.get().OrderItems.add(orderItem);
            }
        });

        AtomicReference<List<String>> envelopeList = new AtomicReference<>();
        envelopeList.set(new ArrayList<>());

        plDocuments.get().stream().forEach(doc -> {
            try {
                String xml = xmlUtil.serialize(doc, false);
                xml = xml.replace("<request>", String.format(ENVELOPE_TOP, stringUtil.getUUID()));
                xml = xml + ENVELOPE_BOTTOM;
                envelopeList.get().add(xml);
            } catch (IOException ioe) {
                logger.error("***** Error: " + ioe.getMessage());
                throw new ApplicationException(ioe);
            }
        });

        return envelopeList.get();
    }

    public String getPlwsCallingApplicationName() {
        String returnValue = DEFAULT_CALLING_APPLICATION_NAME;
        Configuration config = communicationsConfigurationDao.getPlwsCallingApplicationName();

        if (Objects.nonNull(config)) {
            returnValue = config.value;
        }

        return returnValue;
    }

    public String getPlwsOrderingCustomerQualifier() {
        String returnValue = DEFAULT_CUSTOMER_QUALIFIER;
        Configuration config = communicationsConfigurationDao.getPlwsOrderingCustomerQualifier();

        if (Objects.nonNull(config)) {
            returnValue = config.value;
        }

        return returnValue;
    }

    public Integer getPlwsMaximumItems() {
        Integer returnValue = DEFAULT_MAXIMUM_LINE_ITEMS_PER_REQUEST;
        Configuration config = communicationsConfigurationDao.getPlwsMaximumItems();

        if (Objects.nonNull(config)) {
            returnValue = Integer.valueOf(config.value);
        }

        return returnValue;
    }
}
