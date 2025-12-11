import {BaseMaintenanceActivityComponent} from './base-maintenance-activity.component';
import {Subject} from 'rxjs';
import {MaintenanceActivity} from '@lc-maintenance-activity-models';


class TestBaseMaintenanceActivityComponent extends BaseMaintenanceActivityComponent<MaintenanceActivity> {
  public getDestroy(): Subject<boolean> {
    return this.destroy$;
  }
}

describe('BaseMaintenanceActivityComponent', () => {
  let component: TestBaseMaintenanceActivityComponent;

  beforeEach(() => {
    component = new TestBaseMaintenanceActivityComponent();
  });

  describe('Set Maintenance Activity', () => {
    let expected: MaintenanceActivity;

    beforeEach(() => {
      expected = new MaintenanceActivity();
      component.maintenanceActivity = expected;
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
});
