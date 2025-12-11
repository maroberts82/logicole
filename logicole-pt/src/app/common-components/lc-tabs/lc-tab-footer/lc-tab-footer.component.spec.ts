import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcTabFooterComponent} from './lc-tab-footer.component';

describe('LcTabFooterComponent', () => {
  let component: LcTabFooterComponent;
  let fixture: ComponentFixture<LcTabFooterComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcTabFooterComponent]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcTabFooterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
