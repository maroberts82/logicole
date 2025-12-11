import {BaseTechnicianComponent} from './base-technician.component';
import {Technician} from '@lc-maintenance-technician-models';
import {Subject} from 'rxjs';


class TestBaseTechnicianComponent extends BaseTechnicianComponent<Technician> {
  public getDestroy(): Subject<boolean> {
    return this.destroy$;
  }
}

describe('BaseTechnicianComponent', () => {
  let component: TestBaseTechnicianComponent;

  beforeEach(() => {
    component = new TestBaseTechnicianComponent();
  });

  describe('Set Technician', () => {
    let expected: Technician;

    beforeEach(() => {
      expected = new Technician();
      component.technician = expected;
    });

    it('Should set technician', () => {
      expect(component.technician).toEqual(expected);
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

  describe('On Update', () => {
    it('Should set component to be in edit', () => {
      component.updateEdit(true);
      expect(component.isInEdit).toBeTruthy();
    });

    it('Should emit the edit event', (done) => {
      component.edit.subscribe((actual) => {
        expect(actual).toBeTruthy();
        done();
      });

      component.updateEdit(true);
    });
  });

  describe('Update Change', () => {
    it('Should set technician if provided', () => {
      const expected: Technician = new Technician();
      component.updateChange(false, expected);
      expect(component.technician).toEqual(expected);
    });

    it('Should set component to be read only', () => {
      component.updateChange(false);
      expect(component.isInEdit).toBeFalsy();
    });

    it('Should emit the refresh event when refresh is true', (done) => {
      const expected: Technician = new Technician();

      component.refresh.subscribe(() => {
        expect(true).toBeTruthy();
        done();
      });

      component.updateChange(true, expected);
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

  describe('On Edit Change', () => {
    it('Should set component to be in edit to value provided', () => {
      component.onEditChange(true);
      expect(component.isInEdit).toBeTruthy();
    });

    it('Should set component to be Edit Disabled to value provided', () => {
      component.onEditChange(true);
      expect(component.isEditDisabled).toBeTruthy();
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
