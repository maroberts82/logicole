package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.MedsurgePrimeVendorEdi830LineItem;
import logicole.servers.communications.business.translation.datamodel.MedsurgePrimeVendorEdi830TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.QuantityTypeManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.TypeItemIdManager;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Year;

@ApplicationScoped
public class MedsurgePrimeVendorEdi830Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private TypeItemIdManager typeItemIdManager;
    @Inject
    private QuantityTypeManager quantityTypeManager;

    public LowLevelOutboundTranslationResponse translateEdi830(
        String dataElementSeparator,
        String componentElementSeparator,
        String segmentTerminator,
        MedsurgePrimeVendorEdi830TranslationInfo translationInfo) {

        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_830,
            segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        String rec100;

        try {
            rec100 = jsonUtil.serialize(translationInfo.record100);
        } catch (IOException e) {
            rec100 = null;
        }

        if (StringUtil.isBlankOrNull(translationInfo.record100.tradingPartnerCode)) {
            errorUtility.addTranslationError("The trading partner code is missing",
                "Record 100",
                "Trading Partner Code",
                rec100);
        } else {
            ediEnvelopeManager.fillIsaSegment(doc, translationInfo);
            ediEnvelopeManager.fillGsSegment(doc, "PS", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_830);

            String startDate = fillBfrSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillLinSegment(doc, translationInfo, startDate, errorUtility);

            ediEnvelopeManager.fillSESegment(doc);
            ediEnvelopeManager.fillGESegment(doc, translationInfo);
            ediEnvelopeManager.fillIEASegment(doc, translationInfo);
        }

        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        LowLevelOutboundTranslationResponse response = new LowLevelOutboundTranslationResponse();
        response.x12Document = doc;
        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private String fillBfrSegment(X12Document doc,
                                MedsurgePrimeVendorEdi830TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment bfrSegment = x12DocumentManager.createSegment(EdiConstants.BFR_SEGMENT);

        String year = translationInfo.record110.startDate.substring(0, 0 + 4);
        String month = translationInfo.record110.startDate.substring(4, 4 + 2);
        String dayOfMonth = translationInfo.record110.startDate.substring(6, 6 + 2);
        String startDate;

        if (!StringUtil.isBlankOrNull(translationInfo.record110.forecastType)
            && translationInfo.record110.forecastType.equalsIgnoreCase("PR")
            && !StringUtil.isBlankOrNull(translationInfo.record110.startDate)) {
            LocalDate localDate = LocalDate.of(Integer.parseInt(year), Integer.parseInt(month), Integer.parseInt(dayOfMonth));
            Integer dayOfYear = localDate.getDayOfYear();
            String julianDayOfYear = StringUtils.leftPad(dayOfYear.toString().trim(), 3, "0");
            boolean isLeapYear = Year.parse(String.valueOf(year)).isLeap();
            int tempDayOfYear = Integer.valueOf(julianDayOfYear) + 30;
            int yearDayCount = 365;
            int newYear;

            if (isLeapYear) {
                yearDayCount = 366;
            }

            if (tempDayOfYear > yearDayCount) {
                tempDayOfYear = tempDayOfYear - yearDayCount;
                newYear = Integer.valueOf(year) + 1;
                LocalDate newLocalDate = Year.of(newYear).atDay(tempDayOfYear);
                startDate = newLocalDate.getYear()
                    + StringUtils.leftPad(String.valueOf(newLocalDate.getMonthValue()).trim(), 2, "0")
                    + StringUtils.leftPad(String.valueOf(newLocalDate.getDayOfMonth()).trim(), 2, "0");
            } else {
                LocalDate newLocalDate = Year.of(Integer.valueOf(year)).atDay(tempDayOfYear);
                startDate = newLocalDate.getYear()
                    + StringUtils.leftPad(String.valueOf(newLocalDate.getMonthValue()).trim(), 2, "0")
                    + StringUtils.leftPad(String.valueOf(newLocalDate.getDayOfMonth()).trim(), 2, "0");
            }
        } else {
            startDate = translationInfo.record110.startDate;
        }

        bfrSegment.setElementValue(1, "00");
        bfrSegment.setElementValue(2, "Z");
        bfrSegment.setElementValue(3, "");
        bfrSegment.setElementValue(4, translationInfo.record110.forecastType);
        bfrSegment.setElementValue(5, "A");
        bfrSegment.setElementValue(6, startDate);
        bfrSegment.setElementValue(7, translationInfo.record110.historyEndDate);
        bfrSegment.setElementValue(8, x12DateProcessor.getEightDigitX12DateValue());
        bfrSegment.setElementValue(9, "");
        bfrSegment.setElementValue(10, translationInfo.record110.contractNumber);
        bfrSegment.setElementValue(11, "");
        bfrSegment.setElementValue(12, translationInfo.record110.scheduleType);

        bfrSegment.removeTrailingEmptyDataElements();
        doc.addSegment(bfrSegment);
        ediValidationManager.validateBfrSegment(bfrSegment, errorUtility);

        return startDate;
    }

    private void fillN1Segment(X12Document doc,
                               MedsurgePrimeVendorEdi830TranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);

        n1Segment.setElementValue(1, "40");
        n1Segment.setElementValue(2, "");
        n1Segment.setElementValue(3, "1");
        n1Segment.setElementValue(4, translationInfo.record112.partnerId);
        n1Segment.setElementValue(5, "");
        n1Segment.setElementValue(6, "TO");

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);
    }

    private void fillLinSegment(X12Document doc,
                                MedsurgePrimeVendorEdi830TranslationInfo translationInfo,
                                String startDate,
                                TranslationErrorUtility errorUtility) {

        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i).record200;
            String lin01 = record200.typeId + (i + 1);
            String lin02 = typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(record200.typeItemId);
            String lin03 = record200.vendorItemNumber;
            String lin04 = "PD";
            String lin05 = record200.longItemDescription;
            X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);

            if (!StringUtil.isBlankOrNull(lin02) && !StringUtil.isBlankOrNull(lin03)) {
                linSegment.setElementValue(1, lin01);
                linSegment.setElementValue(2, lin02);
                linSegment.setElementValue(3, lin03);
                linSegment.setElementValue(4, lin04);
                linSegment.setElementValue(5, lin05);

                linSegment.removeTrailingEmptyDataElements();
                doc.addSegment(linSegment);
                ediValidationManager.validateLinSegment(linSegment, errorUtility);

                fillLinRefSegment(doc, translationInfo.lineItems.get(i), errorUtility);
                fillLinN1Segment(doc, translationInfo.lineItems.get(i), errorUtility);
                fillLinFstSegment(doc, translationInfo.lineItems.get(i), startDate, errorUtility);
            } else {
                errorUtility.addTranslationError("Data for the LIN segment is missing",
                    "LIN segment", "LIN01",
                    linSegment.getCurrentSegmentBuffer("^", ">"));
            }
        }
    }

    private void fillLinRefSegment(X12Document doc,
                                   MedsurgePrimeVendorEdi830LineItem lineItem,
                                   TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.record200.dapaNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "PL");
            refSegment.setElementValue(2, lineItem.record200.dapaNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillLinN1Segment(X12Document doc,
                                  MedsurgePrimeVendorEdi830LineItem lineItem,
                                  TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.record200.customerId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "41");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, lineItem.record200.customerId);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "FR");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillLinFstSegment(X12Document doc,
                                   MedsurgePrimeVendorEdi830LineItem lineItem,
                                   String startDate,
                                   TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.record200.typeId) &&
            !StringUtil.isBlankOrNull(lineItem.record210.estimatedMonthlyUsage)) {
            String fst01 = lineItem.record210.estimatedMonthlyUsage;
            String fst02 = quantityTypeManager.getAnsiQuantityTypeByDodQyantityType(lineItem.record200.typeId);
            X12Segment fstSegment = x12DocumentManager.createSegment(EdiConstants.FST_SEGMENT);

            fstSegment.setElementValue(1, fst01);
            fstSegment.setElementValue(2, fst02);
            fstSegment.setElementValue(3, "D");
            fstSegment.setElementValue(4, startDate);

            fstSegment.removeTrailingEmptyDataElements();
            doc.addSegment(fstSegment);
            ediValidationManager.validateFstSegment(fstSegment, errorUtility);

            fillSdqSegment(doc, lineItem, errorUtility);
        }
    }

    private void fillSdqSegment(X12Document doc,
                                MedsurgePrimeVendorEdi830LineItem lineItem,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.record200.unitOfPurchaseCode) &&
            !StringUtil.isBlankOrNull(lineItem.record210.quantityType)) {
            String sdq01 = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(lineItem.record200.unitOfPurchaseCode);
            String sdq02 = "";
            String sdq03 = lineItem.record210.quantityType;
            String sdq04 = lineItem.record210.estimatedMonthlyUsage;
            X12Segment sdqSegment = x12DocumentManager.createSegment(EdiConstants.SDQ_SEGMENT);

            sdqSegment.setElementValue(1, sdq01);
            sdqSegment.setElementValue(2, sdq02);
            sdqSegment.setElementValue(3, sdq03);
            sdqSegment.setElementValue(4, sdq04);

            sdqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(sdqSegment);
            ediValidationManager.validateSdqSegment(sdqSegment, errorUtility);
        }
    }
}
