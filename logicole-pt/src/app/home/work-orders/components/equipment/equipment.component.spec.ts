import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquipmentComponent} from './equipment.component';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersServiceMock} from '../../services/work-orders.service.mock';
import {WorkOrdersApiServiceMock} from '../../services/work-orders-api.service.mock';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';

describe('EquipmentComponent', () => {
  let component: EquipmentComponent;
  let fixture: ComponentFixture<EquipmentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [EquipmentComponent],
      providers: [
        LoggerService,
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentComponent);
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
