import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcButtonCellComponent} from './lc-button-cell.component';

describe('LcButtonCellComponent', () => {
  let component: LcButtonCellComponent;
  let fixture: ComponentFixture<LcButtonCellComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcButtonCellComponent ]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcButtonCellComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
