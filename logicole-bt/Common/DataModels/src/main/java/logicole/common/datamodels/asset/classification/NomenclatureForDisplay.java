package logicole.common.datamodels.asset.classification;

import java.util.ArrayList;
import java.util.List;

public class NomenclatureForDisplay {
    
    public NomenclatureForDisplay() {}
    public NomenclatureForDisplay(Nomenclature nomenclature) {
        this.nomenclature = nomenclature;
    }
    
    public Nomenclature nomenclature;
    public List<ManufacturerRef> manufacturerRefs = new ArrayList<>();
}
