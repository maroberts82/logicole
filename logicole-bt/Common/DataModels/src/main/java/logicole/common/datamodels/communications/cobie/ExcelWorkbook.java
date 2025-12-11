package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {

})
@XmlRootElement(name = "ExcelWorkbook")
public class ExcelWorkbook {

    @XmlElement(name = "WindowHeight")
    @XmlSchemaType(name = "unsignedShort")
    public Integer windowHeight;
    @XmlElement(name = "WindowWidth")
    @XmlSchemaType(name = "unsignedShort")
    public Integer windowWidth;
    @XmlElement(name = "WindowTopX")
    public String windowTopX;
    @XmlElement(name = "WindowTopY")
    public String windowTopY;
    @XmlElement(name = "TabRatio")
    @XmlSchemaType(name = "unsignedShort")
    public Integer tabRatio;
    @XmlElement(name = "ActiveSheet")
    @XmlSchemaType(name = "unsignedByte")
    public Short activeSheet;
    @XmlElement(name = "ProtectStructure")
    public String protectStructure;
    @XmlElement(name = "ProtectWindows")
    public String protectWindows;
    @XmlElement(name = "FirstVisibleSheet")
    public String firstVisibleSheet;
    @XmlElement(name = "RefModeR1C1")
    public String refModeR1C1;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "urn:schemas-microsoft-com:office:excel";
}
