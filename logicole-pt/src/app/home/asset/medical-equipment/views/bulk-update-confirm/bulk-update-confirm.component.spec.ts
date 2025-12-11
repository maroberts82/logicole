import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {BulkUpdateConfirmComponent} from './bulk-update-confirm.component';

describe('BulkUpdateConfirmComponent', () => {
  let component: BulkUpdateConfirmComponent;
  let fixture: ComponentFixture<BulkUpdateConfirmComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ BulkUpdateConfirmComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BulkUpdateConfirmComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
