import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent} from './medical-equipment-work-order-associated-records-tab-content.component';
import {HttpTestModule} from '@lc-test-modules';
import {WorkOrder} from '../../../models/work-order.model';

describe('MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent', () => {
  let component: MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent;
  let fixture: ComponentFixture<MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        DirectivesModule,
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentWorkOrderAssociatedRecordsTabContentComponent);
    component = fixture.componentInstance;
    component.workOrder = new WorkOrder();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
