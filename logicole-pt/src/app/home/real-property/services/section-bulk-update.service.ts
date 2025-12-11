import {Injectable} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../services/util.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {SectionService} from './section.service';
import {SectionApiService} from './section-api.service';
import {SectionSummary} from '../section/models/section-summary.model';
import {BulkUpdateResults} from '../models/bulk-update-results';

@Injectable({
  providedIn: 'root'
})
export class SectionBulkUpdateService {

  public RECORD_STATUS: string = 'Record Status';

  public nameLabel: string = 'Name';
  public recordStatusLabel: string = 'Record Status';

  public isAttributesSelected: boolean = false;
  public isRecordStatusActiveSelected: boolean = false;
  public isRecordStatusInactiveSelected: boolean = false;

  public selectedSections: SectionSummary[] = [];
  public selectedSectionIds: string[] = [];
  public sectionBulkUpdateConfirmHeaderText: string = '';
  public sectionBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              private navigationService: StateNavigationService,
              private sectionService: SectionService,
              private sectionApiService: SectionApiService) {

    this.logger.debug(`starting SectionBulkUpdateService`);
  }

  public buildSectionIds() {
    this.selectedSections = [];
    this.selectedSectionIds = [];
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      const sectionSummary: SectionSummary = new SectionSummary(this.sectionService.selectedSectionSummaries[i]);
      this.selectedSections.push(sectionSummary);
      this.selectedSectionIds.push(this.sectionService.selectedSectionSummaries[i].id);
    }
  }

  public clearBulkUpdates() {
    this.initializeSelected();
  }

  public confirmBulkUpdates() {
    const sectionIds: string[] = [];
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      sectionIds.push(this.sectionService.selectedSectionSummaries[i].id);
    }

    if (this.isRecordStatusActiveSelected) {
      this.sectionApiService.bulkSetSectionsActive(sectionIds).subscribe(result => {
        this.sectionBulkUpdateResults = new BulkUpdateResults(result);
        this.clearBulkUpdates();
        this.sectionService.refreshSectionManagementDataRequired$.next(true);
        this.goToSectionBulkUpdateResults();
      });
    } else if (this.isRecordStatusInactiveSelected) {
      this.sectionApiService.bulkSetSectionsInactive(sectionIds).subscribe(result => {
        this.sectionBulkUpdateResults = new BulkUpdateResults(result);
        this.clearBulkUpdates();
        this.sectionService.refreshSectionManagementDataRequired$.next(true);
        this.goToSectionBulkUpdateResults();
      });
    }
  }

  public initializeSelected() {
    this.isRecordStatusActiveSelected = false;
    this.isRecordStatusInactiveSelected = false;
  }

  public goToSectionBulkUpdateConfirm() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_CONFIRM);
  }

  public goToSectionBulkUpdateResults() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_RESULTS);
  }

  public goToSectionManagement() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
  }

  public setSectionBulkUpdateConfirmHeaderText() {
    this.sectionBulkUpdateConfirmHeaderText = 'Bulk Update - Confirm';
  }

  public setRecordStatus(state: string) {
    this.buildSectionIds();
    this.clearBulkUpdates();
    if (state === 'ACTIVE') {
      this.isRecordStatusActiveSelected = true;
    } else {
      this.isRecordStatusInactiveSelected = true;
    }
    this.goToSectionBulkUpdateConfirm();
  }
}
