import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DrawingDashboardDetailsComponent} from './drawing-dashboard-details.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {DrawingService} from '../../../services/drawing.service';
import {DrawingServiceMock} from '../../../services/drawing.service.mock';
import {SpaceApiService} from '../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {SpaceService} from '../../../services/space.service';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import {FloorPlanApiService} from '../../../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../../../services/floor-plan-api.service.mock';
import {DrawingManagementTableComponent} from '../drawing-details/components/drawing-management-table/drawing-management-table.component';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {FloorService} from '../../../services/floor.service';
import {FloorServiceMock} from '../../../services/floor.service.mock';
import {UIRouterModule} from '@uirouter/angular';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {Transition} from '@uirouter/core';

describe('DrawingDashboardDetailsComponent', () => {
  let component: DrawingDashboardDetailsComponent;
  let fixture: ComponentFixture<DrawingDashboardDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        UIRouterModule.forRoot(),
        CommonComponentsModule,
        BrowserAnimationsModule
      ],
      declarations: [
        DrawingDashboardDetailsComponent,
        DrawingManagementTableComponent,
      ],
      providers: [
        LoaderService,
        LoggerService,
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: []
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingDashboardDetailsComponent);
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
