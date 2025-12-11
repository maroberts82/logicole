import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {BusinessIntelligenceService} from '../../../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../../../services/business-intelligence-api.service.mock';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {BusinessIntelligenceServiceMock} from '../../../../../services/business-intelligence.service.mock';
import {SpaceManagementComponent} from './space-management.component';
import {SpaceApiService} from '../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {SpaceService} from '../../../services/space.service';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {SpaceBulkUpdateService} from '../../../services/space-bulk-update.service';
import {SpaceBulkUpdateServiceMock} from '../../../services/space-bulk-update.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('SpaceManagementComponent', () => {
  let component: SpaceManagementComponent;
  let fixture: ComponentFixture<SpaceManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        SpaceManagementComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: SpaceBulkUpdateService, useClass: SpaceBulkUpdateServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: BusinessIntelligenceService, useClass: BusinessIntelligenceServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
    const spaceApiService = TestBed.inject(SpaceApiService);
    // spyOn(spaceApiService, 'getRoomsByRoomUid').and.returnValue(of([]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceManagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
