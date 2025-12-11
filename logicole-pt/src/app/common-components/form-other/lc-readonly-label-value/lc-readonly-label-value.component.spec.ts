import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcReadonlyLabelValueComponent} from '@lc-common-components';

describe('LcReadonlyLabelValueComponent', () => {
  let component: LcReadonlyLabelValueComponent;
  let fixture: ComponentFixture<LcReadonlyLabelValueComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcReadonlyLabelValueComponent]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcReadonlyLabelValueComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
