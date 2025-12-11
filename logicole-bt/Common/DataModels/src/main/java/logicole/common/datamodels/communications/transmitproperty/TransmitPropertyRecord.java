package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransmitPropertyRecord extends PersistedEntity {
    public Integer connectionTimeoutSeconds;
    public Integer callMaximumTimeoutSeconds;
    public Integer readTimeoutSeconds;
    public Integer writeTimeoutSeconds;
    public Integer httpRetries;
    public Integer cachedDmlssAuthTokenExpirationOffset;
    public Boolean externalCommsInd;
    public String transportLayerSecurityProtocol;
    public String maximoUrl;
    public Boolean maximoEnabled;
    public String dmlssDbUrlPattern;
    public String dmlssAuthTokenUrlPattern;
    public String dmlssAuthTokenRequestBody;
    public Boolean useCachedAuthTokens;
    public List<TransmitHeaderField> dmlssAuthTokenHeaders = new ArrayList<>();
    public List<TransmitHeaderField> dmlssRestApiHeaders = new ArrayList<>();
    public String dmlssEhrPlaceOrderApiUrlPattern;
    public List<TransmitHeaderField> dmlssEhrPlaceOrderApiHeaders = new ArrayList<>();
    public List<TransmitHeaderField> genesisEhrSendStatusApiHeaders = new ArrayList<>();
    public DaasProperties daasProperties;
    public String ssoSapTewlsUrl;
    public Integer ssoSapTewlsHttpRetries;
}