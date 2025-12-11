import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DrawingDetailsPaneComponent} from './drawing-details-pane.component';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {PipesModule} from 'app/pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DrawingServiceMock} from 'app/home/real-property/services/drawing.service.mock';
import {FileManagerServiceMock} from 'app/services/file-manager.service.mock';
import {PermissionServiceMock} from 'app/services/permission.service.mock';
import {DrawingService} from 'app/home/real-property/services/drawing.service';
import {FileManagerService} from 'app/services/file-manager.service';
import {PermissionService} from 'app/services/permission.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from 'app/services/services.module';
import {NotificationServiceMock} from 'app/services/core/notification.service.mock';
import {StateNavigationServiceMock} from 'app/services/state-navigation.service.mock';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {FloorServiceMock} from 'app/home/real-property/services/floor.service.mock';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../../services/space-api.service.mock';
import {FloorPlanApiService} from '../../../../../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../../../../../services/floor-plan-api.service.mock';
import {LcElementCheckerDirective} from '../../../../../../../directives/lc-element-checker.directive';

describe('DrawingDetailsPaneComponent', () => {
  let component: DrawingDetailsPaneComponent;
  let fixture: ComponentFixture<DrawingDetailsPaneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
      ],
      declarations: [
        DrawingDetailsPaneComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingDetailsPaneComponent);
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
