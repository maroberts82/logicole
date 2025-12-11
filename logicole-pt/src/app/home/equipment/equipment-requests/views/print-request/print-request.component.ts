import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {RequestApiService} from '../../services/request-api.service';
import {RequestService} from '../../services/request.service';
import {RequestSection} from '../../constants/request-section';
import {Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-print-content',
  templateUrl: './print-request.component.html'
})
export class PrintRequestComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private currentUser: CurrentUserProfile = new CurrentUserProfile();
  public criticalCodes: Array<any>;

  public requestInformationName = RequestSection.REQUEST_INFORMATION;
  public customerInformationName = RequestSection.CUSTOMER_INFORMATION;
  public equipmentInformationName = RequestSection.EQUIPMENT_INFORMATION;
  public suggestedSourcesName = RequestSection.SUGGESTED_SOURCES;
  public compAccSupInfoName = RequestSection.COMP_ACC_SUP_PARTS;
  public trainingInfoName = RequestSection.TRAINING_INFORMATION;
  public facilityInformationName = RequestSection.FACILITY_INFORMATION;
  public maintenanceInformationName = RequestSection.MAINTENANCE_INFORMATION;
  public technologyInformationName = RequestSection.TECHNOLOGY_INFORMATION;
  public safetyInformationName = RequestSection.SAFETY_INFORMATION;
  public acquisitionInformationName = RequestSection.ACQUISITION_INFORMATION;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              public permissionService: PermissionService,
              public requestService: RequestService,
              public requestApiService: RequestApiService,
              public sidePanelService: SidePanelService) {
    this.ngOnInit();
    this.currentUser = this.loginService.getCurrentUser();
  }

  public ngOnInit() {
    this.loadCriticalityCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadCriticalityCodes() {
    this.requestApiService.getCriticalCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
      this.criticalCodes = response[0].criticalCodes;
      if (!this.criticalCodes || !this.criticalCodes[0]) {
        console.log('%s - Error getting criticality codes');
        this.notificationService.errorMsg('Error loading criticality codes');
      }
    }, error => {
      console.log('%s - Error getting criticality codes');
      this.notificationService.errorMsg('Error loading criticality codes');
    });
  }

  public print() {
    window.print();
  }

  public getCustomerNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.customerInformationName);
  }

  public getRequestNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.requestInformationName);
  }

  public getEquipmentNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.equipmentInformationName);
  }

  public getSuggestedSourceNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.suggestedSourcesName);
  }

  public getComAccSupNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.compAccSupInfoName);
  }

  public getTrainingNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.trainingInfoName);
  }

  public getFacilityNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.facilityInformationName);
  }

  public getMaintenanceNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.maintenanceInformationName);
  }

  public getTechnologyNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.technologyInformationName);
  }

  public getSafetyNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.safetyInformationName);
  }

  public getAcquisitionNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.acquisitionInformationName);
  }
}
