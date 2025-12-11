import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequirementsCumulativeEstimateComponent} from './requirements-cumulative-estimate.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {FacilityService} from '../../../services/facility.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {LocationHierarchyServiceMock} from '../../../services/location-hierarchy.service.mock';

describe('RequirementsCumulativeEstimateComponent', () => {
  let component: RequirementsCumulativeEstimateComponent;
  let fixture: ComponentFixture<RequirementsCumulativeEstimateComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [ RequirementsCumulativeEstimateComponent ],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
      ],

    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementsCumulativeEstimateComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.packageTotals = { designTotal: 0, workTotal: 0, temporaryFacilityCost: 0, equipmentCost: 0 };
    fixture.detectChanges();
  });

  afterEach(() => {
    loggerService = null;
    component = null;
    fixture = null;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
