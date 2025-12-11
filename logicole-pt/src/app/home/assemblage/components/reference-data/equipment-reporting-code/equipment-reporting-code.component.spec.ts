import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssemblageLookupApiService} from '../../../services/assemblage-lookup-api.service';
import {AssemblageLookupApiServiceMock} from '../../../services/assemblage-lookup-api.service.mock';
import {EquipmentReportingCodeComponent} from './equipment-reporting-code.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('EquipmentReportingCodeComponent', () => {
  let component: EquipmentReportingCodeComponent;
  let fixture: ComponentFixture<EquipmentReportingCodeComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [EquipmentReportingCodeComponent],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentReportingCodeComponent);
    component = fixture.componentInstance;
    component.equipmentReportingCodeWrapperComponent.populateDataList = function(){};
    component.equipmentReportingCodeWrapperComponent.recordCount = 10;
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

