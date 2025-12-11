import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcTextValueComponent} from './lc-text-value.component';

describe('LcTextValueComponent', () => {
  let component: LcTextValueComponent;
  let fixture: ComponentFixture<LcTextValueComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcTextValueComponent ]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcTextValueComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
