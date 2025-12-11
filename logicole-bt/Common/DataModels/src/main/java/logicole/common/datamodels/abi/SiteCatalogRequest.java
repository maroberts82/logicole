package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SiteCatalogRequest implements Serializable {
    private String requestId;
    private String requestType;
    private String siteCatalogId;
    private String enterpriseItemIdentifier;
    private String tlammCatalogSeqId;
    private String deleteInd;
    private String dodaac;
    private Date siteCatalogLastSyncTime;

    public SiteCatalogRequest() {
    }

    public SiteCatalogRequest(String requestId, String requestType, String siteCatalogId, String enterpriseItemIdentifier) {
        this.requestId = requestId;
        this.requestType = requestType;
        this.siteCatalogId = siteCatalogId;
        this.enterpriseItemIdentifier = enterpriseItemIdentifier;
    }

    public static SiteCatalogRequest create(String requestId, String requestType, String siteCatalogId, String enterpriseItemIdentifier) {
        return new SiteCatalogRequest(requestId, requestType, siteCatalogId, enterpriseItemIdentifier);
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getSiteCatalogId() {
        return siteCatalogId;
    }

    public void setSiteCatalogId(String siteCatalogId) {
        this.siteCatalogId = siteCatalogId;
    }

    public String getEnterpriseItemIdentifier() {
        return enterpriseItemIdentifier;
    }

    public void setEnterpriseItemIdentifier(String enterpriseItemIdentifier) {
        this.enterpriseItemIdentifier = enterpriseItemIdentifier;
    }

    public String getTlammCatalogSeqId() {
        return tlammCatalogSeqId;
    }

    public void setTlammCatalogSeqId(String tlammCatalogSeqId) {
        this.tlammCatalogSeqId = tlammCatalogSeqId;
    }

    public String getDeleteInd() {
        return deleteInd;
    }

    public void setDeleteInd(String deleteInd) {
        this.deleteInd = deleteInd;
    }

    public String getDodaac() {
        return dodaac;
    }

    public void setDodaac(String dodaac) {
        this.dodaac = dodaac;
    }

    public Date getSiteCatalogLastSyncTime() {
        return siteCatalogLastSyncTime;
    }

    public void setSiteCatalogLastSyncTime(Date siteCatalogLastSyncTime) {
        this.siteCatalogLastSyncTime = siteCatalogLastSyncTime;
    }
}
