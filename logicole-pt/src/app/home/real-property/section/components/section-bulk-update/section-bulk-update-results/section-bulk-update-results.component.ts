import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {SectionBulkUpdateService} from '../../../../services/section-bulk-update.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SectionService} from '../../../../services/section.service';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-section-bulk-update-results',
  templateUrl: './section-bulk-update-results.component.html',
  styles: []
})
export class SectionBulkUpdateResultsComponent implements OnInit {

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public sectionService: SectionService,
              public sectionBulkUpdateService: SectionBulkUpdateService,
              private permissionService: PermissionService) { }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_RESULTS)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
    }
  }

  public getSectionName(failedSectionId): string {
    let failedSectionName: string = '';
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      if (this.sectionService.selectedSectionSummaries[i].id === failedSectionId) {
        failedSectionName = this.sectionService.selectedSectionSummaries[i].sectionName;
      }
    }
    return failedSectionName;
  }

  public getInstallYear(failedSectionId): string {
    let failedInstallYear: string = '';
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      if (this.sectionService.selectedSectionSummaries[i].id === failedSectionId) {
        failedInstallYear = this.sectionService.selectedSectionSummaries[i].installYear;
      }
    }
    return failedInstallYear;
  }

  public getFacilityName(failedSectionId): string {
    let failedFacilityName: string = '';
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      if (this.sectionService.selectedSectionSummaries[i].id === failedSectionId) {
        failedFacilityName = this.sectionService.selectedSectionSummaries[i].facility;
      }
    }
    return failedFacilityName;
  }

  public getFacilitySystem(failedSectionId): string {
    let failedFacilitySystemName: string = '';
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      if (this.sectionService.selectedSectionSummaries[i].id === failedSectionId) {
        failedFacilitySystemName = this.sectionService.selectedSectionSummaries[i].system;
      }
    }
    return failedFacilitySystemName;
  }

  public getFacilitySubsystem(failedSectionId): string {
    let failedFacilitySubsystemName: string = '';
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      if (this.sectionService.selectedSectionSummaries[i].id === failedSectionId) {
        failedFacilitySubsystemName = this.sectionService.selectedSectionSummaries[i].subsystem;
      }
    }
    return failedFacilitySubsystemName;
  }

  public getAssemblyCategory(failedSectionId): string {
    let failedAssemblyCategory: string = '';
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      if (this.sectionService.selectedSectionSummaries[i].id === failedSectionId) {
        failedAssemblyCategory = this.sectionService.selectedSectionSummaries[i].assemblyCategory;
      }
    }
    return failedAssemblyCategory;
  }

  public getComponentSubtype(failedSectionId): string {
    let failedComponentSubtype: string = '';
    for (let i = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
      if (this.sectionService.selectedSectionSummaries[i].id === failedSectionId) {
        failedComponentSubtype = this.sectionService.selectedSectionSummaries[i].componentSubtypeRef.description;
      }
    }
    return failedComponentSubtype;
  }

  public goToSectionManagement() {
    // this.spaceBulkUpdateService.spaceBulkUpdateResults = new RoomBulkUpdateResults();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
  }
}
