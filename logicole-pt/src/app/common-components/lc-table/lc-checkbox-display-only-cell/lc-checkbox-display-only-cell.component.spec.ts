import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcCheckboxDisplayOnlyCellComponent} from './lc-checkbox-display-only-cell.component';
import {LoggerService} from '@lc-services/*';

describe('LcCheckboxDisplayOnlyCellComponent', () => {
  let component: LcCheckboxDisplayOnlyCellComponent;
  let fixture: ComponentFixture<LcCheckboxDisplayOnlyCellComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcCheckboxDisplayOnlyCellComponent],
      providers: [LoggerService]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcCheckboxDisplayOnlyCellComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
