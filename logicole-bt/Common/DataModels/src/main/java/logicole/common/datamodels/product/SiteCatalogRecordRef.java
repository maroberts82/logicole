package logicole.common.datamodels.product;

import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class SiteCatalogRecordRef extends ReferenceObject {
    public String enterpriseProductIdentifier;
    public String siteDodaac;
    public Integer itemSerial;
    public String itemId;
    public String shortItemDescription;
    public ABiCatalogRecordRef abiCatalogStagingRecordRef;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SiteCatalogRecordRef that = (SiteCatalogRecordRef) o;
        return Objects.equals(enterpriseProductIdentifier, that.enterpriseProductIdentifier) && Objects.equals(siteDodaac, that.siteDodaac) && Objects.equals(itemSerial, that.itemSerial) && Objects.equals(itemId, that.itemId) && Objects.equals(shortItemDescription, that.shortItemDescription) && Objects.equals(abiCatalogStagingRecordRef, that.abiCatalogStagingRecordRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), enterpriseProductIdentifier, siteDodaac, itemSerial, itemId, shortItemDescription, abiCatalogStagingRecordRef);
    }
}
