package logicole.common.datamodels.abi;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PackagingDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    public String enterprisePackageIdentifier;
    public String gtin;
    public List<String> otherPackageIdentifiers = new ArrayList<>();
    public String packageUnit;
    public Integer packageQuantity;
    public String gudidIdentifierType;
    public List<String> barcodes = new ArrayList<>();
    public String packageUnitText;
    public String packageUnitDescription;
    public Integer doseOrUseCount;
    public Integer innerPackMultiple;
    public List<String> nsn = new ArrayList<>();

    // Package Dimension
    public String packCubeUomCd;
    public Float packCubeVol;
    public Float packLengthDm;
    public String packLengthUomCd;
    public Float packGrossWeight;
    public String packGrossWeightUomCd;
    public Float packHeightDm;
    public String packHeightUomCd;
    public Float packWidthDm;
    public String packWidthUomCd;

    public PackagingDetail() {
    }

    public PackagingDetail(PackagingDetail source) {
        this.enterprisePackageIdentifier = source.enterprisePackageIdentifier;
        this.gtin = source.gtin;
        this.packageUnit = source.packageUnit;
        this.packageQuantity = source.packageQuantity;
        this.gudidIdentifierType = source.gudidIdentifierType;

        if (source.otherPackageIdentifiers != null) {
            this.otherPackageIdentifiers.addAll(source.otherPackageIdentifiers);
        }

        if (source.barcodes != null) {
            this.barcodes.addAll(source.barcodes);
        }

        this.packageUnitText = source.packageUnitText;
        this.packageUnitDescription = source.packageUnitDescription;
        this.doseOrUseCount = source.doseOrUseCount;
        this.innerPackMultiple = source.innerPackMultiple;

        if (source.nsn != null) {
            this.nsn.addAll(source.nsn);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PackagingDetail that = (PackagingDetail) o;
        return Objects.equals(enterprisePackageIdentifier, that.enterprisePackageIdentifier) &&
                Objects.equals(gtin, that.gtin) &&
                Objects.equals(otherPackageIdentifiers, that.otherPackageIdentifiers) &&
                Objects.equals(packageUnit, that.packageUnit) &&
                Objects.equals(packageQuantity, that.packageQuantity) &&
                Objects.equals(gudidIdentifierType, that.gudidIdentifierType) &&
                Objects.equals(barcodes, that.barcodes) &&
                Objects.equals(packageUnitText, that.packageUnitText) &&
                Objects.equals(packageUnitDescription, that.packageUnitDescription) &&
                Objects.equals(doseOrUseCount, that.doseOrUseCount) &&
                Objects.equals(innerPackMultiple, that.innerPackMultiple) &&
                Objects.equals(nsn, that.nsn) &&
                Objects.equals(packCubeUomCd, that.packCubeUomCd) &&
                Objects.equals(packCubeVol, that.packCubeVol) &&
                Objects.equals(packLengthDm, that.packLengthDm) &&
                Objects.equals(packLengthUomCd, that.packLengthUomCd) &&
                Objects.equals(packGrossWeight, that.packGrossWeight) &&
                Objects.equals(packGrossWeightUomCd, that.packGrossWeightUomCd) &&
                Objects.equals(packHeightDm, that.packHeightDm) &&
                Objects.equals(packHeightUomCd, that.packHeightUomCd) &&
                Objects.equals(packWidthDm, that.packWidthDm) &&
                Objects.equals(packWidthUomCd, that.packWidthUomCd);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enterprisePackageIdentifier, gtin, otherPackageIdentifiers, packageUnit, packageQuantity,
                gudidIdentifierType, barcodes, packageUnitText, packageUnitDescription, doseOrUseCount, innerPackMultiple, nsn,
                packCubeUomCd, packCubeVol, packLengthDm, packLengthUomCd, packGrossWeight, packGrossWeightUomCd, packHeightDm,
                packHeightUomCd, packWidthDm, packWidthUomCd);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(100);
        sb.append("{ ");
        sb.append("enterprisePackageIdentifier='");
        sb.append(enterprisePackageIdentifier);
        sb.append("', gtin='");
        sb.append(gtin);
        sb.append("', otherPackageIdentifiers='");
        sb.append(otherPackageIdentifiers.toString());
        sb.append("', packageUnit='");
        sb.append(packageUnit);
        sb.append("', packageQuantity='");
        sb.append(packageQuantity);
        sb.append("', gudidIdentifierType='");
        sb.append(gudidIdentifierType);
        sb.append("', barcodes='");
        sb.append(barcodes.toString());
        sb.append("', packageUnitText='");
        sb.append(packageUnitText);
        sb.append("', packageUnitDescription='");
        sb.append(packageUnitDescription);
        sb.append("', doseOrUseCount='");
        sb.append(doseOrUseCount);
        sb.append("', innerPackMultiple='");
        sb.append(innerPackMultiple);
        sb.append("', nsn='");
        sb.append((nsn != null) ? nsn.toString() : null);
        sb.append("', packCubeUomCd='");
        sb.append((packCubeUomCd != null) ? packCubeUomCd.toString() : null);
        sb.append("', packCubeVol='");
        sb.append((packCubeVol != null) ? packCubeVol.toString() : null);
        sb.append("', packLengthDm='");
        sb.append((packLengthDm != null) ? packLengthDm.toString() : null);
        sb.append("', packLengthUomCd='");
        sb.append((packLengthUomCd != null) ? packLengthUomCd.toString() : null);
        sb.append("', packGrossWeight='");
        sb.append((packGrossWeight != null) ? packGrossWeight.toString() : null);
        sb.append("', packGrossWeightUomCd='");
        sb.append((packGrossWeightUomCd != null) ? packGrossWeightUomCd.toString() : null);
        sb.append("', packHeightDm='");
        sb.append((packHeightDm != null) ? packHeightDm.toString() : null);
        sb.append("', packHeightUomCd='");
        sb.append((packHeightUomCd != null) ? packHeightUomCd.toString() : null);
        sb.append("', packWidthDm='");
        sb.append((packWidthDm != null) ? packWidthDm.toString() : null);
        sb.append("', packWidthUomCd='");
        sb.append((packWidthUomCd != null) ? packWidthUomCd.toString() : null);


        sb.append("' }");
        return sb.toString();
    }

}
