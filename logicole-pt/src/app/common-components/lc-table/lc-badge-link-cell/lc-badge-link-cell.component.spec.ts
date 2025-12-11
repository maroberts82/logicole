import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcBadgeLinkCellComponent} from './lc-badge-link-cell.component';
import {LoggerService} from '../../../services/logger/logger.service';

describe('LcBadgeLinkCellComponent', () => {
  let component: LcBadgeLinkCellComponent;
  let fixture: ComponentFixture<LcBadgeLinkCellComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcBadgeLinkCellComponent ],
      providers: [LoggerService]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcBadgeLinkCellComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
