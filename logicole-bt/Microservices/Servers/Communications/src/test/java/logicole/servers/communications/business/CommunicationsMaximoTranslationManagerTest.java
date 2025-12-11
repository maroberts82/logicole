package logicole.servers.communications.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.maximo.*;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.jsontransformation.JsonTransformationUtil;
import logicole.servers.communications.utils.XmlDocumentUtil;
import logicole.servers.communications.utils.XmlValidator;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.xml.sax.SAXException;

import javax.validation.constraints.AssertTrue;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.Date;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CommunicationsMaximoTranslationManagerTest {
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private CommunicationsQueueManager communicationsQueueManager;
    @Mock
    private XmlValidator xmlValidator;
    @Mock
    private CommunicationsAdminManager communicationsAdminManager;
    @Mock
    private MaximoDocumentFactory maximoDocumentFactory;
    @Mock
    private ImageData imageData;
    @Mock
    private XmlDocumentUtil xmlDocumentUtil;
    @Mock
    private StringUtil stringUtil;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private JsonTransformationUtil jsonTransformationUtil;
    @Mock
    private XmlUtil xmlUtil;
    @Mock
    private CommunicationsResponseManager communicationsResponseManager;
    @Mock
    private ResponseAuditManager responseAuditManager;

    @Spy
    @InjectMocks
    private CommunicationsMaximoTranslationManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";
        imageData.setId("5b86875231a75b357093075b");
        imageData._id = new ObjectId("5b86875231a75b357093075b");
        imageData.responseUuid = "5293fb29-bc78-4694-aaf3-767084d7c9ba";
    }

    @Test
    public void translateMaximoOutboundWorkRequestValidationFailTest()
        throws IOException, SAXException {

        String xmlString = "<ROOT><DOCINFO><ACTION>UPDATE</ACTION><VERSION>V1.0</VERSION><TIMESTAMP>2019-MAY-14 09:38</TIMESTAMP><SOURCE></SOURCE><CHANGEBY>MXINTADM</CHANGEBY></DOCINFO><WORKREQUEST><WORKREQNUM>CS1906887</WORKREQNUM><WORKORDER>DSHZWR</WORKORDER><SUBJECT>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</SUBJECT><WORKREQDESC>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</WORKREQDESC><FACILITYNUM>3</FACILITYNUM><INSTALLNAME>PORTNMC</INSTALLNAME><LOCALROOMNUM>4.3-121</LOCALROOMNUM><OTHERWORKLOC>4.3-121</OTHERWORKLOC><EORCODE>1229185A2019</EORCODE><ESTEQCOST>0.0</ESTEQCOST><ESTLABCOST>0.0</ESTLABCOST><ESTMATCOST>0.0</ESTMATCOST><WORKTYPE>ROUTINE</WORKTYPE><WOPRIORITY>3</WOPRIORITY><LEADCRAFT>DMLSS_ML</LEADCRAFT><FAILURECODE>DMLSS</FAILURECODE><WORKREQSTAT>MAX_APPR</WORKREQSTAT><STATUSCHANGEDATE>2019-MAY-14</STATUSCHANGEDATE><ACTIONTEXT>MAX_APPR//</ACTIONTEXT><REQUESTDATE>2019-MAY-14 10:38</REQUESTDATE><REQUESTERNAME>TRACI SUMMERS</REQUESTERNAME><REQUESTERPHONE>3-28251705104</REQUESTERPHONE><WORKPERFORMED><ACTEQCOST>400.00</ACTEQCOST><ACTLABCOST>50.99</ACTLABCOST><ACTMATCOST>1005.98</ACTMATCOST><EORCODE>1229185A2019</EORCODE><HOURSSPENT>10.8</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE></WORKPERFORMED><WORKPERFORMED><ACTEQCOST>0.0</ACTEQCOST><ACTLABCOST>300.00</ACTLABCOST><ACTMATCOST>0.0</ACTMATCOST><EORCODE>1229185B2019</EORCODE><HOURSSPENT>5.0</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE><PERFSRVDATE></PERFSRVDATE><RPIEINDEXNUM></RPIEINDEXNUM></WORKPERFORMED></WORKREQUEST></ROOT>";
        MaximoWorkRequestOutboundWrapper outboundWrapper = new MaximoWorkRequestOutboundWrapper();
        outboundWrapper.imageData = imageData;
        MaximoWorkRequest workRequest = new MaximoWorkRequest();
        workRequest.estEqCost = new MonetaryValue("3.33");
        workRequest.estMatCost = new MonetaryValue("5.00");
        workRequest.estLabCost = new MonetaryValue("6.99");
        outboundWrapper.maximoWorkRequest = workRequest;
        CommunicationsMaximoResponse communicationsMaximoResponse = new CommunicationsMaximoResponse();
        outboundWrapper.maximoResponse = communicationsMaximoResponse;
        MaximoDocument document = new MaximoDocument();

        MaximoDocument.DOCINFO docInfo = new MaximoDocument.DOCINFO();

        document.docInfo = docInfo;

        outboundWrapper.maximoWorkRequest.docInfo = new MaximoDocInfo();

        when(xmlUtil.serialize(any(), anyBoolean())).thenReturn(xmlString);

        when(communicationsAdminManager.saveImageData(outboundWrapper.imageData)).thenReturn(imageData);

        outboundWrapper.maximoResponse = spy.translateMaximoOutboundWorkRequest(outboundWrapper);

        boolean result = xmlValidator.validate(anyString(), anyString());

        Assert.assertFalse(result);
    }

    @Test
    public void translateMaximoOutboundWorkRequestValidationSuccessTest()
        throws ApplicationException, IOException, SAXException {

        String xmlString = "<ROOT><DOCINFO><ACTION>UPDATE</ACTION><VERSION>V1.0</VERSION><TIMESTAMP>2019-MAY-14 09:38</TIMESTAMP><SOURCE>N0085</SOURCE><CHANGEBY>MXINTADM</CHANGEBY></DOCINFO><WORKREQUEST><WORKREQNUM>CS1906887</WORKREQNUM><WORKORDER>DSHZWR</WORKORDER><SUBJECT>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</SUBJECT><WORKREQDESC>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</WORKREQDESC><FACILITYNUM>3</FACILITYNUM><INSTALLNAME>PORTNMC</INSTALLNAME><LOCALROOMNUM>4.3-121</LOCALROOMNUM><OTHERWORKLOC>4.3-121</OTHERWORKLOC><EORCODE>1229185A2019</EORCODE><ESTEQCOST>0.0</ESTEQCOST><ESTLABCOST>0.0</ESTLABCOST><ESTMATCOST>0.0</ESTMATCOST><WORKTYPE>ROUTINE</WORKTYPE><WOPRIORITY>3</WOPRIORITY><LEADCRAFT>DMLSS_ML</LEADCRAFT><FAILURECODE>DMLSS</FAILURECODE><WORKREQSTAT>MAX_APPR</WORKREQSTAT><STATUSCHANGEDATE>2019-MAY-14</STATUSCHANGEDATE><ACTIONTEXT>MAX_APPR//</ACTIONTEXT><REQUESTDATE>2019-MAY-14 10:38</REQUESTDATE><REQUESTERNAME>TRACI SUMMERS</REQUESTERNAME><REQUESTERPHONE>3-28251705104</REQUESTERPHONE><WORKPERFORMED><ACTEQCOST>400.00</ACTEQCOST><ACTLABCOST>50.99</ACTLABCOST><ACTMATCOST>1005.98</ACTMATCOST><EORCODE>1229185A2019</EORCODE><HOURSSPENT>10.8</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE></WORKPERFORMED><WORKPERFORMED><ACTEQCOST>0.0</ACTEQCOST><ACTLABCOST>300.00</ACTLABCOST><ACTMATCOST>0.0</ACTMATCOST><EORCODE>1229185B2019</EORCODE><HOURSSPENT>5.0</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE><PERFSRVDATE></PERFSRVDATE><RPIEINDEXNUM></RPIEINDEXNUM></WORKPERFORMED></WORKREQUEST></ROOT>";
        MaximoWorkRequestOutboundWrapper outboundWrapper = new MaximoWorkRequestOutboundWrapper();
        outboundWrapper.imageData = imageData;
        MaximoWorkRequest workRequest = new MaximoWorkRequest();
        workRequest.estEqCost = new MonetaryValue("3.33");
        workRequest.estMatCost = new MonetaryValue("5.00");
        workRequest.estLabCost = new MonetaryValue("6.99");
        outboundWrapper.maximoWorkRequest = workRequest;
        CommunicationsMaximoResponse communicationsMaximoResponse = new CommunicationsMaximoResponse();
        outboundWrapper.maximoResponse = communicationsMaximoResponse;
        MaximoDocument document = new MaximoDocument();

        MaximoDocument.DOCINFO docInfo = new MaximoDocument.DOCINFO();

        document.docInfo = docInfo;
        document.workRequest = new MaximoDocument.WORKREQUEST();

        outboundWrapper.maximoWorkRequest.docInfo = new MaximoDocInfo();

        when(xmlUtil.serialize(any(), anyBoolean())).thenReturn(xmlString);

        when(xmlValidator.validate(anyString(), anyString())).thenReturn(true);

        outboundWrapper.maximoResponse = spy.translateMaximoOutboundWorkRequest(outboundWrapper);

        Assert.assertSame(TranslationConstants.TRANSLATION_FORMAT_GOOD, outboundWrapper.maximoResponse.transformationStatus);

        verify(xmlValidator).validate(anyString(), anyString());
    }

    @Test
    public void translateMaximoInboundWorkOrderValidationFailureTest()
        throws ApplicationException, IOException, SAXException {

        String inXml = "<ROOT><DOCINFO><ACTION>UPDATE</ACTION><VERSION>V1.0</VERSION><TIMESTAMP>2019-MAY-14 09:38</TIMESTAMP><SOURCE>N0085</SOURCE><CHANGEBY>MXINTADM</CHANGEBY></DOCINFO><WORKREQUEST><WORKREQNUM>CS1906887</WORKREQNUM><WORKORDER>DSHZWR</WORKORDER><SUBJECT>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</SUBJECT><WORKREQDESC>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</WORKREQDESC><FACILITYNUM>3</FACILITYNUM><INSTALLNAME>PORTNMC</INSTALLNAME><LOCALROOMNUM>4.3-121</LOCALROOMNUM><OTHERWORKLOC>4.3-121</OTHERWORKLOC><EORCODE>1229185A2019</EORCODE><ESTEQCOST>0.0</ESTEQCOST><ESTLABCOST>0.0</ESTLABCOST><ESTMATCOST>0.0</ESTMATCOST><WORKTYPE>ROUTINE</WORKTYPE><WOPRIORITY>3</WOPRIORITY><LEADCRAFT>DMLSS_ML</LEADCRAFT><FAILURECODE>DMLSS</FAILURECODE><WORKREQSTAT>MAX_APPR</WORKREQSTAT><STATUSCHANGEDATE>2019-MAY-14</STATUSCHANGEDATE><ACTIONTEXT>MAX_APPR//</ACTIONTEXT><REQUESTDATE>2019-MAY-14 10:38</REQUESTDATE><REQUESTERNAME>TRACI SUMMERS</REQUESTERNAME><REQUESTERPHONE>3-28251705104</REQUESTERPHONE><WORKPERFORMED><ACTEQCOST>400.00</ACTEQCOST><ACTLABCOST>50.99</ACTLABCOST><ACTMATCOST>1005.98</ACTMATCOST><EORCODE>1229185A2019</EORCODE><HOURSSPENT>10.8</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE></WORKPERFORMED><WORKPERFORMED><ACTEQCOST>0.0</ACTEQCOST><ACTLABCOST>300.00</ACTLABCOST><ACTMATCOST>0.0</ACTMATCOST><EORCODE>1229185B2019</EORCODE><HOURSSPENT>5.0</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE><PERFSRVDATE></PERFSRVDATE><RPIEINDEXNUM></RPIEINDEXNUM></WORKPERFORMED></WORKREQUEST></ROOT>";
        MaximoWorkOrderInboundWrapper woWrapper = new MaximoWorkOrderInboundWrapper();
        CommunicationsMaximoResponse communicationsMaximoResponse = new CommunicationsMaximoResponse();
        MaximoDocument document = new MaximoDocument();
        MaximoDocument.DOCINFO docInfo = new MaximoDocument.DOCINFO();
        document.docInfo = docInfo;
        document.workRequest = new MaximoDocument.WORKREQUEST();
        document.workRequest.workReqNum = "123ABCXYZ";

        woWrapper.maximoWorkOrder = document;

        when(xmlUtil.serialize(document, false)).thenReturn(inXml);

        when(communicationsAdminManager.saveImageData(any(ImageData.class))).thenReturn(imageData);

        try {
            communicationsMaximoResponse = spy.translateMaximoInboundWorkOrder(woWrapper);
        } catch (ApplicationException e) {
            communicationsMaximoResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        Assert.assertSame(TranslationConstants.TRANSLATION_FORMAT_FAIL, communicationsMaximoResponse.transformationStatus);
    }

    @Test
    public void translateMaximoInboundWorkOrderValidationSuccessTest()
        throws ApplicationException, IOException, SAXException {

        String inXml = "<ROOT><DOCINFO><ACTION>UPDATE</ACTION><VERSION>V1.0</VERSION><TIMESTAMP>2019-MAY-14 09:38</TIMESTAMP><SOURCE>N0085</SOURCE><CHANGEBY>MXINTADM</CHANGEBY></DOCINFO><WORKREQUEST><WORKREQNUM>CS1906887</WORKREQNUM><WORKORDER>DSHZWR</WORKORDER><SUBJECT>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</SUBJECT><WORKREQDESC>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</WORKREQDESC><FACILITYNUM>3</FACILITYNUM><INSTALLNAME>PORTNMC</INSTALLNAME><LOCALROOMNUM>4.3-121</LOCALROOMNUM><OTHERWORKLOC>4.3-121</OTHERWORKLOC><EORCODE>1229185A2019</EORCODE><ESTEQCOST>0.0</ESTEQCOST><ESTLABCOST>0.0</ESTLABCOST><ESTMATCOST>0.0</ESTMATCOST><WORKTYPE>ROUTINE</WORKTYPE><WOPRIORITY>3</WOPRIORITY><LEADCRAFT>DMLSS_ML</LEADCRAFT><FAILURECODE>DMLSS</FAILURECODE><WORKREQSTAT>MAX_APPR</WORKREQSTAT><STATUSCHANGEDATE>2019-MAY-14</STATUSCHANGEDATE><ACTIONTEXT>MAX_APPR//</ACTIONTEXT><REQUESTDATE>2019-MAY-14 10:38</REQUESTDATE><REQUESTERNAME>TRACI SUMMERS</REQUESTERNAME><REQUESTERPHONE>3-28251705104</REQUESTERPHONE><WORKPERFORMED><ACTEQCOST>400.00</ACTEQCOST><ACTLABCOST>50.99</ACTLABCOST><ACTMATCOST>1005.98</ACTMATCOST><EORCODE>1229185A2019</EORCODE><HOURSSPENT>10.8</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE></WORKPERFORMED><WORKPERFORMED><ACTEQCOST>0.0</ACTEQCOST><ACTLABCOST>300.00</ACTLABCOST><ACTMATCOST>0.0</ACTMATCOST><EORCODE>1229185B2019</EORCODE><HOURSSPENT>5.0</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE><PERFSRVDATE></PERFSRVDATE><RPIEINDEXNUM></RPIEINDEXNUM></WORKPERFORMED></WORKREQUEST></ROOT>";
        MaximoWorkOrderInboundWrapper woWrapper = new MaximoWorkOrderInboundWrapper();
        CommunicationsMaximoResponse communicationsMaximoResponse = new CommunicationsMaximoResponse();
        communicationsMaximoResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        MaximoDocument document = new MaximoDocument();
        MaximoDocument.DOCINFO docInfo = new MaximoDocument.DOCINFO();
        document.docInfo = docInfo;
        document.docInfo.timestamp = "2019-SEP-19 15:50";
        document.workRequest = new MaximoDocument.WORKREQUEST();
        document.workRequest.workReqNum = "123ABCXYZ";

        woWrapper.maximoWorkOrder = document;

        when(xmlUtil.serialize(document, false)).thenReturn(inXml);

        when(communicationsAdminManager.saveImageData(any(ImageData.class))).thenReturn(imageData);
        when(xmlValidator.validate(anyString(), anyString())).thenReturn(true);
        when(communicationsResponseManager.saveMaximoResponse(any())).thenReturn(communicationsMaximoResponse);

        communicationsMaximoResponse = spy.translateMaximoInboundWorkOrder(woWrapper);

        Assert.assertSame(TranslationConstants.TRANSLATION_FORMAT_GOOD, communicationsMaximoResponse.transformationStatus);
    }

    @Test
    public void convertWorkOrderStringDateToDateTestDateTime() throws ParseException {
        String maximoDateTimeString = "2019-MAY-14 09:38";
        Date maximoDateTime;
        maximoDateTime = spy.convertWorkOrderStringDateToDate(maximoDateTimeString);

        Assert.assertNotNull(maximoDateTime);
    }

    @Test
    public void convertWorkOrderStringDateToDateTestDate() throws ParseException {
        String maximoDateTimeString = "2019-MAY-14";
        Date maximoDateTime;
        maximoDateTime = spy.convertWorkOrderStringDateToDate(maximoDateTimeString);

        Assert.assertNotNull(maximoDateTime);
    }

    @Test
    public void convertWorkOrderStringDateToDateTestNull() throws ParseException {
        String maximoDateTimeString = "";
        String maximoDateTimeNull = null;
        Date maximoDateTime;
        Date maximoDateTimeNullDate;

        maximoDateTime = spy.convertWorkOrderStringDateToDate(maximoDateTimeString);
        maximoDateTimeNullDate = spy.convertWorkOrderStringDateToDate(maximoDateTimeNull);

        Assert.assertNull(maximoDateTime);
        Assert.assertTrue((maximoDateTimeNullDate == null));
    }

    @Test(expected=ParseException.class)
    public void convertWorkOrderStringDateToDateTestParseException() throws ParseException {
        String maximoDateTimeString = "01/01/2019";

        spy.convertWorkOrderStringDateToDate(maximoDateTimeString);
    }
}
