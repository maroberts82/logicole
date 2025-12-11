import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcTabComponent} from './lc-tab.component';

describe('LcTabComponent', () => {
  let component: LcTabComponent;
  let fixture: ComponentFixture<LcTabComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcTabComponent]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcTabComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
