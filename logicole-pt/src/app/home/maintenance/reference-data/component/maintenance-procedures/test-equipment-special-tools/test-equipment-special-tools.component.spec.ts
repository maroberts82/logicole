import {fakeAsync, flush, TestBed} from '@angular/core/testing';
import {TestEquipmentSpecialToolsComponent} from './test-equipment-special-tools.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {MaintenanceProcedureApiService} from '../../../../maintenance-procedure/services/maintenance-procedure-api.service';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';
import {of} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {TestEquipmentSpecialTool} from '@lc-maintenance-procedure-models';

class TableColumn {
  public id: string;
  public label: string;
}

const DESCRIPTION: TableColumn = {id: 'descriptionHeader', label: 'Description'};
const MANAGED_BY: TableColumn = {id: 'managedByHeader', label: 'Managed By'};

class TestEquipmentSpecialToolsComponentPageObject extends BasePageObject<TestEquipmentSpecialToolsComponent> {
  public NEW_BUTTON: string = 'newEquipmentAndTool';
  public SAVE_NEW_BUTTON: string = 'saveNewEquipmentAndTool';
  public CANCEL_NEW_BUTTON: string = 'cancelNewEquipmentAndTool';
  public NEW_FORM: string = 'newEquipmentAndToolForm';
  public NEW_DESCRIPTION: string = 'newDescription';

  public getColumnHeader(tableId: string, id: string): DebugElement {
    return this.fixture.debugElement.query(By.css(`#${tableId} th#${id}`));
  }
}

describe('TestEquipmentSpecialToolsComponent', () => {
  let test: ComponentTestUtility<TestEquipmentSpecialToolsComponent>;
  let pageObject: TestEquipmentSpecialToolsComponentPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;

  describeComponentTests(TestEquipmentSpecialToolsComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new TestEquipmentSpecialToolsComponentPageObject();
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    test.checkElements.and.returnValue(true);
    test.initializeComponent();
  });

  describe('Search Results', () => {
    it('Should show no records when no records exist', () => {
      spyOn(maintenanceProcedureApiService, 'getTestEquipmentSpecialTools').and.returnValue(of([]));
      test.reloadComponent();
      expect(test.component.displayedEquipmentAndTools.length).toBe(0);
    });

    it('Should show records when records exist', () => {
      const equipmentAndTools = [new TestEquipmentSpecialTool(), new TestEquipmentSpecialTool()];
      const populateDataList = spyOn(test.component.equipmentAndToolsDataWrapper, 'populateDataList');
      spyOn(maintenanceProcedureApiService, 'getTestEquipmentSpecialTools').and.returnValue(of(equipmentAndTools));
      test.reloadComponent();
      expect(populateDataList).toHaveBeenCalledWith(equipmentAndTools);
    });

    [DESCRIPTION, MANAGED_BY].forEach((field) => {
      it('Should have column labeled ' + field.label, () => {
        expect(pageObject.getColumnHeader('equipmentAndToolsTable', field.id).nativeElement.textContent.trim()).toBe(field.label);
      });
    });
  });

  describe('New Button', () => {
    it('Should be available when access is allowed', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_REFERENCE_DATA_TEST_EQUIPMENT_SPECIAL_TOOLS_CREATE).and.returnValue(true);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeTruthy();
    });

    it('Should not be available when access is not allowed', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_REFERENCE_DATA_TEST_EQUIPMENT_SPECIAL_TOOLS_CREATE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeFalsy();
    });

    it('Should display thew new test equipment/special tool form when clicked', () => {
      test.checkElements.and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.NEW_BUTTON).click();
      test.detectChanges();
      expect(pageObject.getElement(pageObject.NEW_FORM)).toBeTruthy();
    });
  });

  describe('New Test Equipment/Special Tools Form', () => {
    beforeEach(fakeAsync(() => {
      test.checkElements.and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.NEW_BUTTON).click();
      test.detectChanges();
      flush();
    }));

    it('Should contain input field for Description', () => {
      expect(pageObject.getLcTextInput(pageObject.NEW_DESCRIPTION)).toBeTruthy();
    });

    it('Should have a Save Button', () => {
      expect(pageObject.getButton(pageObject.SAVE_NEW_BUTTON)).toBeTruthy();
    });

    it('Should have a Cancel Button', () => {
      expect(pageObject.getButton(pageObject.CANCEL_NEW_BUTTON)).toBeTruthy();
    });

    describe('When new record is saved', () => {
      const equipmentAndTools = [new TestEquipmentSpecialTool()];
      let populateDataList;

      beforeEach(() => {
        populateDataList = spyOn(test.component.equipmentAndToolsDataWrapper, 'populateDataList');
        spyOn(maintenanceProcedureApiService, 'createTestEquipmentSpecialTool').and.returnValue(of(new TestEquipmentSpecialTool()));
        spyOn(maintenanceProcedureApiService, 'getTestEquipmentSpecialTools').and.returnValue(of(equipmentAndTools));
        spyOnProperty(test.component.newEquipmentAndToolForm, 'valid').and.returnValue(true);
        pageObject.getButton(pageObject.SAVE_NEW_BUTTON).click();
        test.detectChanges();
      });

      it('Should show success message', () => {
        expect(test.successMsg).toHaveBeenCalled();
      });

      it('Should reload the equipment and tools table', () => {
        expect(populateDataList).toHaveBeenCalledWith(equipmentAndTools);
      });

      it('Should hide the new equipment and tool form', () => {
        expect(pageObject.getElement(pageObject.NEW_FORM)).toBeFalsy();
      });
    });

    it('Should cancel the new record when the cancel button is clicked', () => {
      pageObject.getButton(pageObject.CANCEL_NEW_BUTTON).click();
      test.detectChanges();
      expect(pageObject.getElement(pageObject.NEW_FORM)).toBeFalsy();
    });
  });
});
