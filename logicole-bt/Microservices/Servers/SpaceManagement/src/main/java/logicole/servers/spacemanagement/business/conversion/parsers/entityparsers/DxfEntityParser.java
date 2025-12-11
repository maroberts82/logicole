package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.converters.ConversionUtility;
import logicole.servers.spacemanagement.business.conversion.models.DxfBlock;
import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfAttDef;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfOtherEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfText;
import logicole.servers.spacemanagement.business.conversion.models.sections.DxfEntitiesSection;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class DxfEntityParser {
    private DxfPolyLineParser dxfPolyLineParser = new DxfPolyLineParser();
    private DxfLwPolyLineParser dxfLwPolyLineParser = new DxfLwPolyLineParser();
    private DxfTextParser dxfTextParser = new DxfTextParser();
    private DxfLineParser dxfLineParser = new DxfLineParser();
    private DxfCircleParser dxfCircleParser = new DxfCircleParser();
    private DxfArcParser dxfArcParser = new DxfArcParser();
    private DxfEllipseParser dxfEllipseParser = new DxfEllipseParser();
    private DxfAttDefParser dxfAttDefParser = new DxfAttDefParser();
    private DxfInsertParser dxfInsertParser = new DxfInsertParser();
    private DxfHatchParser dxfHatchParser = new DxfHatchParser();
    private DxfImageParser dxfImageParser = new DxfImageParser();
    private DxfViewportParser dxfViewportParser = new DxfViewportParser();

    public DxfGroup parseEntities(DxfParser p) {
        List<DxfEntity> entities = new ArrayList<>();
        DxfGroup grp = addToEntitiesList(p, entities);
        DxfEntitiesSection entitiesSection = p.getDxfDocument().entitiesSection;
        entitiesSection.entities.addAll(entities);
        for (DxfEntity entity : entities) {
            String id = ConversionUtility.getHandleId(entity.handle);
            entitiesSection.entityLookup.put(id, entity);
            addEntityToLayerLookup(entity, entitiesSection.layerLookup);
            String layerName = entity.layerName;
            if ((entity instanceof DxfText) && (!entitiesSection.textLayers.contains(layerName))) {
                entitiesSection.textLayers.add(layerName);
            }
            if ((entity instanceof DxfAttDef) && (!entitiesSection.attDefLayers.contains(layerName))) {
                entitiesSection.attDefLayers.add(layerName);
            }
        }
        return grp;
    }

    public DxfGroup parseEntities(DxfParser p, DxfBlock block) {
        List<DxfEntity> entities = new ArrayList<DxfEntity>();
        DxfGroup grp = addToEntitiesList(p, entities);
        block.entities.addAll(entities);
        return grp;
    }

    protected DxfGroup addToEntitiesList(DxfParser p, List<DxfEntity> entities) {
        DxfGroup grp = p.getNextGroup();
        while (true) {
            if (p.atEndOfFile()) {
                break;
            }
            String val = grp.value.toString();
            p.onSubsectionChanged(val);
            switch (val) {
                case "POLYLINE":
                    grp = dxfPolyLineParser.parsePolyLine(p, entities);
                    break;
                case "LWPOLYLINE":
                    grp = dxfLwPolyLineParser.parseLwPolyLine(p, entities);
                    break;
                case "TEXT":
                    grp = dxfTextParser.parseText(p, entities);
                    break;
                case "LINE":
                    grp = dxfLineParser.parseLine(p, entities);
                    break;
                case "CIRCLE":
                    grp = dxfCircleParser.parseCircle(p, entities);
                    break;
                case "ARC":
                    grp = dxfArcParser.parseArc(p, entities);
                    break;
                case "ELLIPSE":
                    grp = dxfEllipseParser.parseEllipse(p, entities);
                    break;
                case "ATTDEF":
                    grp = dxfAttDefParser.parseAttributeDefinition(p, entities);
                    break;
                case "INSERT":
                    grp = dxfInsertParser.parseInsert(p, entities);
                    break;
                case "HATCH":
                    grp = dxfHatchParser.parseHatch(p, entities);
                    break;
                case "IMAGE":
                    grp = dxfImageParser.parseImage(p, entities);
                    break;
                case "VIEWPORT":
                    grp = dxfViewportParser.parseViewport(p, entities);
                    break;
                case "SHAPE":
                case "3DFACE":
                case "3DSOLID":
                case "ACAD_PROXY_ENTITY":
                case "ARCALIGNEDTEXT":
                case "ATTRIB":
                case "BODY":
                case "DIMENSION":
                case "LEADER":
                case "MLINE":
                case "MTEXT":
                case "OLEFRAME":
                case "OLE2FRAME":
                case "POINT":
                case "RAY":
                case "REGION":
                case "RTEXT":
                case "SEQEND":
                case "SOLID":
                case "SPLINE":
                case "TOLERANCE":
                case "TRACE":
                case "VERTEX":
                case "WIPEOUT":
                case "XLINE":
                default:
                    DxfOtherEntity entity = new DxfOtherEntity();
                    entity.entityType = val;
                    while (true) {
                        grp = p.getNextGroup();
                        if (grp.code == 0) {
                            entities.add(entity);
                            break;
                        } else {
                            entity.groups.add(grp);
                        }
                    }
                    break;
            }
            if ((grp.isGroup(0, "ENDSEC")) || (grp.isGroup(0, "ENDBLK"))) {
                grp = p.rewindToPreviousGroup();
                break;
            }
        }
        return grp;
    }

    protected void addEntityToLayerLookup(DxfEntity entity, Map<String, List<DxfEntity>> layerLookup) {
        String layerName = entity.layerName;
        List<DxfEntity> entityList = layerLookup.computeIfAbsent(layerName, key -> new ArrayList<>());
        entityList.add(entity);
    }
}
