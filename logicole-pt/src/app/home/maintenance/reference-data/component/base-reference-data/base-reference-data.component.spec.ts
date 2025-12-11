import {Subject} from 'rxjs';
import {BaseReferenceDataComponent} from "./base-reference-data.component";


class TestBaseReferenceDataComponent extends BaseReferenceDataComponent<any> {
  public getDestroy(): Subject<boolean> {
    return this.destroy$;
  }
}

describe('TestBaseReferenceDataComponent', () => {
  let component: TestBaseReferenceDataComponent;

  beforeEach(() => {
    component = new TestBaseReferenceDataComponent();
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
});
