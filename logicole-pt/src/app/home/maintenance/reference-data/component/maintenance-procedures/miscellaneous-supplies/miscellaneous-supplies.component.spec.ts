import {fakeAsync, flush, TestBed} from '@angular/core/testing';

import {MiscellaneousSuppliesComponent} from './miscellaneous-supplies.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {MaintenanceProcedureApiService} from '../../../../maintenance-procedure/services/maintenance-procedure-api.service';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';
import {of} from 'rxjs';
import {MiscellaneousSupply} from '@lc-maintenance-procedure-models';
import {ElementConstants} from '@lc-constants/*';

class TableColumn {
  public id: string;
  public label: string;
}

const DESCRIPTION: TableColumn = {id: 'descriptionHeader', label: 'Description'};
const MANAGED_BY: TableColumn = {id: 'managedByHeader', label: 'Managed By'};

class MiscellaneousSuppliesComponentPageObject extends BasePageObject<MiscellaneousSuppliesComponent> {
  public NEW_BUTTON: string = 'newMiscellaneousSupply';
  public SAVE_NEW_BUTTON: string = 'saveNewMiscellaneousSupply';
  public CANCEL_NEW_BUTTON: string = 'cancelNewMiscellaneousSupply';
  public NEW_FORM: string = 'newMiscellaneousSupplyForm';
  public NEW_DESCRIPTION: string = 'newDescription';

  public getColumnHeader(tableId: string, id: string): DebugElement {
    return this.fixture.debugElement.query(By.css(`#${tableId} th#${id}`));
  }
}

describe('MiscellaneousSuppliesComponent', () => {
  let test: ComponentTestUtility<MiscellaneousSuppliesComponent>;
  let pageObject: MiscellaneousSuppliesComponentPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;

  describeComponentTests(MiscellaneousSuppliesComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MiscellaneousSuppliesComponentPageObject();
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    test.checkElements.and.returnValue(true);
    test.initializeComponent();
  });

  describe('Search Results', () => {
    it('Should show no records when no records exist', () => {
      spyOn(maintenanceProcedureApiService, 'getMiscellaneousSupplies').and.returnValue(of([]));
      test.reloadComponent();
      expect(test.component.displayedMiscellaneousSupplies.length).toBe(0);
    });

    it('Should show records when records exist', () => {
      const miscellaneousSupplies = [new MiscellaneousSupply(), new MiscellaneousSupply()];
      const populateDataList = spyOn(test.component.miscellaneousSuppliesDataWrapper, 'populateDataList');
      spyOn(maintenanceProcedureApiService, 'getMiscellaneousSupplies').and.returnValue(of(miscellaneousSupplies));
      test.reloadComponent();
      expect(populateDataList).toHaveBeenCalledWith(miscellaneousSupplies);
    });

    [DESCRIPTION, MANAGED_BY].forEach((field) => {
      it('Should have column labeled ' + field.label, () => {
        expect(pageObject.getColumnHeader('miscellaneousSuppliesTable', field.id).nativeElement.textContent.trim()).toBe(field.label);
      });
    });
  });

  describe('New Button', () => {
    it('Should be available when access is allowed', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_REFERENCE_DATA_MISCELLANEOUS_SUPPLIES_CREATE).and.returnValue(true);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeTruthy();
    });

    it('Should not be available when access is not allowed', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_REFERENCE_DATA_MISCELLANEOUS_SUPPLIES_CREATE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeFalsy();
    });

    it('Should display thew new miscellaneous supply form when clicked', () => {
      test.checkElements.and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.NEW_BUTTON).click();
      test.detectChanges();
      expect(pageObject.getElement(pageObject.NEW_FORM)).toBeTruthy();
    });
  });

  describe('New Miscellaneous Supply Form', () => {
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
      const miscellaneousSupplies = [new MiscellaneousSupply()];
      let populateDataList;

      beforeEach(() => {
        populateDataList = spyOn(test.component.miscellaneousSuppliesDataWrapper, 'populateDataList');
        spyOn(maintenanceProcedureApiService, 'addMiscellaneousSupply').and.returnValue(of(new MiscellaneousSupply()));
        spyOn(maintenanceProcedureApiService, 'getMiscellaneousSupplies').and.returnValue(of(miscellaneousSupplies));
        spyOnProperty(test.component.newMiscellaneousSupplyForm, 'valid').and.returnValue(true);
        pageObject.getButton(pageObject.SAVE_NEW_BUTTON).click();
        test.detectChanges();
      });

      it('Should show success message', () => {
        expect(test.successMsg).toHaveBeenCalled();
      });

      it('Should reload the miscellaneous supplies table', () => {
        expect(populateDataList).toHaveBeenCalledWith(miscellaneousSupplies);
      });

      it('Should hide the new miscellaneous supply form', () => {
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
