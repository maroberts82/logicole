import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {DrawingManagementTableComponent} from './drawing-management-table.component';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from 'app/pipes/pipes.module';
import {LcButtonComponent, LcCheckboxComponent, LcDataWrapperComponent, LcExportFileComponent, LcLoadingIconComponent, LcSelectInputComponent, LcSortByComponent} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../../../services/state-navigation.service.mock';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {LcButtonGroupComponent} from '../../../../../../../common-components/lc-button-group/lc-button-group.component';
import {DrawingService} from '../../../../../services/drawing.service';
import {DrawingServiceMock} from '../../../../../services/drawing.service.mock';
import {FloorService} from '../../../../../services/floor.service';
import {FloorServiceMock} from '../../../../../services/floor.service.mock';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../../services/space-api.service.mock';
import {SpaceService} from '../../../../../services/space.service';
import {SpaceServiceMock} from '../../../../../services/space.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('DrawingManagementTableComponent', () => {
  let component: DrawingManagementTableComponent;
  let fixture: ComponentFixture<DrawingManagementTableComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        MatCheckboxModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        DrawingManagementTableComponent,
        LcButtonComponent,
        LcButtonGroupComponent,
        LcCheckboxComponent,
        LcDataWrapperComponent,
        LcExportFileComponent,
        LcLoadingIconComponent,
        LcSelectInputComponent,
        LcSortByComponent
      ],
      providers: [
        LoggerService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingManagementTableComponent);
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
