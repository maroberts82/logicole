import {Subject} from 'rxjs';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {BaseMaintenanceComponent} from './base-maintenance.component';

class TestBaseMaintenanceComponent extends BaseMaintenanceComponent<any> {
  public getDestroy(): Subject<boolean> {
    return this.destroy$;
  }
}

describe('BaseMaintenanceComponent', () => {
  let component: TestBaseMaintenanceComponent;

  beforeEach(() => {
    component = new TestBaseMaintenanceComponent();
  });

  describe('Set Maintenance Procedure', () => {
    let expected: any;

    beforeEach(() => {
      expected = {};
      component['model'] = expected;
    });

    it('Should set maintenance procedure', () => {
      expect(component['model']).toEqual(expected);
    });

    it('Should set that child components are read only', () => {
      expect(component.isChildInEdit).toBeFalsy();
    });
  });

  describe('On Destroy', () => {
    it('Should emit the destroy event', () => {
      const destroySpy = spyOn(component.getDestroy(), 'next').and.callThrough();
      component.ngOnDestroy();
      expect(destroySpy).toHaveBeenCalled();
    });

    it('Should complete the subject', () => {
      const destroySpy = spyOn(component.getDestroy(), 'complete').and.callThrough();
      component.ngOnDestroy();
      expect(destroySpy).toHaveBeenCalled();
    });
  });

  describe('Update Edit', () => {
    it('Should set component to be in edit', () => {
      component.onEdit();
      expect(component.isInEdit).toBeTruthy();
    });

    it('Should emit the edit event', (done) => {
      component.edit.subscribe((actual) => {
        expect(actual).toBeTruthy();
        done();
      });

      component.onEdit();
    });
  });

  describe('On Edit', () => {
    it('Should set component to be in edit', () => {
      component.onEdit();
      expect(component.isInEdit).toBeTruthy();
    });

    it('Should emit the edit event', (done) => {
      component.edit.subscribe((actual) => {
        expect(actual).toBeTruthy();
        done();
      });

      component.onEdit();
    });
  });

  describe('On Success', () => {
    it('Should set component to be read only', () => {
      component.onSuccess();
      expect(component.isInEdit).toBeFalsy();
    });

    it('Should emit the refresh event when refresh is true', (done) => {
      const expected: MaintenanceProcedure = new MaintenanceProcedure();

      component.refresh.subscribe(() => {
        expect(true).toBeTruthy();
        done();
      });

      component.onSuccessRefresh(expected);
    });
  });

  describe('On Cancel Edit', () => {
    it('Should set component to be read only', () => {
      component.onCancelEdit();
      expect(component.isInEdit).toBeFalsy();
    });

    it('Should emit the edit event as read only', (done) => {
      component.edit.subscribe((actual) => {
        expect(actual).toBeFalsy();
        done();
      });

      component.onCancelEdit();
    });
  });

  describe('On Child Edit Change', () => {
    it('Should set component to be Edit Disabled to value provided', () => {
      component.onChildEditChange(true);
      expect(component.isEditDisabled).toBeTruthy();
    });

    it('Should emit changes to edit disabled', (done) => {
      component.isEditDisabledChange.subscribe((actual) => {
        expect(actual).toBeTruthy();
        done();
      });

      component.onChildEditChange(true);
    });
  });
});
