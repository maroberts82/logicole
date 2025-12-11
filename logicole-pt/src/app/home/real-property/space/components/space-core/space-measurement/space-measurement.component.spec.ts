import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceMeasurementComponent} from './space-measurement.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SpaceService} from '../../../../services/space.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {SpaceApiService} from '../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('SpaceMeasurementComponent', () => {
  let component: SpaceMeasurementComponent;
  let fixture: ComponentFixture<SpaceMeasurementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule
      ],
      declarations: [
        SpaceMeasurementComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));


  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceMeasurementComponent);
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
