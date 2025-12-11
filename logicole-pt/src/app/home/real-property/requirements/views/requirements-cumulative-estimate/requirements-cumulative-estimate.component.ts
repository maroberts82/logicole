import {Component, Input} from '@angular/core';
import {RequirementsService} from '../../../services/requirements.service';
import {NotificationService} from '../../../../../services/core';
import {FacilityService} from '../../../services/facility.service';
import {UtilService} from '../../../../../services/util.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {PackageTotals, RequirementBase} from '../common/requirement.base';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';

@Component({
  selector: 'lc-requirements-cumulative-estimate',
  templateUrl: './requirements-cumulative-estimate.component.html',
})
export class RequirementsCumulativeEstimateComponent extends RequirementBase {
  @Input() public packageTotals: PackageTotals;

  constructor(public notificationService: NotificationService,
              public facilityService: FacilityService,
              public utilService: UtilService,
              public sidePanelService: SidePanelService,
              public requirementsService: RequirementsService,
              public installationSiteApiService: InstallationSiteApiService,
              public installationSiteService: InstallationSiteService,
              public facilityApiService: FacilityApiService,
              public locationHierarchyService: LocationHierarchyService) {
    super(requirementsService, utilService, notificationService, facilityService, facilityApiService, installationSiteService, installationSiteApiService, locationHierarchyService);
  }

  public trackById(index, requirement) {
    return requirement.id;
  }
}
