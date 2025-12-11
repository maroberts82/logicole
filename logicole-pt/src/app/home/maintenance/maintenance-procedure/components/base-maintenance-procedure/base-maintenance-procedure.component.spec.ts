import {BaseMaintenanceProcedureComponent} from './base-maintenance-procedure.component';
import {Subject} from 'rxjs';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';

class TestBaseMaintenanceProcedureComponent extends BaseMaintenanceProcedureComponent {
  public getDestroy(): Subject<boolean> {
    return this.destroy$;
  }
}

describe('BaseMaintenanceProcedureComponent', () => {
  let component: TestBaseMaintenanceProcedureComponent;

  beforeEach(() => {
    component = new TestBaseMaintenanceProcedureComponent();
  });

  describe('Set Maintenance Procedure', () => {
    let expected: MaintenanceProcedure;

    beforeEach(() => {
      expected = new MaintenanceProcedure();
      component.maintenanceProcedure = expected;
    });

    it('Should set maintenance procedure', () => {
      expect(component.maintenanceProcedure).toEqual(expected);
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
