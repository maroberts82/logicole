package logicole.servers.inventory.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.inventory.*;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.inventory.dao.InventorySystemDao;
import logicole.servers.inventory.dao.InventoryRecordDao;
import logicole.servers.inventory.dao.InventoryPlanningDao;
import logicole.common.general.exception.ApplicationException;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PlanningManager extends BaseManager {

    @Inject
    InventoryRecordDao inventoryRecordDao;
    @Inject
    private DateUtil dateUtil;
    @Inject
    InventorySystemDao inventorySystemDao;
    @Inject
    InventoryPlanningDao planningDao;

    private static final String MONTH_YEAR_PATTERN = "MMM YYYY";

    public List<InventoryPlanning> getRecommendedLevelChanges(String inventorySystemRefId) {
        return planningDao.getRecommendedLevelChanges(inventorySystemRefId);
    }

      public InventoryPlanning acceptLevelChange(String inventoryRecordId, String locationId) {
         InventoryPlanning inventoryPlanning =
                 planningDao.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, locationId);

         if (inventoryPlanning != null) {
             inventoryPlanning.priorLevelType = inventoryPlanning.currentLevelType;
             inventoryPlanning.priorLevel = inventoryPlanning.currentLevel;
             inventoryPlanning.priorReorder = inventoryPlanning.currentReorder;

             // Set the new values
             inventoryPlanning.currentLevelType = inventoryPlanning.recommendedLevelType;
             inventoryPlanning.currentLevel = inventoryPlanning.recommendedLevel;
             inventoryPlanning.currentReorder = inventoryPlanning.recommendedReorder;

             inventoryPlanning.recommendedDate = null;
             inventoryPlanning.recommendedLevelType = null;
             inventoryPlanning.recommendedLevel = 0;
             inventoryPlanning.recommendedReorder = 0;
         } else {
            throw new ApplicationException("Cannot find the Inventory Planning record.");
         }
          return planningDao.update(inventoryPlanning);
    }

    public InventoryPlanning rejectLevelChange(String inventoryRecordId, String locationId) {
      InventoryPlanning planningRecord = planningDao.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, locationId);

      if (planningRecord != null) {
          planningRecord.recommendedDate = null;
          planningRecord.recommendedLevelType = null;
          planningRecord.recommendedLevel = 0;
          planningRecord.recommendedReorder = 0;
      } else {
          throw new ApplicationException("Cannot find the Inventory Planning Record.");
      }

      return planningDao.update(planningRecord);
    }

    public InventoryPlanning updateDemand(String inventoryRecordId, String itemLocationIdentifier, Date demandDate, Integer demandQuantity){
        Boolean demandRecordFound = false;

        InventoryRecord invRecord = inventoryRecordDao.findById(inventoryRecordId);
        InventoryPlanning planningRecord = planningDao.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, itemLocationIdentifier);

        if (planningRecord == null) {
           planningRecord = createOrUpdatePlanningRecord(invRecord, itemLocationIdentifier);
        }

        Calendar demandcal = Calendar.getInstance();
        demandcal.setTime(demandDate);
        Integer demandYear = demandcal.get(Calendar.YEAR);
        Integer demandMonth = demandcal.get(Calendar.MONTH);
        SimpleDateFormat dateStrFormatter = new SimpleDateFormat(MONTH_YEAR_PATTERN);
        String demandDateStr = dateStrFormatter.format(demandDate);


        // Only one demand record per year and month...
        List<InventoryDemand> demandList = planningRecord.inventoryDemand;

        // Update the demand quantity.
        if(demandList != null ) {
            for (InventoryDemand demandRecord : demandList) {
                Date demandListDate = demandRecord.demandDate;
                Integer demandListQuantity = demandRecord.demandQty;

                Calendar cal = Calendar.getInstance();

                cal.setTime(demandListDate);
                Integer demandListyear = cal.get(Calendar.YEAR);
                Integer demandListMonth = cal.get(Calendar.MONTH);

                if ((demandListyear.equals(demandYear)) && (demandListMonth.equals(demandMonth))) {
                    demandRecord.demandDate = demandDate;
                    demandRecord.demandQty = demandListQuantity + demandQuantity;
                    demandRecordFound = true;
                    break;
                }
            }
        }

        // insert the demand record if not found.
        if (!demandRecordFound) {
            InventoryDemand newDemand = new InventoryDemand();
            // capture history begin date
            if (planningRecord.historyBeginDate == null) {
                planningRecord.historyBeginDate = new Date();
            }
            newDemand.demandDate = demandDate;
            newDemand.demandQty = demandQuantity;
            newDemand.demandDateStr = demandDateStr;

            if (demandList != null) {
                demandList.add(newDemand);
            } else {
                demandList = new ArrayList<>();
                demandList.add(newDemand);
            }
            planningRecord.inventoryDemand = demandList;
        }

        twentyFourMonthCheck(planningRecord);
        // if the record found, increment the quantity, else insert a new one...
        return planningDao.update(planningRecord);
    }

    public InventoryPlanning updateLeadTime(String inventoryRecordId, String itemLocationId, Date dueinDate){

        InventoryRecord invRecord = inventoryRecordDao.findById(inventoryRecordId);
        InventoryPlanning planningRecord = planningDao.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, itemLocationId);
        if (planningRecord == null) {
            planningRecord = createOrUpdatePlanningRecord(invRecord, itemLocationId);
        }
            // determine the leadtime from duein date to receipt date.
            long pipelineTime = dateUtil.getDaysSince(dueinDate);

            List<InventoryPipeline> pipelineList = planningRecord.inventoryPipeline;

            if (pipelineTime > 0) {
                // Insert the current pipeline data...
                InventoryPipeline pipelineRecord = new InventoryPipeline();
                pipelineRecord.pipelineDate = dueinDate;
                pipelineRecord.pipelineTime = Math.toIntExact(pipelineTime);

                if (pipelineList != null) {
                    pipelineList.add(pipelineRecord);
                } else {
                    pipelineList = new ArrayList<>();
                    pipelineList.add(pipelineRecord);
                }

                planningRecord.inventoryPipeline = pipelineList;
            }
            // TODO:Keep only 6 entries of pipeline data...
            planningRecord = planningDao.update(planningRecord);
        return planningRecord;
    }

    public InventoryPlanning createOrUpdatePlanningRecord(InventoryRecord record,
                                                      String itemLocationId) {
        InventorySystem system = inventorySystemDao.getSystemByCurrentNodeId(record.inventorySystemRef.organizationId);
        InventoryPlanning returnedRecord = new InventoryPlanning();
        if (system.inventoryPlanningConfiguration.equalsIgnoreCase("Item")) {
            List<InventoryPlanning> planningList = planningDao.getInventoryPlanningByRecordId(record.getId());
            if (planningList.isEmpty()) {
                returnedRecord.itemLocationIdentifiersList = new ArrayList<>();
                returnedRecord.itemLocationIdentifiersList.add(itemLocationId);
                returnedRecord.inventoryRecordRef = new InventoryRecordRef();
                returnedRecord.inventoryRecordRef.inventorySystemRef = record.inventorySystemRef;
                returnedRecord.inventoryRecordRef.id = record.getId();
                returnedRecord.inventoryRecordRef.recordStatus = record.recordStatus;
               returnedRecord = planningDao.insert(returnedRecord);
            } else {
                planningList.get(0).itemLocationIdentifiersList.add(itemLocationId);
              returnedRecord = planningDao.update(planningList.get(0));
            }
        } else if (system.inventoryPlanningConfiguration.equalsIgnoreCase("Location")) {
            returnedRecord.itemLocationIdentifiersList = new ArrayList<>();
            returnedRecord.itemLocationIdentifiersList.add(itemLocationId);
            returnedRecord.inventoryRecordRef = new InventoryRecordRef();
            returnedRecord.inventoryRecordRef.inventorySystemRef = record.inventorySystemRef;
            returnedRecord.inventoryRecordRef.id = record.getId();
            returnedRecord.inventoryRecordRef.recordStatus = record.recordStatus;
            returnedRecord = planningDao.insert(returnedRecord);
        }
       return returnedRecord;
    }

    public double computeDailyDemandRate(InventoryPlanning planning) {
        double dailyDemandRate = 0;
        Integer dailyDemandMonths = 0;
        Date demandStartDate = null;
        Date demandEndDate = null;
        Date historyBeginDate = null;

        historyBeginDate = planning.historyBeginDate;

        if (historyBeginDate == null) {
            return 0;
        }

        // Find number of months between today and history begin date...
        Integer numberOfMonths = dateUtil.getMonthsBetween(historyBeginDate, new Date());

        // if there are less than 1 month of data, then return 0; not enough data to calculate.
        if (numberOfMonths < 1) {
            return 0;
        }

        // if there are more than 12 months, then take the last 12 months of data.
        if (numberOfMonths > 12) {
            dailyDemandMonths = 12;
            demandStartDate = dateUtil.subtractMonths(12);
        } else {
            dailyDemandMonths = numberOfMonths;
            demandStartDate = historyBeginDate;
        }

       // demandEndDate = new Date();
        demandEndDate = dateUtil.subtractMonths(1);
        // Get the demand data from the past 12 months
        List<InventoryDemand> demandList = planning.inventoryDemand;
        double totalDemandQuantity = 0;

        for (InventoryDemand demandRecord : demandList) {
            if ((demandRecord.demandDate.after(demandStartDate)) && (demandRecord.demandDate.before(demandEndDate))) {
               totalDemandQuantity += demandRecord.demandQty;
            }
        }

        if ((totalDemandQuantity > 0) && (dailyDemandMonths < 12)) {
            dailyDemandRate = (totalDemandQuantity / (dailyDemandMonths * 30));
        } else if ((totalDemandQuantity > 0) && (dailyDemandMonths == 12)) {
            dailyDemandRate = (totalDemandQuantity / 365);
        }

        DecimalFormat df = new DecimalFormat("0.000");
        df.setRoundingMode(RoundingMode.CEILING);
        dailyDemandRate = Double.parseDouble(df.format(dailyDemandRate));

        return dailyDemandRate;
    }

    public double computeAverageLeadTime(String inventoryRecordId, String locationId) {
        double averageLeadTime = 0d;
        int totalPipelineTime = 0;
        int pipelineCount = 0;
        InventoryPlanning planning = planningDao.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, locationId);

        if (!Objects.isNull(planning)) {
            List<InventoryPipeline> pipelineList = planning.inventoryPipeline;

            // Take the last 6 pipeline data to compute...
            if (pipelineList != null) {
                for (InventoryPipeline pipeline : pipelineList) {
                    pipelineCount++;
                    totalPipelineTime += pipeline.pipelineTime;
                    if (pipelineCount == 6) {
                        break;
                    }
                }
            }

            // if no pipeline info or not sufficient pipeline data, then use the Default lead days...
            if ((totalPipelineTime == 0) || (pipelineCount < 6)) {
                InventorySystem inventorySystem = inventorySystemDao.findById(planning.inventoryRecordRef.inventorySystemRef.getId());
                averageLeadTime = inventorySystem.defaultInventoryDays;
            } else {
                if (pipelineCount > 0) {
                    averageLeadTime = totalPipelineTime / pipelineCount;
                }
            }
        }

        return averageLeadTime;
    }

    public int calculateLevelQuantity(String inventoryRecordId, String locationId, boolean calculateForLog) {
        double calculatedLevel = 0d;

        InventoryRecord invRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (invRecord != null) {
            InventorySystem inventorySystem = inventorySystemDao.findById(invRecord.inventorySystemRef.id);

            Integer operatingLevelDays = inventorySystem.operatingLevelDays;
            Integer safetyLevelDays = inventorySystem.safetyLevelDays;
            Integer defaultInventoryDays = inventorySystem.defaultInventoryDays;
            InventoryPlanning planning = getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, locationId);

            Double dailyDemandRate = computeDailyDemandRate(planning);
            Double averagePipeline = computeAverageLeadTime(inventoryRecordId, locationId);

            if (dailyDemandRate > 0) {
                if (calculateForLog) {
                    //  Log Level Qty=DailyDemandRate* ( Operating Level Days + Safety Level days + Avg Pipeline)
                    calculatedLevel = (dailyDemandRate * (operatingLevelDays + safetyLevelDays + averagePipeline));
                } else {
                    calculatedLevel = dailyDemandRate * defaultInventoryDays;
                }
            }
        }

        return (int)Math.round(calculatedLevel);
    }

    public int calculateReorderQuantity(String inventoryRecordId, String locationId, boolean calculateForLog) {
        double calculatedReorderQty = 0d;

        InventoryRecord invRecord = inventoryRecordDao.findById(inventoryRecordId);

        if (invRecord != null) {
            InventorySystem inventorySystem = inventorySystemDao.findById(invRecord.inventorySystemRef.id);

            Integer safetyLevelDays = inventorySystem.safetyLevelDays;
            Integer defaultInventoryDays = inventorySystem.defaultInventoryDays;
            InventoryPlanning planning = getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, locationId);

            //  Log Reorder Qty=DailyDemandRate * ( Safety Level days + Avg Pipeline)
            Double dailyDemandRate = computeDailyDemandRate(planning);
            Double averagePipeline = computeAverageLeadTime(inventoryRecordId, locationId);

            if (dailyDemandRate > 0) {
                if (calculateForLog) {
                    calculatedReorderQty = (dailyDemandRate * (safetyLevelDays + averagePipeline));
                } else {
                    calculatedReorderQty = dailyDemandRate * defaultInventoryDays;  // TODO: May need to revisit this calculation again.
                }
            }
        }

        return (int)Math.round(calculatedReorderQty);
    }

    public InventoryPlanning updateRecommendedLevel(String inventoryRecordId, String locationId) {
        boolean calculateForLog = false;
        int recommendedLevelQty = 0;
        int recommendedReorderQty = 0;
        ELevelingType recommendedLevelType;


        InventoryPlanning inventoryPlanning = getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, locationId);
        if (!Objects.isNull(inventoryPlanning)) {
        InventorySystem inventorySystem = inventorySystemDao.findById(inventoryPlanning.inventoryRecordRef.inventorySystemRef.id);

        //TODO: Find out a inventory system is log or customer...
        if (inventorySystem.materialOwnershipType == EStockOwnership.LOGISTICS) {
            calculateForLog = true;
        }

            recommendedLevelQty = calculateLevelQuantity(inventoryRecordId, locationId, calculateForLog );
            recommendedReorderQty = calculateReorderQuantity(inventoryRecordId, locationId, calculateForLog);

            // TODO: Get the business rules to apply CORE=>STATIC or STATIC=>CORE.
            if (recommendedLevelQty > 0) {
                recommendedLevelType = ELevelingType.SYSTEM; // "System Managed";
            } else {
                recommendedLevelType = ELevelingType.MANUAL; // "Manual";
            }

            inventoryPlanning.recommendedLevelType = recommendedLevelType;
            inventoryPlanning.recommendedLevel = recommendedLevelQty;
            inventoryPlanning.recommendedReorder = recommendedReorderQty;
            inventoryPlanning.recommendedDate = new Date();

            inventoryPlanning = planningDao.update(inventoryPlanning);

        } else {
            throw new ApplicationException("Cannot find the Inventory Planning Record.");
        }
        return inventoryPlanning;
    }

    public InventoryPlanning createInventoryPlanning(InventoryPlanning inventoryPlanning) {
       return planningDao.insert(inventoryPlanning);
    }

    public List<InventoryPlanning> getInventoryPlanningByRecordId(String inventoryRecordId) {
        return planningDao.getInventoryPlanningByRecordId(inventoryRecordId);
    }

    public InventoryPlanning getInventoryPlanningByRecordIdAndItemLocId(String inventoryRecordId,
                                                                        String itemLocationIdentifier) {
        return planningDao.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, itemLocationIdentifier);
    }

    public List<InventoryPlanning> getInventoryPlanningByInventorySystemRefId(String inventorySystemId) {
        List<InventoryPlanning> planningList = planningDao.getInventoryPlanningByInventorySystemRefId(inventorySystemId);
        for (InventoryPlanning planning : planningList) {
            twentyFourMonthCheck(planning);
            planningDao.update(planning);
        }
        return planningList;
    }

    public InventoryPlanning updatePlanningRecord(InventoryPlanning planningRecordToUpdate) {
        twentyFourMonthCheck(planningRecordToUpdate);
        return planningDao.update(planningRecordToUpdate);
    }

    public boolean deletePlanningRecord(String id) {
        boolean successfulDeletion = false;
        if (!StringUtil.isEmptyOrNull(id)) {
            planningDao.deleteById(id);
            successfulDeletion = true;
        }
        return successfulDeletion;
    }

    public InventoryPlanning getInventoryPlanningById(String inventoryPlanningId) {
       InventoryPlanning planning = planningDao.findById(inventoryPlanningId);
       if ( planning == null) {
           throw new ApplicationException("Inventory Planning record not found.");
       }
       return planning;
    }

    public InventoryPlanning saveDemandPlanningInfo(String planningId, InventoryDemand updatedDemand) {
        InventoryPlanning planning = planningDao.findById(planningId);
        for (InventoryDemand demand : planning.inventoryDemand) {
            if (updatedDemand.demandDateStr.equalsIgnoreCase(demand.demandDateStr)) {
                    demand.demandDateStr = updatedDemand.demandDateStr;
                    demand.demandDate = updatedDemand.demandDate;
                    demand.demandQty = updatedDemand.demandQty;
                    break;
            }
        }
        twentyFourMonthCheck(planning);
        return planningDao.update(planning);
    }

    public InventoryPlanning savePipelineInfo(InventoryPlanning planningRecordToUpdate) {
        InventoryPlanning planning = planningDao.findById(planningRecordToUpdate.getId());

        planning.inventoryPipeline = planningRecordToUpdate.inventoryPipeline;
        return planningDao.update(planning);
    }

    public InventoryPlanning addPipelineInfo(String planningId, InventoryPipeline pipelineInfo) {
        InventoryPlanning  planning = planningDao.findById(planningId);
        List <InventoryPipeline> pipelineList = planning.inventoryPipeline;

        if (pipelineList == null) {
            pipelineList = new ArrayList<>();
            pipelineList.add(pipelineInfo);
        } else {
            pipelineList.add(pipelineInfo);
        }

        planning.inventoryPipeline = pipelineList;
        return planningDao.update(planning);
    }

    private int calculateTotalUsage(List<InventoryDemand> demandList) {
      int totalUsage = 0;
      if (!demandList.isEmpty()) {
          for (InventoryDemand demand : demandList) {
              // current month
              SimpleDateFormat dateStrFormatter = new SimpleDateFormat(MONTH_YEAR_PATTERN);
              Date demandDate = new Date();
              String currentDateStr = dateStrFormatter.format(demandDate);
              if (demand.demandDateStr.equalsIgnoreCase(currentDateStr)) {
                  totalUsage += demand.demandQty;
              } else {
                  totalUsage += 0;
              }

              // Get previous months amounts
              for (int i = 1; i < 24; i++) {
                  Date previousDate = dateUtil.subtractMonths(demandDate, i);
                  String previousDateStr = dateStrFormatter.format(previousDate);

                  if (demand.demandDateStr.equalsIgnoreCase(previousDateStr)) {
                     totalUsage += demand.demandQty;
                  } else {
                      totalUsage += 0;
                  }
              }
          }
      }
      return totalUsage;
    }

    private int calculateAnnualUsage(List<InventoryDemand> demandList) {

        int annualUsage = 0;

        if (!demandList.isEmpty()) {
            for (InventoryDemand demand : demandList) {
                // current month
                SimpleDateFormat dateStrFormatter = new SimpleDateFormat(MONTH_YEAR_PATTERN);
                Date demandDate = new Date();
                String currentDateStr = dateStrFormatter.format(demandDate);
                if (demand.demandDateStr.equalsIgnoreCase(currentDateStr)) {
                    annualUsage += demand.demandQty;
                } else {
                    annualUsage += 0;
                }

            // Get previous months amounts
                for (int i = 1; i < 12; i++) {
                    Date previousDate = dateUtil.subtractMonths(demandDate, i);
                    String previousDateStr = dateStrFormatter.format(previousDate);

                    if (demand.demandDateStr.equalsIgnoreCase(previousDateStr)) {
                        annualUsage += demand.demandQty;
                    } else {
                        annualUsage += 0;
                    }
                }
            }
        }
        return annualUsage;
    }

    private MonetaryValue computeAnnualSales(double dailyDemandRate, String inventoryRecordId) {
        InventoryRecord record = inventoryRecordDao.findById(inventoryRecordId);
        MonetaryValue annualSales;
        double price;
        double sales = 0d;

        if (Objects.nonNull(record)) {
            price = record.movingAverageCost != null ? record.movingAverageCost.getDoubleVal() : 0d;
            sales = (dailyDemandRate * 365 * price);
        }

        annualSales = new MonetaryValue(sales);
        return annualSales;
    }

    private InventoryPlanning twentyFourMonthCheck(InventoryPlanning planning) {
        List<InventoryDemand> demandList = new ArrayList<>();

        Comparator<InventoryDemand> demandComparator = (InventoryDemand o1, InventoryDemand o2) -> {
            if (o1.demandDate == null || o2.demandDate == null) {
                return 0;
            }
            return o1.demandDate.compareTo(o2.demandDate);
        };

        if (planning.inventoryDemand != null) {
            for (InventoryDemand usage : planning.inventoryDemand) {
                Date currentDate = new Date();
                Date previousDate = dateUtil.subtractMonths(currentDate, 24);
                if (usage.demandDate.after(previousDate) && usage.demandDate.before(currentDate)) {
                    demandList.add(usage);
                }
            }
        }

        Collections.sort(demandList, demandComparator);
        planning.inventoryDemand = demandList;
        planning.annualUsage = calculateAnnualUsage(planning.inventoryDemand);
        planning.totalUsage = calculateTotalUsage(planning.inventoryDemand);
        planning.dailyDemandRate = computeDailyDemandRate(planning);
        planning.annualSales = computeAnnualSales(planning.dailyDemandRate, planning.inventoryRecordRef.getId());
        return planning;
    }
}
