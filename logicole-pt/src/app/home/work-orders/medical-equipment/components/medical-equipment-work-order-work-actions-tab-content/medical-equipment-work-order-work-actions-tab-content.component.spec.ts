import {TestBed} from '@angular/core/testing';
import {ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MedicalEquipmentWorkOrderWorkActionsTabContentComponent} from './medical-equipment-work-order-work-actions-tab-content.component';
import {WorkOrder} from '../../../models/work-order.model';
import {MedicalEquipmentWorkOrdersTestModule} from '../../test/medical-equipment-work-orders-test.module';

describe('MedicalEquipmentWorkOrderWorkActionsTabContentComponent', () => {
  let test: ComponentTestUtility<MedicalEquipmentWorkOrderWorkActionsTabContentComponent>;

  describeComponentTests(MedicalEquipmentWorkOrderWorkActionsTabContentComponent, MedicalEquipmentWorkOrdersTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    test.component.workOrder = new WorkOrder();
    test.initializeComponent();
  });
});
