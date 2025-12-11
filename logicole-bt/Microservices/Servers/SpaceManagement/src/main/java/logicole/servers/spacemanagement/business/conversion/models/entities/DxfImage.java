package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

import java.util.ArrayList;
import java.util.List;

public class DxfImage extends DxfEntity {
    public String subclassMarker;
    public Integer classVersion;
    public DxfVertex insertionPoint;
    public DxfVertex uVector;
    public DxfVertex vVector;
    public Double imageSizePixelsU;
    public Double imageSizePixelsV;
    public String hardReferenceToImageDef;
    public Integer imageDisplayProperties;
    public Integer clippingState;
    public Integer brightnessValue;
    public Integer contrastValue;
    public Integer fadeValue;
    public String hardReferenceToImageDefReactor;
    public Integer clippingBoundaryType;
    public Integer numberOfClipBoundaryVertices;
    public List<DxfVertex> clipBoundaryVertices;

    public DxfImage() {
        clipBoundaryVertices = new ArrayList<>();
    }
}
