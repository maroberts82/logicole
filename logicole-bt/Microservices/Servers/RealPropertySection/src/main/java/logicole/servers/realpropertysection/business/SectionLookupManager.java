package logicole.servers.realpropertysection.business;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtype;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeHierarchy;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeUnit;
import logicole.common.datamodels.realpropertysection.lookupdata.PaintType;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.business.BaseManager;
import logicole.servers.realpropertysection.dao.sectionlookup.ComponentSubtypeDao;
import logicole.servers.realpropertysection.dao.sectionlookup.ComponentSubtypeHierarchyDao;
import logicole.servers.realpropertysection.dao.sectionlookup.ComponentSubtypeUnitDao;
import logicole.servers.realpropertysection.dao.sectionlookup.PaintTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class SectionLookupManager extends BaseManager {

    @Inject
    PaintTypeDao paintTypeDao;

    @Inject
    ComponentSubtypeDao componentSubtypeDao;

    @Inject
    ComponentSubtypeUnitDao componentSubtypeUnitDao;

    @Inject
    ComponentSubtypeHierarchyDao subtypeHierarchyDao;

    public List<PaintType> getAllPaintTypes() {
        return  paintTypeDao.findAll();
    }

    public List<ComponentSubtype> getAllComponentSubtypes() { return componentSubtypeDao.findAll(); }

    public List<ComponentSubtypeUnit> getAllComponentSubtypeUnits() { return componentSubtypeUnitDao.findAll(); }

    public PaintType createNewPaintType(PaintType paintType) { return paintTypeDao.insert(paintType); }

    public ComponentSubtype createComponentSubtype(ComponentSubtype componentSubtype) {
        return componentSubtypeDao.insert(componentSubtype);
    }

    public ComponentSubtypeUnit createComponentSubtypeUnit(ComponentSubtypeUnit componentSubtypeUnit) {
        return componentSubtypeUnitDao.insert(componentSubtypeUnit);
    }

    public PaintType updatePaintType(PaintType paintType) { return paintTypeDao.update(paintType); }

    public ComponentSubtype updateComponentSubtype(ComponentSubtype componentSubtype) {
        return componentSubtypeDao.update(componentSubtype);
    }

    public ComponentSubtypeUnit updateComponentSubtypeUnit(ComponentSubtypeUnit componentSubtypeUnit) {
        return componentSubtypeUnitDao.update(componentSubtypeUnit);
    }

    public boolean deletePaintType(String id) {
        paintTypeDao.deleteById(id);
        return true;
    }

    public boolean deleteComponentSubtype(String id) {
        componentSubtypeDao.deleteById(id);
        return true;
    }

    public boolean deleteComponentSubtypeUnit(String id) {
        componentSubtypeUnitDao.deleteById(id);
        return true;
    }

    public PaintType getPaintTypeById(String id) { return paintTypeDao.findById(id); }

    public ComponentSubtype getComponentSubtypeById(String id) { return componentSubtypeDao.findById(id); }

    public ComponentSubtypeUnit getComponentSubtypeUnitById(String id) { return componentSubtypeUnitDao.findById(id); }

    public ComponentSubtype getComponentSubtypeByDescription(String description) { return componentSubtypeDao.findByDescription(description); }

    public ComponentSubtypeUnit getComponentSubtypeUnitByDescription(String description) { return componentSubtypeUnitDao.findByDescription(description); }

    public PaintType getPaintTypeByType(String type) { return paintTypeDao.findByType(type); }

    public ComponentSubtypeHierarchy getComponentSubtypeHierarchyById(String id) {
        return subtypeHierarchyDao.findById(id);
    }

    public List<ComponentSubtypeHierarchy> getComponentSubtypeHierarchies() {
        return subtypeHierarchyDao.findAll();
    }

    public ComponentSubtypeHierarchy createComponentSubtypeHierarchy(ComponentSubtypeHierarchy componentSubtypeHierarchy) {
        return subtypeHierarchyDao.insert(componentSubtypeHierarchy);
    }

    public ComponentSubtypeHierarchy updateComponentSubtypeHierarchy(ComponentSubtypeHierarchy componentSubtypeHierarchy) {
        return subtypeHierarchyDao.update(componentSubtypeHierarchy);
    }

    public boolean deleteComponentSubtypeHierarchy(String id) {
        subtypeHierarchyDao.deleteById(id);
        return true;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = componentSubtypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ComponentSubType(s)", refObjectName, id, count);

                count = subtypeHierarchyDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ComponentSubTypeHierarchy(s)", refObjectName, id, count);

                count = componentSubtypeUnitDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ComponentSubTypeUnit(s)", refObjectName, id, count);

                count = paintTypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} PaintType(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update Requirement data reference", refObjectName);
                break;
        }
    }
}
