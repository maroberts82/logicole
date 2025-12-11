import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {DrawingManagementComponent} from './drawing-management.component';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from 'app/pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {DrawingService} from '../../../services/drawing.service';
import {InstallationSiteApiService} from 'app/home/real-property/services/installation-site-api.service';
import {FacilityApiService} from 'app/home/real-property/services/facility-api.service';
import {FileManagerService} from 'app/services/file-manager.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DrawingServiceMock} from '../../../services/drawing.service.mock';
import {InstallationSiteServiceMock} from 'app/home/real-property/services/installation-site.service.mock';
import {FacilityApiServiceMock} from 'app/home/real-property/services/facility-api.service.mock';
import {FileManagerServiceMock} from 'app/services/file-manager.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StateNavigationServiceMock} from 'app/services/state-navigation.service.mock';
import {UtilServiceMock} from 'app/services/util.service.mock';
import {UtilService} from 'app/services/util.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {FloorPlanApiService} from '../../../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../../../services/floor-plan-api.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';

describe('DrawingManagementComponent', () => {
  let component: DrawingManagementComponent;
  let fixture: ComponentFixture<DrawingManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [DrawingManagementComponent],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingManagementComponent);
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
