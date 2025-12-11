import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FacilityFloorsDetailsTableComponent} from './facility-floors-details-table.component';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {UtilService} from 'app/services/util.service';
import {UtilServiceMock} from 'app/services/util.service.mock';
import {PermissionService} from 'app/services/permission.service';
import {PermissionServiceMock} from 'app/services/permission.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {FloorServiceMock} from 'app/home/real-property/services/floor.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {ModalModule} from 'ngx-bootstrap/modal';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {SpaceApiService} from '../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {NotificationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {Facility} from '../../../../models/facility.model';

describe('FacilityFloorsDetailsTableComponent', () => {
  let component: FacilityFloorsDetailsTableComponent;
  let fixture: ComponentFixture<FacilityFloorsDetailsTableComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        ModalModule.forRoot()
      ],
      declarations: [
        LcElementCheckerDirective,
        FacilityFloorsDetailsTableComponent
      ],
      providers: [
        LoggerService,
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [
        NO_ERRORS_SCHEMA
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityFloorsDetailsTableComponent);
    component = fixture.componentInstance;
    component.facility = new Facility();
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
