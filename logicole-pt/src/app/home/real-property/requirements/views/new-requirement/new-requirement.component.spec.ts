import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NewRequirementComponent} from './new-requirement.component';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {LoggerService} from '@lc-logger-service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {CommonComponentsModule} from '@lc-common-components';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LocationHierarchyServiceMock} from '../../../services/location-hierarchy.service.mock';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {Transition} from '@uirouter/core';

describe('NewRequirementComponent', () => {
  let component: NewRequirementComponent;
  let fixture: ComponentFixture<NewRequirementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        NewRequirementComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: LocationHierarchyService, useClass: LocationHierarchyServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {
          provide: Transition, useValue: {
            params: function ()  {
              return {id: 'xyz', name: 'xyz'};
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewRequirementComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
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
