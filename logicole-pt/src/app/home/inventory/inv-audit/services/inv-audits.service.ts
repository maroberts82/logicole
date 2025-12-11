import {Injectable} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {LoggerService} from 'app/services/logger/logger.service';
import {InvAudit} from '../models/inv-audit.model';
import {InvAuditTypeRef} from '../models/inv-audit-type-ref.model';
import {InvAuditCount} from '../models/inv-audit-count.model';
import {InvAuditApiService} from './inv-audit-api.service';
import {LcStatusSetting} from '@lc-common-components';
import { takeUntil } from 'rxjs/operators';
import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';
import {LocationService} from '../../services/location.service';
import { Offer } from 'app/home/order/catalog/catalog-search/models/offer.model';

@Injectable({
  providedIn: 'root'
})
export class InvAuditsService {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private serviceName: string = 'InvAuditsService';

  public invAudits: InvAudit[] = [];
  public selectedAudit: InvAudit = new InvAudit();

  public selectedCountList: InvAuditCount[] = [];
  public selectedCountStorageArea: InventoryStorageLocationRef;
  public selectedCountListStorageAreas: InventoryStorageLocationRef[] = [];
  public selectedCountListByStorageArea = {};

  public counts = {};
  public totalCounts = {};
  public countDone = {};

  public selectedLocationOptions: Array<any> = [];
  public selectedLocationRefs = {};
  public gettingLocationOptions: boolean = false;

  public statusSettings: LcStatusSetting[] = [];
  public statuses: LcStatusSetting[]  = [
    {
      label: 'Scheduled',
      value: 20,
      title: 'Physical Inventory is Scheduled',
      type: '',
      striped: false,
      animated: false,
      bold: false,
    },
    {
      label: 'In Progress',
      value: 20,
      title: 'Physical Inventory is In Progress',
      type: '',
      striped: false,
      animated: false,
      bold: false,
    },
    {
      label: 'Research',
      value: 20,
      title: 'Physical Inventory is in Research',
      type: '',
      striped: false,
      animated: false,
      bold: false,
    },
    {
      label: 'Finalize',
      value: 20,
      title: 'Physical Inventory is in Finalize',
      type: '',
      striped: false,
      animated: false,
      bold: false,
    }
  ];


  constructor(private logger: LoggerService,
              private locationService: LocationService,
              private invAuditApiService: InvAuditApiService) {
    this.logger.debug(`starting ` + this.serviceName);
  }

  public getSelectedAudit(): InvAudit {
    // this.logger.debug(`retrieved this.selectedAudit = ${JSON.stringify(this.selectedAudit)}`);
    return this.selectedAudit;
  }

  public setSelectedAudit(value: InvAudit) {
    this.selectedAudit = value;
    this.initializeStatusBar();
    // this.logger.debug(`saved this.selectedAudit = ${JSON.stringify(this.selectedAudit)}`);
  }

  public setSelectCountStorageArea(storageArea: InventoryStorageLocationRef){
    this.selectedCountStorageArea = storageArea;
  }

  public initializeStatusBar() {
    let type: string;
    this.statusSettings = [];
    let statusSetting: LcStatusSetting;

    if (this.selectedAudit.auditStatusRef.name === 'Complete') {
      type = 'success';
      statusSetting = {
        label: 'Complete',
        value: 20,
        title: 'Physical Inventory is Complete',
        type: type,
        striped: true,
        animated: true,
        bold: true
      };
    } else if (this.selectedAudit.auditStatusRef.name === 'Canceled') {
      type = 'danger';
      statusSetting = {
        label: 'Canceled',
        value: 20,
        title: 'Physical Inventory is Canceled',
        type: type,
        striped: true,
        animated: true,
        bold: true
      };
    } else {
      type = 'success';
      statusSetting = {
        label: 'Complete',
        value: 20,
        title: 'Physical Inventory is Complete',
        type: '',
        striped: false,
        animated: false,
        bold: false
      };
    }

    let stepComplete: boolean = true;
    for (let i = 0; i < this.statuses.length; i ++) {
      if (this.statuses[i].label === this.selectedAudit.auditStatusRef.name) {
        stepComplete = false;
        this.statuses[i].type = 'warning';
        this.statuses[i].striped = true;
        this.statuses[i].animated = true;
        this.statuses[i].bold = true;
      } else if (!stepComplete) {
        this.statuses[i].type = '';
        this.statuses[i].striped = false;
        this.statuses[i].animated = false;
        this.statuses[i].bold = false;
      } else {
        this.statuses[i].type = type;
        this.statuses[i].striped = true;
        this.statuses[i].animated = true;
        this.statuses[i].bold = true;
      }

      this.statusSettings.push(this.statuses[i]);
    }

    this.statusSettings.push(statusSetting);
  }

