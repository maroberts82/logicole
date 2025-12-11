package logicole.common.datamodels.asset.minimumessentialcharacteristics;

import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

public class MinimumEssentialCharacteristicsRef extends ReferenceObject {
    public String jsn;
    public String nomenclature;
    public String description;

    public MinimumEssentialCharacteristicsRef(){}

    public MinimumEssentialCharacteristicsRef(String id, String jsn, String nomenclature, String description) {
        this.id = id;
        this.jsn = jsn;
        this.nomenclature = nomenclature;
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MinimumEssentialCharacteristicsRef that = (MinimumEssentialCharacteristicsRef) o;
        return Objects.equals(jsn, that.jsn) && Objects.equals(nomenclature, that.nomenclature) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), jsn, nomenclature, description);
    }
}
