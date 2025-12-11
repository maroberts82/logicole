import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcSlepModalComponent} from './lc-slep-modal.component';

describe('LcSlepModalComponent', () => {
  let component: LcSlepModalComponent;
  let fixture: ComponentFixture<LcSlepModalComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcSlepModalComponent]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSlepModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
