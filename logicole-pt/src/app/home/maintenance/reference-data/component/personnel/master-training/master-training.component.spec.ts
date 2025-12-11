import {TestBed} from '@angular/core/testing';

import {MasterTrainingComponent} from './master-training.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {ReferenceDataTestModule} from '../../../test/reference-data-test.module';
import {of} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {TechnicianApiService} from '../../../../technician/services/technician-api.service';
import {MasterTrainingRecord} from '@lc-maintenance-technician-models';

class MasterTrainingComponentComponentPageObject extends BasePageObject<MasterTrainingComponent> {
  public NEW_BUTTON: string = 'newMasterTrainingButton';
  public NEW_FORM: string = 'masterTrainingRecordForm';
}

describe('MasterTrainingComponent', () => {
  let test: ComponentTestUtility<MasterTrainingComponent>;
  let pageObject: MasterTrainingComponentComponentPageObject;
  let technicianApiService: TechnicianApiService;

  describeComponentTests(MasterTrainingComponent, ReferenceDataTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MasterTrainingComponentComponentPageObject();
    technicianApiService = TestBed.inject(TechnicianApiService);
    test.checkElements.and.returnValue(true);
    test.initializeComponent();
  });

  describe('Search Results', () => {
    it('Should show no records when no records exist', () => {
      spyOn(technicianApiService, 'getMasterTrainingRecords').and.returnValue(of([]));
      test.reloadComponent();
      expect(test.component.displayedMasterTrainingRecords.length).toBe(0);
    });

    it('Should show records when records exist', () => {
      const masterTrainingRecords = [new MasterTrainingRecord(), new MasterTrainingRecord()];
      const populateDataList = spyOn(test.component.masterTrainingRecordDataWrapper, 'populateDataList');
      spyOn(technicianApiService, 'getMasterTrainingRecords').and.returnValue(of(masterTrainingRecords));
      test.reloadComponent();
      expect(populateDataList).toHaveBeenCalledWith(masterTrainingRecords);
    });
  });

  describe('New Button', () => {
    it('Should be available when access is allowed', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_REFERENCE_DATA_MASTER_TRAINING_CREATE).and.returnValue(true);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeTruthy();
    });

    it('Should not be available when access is not allowed', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_REFERENCE_DATA_MASTER_TRAINING_CREATE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeFalsy();
    });

    it('Should display the new master training form when clicked', () => {
      test.checkElements.and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.NEW_BUTTON).click();
      test.detectChanges();
      expect(pageObject.getElement(pageObject.NEW_FORM)).toBeTruthy();
    });
  });
});
