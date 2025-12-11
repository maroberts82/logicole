import {fakeAsync, flush, TestBed} from '@angular/core/testing';

import {GenericPartsComponent} from './generic-parts.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {MaintenanceProcedureApiService} from '../../../../maintenance-procedure/services/maintenance-procedure-api.service';
import {GenericPart} from '@lc-maintenance-procedure-models';
import {of} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';

class TableColumn {
  public id: string;
  public label: string;
}

const PART_NUMBER: TableColumn = {id: 'partNumberHeader', label: 'Part Number'};
const PART_DESCRIPTION: TableColumn = {id: 'partDescriptionHeader', label: 'Part Description'};
const PART_MANUFACTURER: TableColumn = {id: 'partManufacturerHeader', label: 'Part Manufacturer'};
const MANAGED_BY: TableColumn = {id: 'managedByHeader', label: 'Managed By'};

class GenericPartsComponentPageObject extends BasePageObject<GenericPartsComponent> {
  public NEW_BUTTON: string = 'newGenericPart';
  public SAVE_NEW_BUTTON: string = 'saveNewGenericPart';
  public CANCEL_NEW_BUTTON: string = 'cancelNewGenericPart';
  public NEW_GENERIC_PART_FORM: string = 'newGenericPartForm';
  public NEW_PART_NUMBER: string = 'newPartNumber';
  public NEW_PART_DESCRIPTION: string = 'newPartDescription';
  public NEW_PART_MANUFACTURER: string = 'newPartManufacturer';

  public getColumnHeader(tableId: string, id: string): DebugElement {
    return this.fixture.debugElement.query(By.css(`#${tableId} th#${id}`));
  }
}

describe('GenericPartsComponent', () => {
  let test: ComponentTestUtility<GenericPartsComponent>;
  let pageObject: GenericPartsComponentPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;

  describeComponentTests(GenericPartsComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new GenericPartsComponentPageObject();
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    test.checkElements.and.returnValue(true);
    test.initializeComponent();
  });

  describe('Search Results', () => {
    it('Should show no records when no records exist', () => {
      spyOn(maintenanceProcedureApiService, 'getGenericParts').and.returnValue(of([]));
      test.reloadComponent();
      expect(test.component.displayedParts.length).toBe(0);
    });

    it('Should show records when records exist', () => {
      const parts = [new GenericPart(), new GenericPart()];
      const populateDataList = spyOn(test.component.genericPartsDataWrapper, 'populateDataList');
      spyOn(maintenanceProcedureApiService, 'getGenericParts').and.returnValue(of(parts));
      test.reloadComponent();
      expect(populateDataList).toHaveBeenCalledWith(parts);
    });

    [PART_NUMBER, PART_DESCRIPTION, PART_MANUFACTURER, MANAGED_BY].forEach((field) => {
      it('Should have column labeled ' + field.label, () => {
        expect(pageObject.getColumnHeader('genericPartsTable', field.id).nativeElement.textContent.trim()).toBe(field.label);
      });
    });
  });

  describe('New Button', () => {
    it('Should be available when access is allowed', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_REFERENCE_DATA_GENERIC_PART_CREATE).and.returnValue(true);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeTruthy();
    });

    it('Should not be available when access is not allowed', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_REFERENCE_DATA_GENERIC_PART_CREATE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeFalsy();
    });

    it('Should display thew new generic part form when clicked', () => {
      test.checkElements.and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.NEW_BUTTON).click();
      test.detectChanges();
      expect(pageObject.getElement(pageObject.NEW_GENERIC_PART_FORM)).toBeTruthy();
    });
  });

  describe('New Generic Part Form', () => {
    beforeEach(fakeAsync(() => {
      test.checkElements.and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.NEW_BUTTON).click();
      test.detectChanges();
      flush();
    }));

    it('Should contain input field for Part Number', () => {
      expect(pageObject.getLcTextInput(pageObject.NEW_PART_NUMBER)).toBeTruthy();
    });

    it('Should contain input field for Part Manufacturer', () => {
      expect(pageObject.getLcTextInput(pageObject.NEW_PART_MANUFACTURER)).toBeTruthy();
    });

    it('Should contain input field for Part Description', () => {
      expect(pageObject.getLcTextInput(pageObject.NEW_PART_DESCRIPTION)).toBeTruthy();
    });

    it('Should have a Save Button', () => {
      expect(pageObject.getButton(pageObject.SAVE_NEW_BUTTON)).toBeTruthy();
    });

    it('Should have a Cancel Button', () => {
      expect(pageObject.getButton(pageObject.CANCEL_NEW_BUTTON)).toBeTruthy();
    });

    describe('When new record is saved', () => {
      const parts = [new GenericPart()];
      let populateDataList;

      beforeEach(() => {
        populateDataList = spyOn(test.component.genericPartsDataWrapper, 'populateDataList');
        spyOn(maintenanceProcedureApiService, 'addGenericPart').and.returnValue(of(new GenericPart()));
        spyOn(maintenanceProcedureApiService, 'getGenericParts').and.returnValue(of(parts));
        spyOnProperty(test.component.newGenericPartForm, 'valid').and.returnValue(true);
        pageObject.getButton(pageObject.SAVE_NEW_BUTTON).click();
        test.detectChanges();
      });

      it('Should show success message', () => {
        expect(test.successMsg).toHaveBeenCalled();
      });

      it('Should reload the generic parts table', () => {
        expect(populateDataList).toHaveBeenCalledWith(parts);
      });

      it('Should hide the new generic party form', () => {
        expect(pageObject.getElement(pageObject.NEW_GENERIC_PART_FORM)).toBeFalsy();
      });
    });

    it('Should cancel the new record when the cancel button is clicked', () => {
      pageObject.getButton(pageObject.CANCEL_NEW_BUTTON).click();
      test.detectChanges();
      expect(pageObject.getElement(pageObject.NEW_GENERIC_PART_FORM)).toBeFalsy();
    });
  });
});
