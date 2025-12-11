package logicole.servers.spacemanagement.business.cobie;

import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@ApplicationScoped
public class COBieSheetProcessorLookup extends BaseManager {
    @Inject
    private COBieInstructionSheetProcessor cobieInstructionSheetProcessor;
    @Inject
    private COBieContactSheetProcessor cobieContactSheetProcessor;
    @Inject
    private COBieFacilitySheetProcessor cobieFacilitySheetProcessor;
    @Inject
    private COBieFloorSheetProcessor cobieFloorSheetProcessor;
    @Inject
    private COBieSpaceSheetProcessor cobieSpaceSheetProcessor;
    @Inject
    private COBieZoneSheetProcessor cobieZoneSheetProcessor;
    @Inject
    private COBieTypeSheetProcessor cobieTypeSheetProcessor;
    @Inject
    private COBieComponentSheetProcessor cobieComponentSheetProcessor;
    @Inject
    private COBieSystemSheetProcessor cobieSystemSheetProcessor;
    @Inject
    private COBieSpareSheetProcessor cobieSpareSheetProcessor;
    @Inject
    private COBieResourceSheetProcessor cobieResourceSheetProcessor;
    @Inject
    private COBieJobSheetProcessor cobieJobSheetProcessor;
    @Inject
    private COBieDocumentSheetProcessor cobieDocumentSheetProcessor;
    @Inject
    private COBieAttributeSheetProcessor cobieAttributeSheetProcessor;
    @Inject
    private COBieCoordinateSheetProcessor cobieCoordinateSheetProcessor;
    @Inject
    private COBieConnectionSheetProcessor cobieConnectionSheetProcessor;
    @Inject
    private COBieIssueSheetProcessor cobieIssueSheetProcessor;
    @Inject
    private COBiePicklistsSheetProcessor cobiePicklistsSheetProcessor;

    public HashMap<String, ICOBieSheetProcessor> getSheetProcessorLookup() {
        HashMap<String, ICOBieSheetProcessor> lookup = new HashMap<>();
        for (ICOBieSheetProcessor isp : getSheetProcessorList()) {
            lookup.put(isp.getSheetName(), isp);
        }
        return lookup;
    }

    public List<ICOBieSheetProcessor> getSheetProcessorList() {
        ArrayList<ICOBieSheetProcessor> list = new ArrayList<>();
        list.add(cobieInstructionSheetProcessor);
        list.add(cobieContactSheetProcessor);
        list.add(cobieFacilitySheetProcessor);
        list.add(cobieFloorSheetProcessor);
        list.add(cobieSpaceSheetProcessor);
        list.add(cobieZoneSheetProcessor);
        list.add(cobieTypeSheetProcessor);
        list.add(cobieComponentSheetProcessor);
        list.add(cobieSystemSheetProcessor);
        list.add(cobieSpareSheetProcessor);
        list.add(cobieResourceSheetProcessor);
        list.add(cobieJobSheetProcessor);
        list.add(cobieDocumentSheetProcessor);
        list.add(cobieAttributeSheetProcessor);
        list.add(cobieCoordinateSheetProcessor);
        list.add(cobieConnectionSheetProcessor);
        list.add(cobieIssueSheetProcessor);
        list.add(cobiePicklistsSheetProcessor);

        list.sort((left, right) -> {
            return left.getSheetIndex() - right.getSheetIndex();
        });
        return list;
    }
}
