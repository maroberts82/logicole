import {Component, OnDestroy} from '@angular/core';
import {RequirementsService} from '../../../services/requirements.service';
import {Observable, Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {Requirement} from '../../models/requirement.model';
import {map, takeUntil, tap} from 'rxjs/operators';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityService} from '../../../services/facility.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {FacilitySummary} from '../../../models/facility-summary.model';
import {RequirementSummary} from '../../models/requirement-summary.model';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {Facility} from '../../../models/facility.model';
import {LocationHierarchy, RealPropertyBase} from '../../../common/real-property.base';
import {FacilityRef} from '../../../models/facility-ref.model';
import {FacilityContainer, LocationHierarchyContainer} from '../../../models/location-hierarchy.container';
import {mapOrgRefIdAndName} from '../../../common/real-property-utils';

export interface PackageTotals {
  designTotal: number;
  workTotal: number;
  temporaryFacilityCost: number;
  equipmentCost: number;
}

@Component({
  selector: 'requirement-base',
  template: ``
})
// eslint-disable-next-line @angular-eslint/component-class-suffix
export class RequirementBase extends RealPropertyBase implements OnDestroy {
  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public loadingLocationHierarchy: boolean = false;
  public facilitySummaries: FacilitySummary[];
  public loadingFacilities: boolean;
  public facilitySummary: FacilitySummary = new FacilitySummary();
  public selectedFacility: Facility;

  constructor(public requirementsService: RequirementsService,
              public utilService: UtilService,
              public notificationService: NotificationService,
              public facilityService: FacilityService,
              public facilityApiService: FacilityApiService,
              public installationSiteService: InstallationSiteService,
              public installationSiteApiService: InstallationSiteApiService,
              public locationHierarchyService: LocationHierarchyService) {
    super();
  }

  protected getPackageTotals(packageListRequirements: Requirement[] = []): PackageTotals {
    const packageTotals: PackageTotals = { designTotal: 0, workTotal: 0, temporaryFacilityCost: 0, equipmentCost: 0 };

    packageListRequirements.forEach(requirement => {
      packageTotals.designTotal = packageTotals.designTotal + requirement.estimateDesignAmt;
      packageTotals.workTotal = packageTotals.workTotal + requirement.estimateWorkAmt;
      packageTotals.temporaryFacilityCost = packageTotals.temporaryFacilityCost + requirement.temporaryFacilityCostAmt;
      packageTotals.equipmentCost = packageTotals.equipmentCost + requirement.equipmentCostAmt;
    });
    return packageTotals;
  }

  public loadFacilitySummaries(rpsuid: string): Observable<FacilitySummary[]> {
    return this.locationHierarchyService.getFacilitySummaries(rpsuid, this.destroy$)
      .pipe(
        tap(facilitySummaries => {
          this.facilitySummaries = facilitySummaries;
        })
      );
  }

  protected getRequirementsList(requirementSelections?: RequirementSummary[]): Observable<Requirement[]> {
    return this.requirementsService.getRequirementsList(requirementSelections)
      .pipe(
        tap(requirementList => {
          this.requirementsService.associatedRequirementsForPackage = requirementList;
        }),
        takeUntil(this.destroy$)
      );
  }

  protected getFacilitySummaryFromMeasurement(): Observable<FacilitySummary> {
    return this.locationHierarchyService.getPrimaryFacilityMeasurement(this.facilityService.selectedFacility.id)
      .pipe(
        map(facilityMeasurement => {
          const managedByNodeRef = (this.facilityService.selectedFacility.managedByNodeRef) ? this.facilityService.selectedFacility.managedByNodeRef : null;
          if (managedByNodeRef) {
            managedByNodeRef.orgIdAndName = mapOrgRefIdAndName(managedByNodeRef);
          }
          return new FacilitySummary({
            facilityType: this.facilityService.selectedFacility.facilityTypeRef.name,
            primaryUnitOfMeasureValue: facilityMeasurement.value,
            primaryUnitOfMeasurEuomCode: facilityMeasurement.uomCode,
            managedByNodeRef: managedByNodeRef
          } as FacilitySummary);
        })
      );
  }

  public updateLocationHierarchyContainer(requirement: Requirement, locationHierarchies?: LocationHierarchy[]): LocationHierarchyContainer {
    return {
      installation: {
        name: this.installationSiteService.currentInstallation.name,
        installation: this.installationSiteService.currentInstallation,
      },
      site: {
        name: `${this.installationSiteService.currentSite.rpsuid} - ${this.installationSiteService.currentSite.name}`,
        site: this.installationSiteService.currentSite,
      },
      facility: this.getFacilityContainerFromLoc(locationHierarchies, requirement),
    };
  }

  private getFacilityContainerFromLoc(locationHierarchies: LocationHierarchy[], requirement: Requirement): FacilityContainer[] | FacilityContainer {
    if (locationHierarchies && locationHierarchies.length > 0) {
      const facilityContainers: FacilityContainer[] = [];
      locationHierarchies.forEach(loc => {
        const facilityContainer: FacilityContainer = {
          name: `${loc.facility.facilityNumber} - ${loc.facility.name}`,
          facilityRef: {
            id: loc.facility.id,
            facilityNumber: loc.facility.facilityNumber,
            name: loc.facility.name,
            siteDodaac: loc.facility.siteDodaac,
            hashValue: null,
          }
        };
        facilityContainers.push(facilityContainer);
      });
      return (facilityContainers.length === 1) ? facilityContainers[0] : facilityContainers;
    } else {
      const facilityRef: FacilityRef = requirement.facilityRef;
      return (facilityRef) ? { name: `${facilityRef.facilityNumber} - ${facilityRef.name}`, facilityRef: facilityRef, } : null;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
