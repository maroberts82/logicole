package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;
import java.util.List;

/*
    NOTE: The XmlElement name, WOSrvNounsYype, is misspelled and must remain that way so the XML gets created as
          expected.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EquipmentExportType", propOrder = {
        "originatingData",
        "destinationData",
        "catalog",
        "externalOrg",
        "mfrDivison",
        "device",
        "deviceClass",
        "maintenancePlan",
        "woServiceType",
        "woSrvNounsType",
        "poc",
        "medicalEquipment"
})
public class EquipmentExportType {

    @XmlElement(name = "OriginatingData", required = true)
    public OriginatingDataType originatingData;
    @XmlElement(name = "DestinationData")
    public DestinationDataType destinationData;
    @XmlElement(name = "Catalog")
    public EquipmentExportType.Catalog catalog;
    @XmlElement(name = "ExternalOrg")
    public EquipmentExportType.ExternalOrg externalOrg;
    @XmlElement(name = "MfrDivison")
    public EquipmentExportType.MfrDivison mfrDivison;
    @XmlElement(name = "Device")
    public EquipmentExportType.Device device;
    @XmlElement(name = "DeviceClass")
    public EquipmentExportType.DeviceClass deviceClass;
    @XmlElement(name = "MaintenancePlan")
    public EquipmentExportType.MaintenancePlan maintenancePlan;
    @XmlElement(name = "WOServiceType")
    public EquipmentExportType.WOServiceType woServiceType;
    @XmlElement(name = "WOSrvNounsYype")
    public EquipmentExportType.WOSrvNounsType woSrvNounsType;
    @XmlElement(name = "poc")
    public EquipmentExportType.Poc poc;
    @XmlElement(name = "MedicalEquipment", required = true)
    public EquipmentExportType.MedicalEquipment medicalEquipment;
    @XmlAttribute(name = "exportTime", required = true)
    @XmlSchemaType(name = "dateTime")
    public String exportTime;
    @XmlAttribute(name = "exportHost", required = true)
    public String exportHost;
    @XmlAttribute(name = "exportInstance", required = true)
    public String exportInstance;
    @XmlAttribute(name = "exportType")
    public ExportFileType exportType;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class Catalog {

        @XmlElement(name = "ROW")
        public List<CatalogRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class Device {

        @XmlElement(name = "ROW")
        public List<DeviceRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class DeviceClass {

        @XmlElement(name = "ROW")
        public List<DeviceClassRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class ExternalOrg {

        @XmlElement(name = "ROW")
        public List<ExternalOrgRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class MaintenancePlan {

        @XmlElement(name = "ROW")
        public List<MaintenancePlanType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class MedicalEquipment {

        @XmlElement(name = "ROW", required = true)
        public List<MedicalEquipmentRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class MfrDivison {

        @XmlElement(name = "ROW")
        public List<MfrDivisionRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class Poc {

        @XmlElement(name = "ROW")
        public List<PocRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class WOServiceType {

        @XmlElement(name = "ROW")
        public List<WOServiceTypeRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class WOSrvNounsType {

        @XmlElement(name = "ROW")
        public List<WOSrvNounsTypeRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;

    }
}