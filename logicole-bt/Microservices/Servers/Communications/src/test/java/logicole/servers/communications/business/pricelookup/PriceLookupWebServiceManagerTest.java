package logicole.servers.communications.business.pricelookup;

import logicole.common.datamodels.communications.pricelookup.PlwsTransmitResponseWrapper;
import logicole.common.datamodels.communications.pricelookup.PriceLookupResponseDocument;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequest;
import logicole.common.general.util.XmlUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static org.jgroups.util.Util.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PriceLookupWebServiceManagerTest {

    @Mock
    private XmlUtil xmlUtil;

    @Spy
    @InjectMocks
    private PriceLookupWebServiceManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    /*
    This test case uses a PLWS response envelop as input and creates PriceLookupResponse XML document. That document
    will contain a list of OrderItemResponse objects which is the list of response data that Purchasing will need
    to process the 855 data pricing.
     */
    @Test
    public void processPwlsResponseTest() {
        PlwsTransmitResponseWrapper wrapper = new PlwsTransmitResponseWrapper();
        wrapper.logRecord.responseBody =
                "<s:Envelope xmlns:s=\"http://www.w3.org/2003/05/soap-envelope\" xmlns:a=\"http://www.w3.org/2005/08/addressing\">\n" +
                "  <s:Header>\n" +
                "    <a:Action s:mustUnderstand=\"1\">https://dmmonline.dscp.dla.mil/WebServices/EntSec/PriceLookup/ServiceContracts/V20090810/IPriceLookup/GetVendorOrderPricesResponse</a:Action>\n" +
                "    <a:RelatesTo>urn:uuid:b7dc931e-96aa-43fa-b902-09e7328ea60d</a:RelatesTo>\n" +
                "  </s:Header>\n" +
                "  <s:Body>\n" +
                "    <GetVendorOrderPricesResponse xmlns=\"https://dmmonline.dscp.dla.mil/WebServices/EntSec/PriceLookup/ServiceContracts/V20090810\">\n" +
                "      <GetVendorOrderPricesResult xmlns:b=\"http://schemas.datacontract.org/2004/07/DscpMed.EntSec.PriceLookupSvc.PriceLookup.DataContracts.V20090810\" xmlns:i=\"http://www.w3.org/2001/XMLSchema-instance\">\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>16</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>CA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>SP020008H0036</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00409781124</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>36.82</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>8/6/2015 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>12/31/2030 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>13</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>36F79720D0180B</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00065064435</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>141.24</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>1/1/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>8/31/2025 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>15</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>SP020002H9101</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00378698601</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>36.73</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>8/2/2020 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>12/31/2030 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>2</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>V797D30226</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>61314064705</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>36.27</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>1/1/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>3/31/2022 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>3</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>36F79718D0562</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>45802026937</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>6.7</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>10/7/2020 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>9/30/2023 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>12</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>SP020002H9101</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>68180016013</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>30.03</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>3/29/2019 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>12/31/2030 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>7</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>VA797E17C0053</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00781185220</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>2.65</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>1/21/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>1/14/2022 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>10</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>V797D30226</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00168020437</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>107.56</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>7/1/2017 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>3/31/2022 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>11</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>SP020015H0041</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>17478007031</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>238.54</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>6/19/2015 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>12/31/2030 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>18</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>V797D40269B</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00009069801</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>22.11</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>1/1/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>6/30/2022 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>4</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>36F79718D0318</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>51672207501</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TO</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>2.76</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>1/1/2018 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>12/31/2022 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>6</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>V797D30273R</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>67457029202</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>26.22</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>3/15/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>11/14/2022 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>17</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>V797P2298DB</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00173013555</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>289.95</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>1/1/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>2/28/2022 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>14</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>36F79720D0232</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>43598044770</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>6.64</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>9/15/2020 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>9/14/2025 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>8</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>V797D50355R</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00597008717</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>74.04</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>1/1/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>12/31/2021 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>9</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>V797D70253</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>63323054213</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>32.57</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>7/22/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>9/30/2021 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>1</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>PK</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>SP020008H0036</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00409733201</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>12.22</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>8/6/2015 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>12/31/2030 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "        <b:OrderItemResult>\n" +
                "          <b:CLIN>5</b:CLIN>\n" +
                "          <b:ORDER_ID>FM991212280016</b:ORDER_ID>\n" +
                "          <b:PACK_CD>EA</b:PACK_CD>\n" +
                "          <b:PRICING_AGREEMENT_NUM>SP020002H9101</b:PRICING_AGREEMENT_NUM>\n" +
                "          <b:PRODUCT_NUM>00409493301</b:PRODUCT_NUM>\n" +
                "          <b:PVER_RESPONSE>VALID</b:PVER_RESPONSE>\n" +
                "          <b:PVER_STATUS>TV</b:PVER_STATUS>\n" +
                "          <b:VALIDATED_PACK_PRICE_AMT>54.18</b:VALIDATED_PACK_PRICE_AMT>\n" +
                "          <b:VALIDATED_PRICE_EFF_DT>6/24/2021 12:00:00 AM</b:VALIDATED_PRICE_EFF_DT>\n" +
                "          <b:VALIDATED_PRICE_EXP_DT>12/31/2030 12:00:00 AM</b:VALIDATED_PRICE_EXP_DT>\n" +
                "        </b:OrderItemResult>\n" +
                "      </GetVendorOrderPricesResult>\n" +
                "    </GetVendorOrderPricesResponse>\n" +
                "  </s:Body>\n" +
                "</s:Envelope>";

        try {
            when(xmlUtil.deserialize(anyString(), any(), anyBoolean())).thenCallRealMethod();
        } catch (IOException ioe) {
            //
        }

        wrapper = spy.processPwlsResponse(wrapper);

        assertNotNull(wrapper.responseDocument);
        assertEquals(18, wrapper.responseDocument.OrderItemResults.size());
    }

    /*
    This test represents a scenario where the PLWS sent back an exception. The exception is a JSON document in the
    response body and will not translate to a list of OrderItemResponse objects.
     */
    @Test
    public void processPwlsResponseErrorTest() {
        PlwsTransmitResponseWrapper wrapper = new PlwsTransmitResponseWrapper();
        wrapper.logRecord.responseBody =
                "{\"ClassName\":\"System.ServiceModel.ServerTooBusyException\",\"Message\":\"The HTTP service located at https://www.medical.dla.mil/WebServices/cdmia/pricelookup/Host.svc/Soap12 is unavailable.  This could be because the service is too busy or because no endpoint was found listening at the specified address. Please ensure that the address is correct and try accessing the service again later.\",\"Data\":null,\"InnerException\":{\"ClassName\":\"System.Net.WebException\",\"Message\":\"The remote server returned an error: (503) Server Unavailable.\",\"Data\":null,\"InnerException\":null,\"HelpURL\":null,\"StackTraceString\":\"   at System.Net.HttpWebRequest.GetResponse()\\r\\n   at System.ServiceModel.Channels.HttpChannelFactory`1.HttpRequestChannel.HttpChannelRequest.WaitForReply(TimeSpan timeout)\",\"RemoteStackTraceString\":null,\"RemoteStackIndex\":0,\"ExceptionMethod\":\"8\\nGetResponse\\nSystem, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089\\nSystem.Net.HttpWebRequest\\nSystem.Net.WebResponse GetResponse()\",\"HResult\":-2146233079,\"Source\":\"System\",\"WatsonBuckets\":null},\"HelpURL\":null,\"StackTraceString\":\"   at System.Runtime.Remoting.Proxies.RealProxy.HandleReturnMessage(IMessage reqMsg, IMessage retMsg)\\r\\n   at System.Runtime.Remoting.Proxies.RealProxy.PrivateInvoke(MessageData& msgData, Int32 type)\\r\\n   at IPriceLookup.GetVendorOrderPrices(OrderItemsOfOrderItem request)\\r\\n   at DN.WebServiceClients.PriceLookupWebServiceClient.<>c__DisplayClass1_0.<GetVendorOrderPrices>b__0() in S:\\\\data\\\\dmlss\\\\rlse3\\\\_Src\\\\DmlssNext\\\\WebServiceClients\\\\DN.WebServiceClients\\\\PriceLookupWebServiceClient.cs:line 33\\r\\n   at DN.WebServiceClients.WebServiceClientManager`2.ExecuteWebServiceMethod[T](Func`1 function) in S:\\\\data\\\\dmlss\\\\rlse3\\\\_Src\\\\DmlssNext\\\\WebServiceClients\\\\DN.WebServiceClients\\\\WebServiceClientManager.cs:line 121\",\"RemoteStackTraceString\":\"\\r\\nServer stack trace: \\r\\n   at System.ServiceModel.Channels.HttpChannelUtilities.ProcessGetResponseWebException(WebException webException, HttpWebRequest request, HttpAbortReason abortReason)\\r\\n   at System.ServiceModel.Channels.HttpChannelFactory`1.HttpRequestChannel.HttpChannelRequest.WaitForReply(TimeSpan timeout)\\r\\n   at System.ServiceModel.Channels.RequestChannel.Request(Message message, TimeSpan timeout)\\r\\n   at System.ServiceModel.Dispatcher.RequestChannelBinder.Request(Message message, TimeSpan timeout)\\r\\n   at System.ServiceModel.Channels.ServiceChannel.Call(String action, Boolean oneway, ProxyOperationRuntime operation, Object[] ins, Object[] outs, TimeSpan timeout)\\r\\n   at System.ServiceModel.Channels.ServiceChannelProxy.InvokeService(IMethodCallMessage methodCall, ProxyOperationRuntime operation)\\r\\n   at System.ServiceModel.Channels.ServiceChannelProxy.Invoke(IMessage message)\\r\\n\\r\\nException rethrown at [0]: \\r\\n\",\"RemoteStackIndex\":1,\"ExceptionMethod\":\"8\\nHandleReturnMessage\\nmscorlib, Version=4.0.0.0, Culture=neutral, PublicKeyToken=b77a5c561934e089\\nSystem.Runtime.Remoting.Proxies.RealProxy\\nVoid HandleReturnMessage(System.Runtime.Remoting.Messaging.IMessage, System.Runtime.Remoting.Messaging.IMessage)\",\"HResult\":-2146233087,\"Source\":\"mscorlib\",\"WatsonBuckets\":null}";

        wrapper = spy.processPwlsResponse(wrapper);

        assertNotNull(wrapper.responseDocument);
        assertEquals(0, wrapper.responseDocument.OrderItemResults.size());
    }
}
