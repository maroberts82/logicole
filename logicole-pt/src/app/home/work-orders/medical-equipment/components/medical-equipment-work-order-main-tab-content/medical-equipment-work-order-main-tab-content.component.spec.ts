import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {MedicalEquipmentWorkOrderApiServiceMock} from '../../mocks/medical-equipment-work-order-api.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {MedicalEquipmentWorkOrderMainTabContentComponent} from './medical-equipment-work-order-main-tab-content.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {MedicalEquipmentWorkOrderServiceMock} from '../../mocks/medical-equipment-work-order.service.mock';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';

describe('MedicalEquipmentWorkOrderMainTabContentComponent', () => {
  let component: MedicalEquipmentWorkOrderMainTabContentComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderMainTabContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule
      ],
      declarations: [
        MedicalEquipmentWorkOrderMainTabContentComponent
      ],
      providers: [
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderMainTabContentComponent);
    component = fixture.componentInstance;
    component.workOrder = MedicalEquipmentWorkOrderApiServiceMock.mockWorkOrders[0];
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
