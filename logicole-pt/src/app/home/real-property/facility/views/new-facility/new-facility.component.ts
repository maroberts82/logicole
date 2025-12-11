import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {FacilityDetailsComponent} from '../facility-details/facility-details.component';
import {Facility} from '../../../models/facility.model';
import {FacilityClassification} from '../../../models/facility-classification.model';
import {FacilityHeader} from '../../../models/facility-header.model';
import {Site} from '../../../models/site.model';
import {FacilityStructural} from '../../../models/facility-structural.model';
import {FacilityMeasurement} from '../../../models/facility-measurement.model';
import {FacilityOccupancy} from '../../../models/facility-occupancy.model';
import {FacilityService} from '../../../services/facility.service';
import {NotificationService} from '@lc-services/*';
import {CategoryCode} from '../../../models/category-code.model';

@Component({
  selector: 'new-facility',
  templateUrl: './new-facility.component.html',
  styles: []
})
export class NewFacilityComponent implements OnInit {

  @ViewChild('newFacilityDetails', { static: true }) public newFacilityDetails: FacilityDetailsComponent;

  public newFacility: Facility = new Facility();
  public selectedSiteEdit: Site = new Site();
  public selectedSiteDodaac: string = '';
  public facilityHeaderEdit: FacilityHeader = new FacilityHeader();
  public facilityClassificationEdit: FacilityClassification = new FacilityClassification();
  public facilityMeasurementEdit: FacilityMeasurement[] = [];
  public facilityOccupancyEdit: FacilityOccupancy[] = [];
  public facilityStructuralEdit: FacilityStructural = new FacilityStructural();

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              public facilityService: FacilityService) {
  }

  public ngOnInit() {
    // make sure these get initialized to empty
    this.facilityService.currentPtFacilityAllocations = [];
    this.facilityService.currentPtFacilityConfigurations = [];
    this.facilityService.currentPtFacilityFunctions = [];

    this.facilityService.currentFacilityMeasurements = [];
    this.facilityService.currentFacilityOccupancies = [];
    this.facilityService.currentFacilityAssetReviews = [];
    this.facilityService.currentFacilityPermits = [];

    this.facilityService.fullCategoryCode = new CategoryCode();
    this.facilityService.facilityMeasurementEdit = [];

    this.facilityService.rpimAsset = null;
  }

  public cancelCreateFacility() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT);
  }

  public createFacility() {
    if (this.allChildComponentsAreValid()) {
      this.retrieveDataFromChildComponents();
      this.facilityService.createFacility(this.selectedSiteEdit.rpsuid, this.newFacility).subscribe(createdFacility => {
        this.facilityService.selectedFacility = createdFacility;
        this.notificationService.successMsg('Facility ' + this.facilityService.selectedFacility.name + ' has been created');

        this.newFacilityDetails.facilityCore.facilityMeasurement.save();
        this.newFacilityDetails.facilityCore.facilityOccupancy.save();
        this.newFacilityDetails.facilitySpace.facilityAllocation.save();
        this.newFacilityDetails.facilitySpace.facilityConfiguration.save();

        this.facilityService.determineRetrievedCategoryCode(this.facilityClassificationEdit.categoryCodeId);
        this.facilityService.determineRetrievedRpaDesignCategoryCode(this.facilityClassificationEdit.rpaDesignCategoryId);

        // refresh Facility Summaries list
        this.facilityService.refreshFacilityManagementDataRequired$.next(true);

        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_VIEW);
      }, error => {
        this.notificationService.errorMsg('Facility ' + this.facilityService.selectedFacility.name + ' could not be created');
      });
    }
  }

  private allChildComponentsAreValid(): boolean {
    let valid: boolean = false;
    // check one child component at a time - so errors are caught in user-friendly top-to-bottom order
    if (this.newFacilityDetails.isValid()) {
      if (this.newFacilityDetails.facilityCore.facilityClassification.isValid()) {
        if (this.newFacilityDetails.facilityCore.facilityMeasurement.isValid()) {
          if (this.newFacilityDetails.facilityCore.facilityOccupancy.isValid()) {
            if (this.newFacilityDetails.facilityCore.facilityStructural.isValid()) {
              if (this.newFacilityDetails.facilitySpace.facilityAllocation.isValid()) {
                if (this.newFacilityDetails.facilitySpace.facilityConfiguration.isValid()) {
                  valid = true;
                } else {
                  valid = false;
                }
              } else {
                valid = false;
              }
            } else {
              valid = false;
            }
          } else {
            valid = false;
          }
        } else {
          valid = false;
        }
      } else {
        valid = false;
      }
    } else {
      valid = false;
    }
    return valid;
  }

  private retrieveDataFromChildComponents() {
    // initialize
    this.selectedSiteEdit = new Site();
    this.selectedSiteDodaac = '';
    this.facilityHeaderEdit = new FacilityHeader();
    this.facilityClassificationEdit = new FacilityClassification();
    this.facilityMeasurementEdit = [];
    this.facilityOccupancyEdit = [];
    this.facilityStructuralEdit = new FacilityStructural();

    this.selectedSiteEdit = new Site(this.newFacilityDetails.getSelectedSiteEdit());
    this.selectedSiteDodaac = this.newFacilityDetails.getSelectedSiteDodaac();
    this.facilityHeaderEdit = this.newFacilityDetails.getFacilityHeaderEdit();
    this.facilityClassificationEdit = this.newFacilityDetails.facilityCore.facilityClassification.getFacilityClassificationEdit();
    this.facilityMeasurementEdit = this.newFacilityDetails.facilityCore.facilityMeasurement.getFacilityMeasurementEdit();
    this.facilityOccupancyEdit = this.newFacilityDetails.facilityCore.facilityOccupancy.getFacilityOccupancyEdit();
    this.facilityStructuralEdit = this.newFacilityDetails.facilityCore.facilityStructural.getFacilityStructuralEdit();

    // build up the newFacility
    this.newFacility.siteRef.rpsuid = this.selectedSiteEdit.rpsuid;
    this.newFacility.facilityNumber = this.facilityHeaderEdit.facilityNumber;
    this.newFacility.name = this.facilityHeaderEdit.name;
    this.newFacility.facilityTypeRef = this.facilityClassificationEdit.facilityTypeRef;
    this.newFacility.yearBuilt = this.facilityHeaderEdit.yearBuilt;
    this.newFacility.siteDodaac = this.selectedSiteDodaac;
    this.newFacility.isPrimaryFacility = this.facilityHeaderEdit.isPrimaryFacility;
    this.newFacility.managedByNodeRef = this.facilityHeaderEdit.managedByNodeRef;

    this.newFacility.categoryCodeId = this.facilityClassificationEdit.categoryCodeId;
    this.newFacility.constructionTypeRef = this.facilityStructuralEdit.constructionTypeRef;
    this.newFacility.facilityRpuid = this.facilityHeaderEdit.facilityRpuid;

    this.newFacility.rpaTypeRef = this.facilityClassificationEdit.rpaTypeRef;
    this.newFacility.rpaInterestTypeRef = this.facilityHeaderEdit.rpaInterestTypeRef;
    this.newFacility.rpaOperationalStatusRef = this.facilityHeaderEdit.rpaOperationalStatusRef;
    this.newFacility.rpaPlacedInServiceDate = null;
    this.newFacility.floorsAboveGroundQty = this.facilityStructuralEdit.floorsAboveGroundQty;
    this.newFacility.floorsBelowGroundQty = this.facilityStructuralEdit.floorsBelowGroundQty;
    this.newFacility.rpaDesignCategoryId = this.facilityClassificationEdit.rpaDesignCategoryId;
    this.newFacility.rpaHistoricStatusRef = this.facilityStructuralEdit.rpaHistoricStatusRef;
    this.newFacility.rpaHistoricStatusDate = this.facilityStructuralEdit.rpaHistoricStatusDate;

    this.newFacility.rpaConstructMaterialRef = this.facilityStructuralEdit.rpaConstructMaterialRef;

    this.newFacility.adaComplianceRef = this.facilityStructuralEdit.adaComplianceRef;
    this.newFacility.isHandicappedAccessible = this.facilityStructuralEdit.isHandicappedAccessible;
    this.newFacility.isFacilityActive = this.facilityHeaderEdit.isFacilityActive;


    this.newFacility.attachments = [];
    this.newFacility.notes = [];

    // delete the properties added to the Facility model for PT-only use
    delete this.newFacility.retrievedCategoryCode;
    delete this.newFacility.retrievedRpaDesignCategoryCode;

    // set a variable that is needed when we switch back to Facility View mode - used by alternative breadcrumbs
    this.facilityService.selectedSiteOnFacilityManagementView = this.selectedSiteEdit;
  }
}
