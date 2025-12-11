import {Component, OnInit} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvExcessService} from '../../services/inv-excess.service';
import {RouteConstants} from '@lc-constants/*';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import {InventoryService} from '../../services/inventory.service';
import * as $ from 'jquery';
import {InventorySystem} from '../../models/inv-system.model';
import {LoginService, NotificationService} from '@lc-services/*';
import {InvRecord} from '../../models/inv-record.model';
import {InvPotentialExcess} from '../../models/inv-potential-excess.model';
import {InvPotentialExcessItemStorage} from '../../models/inv-potential-excess-item-storage.model';
import {InvPotentialExcessItemLocation} from '../../models/inv-potential-excess-item-location.model';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';

@Component({
  selector: 'lc-inv-excess-report',
  templateUrl: './inv-excess-report.component.html',
  styles: []
})
export class InvExcessReportComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  // public inventoryOwners: InvOwner[] = [];
  // public searchingForInventoryOwners: boolean = false;

  public inventoryRecords: InvRecord[] = [];
  public inventoryRecordsWithDifferentOwner: InvRecord[] = [];

  public viewPotentialExcess: boolean = true;
  public viewMyOrgsExcessReports: boolean = false;

  // Potential Excess Table variables
  public gettingPotentialExcess: boolean = false;
  public collapsedPotentialExcessFlags: Array<boolean> = [];

  public sortOrderPotentialExcess: string = 'itemDescription';
  public fieldToSearchPotentialExcess: any;
  public searchFieldsPotentialExcess = [
    {field: '', label: 'Filter All Fields'},
    {field: 'itemDescription', label: 'Description'},
    {field: 'itemId', label: 'Item ID'},
  ];
  public searchTextPotentialExcess: string;

  public listStartIndexPotentialExcess: number;
  public listEndIndexPotentialExcess: number;
  public PAGE_SIZE_POTENTIAL_EXCESS: number = 10;

  public potentialExcessCardTitle: string = 'Potential Excess';
  public potentialExcessCardTitleIcon: string = 'fa fa-paper-plane';
  public potentialExcessCardShowDownload: boolean = true;
  public potentialExcessCardShowGlobalSearch: boolean = false;
  public potentialExcessCardShowRefresh: boolean = true;
  public potentialExcessCardShowHeader: boolean = true;

  // My Organization's Reported Excess table
  public gettingMyOrgsExcessReports: boolean = false;
  public collapsedMyOrgsExcessReportsFlags: Array<boolean> = [];

  public sortOrderMyOrgsExcessReports: string = 'itemDescription';
  public fieldToSearchMyOrgsExcessReports: any;
  public searchFieldsMyOrgsExcessReports = [
    {field: '', label: 'Filter All Fields'},
    {field: 'itemDescription', label: 'Description'},
    {field: 'itemId', label: 'Item ID'},
  ];
  public searchTextMyOrgsExcessReports: string;

  public listStartIndexMyOrgsExcessReports: number;
  public listEndIndexMyOrgsExcessReports: number;
  public PAGE_SIZE_MY_ORGS_EXCESS_REPORTS: number = 10;

  public myOrgsExcessReportsCardTitle: string = 'My Organization\'s Reported Excess';
  public myOrgsExcessReportsCardTitleIcon: string = 'fa fa-paper-plane';
  public myOrgsExcessReportsCardShowDownload: boolean = true;
  public myOrgsExcessReportsCardShowGlobalSearch: boolean = false;
  public myOrgsExcessReportsCardShowRefresh: boolean = true;
  public myOrgsExcessReportsCardShowHeader: boolean = true;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              public invExcessService: InvExcessService,
              public inventoryService: InventoryService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private filterOn: FilterOnPipe) {
  }

  public ngOnInit() {
    this.logger.debug(`this.loginService.getCurrentUserProfileNodeRefId() = ${JSON.stringify(this.loginService.getCurrentUserProfileNodeRefId())}`);
    this.logger.debug(`this.loginService.currentUser = ${JSON.stringify(this.loginService.currentUser)}`);

    this.sortOrderPotentialExcess = 'itemDescription';
    this.fieldToSearchPotentialExcess = this.searchFieldsPotentialExcess[0].field;
    this.listStartIndexPotentialExcess = 0;
    this.listEndIndexPotentialExcess = this.PAGE_SIZE_POTENTIAL_EXCESS;

    this.sortOrderMyOrgsExcessReports = 'itemDescription';
    this.fieldToSearchMyOrgsExcessReports = this.searchFieldsMyOrgsExcessReports[0].field;
    this.listStartIndexMyOrgsExcessReports = 0;
    this.listEndIndexMyOrgsExcessReports = this.PAGE_SIZE_MY_ORGS_EXCESS_REPORTS;

    // this.getOwners();
    this.getPotentialExcess();
    this.getMyOrgsExcessReports();
  }

  /***
   private getOwners() {
    this.searchingForInventoryOwners = true;
    this.inventoryService.getOwners().then(result => {
      this.searchingForInventoryOwners = false;
      this.inventoryOwners = result;
      this.invExcessService.selectedInventoryOwnerOnExcessView = this.inventoryOwners[0];

      this.getPotentialExcess();
      this.getMyOrgsExcessReports();
    }, error => {
      this.logger.error(`getOwners() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Owners');
      this.searchingForInventoryOwners = false;
    });
  }
   ***/

  public compareInventoryOwnersById(o1: InventorySystem, o2: InventorySystem) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  private getPotentialExcess() {
    this.gettingPotentialExcess = true;
    this.logger.debug(`this.loginService.getCurrentUserProfileNodeRefId() = ${JSON.stringify(this.loginService.getCurrentUserProfileNodeRefId())}`);
    this.invExcessService.getPotentialExcessByOrgId(this.loginService.getCurrentUserProfileNodeRefId())
      .pipe(takeUntil(this.destroy$))
      .subscribe( () => {
      this.gettingPotentialExcess = false;
      this.listStartIndexPotentialExcess = 0;
      this.listEndIndexPotentialExcess = this.PAGE_SIZE_POTENTIAL_EXCESS;
      this.setPotentialExcessCollapsedFlags();
      this.gettingPotentialExcess = false;
    });
  }

  private getMyOrgsExcessReports() {
    this.gettingMyOrgsExcessReports = true;
    this.invExcessService.getExcessReportsByOrgId(this.loginService.getCurrentUserProfileNodeRefId())
      .pipe(takeUntil(this.destroy$))
      .subscribe( () => {
      this.gettingMyOrgsExcessReports = false;

      this.listStartIndexMyOrgsExcessReports = 0;
      this.listEndIndexMyOrgsExcessReports = this.PAGE_SIZE_MY_ORGS_EXCESS_REPORTS;
      this.setMyOrgsExcessReportsCollapsedFlags();
    }, error => {
      this.logger.error(`getMyOrgsExcessReports() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching My Organization\'s Excess Reports');
      this.gettingMyOrgsExcessReports = false;
    });
  }

  public goToPotentialExcess() {
    this.viewPotentialExcess = true;
    this.viewMyOrgsExcessReports = false;
    this.getPotentialExcess();
  }

  public goToMyOrgsExcessReports() {
    this.viewPotentialExcess = false;
    this.viewMyOrgsExcessReports = true;
    this.getMyOrgsExcessReports();
  }

  public iconChangePotentialExcess(i) {
    this.collapsedPotentialExcessFlags[i] = !this.collapsedPotentialExcessFlags[i];
  }

  // This is for the expanding and collapsing icons
  public setPotentialExcessCollapsedFlags() {
    this.collapsedPotentialExcessFlags = [];
    for (let i = 0; i < this.invExcessService.getPotentialExcess().length; i++) {
      this.collapsedPotentialExcessFlags.push(true);
    }
  }

  private collapsePotentialExcess() {
    for (let i = 0; i < this.collapsedPotentialExcessFlags.length; i++) {
      $('#collapsePotentialExcess' + i).removeClass('show');
    }
  }

  public iconChangeMyOrgsExcessReports(i) {
    this.collapsedMyOrgsExcessReportsFlags[i] = !this.collapsedMyOrgsExcessReportsFlags[i];
  }

  // This is for the expanding and collapsing icons
  public setMyOrgsExcessReportsCollapsedFlags() {
    this.collapsedMyOrgsExcessReportsFlags = [];
    for (let i = 0; i < this.invExcessService.myOrgsExcessReports.length; i++) {
      this.collapsedMyOrgsExcessReportsFlags.push(true);
    }
  }

  private collapseMyOrgsExcessReports() {
    for (let i = 0; i < this.collapsedMyOrgsExcessReportsFlags.length; i++) {
      $('#collapseMyOrgsExcessReports' + i).removeClass('show');
    }
  }

  public exportClick() {
    this.logger.debug(`exportClick`);
  }

  public refreshClick() {
    this.logger.debug(`refreshClick`);
  }

  public onSearch(searchValue: string) {
    this.logger.debug(`onSearch() searchValue = ${searchValue}`);
  }

  public lcOnRefresh(refresh: string) {
    this.logger.debug(`refreshClick > ${refresh}`);
  }

  public reportExcess(potentialExcessItem: InvPotentialExcess,
                      invPotentialExcessItemLocation: InvPotentialExcessItemLocation,
                      invPotentialExcessItemStorage: InvPotentialExcessItemStorage): void {
    this.logger.debug(`reportExcess() - before potentialExcessItem = ${JSON.stringify(potentialExcessItem)}`);
    this.logger.debug(`reportExcess() - before invPotentialExcessItemLocation = ${JSON.stringify(invPotentialExcessItemLocation)}`);
    this.logger.debug(`reportExcess() - before invPotentialExcessItemStorage = ${JSON.stringify(invPotentialExcessItemStorage)}`);

    // find the right InvPotentialExcessItemStorage element to update
    for (let i = 0; i < potentialExcessItem.itemLocations.length; i++) {
      if (potentialExcessItem.itemLocations[i].itemLocationId === invPotentialExcessItemLocation.itemLocationId) {
        for (let j = 0; j < potentialExcessItem.itemLocations[i].itemStorage.length; j++) {
          if (potentialExcessItem.itemLocations[i].itemStorage[j].itemStorageId === invPotentialExcessItemStorage.itemStorageId) {
            potentialExcessItem.itemLocations[i].itemStorage[j].reportedExcessQty += potentialExcessItem.itemLocations[i].itemStorage[j].adjustmentToReportedExcessQty;
            potentialExcessItem.itemLocations[i].itemStorage[j].adjustmentToReportedExcessQty = 0;
          }
        }
      }
    }
    this.logger.debug(`reportExcess() - after potentialExcessItem = ${JSON.stringify(potentialExcessItem)}`);

    this.invExcessService.reportExcess(potentialExcessItem).then(result => {
      this.logger.debug(`reportExcess() - result = ${JSON.stringify(result)}`);
      if (result) {
        this.notificationService.successMsg('Excess item reported successfully');
      }

      /***
       // refresh Potential Excess Items and navigate back to the Potential Excess Items view
       this.invExcessService.getPotentialExcessByOrgId(this.invExcessService.getSelectedPotentialExcessItem().inventoryOwnerRef.id).then(result => {

        // also refresh My Organization's Reported Excess and navigate back to the Excess view
        this.invExcessService.getExcessReportsByOrgId(this.loginService.getCurrentUserProfileNodeRefId()).then(result => {
        }, error => {
          this.logger.error(`getExcessReportsByOrgId() - error = ${error}`);
          this.notificationService.errorMsg('Error fetching My Organization\'s Reported Excess');
        });

        this.goToExcessReport();

      }, error => {
        this.logger.error(`getPotentialExcess() - error = ${error}`);
        this.notificationService.errorMsg('Error fetching the Potential Excess');
      });
       ***/
    }, error => {
      this.logger.error(`reportExcess() - error = ${error}`);
      this.notificationService.errorMsg('Error reporting Potential Excess');
    });
  }

  public goToExcessDetails(row) {
    this.logger.debug(`row = ${JSON.stringify(row)}`);
    this.invExcessService.setSelectedPotentialExcessItem(row);

    // retrieve the data that we need for Customer Details
    this.inventoryService.getInventoryRecordsByProduct(row.enterpriseProductIdentifier).then(result => {
      // this.logger.debug(`this.loginService.currentUser.profile.currentNodeRef.id = ${JSON.stringify(this.loginService.currentUser.profile.currentNodeRef.id)}`);
      this.logger.debug(`this.loginService.getCurrentUserProfileNodeRefId() = ${JSON.stringify(this.loginService.getCurrentUserProfileNodeRefId())}`);

      // exclude the inventory records where inventoryOwnerRef.id === this.loginService.getCurrentUserProfileNodeRefId()
      this.inventoryRecordsWithDifferentOwner = [];
      this.inventoryRecords = result;
      this.logger.debug(`getInventoryRecordsByProduct() this.inventoryRecords = ${JSON.stringify(this.inventoryRecords)}`);
      for (let i = 0; i < this.inventoryRecords.length; i++) {
        if (this.inventoryRecords[i].inventorySystemRef.id !== this.loginService.getCurrentUserProfileNodeRefId()) {
          this.inventoryRecordsWithDifferentOwner.push(this.inventoryRecords[i]);
        }
      }
      this.logger.debug(`getInventoryRecordsByProduct() this.inventoryRecordsWithDifferentOwner = ${JSON.stringify(this.inventoryRecordsWithDifferentOwner)}`);
      this.invExcessService.setInventoryRecordsContainingSameProductAsSelectedPotentialExcessItem(this.inventoryRecordsWithDifferentOwner);
      this.navigationService.navigateTo(RouteConstants.INVENTORY_POTENTIAL_EXCESS_DETAILS);
    }, error => {
      this.logger.error(`getInventoryRecordsByProduct() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Records containing the same product as selected Potential Excess Item');
    });
  }

  public goToMyExcessReportDetails(row) {
    this.logger.debug(`row = ${JSON.stringify(row)}`);
    this.invExcessService.setSelectedExcessReportItem(row);
    this.navigationService.navigateTo(RouteConstants.INVENTORY_MY_EXCESS_REPORT_DETAILS);
  }
}
