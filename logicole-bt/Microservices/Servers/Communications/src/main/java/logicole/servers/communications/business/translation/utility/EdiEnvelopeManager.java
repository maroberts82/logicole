package logicole.servers.communications.business.translation.utility;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.BaseOutboundTranslationInfo;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EdiEnvelopeManager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;

    public void fillIsaSegment(X12Document doc, BaseOutboundTranslationInfo translateInfo) {
        X12Segment isaSegment = x12DocumentManager.createSegment(EdiConstants.ISA_SEGMENT);
        isaSegment.setElementValue(1, "00");
        isaSegment.setElementValue(2, "          ");
        isaSegment.setElementValue(3, "00");
        isaSegment.setElementValue(4, "          ");
        String val = translateInfo.record112.dmlssTypeId.substring(0, 2);
        isaSegment.setElementValue(5, val);
        isaSegment.setElementValue(6, String.format("%-15s", translateInfo.record112.dmlssId.trim()));
        val = translateInfo.record112.partnerTypeId.substring(0,2);
        isaSegment.setElementValue(7, val);

        isaSegment.setElementValue(8, String.format("%-15s", translateInfo.record112.partnerId.trim()));
        isaSegment.setElementValue(9, x12DateProcessor.getSixDigitX12DateValue());
        isaSegment.setElementValue(10, x12DateProcessor.getFourDigitX12TimeFormat());
        isaSegment.setElementValue(11, "U");
        isaSegment.setElementValue(12, EdiConstants.ISA_X12_VERSION);
        isaSegment.setElementValue(13, formatControlNumber(translateInfo.record112.controlNumber));
        isaSegment.setElementValue(14, "0");
        isaSegment.setElementValue(15, translateInfo.record112.testIndicator);

        doc.addSegment(isaSegment);
    }

    public void fillGsSegment(X12Document doc, String functionalIdentifierCode,
                              BaseOutboundTranslationInfo translateInfo) {
        X12Segment gsSegment = x12DocumentManager.createSegment(EdiConstants.GS_SEGMENT);

        gsSegment.setElementValue(1, functionalIdentifierCode);
        String dmlssAppId = (isBsm850TradingPartner(translateInfo.record100.tradingPartnerCode)) ?
                translateInfo.record112.dmlssId : translateInfo.record112.dmlssAppId;
        gsSegment.setElementValue(2, String.format("%15s", dmlssAppId.trim()).trim());
        gsSegment.setElementValue(3, String.format("%15s", translateInfo.record112.partnerAppId.trim()).trim());
        gsSegment.setElementValue(4, x12DateProcessor.getEightDigitX12DateValue());
        gsSegment.setElementValue(5, x12DateProcessor.getFourDigitX12TimeFormat());
        gsSegment.setElementValue(6, translateInfo.record112.controlNumber);
        gsSegment.setElementValue(7, "X");
        gsSegment.setElementValue(8, EdiConstants.GS_X12_VERSION);
            
        doc.addSegment(gsSegment);
    }

    public void fillStSegment(X12Document doc, String documentType) {
        X12Segment stSegment = x12DocumentManager.createSegment(EdiConstants.ST_SEGMENT);

        stSegment.setElementValue(1, documentType);
        stSegment.setElementValue(2, "0001");

        doc.addSegment(stSegment);
    }

    public void fillSESegment(X12Document doc) {
        X12Segment seSegment = x12DocumentManager.createSegment(EdiConstants.SE_SEGMENT);
        Integer transactionSetSegmentCount = getTransactionSetSegmentCount(doc);
        // add one for the SE segment
        transactionSetSegmentCount = transactionSetSegmentCount + 1; 
        seSegment.setElementValue(EdiConstants.SE_SEGMENT, 1, transactionSetSegmentCount.toString());
        seSegment.setElementValue(EdiConstants.SE_SEGMENT, 2, "0001");
        seSegment.removeTrailingEmptyDataElements();
        doc.addSegment(seSegment);
    }

    public void fillGESegment(X12Document doc, BaseOutboundTranslationInfo translateInfo) {
        X12Segment geSegment = x12DocumentManager.createSegment(EdiConstants.GE_SEGMENT);
        geSegment.setElementValue(EdiConstants.GE_SEGMENT, 1, "1");
        geSegment.setElementValue(EdiConstants.GE_SEGMENT, 2, translateInfo.record112.controlNumber);
        geSegment.removeTrailingEmptyDataElements();
        doc.addSegment(geSegment);
    }

    public void fillIEASegment(X12Document doc, BaseOutboundTranslationInfo translateInfo) {
        X12Segment ieaSegment = x12DocumentManager.createSegment(EdiConstants.IEA_SEGMENT);
        ieaSegment.setElementValue(EdiConstants.IEA_SEGMENT, 1, "1");
        String formattedNumber = formatControlNumber(translateInfo.record112.controlNumber);
        ieaSegment.setElementValue(EdiConstants.IEA_SEGMENT, 2, formattedNumber);
        ieaSegment.removeTrailingEmptyDataElements();
        doc.addSegment(ieaSegment);
    }

    public boolean isBsm850TradingPartner(String tpCode) {
        return (!StringUtil.isEmptyOrNull(tpCode)
                && StringUtil.safeToUppercase(tpCode).startsWith("BSM")
                && tpCode.contains("850"));
    }

    private String formatControlNumber(String controlNumber) {
        return String.format("%9s",controlNumber.trim()).replace(' ', '0');
    }

    private Integer getTransactionSetSegmentCount(X12Document doc) {
        List<X12Segment> segments = doc.getSegments();
        int count = 0;
        for (X12Segment seg : segments) {
            switch (seg.getSegmentName()) {
                case EdiConstants.ISA_SEGMENT:
                case EdiConstants.IEA_SEGMENT:
                case EdiConstants.GS_SEGMENT:
                case EdiConstants.GE_SEGMENT:
                    break;
                default:
                    count++;
            }
        }
        return count;
    }
}
