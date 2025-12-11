package logicole.servers.realpropertysection;

import logicole.apis.realpropertysection.ISectionLookupMicroserviceApi;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtype;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeHierarchy;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeUnit;
import logicole.common.datamodels.realpropertysection.lookupdata.PaintType;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realpropertysection.business.SectionLookupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class SectionLookupMicroservice extends Microservice implements ISectionLookupMicroserviceApi {

    public SectionLookupMicroservice() {
        super("Real Property Section Lookup");
    }

    @Inject
    private SectionLookupManager sectionLookupManager;

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = sectionLookupManager;
    }

    @Override
    public List<PaintType> getAllPaintTypes() {
        return sectionLookupManager.getAllPaintTypes();
    }

    @Override
    public List<ComponentSubtype> getAllComponentSubtypes() {
        return sectionLookupManager.getAllComponentSubtypes();
    }

    @Override
    public List<ComponentSubtypeUnit> getAllComponentSubtypeUnits() {
        return sectionLookupManager.getAllComponentSubtypeUnits();
    }

    @Override
    public PaintType createNewPaintType(PaintType paintType) {
        return sectionLookupManager.createNewPaintType(paintType);
    }

    @Override
    public ComponentSubtype createComponentSubtype(ComponentSubtype componentSubtype) {
        return sectionLookupManager.createComponentSubtype(componentSubtype);
    }

    @Override
    public ComponentSubtypeUnit createComponentSubtypeUnit(ComponentSubtypeUnit componentSubtypeUnit) {
        return sectionLookupManager.createComponentSubtypeUnit(componentSubtypeUnit);
    }

    @Override
    public PaintType updatePaintType(PaintType paintType) {
        return sectionLookupManager.updatePaintType(paintType);
    }

    @Override
    public ComponentSubtype updateComponentSubtype(ComponentSubtype componentSubtype) {
        return sectionLookupManager.updateComponentSubtype(componentSubtype);
    }

    @Override
    public ComponentSubtypeUnit updateComponentSubtypeUnit(ComponentSubtypeUnit componentSubtypeUnit) {
        return sectionLookupManager.updateComponentSubtypeUnit(componentSubtypeUnit);
    }

    @Override
    public boolean deletePaintType(String id) {
        return sectionLookupManager.deletePaintType(id);
    }

    @Override
    public boolean deleteComponentSubtype(String id) {
        return sectionLookupManager.deleteComponentSubtype(id);
    }

    @Override
    public boolean deleteComponentSubtypeUnit(String id) {
        return sectionLookupManager.deleteComponentSubtypeUnit(id);
    }

    @Override
    public PaintType getPaintTypeById(String id) {
        return sectionLookupManager.getPaintTypeById(id);
    }

    @Override
    public ComponentSubtype getComponentSubtypeById(String id) {
        return sectionLookupManager.getComponentSubtypeById(id);
    }

    @Override
    public ComponentSubtypeUnit getComponentSubtypeUnitById(String id) {
        return sectionLookupManager.getComponentSubtypeUnitById(id);
    }

    @Override
    public ComponentSubtype getComponentSubtypeByDescription(String description) {
        return sectionLookupManager.getComponentSubtypeByDescription(description);
    }

    @Override
    public ComponentSubtypeUnit getComponentSubtypeUnitByDescription(String description) {
        return sectionLookupManager.getComponentSubtypeUnitByDescription(description);
    }

    @Override
    public PaintType getPaintTypeByType(String type) {
        return sectionLookupManager.getPaintTypeByType(type);
    }

    @Override
    public ComponentSubtypeHierarchy getComponentSubtypeHierarchyById(@QueryParam("id") String id) {
        return sectionLookupManager.getComponentSubtypeHierarchyById(id);
    }

    @Override
    public List<ComponentSubtypeHierarchy> getComponentSubtypeHierarchies() {
        return sectionLookupManager.getComponentSubtypeHierarchies();
    }

    @Override
    public ComponentSubtypeHierarchy createComponentSubtypeHierarchy(ComponentSubtypeHierarchy componentSubtypeHierarchy) {
        return sectionLookupManager.createComponentSubtypeHierarchy(componentSubtypeHierarchy);
    }

    @Override
    public ComponentSubtypeHierarchy updateComponentSubtypeHierarchy(ComponentSubtypeHierarchy componentSubtypeHierarchy) {
        return sectionLookupManager.updateComponentSubtypeHierarchy(componentSubtypeHierarchy);
    }

    @Override
    public boolean deleteComponentSubtypeHierarchy(@QueryParam("id") String id) {
        return sectionLookupManager.deleteComponentSubtypeHierarchy(id);
    }
}
