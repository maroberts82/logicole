import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcExpandCollapseComponent} from './lc-expand-collapse.component';

describe('LcExpandCollapseComponent', () => {
  let component: LcExpandCollapseComponent;
  let fixture: ComponentFixture<LcExpandCollapseComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcExpandCollapseComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcExpandCollapseComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
