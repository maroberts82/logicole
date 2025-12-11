package logicole.servers.inventory;

import logicole.apis.inventory.IPlanningMicroserviceApi;
import logicole.common.datamodels.inventory.InventoryDemand;
import logicole.common.datamodels.inventory.InventoryPipeline;
import logicole.common.datamodels.inventory.InventoryPlanning;
import logicole.common.datamodels.inventory.InventoryRecord;
import logicole.common.servers.servers.Microservice;
import logicole.servers.inventory.business.PlanningManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class PlanningMicroservice extends Microservice<PlanningManager> implements IPlanningMicroserviceApi {

    @Inject
    PlanningManager planningManager;


    public PlanningMicroservice() {
        super("Planning");
    }

    @PostConstruct
    public void postConstruct() {
        manager = planningManager;
    }

    @Override
    public List<InventoryPlanning> getRecommendedLevelChanges(String inventorySystemRefId) {
        return planningManager.getRecommendedLevelChanges(inventorySystemRefId);
    }

    @Override
    public InventoryPlanning acceptLevelChange(String inventoryRecordId, String locationId) {
        return planningManager.acceptLevelChange(inventoryRecordId, locationId);
    }

    @Override
    public InventoryPlanning rejectLevelChange(String inventoryRecordId, String locationId) {
        return planningManager.rejectLevelChange(inventoryRecordId, locationId);
    }

    @Override
    public InventoryPlanning updateDemand(String inventoryRecordId,
                                        String itemLocationIdentifier,
                                        Date demandDate,
                                        Integer demandQuantity) {
        return planningManager.updateDemand(inventoryRecordId, itemLocationIdentifier, demandDate, demandQuantity);
    }

    @Override
    public InventoryPlanning updateLeadTime(String inventoryRecordId, String itemLocationId, Date dueinDate) {
        return planningManager.updateLeadTime(inventoryRecordId, itemLocationId, dueinDate);

    }

    @Override
    public double computeAverageLeadTime(String inventoryRecordId, String locationId) {
        return planningManager.computeAverageLeadTime(inventoryRecordId, locationId);
    }

    @Override
    public double computeDailyDemandRate(InventoryPlanning planning) {
       return planningManager.computeDailyDemandRate(planning);
    }


    @Override
    public long calculateLevelQuantity(String inventoryRecordId,
                                       String locationId,
                                       boolean calculateForLog) {
        return planningManager.calculateLevelQuantity(inventoryRecordId, locationId, calculateForLog);
    }

    @Override
    public long calculateReorderQuantity(String inventoryRecordId,
                                         String locationId,
                                         boolean calculateForLog) {
        return planningManager.calculateReorderQuantity(inventoryRecordId, locationId, calculateForLog);
    }

    @Override
    public InventoryPlanning updateRecommendedLevel(String inventoryRecordId,
                                                    String locationId) {
        return planningManager.updateRecommendedLevel(inventoryRecordId, locationId);
    }

    @Override
    public InventoryPlanning createInventoryPlanning(InventoryPlanning inventoryPlanning) {
        return planningManager.createInventoryPlanning(inventoryPlanning);
    }

    @Override
    public List<InventoryPlanning> getInventoryPlanningByRecordId(String inventoryRecordId) {
        return planningManager.getInventoryPlanningByRecordId(inventoryRecordId);
    }

    @Override
    public InventoryPlanning getInventoryPlanningByRecordIdAndItemLocId(String inventoryRecordId,
                                                                        String itemLocationIdentifier) {
        return planningManager.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, itemLocationIdentifier);
    }

    @Override
    public List<InventoryPlanning> getInventoryPlanningByInventorySystemRefId(String inventorySystemId) {
        return planningManager.getInventoryPlanningByInventorySystemRefId(inventorySystemId);
    }

    @Override
    public InventoryPlanning updatePlanningRecord(InventoryPlanning planningRecordToUpdate) {
        return planningManager.updatePlanningRecord(planningRecordToUpdate);
    }

    @Override
    public boolean deletePlanningRecord(String id) {
        return planningManager.deletePlanningRecord(id);
    }

    @Override
    public InventoryPlanning getInventoryPlanningById(String inventoryPlanningId) {
        return planningManager.getInventoryPlanningById(inventoryPlanningId);
    }

    @Override
    public InventoryPlanning saveDemandPlanningInfo(String planningId, InventoryDemand updatedDemand) {
        return planningManager.saveDemandPlanningInfo(planningId, updatedDemand);
    }

    @Override
    public InventoryPlanning savePipelineInfo(InventoryPlanning planningRecordToUpdate) {
        return planningManager.savePipelineInfo(planningRecordToUpdate);
    }

    @Override
    public InventoryPlanning addPipelineInfo(String planningId, InventoryPipeline pipelineInfo) {
        return planningManager.addPipelineInfo(planningId, pipelineInfo);
    }

}
