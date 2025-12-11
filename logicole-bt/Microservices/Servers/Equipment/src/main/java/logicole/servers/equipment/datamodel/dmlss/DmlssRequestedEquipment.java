package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssRequestedEquipment implements Serializable {
    private static final long serialVersionUID = 1L;
    public String catalogId;
    public String description;
    public Boolean isFoundInCatalog;
    public String manufacturer;
    public String model;
    public String nomenclature;
    public String deviceCode;
    public String otherSystemRequired;
    public Float unitCost;
}
