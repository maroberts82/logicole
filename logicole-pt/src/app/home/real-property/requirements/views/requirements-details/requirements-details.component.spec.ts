import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';

import {RequirementsDetailsComponent} from './requirements-details.component';
import {LoggerService} from '@lc-logger-service';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {RequirementsService} from '../../../services/requirements.service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {FacilityService} from '../../../services/facility.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {CommonComponentsModule} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {RequirementsApiServiceMock} from '../../../services/requirements-api.service.mock';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {LocationHierarchyServiceMock} from '../../../services/location-hierarchy.service.mock';
import {ProjectService} from '../../../services/project.service';
import {ProjectServiceMock} from '../../../services/project.service.mock';
import {WorkOrdersService} from '../../../../work-orders/services/work-orders.service';
import {WorkOrdersServiceMock} from '../../../../work-orders/services/work-orders.service.mock';
import {Transition} from '@uirouter/core';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';
import {SpaceService} from '../../../services/space.service';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';

describe('RequirementsDetailsComponent', () => {
  let component: RequirementsDetailsComponent;
  let fixture: ComponentFixture<RequirementsDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        ReactiveFormsModule,
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        RequirementsDetailsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        SidePanelService,
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: RequirementsApiService, useClass: RequirementsApiServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {
          provide: Transition, useValue: {
            params: function ()  {
              return {id: 'xyz', name: 'xyz'};
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementsDetailsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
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
