import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquipmentGroupComponent} from './equipment-group.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {MaintenanceScheduleServiceMock} from '../../services/maintenance-schedule.service.mock';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {MaintenanceScheduleApiServiceMock} from '../../services/maintenance-schedule-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('EquipmentGroupComponent', () => {
  let component: EquipmentGroupComponent;
  let fixture: ComponentFixture<EquipmentGroupComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [EquipmentGroupComponent],
      providers: [
        LoggerService,
        {provide: MaintenanceScheduleService, useClass: MaintenanceScheduleServiceMock},
        {provide: MaintenanceScheduleApiService, useClass: MaintenanceScheduleApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentGroupComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
