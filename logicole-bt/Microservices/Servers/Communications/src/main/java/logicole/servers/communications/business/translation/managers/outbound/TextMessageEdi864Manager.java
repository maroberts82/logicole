package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.Record210;
import logicole.servers.communications.business.translation.datamodel.TextMessageEdi864TranslationInfo;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class TextMessageEdi864Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateEdi864TextMessage(String dataElementSeparator,
                                                                          String componentElementSeparator,
                                                                          String segmentTerminator,
                                                                          TextMessageEdi864TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_864,
            segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        String rec100;

        try {
            rec100 = jsonUtil.serialize(translationInfo.record100);
        } catch (IOException e) {
            rec100 = null;
        }

        if (StringUtil.isEmptyOrNull(translationInfo.record100.tradingPartnerCode)) {
            errorUtility.addTranslationError("The trading partner code is missing",
                "Record 100",
                "Trading Partner Code",
                rec100);
        } else {
            ediEnvelopeManager.fillIsaSegment(doc, translationInfo);
            ediEnvelopeManager.fillGsSegment(doc, "TX", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_864);

            fillBmgSegment(doc, translationInfo.record100, errorUtility);
            fillMitSegment(doc, translationInfo);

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

    private void fillBmgSegment(X12Document doc, Record100 record100, TranslationErrorUtility errorUtility) {
        String bmg01 = "00";
        String bmg02 = "Monthly DMLSS Due-In/Due-Out file to SMAS";
        X12Segment bmgSegment = x12DocumentManager.createSegment(EdiConstants.BMG_SEGMENT);

        if (record100.tradingPartnerCode.contains("846N")) {
            bmg02 = "DMLSS Navy MSC-FMS transactions";
        }

        bmgSegment.setElementValue(1, bmg01);
        bmgSegment.setElementValue(2, bmg02);

        bmgSegment.removeTrailingEmptyDataElements();
        doc.addSegment(bmgSegment);
        ediValidationManager.validateBmgSegment(bmgSegment, errorUtility);
    }

    private void fillMitSegment(X12Document doc, TextMessageEdi864TranslationInfo translationInfo) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i).record200;
            List<Record210> record210s = translationInfo.lineItems.get(i).record210s;
            X12Segment mitSegment = x12DocumentManager.createSegment(EdiConstants.MIT_SEGMENT);
            mitSegment.setElementValue(1, record200.recordType);

            mitSegment.removeTrailingEmptyDataElements();
            doc.addSegment(mitSegment);

            fillMsgSegment(doc, record210s);
        }
    }

    private void fillMsgSegment(X12Document doc, List<Record210> record210s) {
        for (int i = 0; i < record210s.size(); i++) {
            Record210 record210 = record210s.get(i);
            X12Segment msgSegment = x12DocumentManager.createSegment(EdiConstants.MSG_SEGMENT);
            msgSegment.setElementValue(1, record210.detailMessage);

            msgSegment.removeTrailingEmptyDataElements();
            doc.addSegment(msgSegment);
        }
    }
}