  public addItemToCountList(offer: Offer) {
    return this.invAuditApiService.addItemToCountList(this.selectedAudit.id, offer).toPromise().then(result => {
      return result;
    });
  }

  public beginInventory() {
    return this.invAuditApiService.beginInventory(this.selectedAudit).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public cancelSchedule() {
    return this.invAuditApiService.cancelSchedule(this.selectedAudit).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public completeAudit() {
    return this.invAuditApiService.completeAudit(this.selectedAudit).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public createSchedule() {
    return this.invAuditApiService.createSchedule(this.selectedAudit).toPromise().then(result => {
      this.refreshInventoryAudits();
      this.selectedAudit = result;
      return result;
    });
  }

  public refreshInventoryAudits() {
    // todo update to currentInvSystem

    this.locationService.getCurrentUserInventorySystem()
      .pipe(takeUntil(this.destroy$))
      .subscribe(system => {

        return this.invAuditApiService.getInventoryAuditsByInventorySystemId(system.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe((invAudits) => {
            this.invAudits = invAudits;
            // refresh the selected audit
            if (this.selectedAudit && this.selectedAudit.id) {
              for (const invAudit of this.invAudits) {
                if (this.selectedAudit.id === invAudit.id) {
                  this.setSelectedAudit(invAudit);
                  break;
                }
              }
            }
          });
      });
  }

  public refreshCountList() {
    this.selectedCountList = [];
    this.selectedCountListStorageAreas = [];
    this.selectedCountListByStorageArea = {};
    if (this.selectedAudit.storageArea && this.selectedAudit.storageArea.length > 0) {
      for (let i = 0; i < this.selectedAudit.storageArea.length; i++) {
        this.getCountListByStorageArea(this.selectedAudit.id, this.selectedAudit.storageArea[i].id)
          .pipe(takeUntil(this.destroy$))
          .subscribe((result) => {
          const countList: InvAuditCount[] = [];
          for (let j = 0; j < result.length; j++) {
            countList.push(result[j]);
            this.selectedCountList.push(result[j]);
          }

          if (countList.length > 0) {
            this.selectedCountListStorageAreas.push(this.selectedAudit.storageArea[i]);
            this.selectedCountListByStorageArea[this.selectedAudit.storageArea[i].id] = countList;
            if (!this.selectedCountStorageArea) {
              this.selectedCountStorageArea = this.selectedCountListStorageAreas[0];
            }
          }
        });
      }
    }
  }

  public refreshResearchList() {
    this.selectedCountList = [];
    this.selectedCountListStorageAreas = [];
    this.selectedCountListByStorageArea = {};
    if (this.selectedAudit.storageArea && this.selectedAudit.storageArea.length > 0) {
      for (let i = 0; i < this.selectedAudit.storageArea.length; i++) {
        this.getResearchListByStorageArea(this.selectedAudit.id, this.selectedAudit.storageArea[i].id)
          .pipe(takeUntil(this.destroy$))
          .subscribe((result) => {
          const countList: InvAuditCount[] = [];
          for (let j = 0; j < result.length; j++) {
            countList.push(result[j]);
            this.selectedCountList.push(result[j]);
          }

          if (countList.length > 0) {
            this.selectedCountListStorageAreas.push(this.selectedAudit.storageArea[i]);
            this.selectedCountListByStorageArea[this.selectedAudit.storageArea[i].id] = countList;
            this.calculateMissingCounts(this.selectedAudit.storageArea[i]);
            if (!this.selectedCountStorageArea) {
              this.selectedCountStorageArea = this.selectedCountListStorageAreas[0];
            }
          }
        });
      }
    }
  }

  private calculateMissingCounts(storageArea: InventoryStorageLocationRef) {
    const countList = this.selectedCountListByStorageArea[storageArea.id];
    let counts: number = 0;
    for (const count of countList) {
      if (count.researchQuantity !== null &&
        count.researchComments !== null && count.researchComments.length > 0) {
        counts++;
      }
    }

    this.totalCounts[storageArea.id] = countList.length;
    this.counts[storageArea.id] = counts;
    this.countDone[storageArea.id] = this.totalCounts[storageArea.id] === this.counts[storageArea.id];
  }

  public getCountlistByAuditId(auditId: string): Observable<InvAuditCount[]> {
    return this.invAuditApiService.getCountListByAudit(auditId);
  }

  public getCountListByStorageArea(auditId: string, storageAreaId: string): Observable<InvAuditCount[]> {
    return this.invAuditApiService.getCountListByStorageArea(auditId, storageAreaId);
  }

  public deleteAuditCount(auditCount: InvAuditCount) {
    return this.invAuditApiService.deleteAuditCount(auditCount).toPromise().then(result => {
      if (this.selectedAudit.auditStatusRef.name === 'In Progress') {
        this.refreshCountList();
      } else {
        this.refreshResearchList();
      }
      return result;
    }, error => {});
  }


  public getFinalizeListByAudit(auditId: string): Observable<InvAuditCount[]> {
    return this.invAuditApiService.getFinalizeListByAudit(auditId);
  }

  public getInventoryAuditTypes(): Observable<InvAuditTypeRef[]> {
    return this.invAuditApiService.getAuditTypes();
  }

  public getResearchListByAudit(auditId: string): Observable<InvAuditCount[]> {
    return this.invAuditApiService.getResearchListByAudit(auditId);
  }

  public getResearchListByStorageArea(auditId: string, storageAreaId: string): Observable<InvAuditCount[]> {
    return this.invAuditApiService.getResearchListByStorageArea(auditId, storageAreaId);
  }

  public saveAuditNotificationContacts() {
    return this.invAuditApiService.saveAuditNotificationContacts(this.selectedAudit).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public saveAuditPOCInfo() {
    return this.invAuditApiService.saveAuditPOCInfo(this.selectedAudit).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public saveAuditScheduleInfo() {
    return this.invAuditApiService.saveAuditScheduleInfo(this.selectedAudit).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public saveAuditScopeInfo() {
    return this.invAuditApiService.saveAuditScopeInfo(this.selectedAudit).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public saveCountListByAudit(countList: Array<InvAuditCount>) {
    return this.invAuditApiService.saveCountListByAudit(this.selectedAudit.id, countList).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public saveResearchListByAudit(researchList: Array<InvAuditCount>) {
    return this.invAuditApiService.saveResearchListByAudit(this.selectedAudit.id, researchList).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public submitResearchListByAudit(researchList: Array<InvAuditCount>) {
    return this.invAuditApiService.submitResearchListByAudit(this.selectedAudit.id, researchList).toPromise().then(result => {
      this.refreshInventoryAudits();
      return result;
    });
  }

  public transferAuditCount(auditCount: InvAuditCount) {
    return this.invAuditApiService.transferAuditCount(auditCount).toPromise().then(result => {
      if (this.selectedAudit.auditStatusRef.name === 'In Progress') {
        this.refreshCountList();
      } else {
        this.refreshResearchList();
      }
      return result;
    }, error => {});
  }
}
