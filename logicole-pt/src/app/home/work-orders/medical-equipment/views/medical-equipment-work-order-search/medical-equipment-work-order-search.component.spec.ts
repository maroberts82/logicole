import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MedicalEquipmentWorkOrderSearchComponent} from './medical-equipment-work-order-search.component';
import {LoggerService} from '@lc-logger-service';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {MedicalEquipmentWorkOrderApiService} from '../../services/medical-equipment-work-order-api.service';
import {MedicalEquipmentWorkOrderApiServiceMock} from '../../mocks/medical-equipment-work-order-api.service.mock';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {MedicalEquipmentWorkOrderServiceMock} from '../../mocks/medical-equipment-work-order.service.mock';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {DirectivesModule} from '../../../../../directives/directives.module';

describe('MedicalEquipmentWorkOrderSearchComponent', () => {
  let component: MedicalEquipmentWorkOrderSearchComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        DirectivesModule
      ],
      declarations: [MedicalEquipmentWorkOrderSearchComponent],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock},
        {provide: MedicalEquipmentWorkOrderApiService, useClass: MedicalEquipmentWorkOrderApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
