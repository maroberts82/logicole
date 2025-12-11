import {Component, OnInit} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InventoryService} from '../../services/inventory.service';
import {NotificationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {LocationService} from '../../services/location.service';
import {PlanningService} from '../../services/planning.service';

@Component({
  selector: 'lc-inv-planning-details',
  templateUrl: './inv-planning-details.component.html'
})
export class InvPlanningDetailsComponent implements OnInit {
  private componentName: string = 'Inventory Planning Details';

  public isLvlChangeEditable: boolean = false;

  public totalOnHandQuantity: number = 0;

  public totalConsumptionQty: number = 0;

  public newLevelMethod: string = '';
  public newLevelType: string = '';
  public newLevelQty: number = 0;
  public newReorderPointQty: number = 0;

  public levelTypes: string[] = [
    'System Managed', 'Manual'
  ];

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public inventoryService: InventoryService,
              public planningService: PlanningService,
              private locationService: LocationService,
              private  notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.logger.info(this.componentName + ' component - start');
    // TODO move inventory planning to item location
    // this.newLevelMethod = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelMethod;
    // this.newLevelType = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelType;
    // this.newLevelQty = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelQty;
    // this.newReorderPointQty = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedReorderQty;
    this.computeDailyDemandRate();
    this.computeAverageLeadTime();
  }

  public computeAverageLeadTime(): void {
    // TODO need to change to use correct item location Id
    this.planningService.computeAverageLeadTime(this.inventoryService.selectedInventoryRecord.id,
      this.inventoryService.selectedInventoryRecord.itemLocations[0].itemLocationIdentifier).then(result => {
      this.logger.debug(`computeAverageLeadTime() result = ${JSON.stringify(result)}`);
    }, error => {
      this.logger.error(`Error computing Average Lead Time/Average Pipeline Days: ${error}`);
    });
  }

  public computeDailyDemandRate(): void {
    // TODO need to change to use the correct item location Id
   /* this.planningService.computeDailyDemandRate(this.inventoryService.selectedInventoryRecord.id,
      this.inventoryService.selectedInventoryRecord.itemLocations[0].itemLocationIdentifier).then(result => {
      this.logger.debug(`computeDailyDemandRate() result = ${JSON.stringify(result)}`);
    }, error => {
      this.logger.error(`Error computing Daily Demand Rate: ${error}`);
    }); */
  }

  public determineTotalOnHandQuantity() {
    this.totalOnHandQuantity = 0;
    for (let i = 0; i < this.inventoryService.selectedInventoryRecord.itemLocations.length; i++) {
      for (let j = 0; j < this.inventoryService.selectedInventoryRecord.itemLocations[i].itemStorage.length; j++) {
        this.totalOnHandQuantity += this.inventoryService.selectedInventoryRecord.itemLocations[i].itemStorage[j].onHandQty;
      }
    }
    this.logger.debug(`this.totalOnHandQuantity = ${JSON.stringify(this.totalOnHandQuantity)}`);
  }

  public isLocationEditable(): boolean {
    if (this.newLevelType !== 'Non-stocked' &&
      (this.inventoryService.selectedInventoryRecord.itemLocations[0].locationRef.name === null)) {
      return true;
    } else {
      return false;
    }
  }

  public checkLevelChange(): boolean {
    // todo
    // this.logger.info('checkLevelChange()');
    // this.logger.info('new Level Qty = ' + this.newLevelQty + ', recommended Level Qty = ' + this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelQty);

    return this.validateLevelChanges();
  }

  public validateLevelChanges(): boolean {
    this.logger.info('validateLevelChange()');

    if (this.newLevelType === 'Non-Stocked' && this.newLevelQty !== 0) {
      this.notificationService.errorMsg('Non-stocked items must have a Level Qty of zero and no Re-order Point Qty.');
      return false;
    }

    if (this.newLevelType !== 'Non-stocked' && this.newLevelType !== undefined && this.newLevelType !== null) {
      if (this.newLevelQty === 0 || this.newLevelQty === null) {
        this.notificationService.errorMsg('Stocked items must have a Level Qty greater than zero and a Re-order Point Qty.');
        return false;
      }
    }

    if (this.newLevelType !== 'Non-stocked' && this.newReorderPointQty >= this.newLevelQty) {
      // this.notificationService.errorMsg('Re-order Point Qty must be less than the Level Qty.');
      return false;
    }

    return true;
  }

  public revertToSuggestedLevel(): void {
    this.logger.info('revertToSuggestedLevel()');
    // TODO move inventory planning to item location
    // this.newLevelMethod = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelMethod;
    // this.newLevelType = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelType;
    // this.newLevelQty = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelQty;
    // this.newReorderPointQty = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedReorderQty;
  }

  public goToLevelEditMode(): void {
    this.isLvlChangeEditable = true;
    this.logger.info('goToLevelEditMode()');
  }

  public saveLevelEdit(): void {
    this.isLvlChangeEditable = false;
    this.logger.info('saveLevelEdit()');
    // TODO move inventory planning to item location
    // save the current info to prior info
    // this.inventoryService.selectedInventoryRecord.inventoryPlanning.priorLevelMethod = this.inventoryService.selectedInventoryRecord.inventoryPlanning.currentLevelMethod;
    // this.inventoryService.selectedInventoryRecord.inventoryPlanning.priorLevelType = this.inventoryService.selectedInventoryRecord.inventoryPlanning.currentLevelType;
    // this.inventoryService.selectedInventoryRecord.inventoryPlanning.priorLevelQty = this.inventoryService.selectedInventoryRecord.inventoryPlanning.currentLevelQty;
    // this.inventoryService.selectedInventoryRecord.inventoryPlanning.priorReorderQty = this.inventoryService.selectedInventoryRecord.inventoryPlanning.currentReorderQty;

    // now save the new values to current
    // this.inventoryService.selectedInventoryRecord.inventoryPlanning.currentLevelMethod = this.newLevelMethod;
    // this.inventoryService.selectedInventoryRecord.inventoryPlanning.currentLevelType = this.newLevelType;
    // this.inventoryService.selectedInventoryRecord.inventoryPlanning.currentLevelQty = this.newLevelQty;
    // this.inventoryService.selectedInventoryRecord.inventoryPlanning.currentReorderQty = this.newReorderPointQty;
  }

  public cancelLevelEdit(): void {
    this.isLvlChangeEditable = false;
    // this.logger.info('cancelLevelEdit()'); TODO move inventory planning to item location
    // this.newLevelMethod = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelMethod;
    // this.newLevelType = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelType;
    // this.newLevelQty = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedLevelQty;
    // this.newReorderPointQty = this.inventoryService.selectedInventoryRecord.inventoryPlanning.recommendedReorderQty;
  }

  public acceptLevelChange(): void {
    // TODO need to change to use correct item location Id
    this.planningService.acceptLevelChange(this.inventoryService.selectedInventoryRecord.id,
      this.inventoryService.selectedInventoryRecord.itemLocations[0].itemLocationIdentifier).then(result => {
      this.logger.debug(`acceptLevelChange() - result = ${result}`);
      this.refreshRecommendedLevelChanges();
    }, error => {
      this.logger.debug(`acceptLevelChange() - error = ${error}`);
      this.notificationService.errorMsg('Error accepting the recommended level change');
    });
  }

  public rejectLevelChange(): void {
    // TODO need to change to use correct item location Id
    this.planningService.rejectLevelChange(this.inventoryService.selectedInventoryRecord.id,
      this.inventoryService.selectedInventoryRecord.itemLocations[0].itemLocationIdentifier).then(result => {
      this.logger.debug(`rejectLevelChange() - result = ${result}`);
      this.refreshRecommendedLevelChanges();
    }, error => {
      this.logger.debug(`rejectLevelChange() - error = ${error}`);
      this.notificationService.errorMsg('Error rejectting the recommended level change');
    });
  }

  public refreshRecommendedLevelChanges() {
    this.planningService.getRecommendedLevelChanges(this.locationService.selectedInventorySystem.nodeRef.id).then(result => {
      this.logger.debug(`acceptLevelChange getRecommendedLevelChanges() - result = ${result}`);
      this.goToInventoryPlanning();
    }, error => {
      this.logger.debug(`acceptLevelChange getRecommendedLevelChanges() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Recommended Level Changes');
    });
  }

  public goToInventoryPlanning(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_PLANNING);
  }
}
