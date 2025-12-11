import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcSubmitButtonComponent} from './lc-submit-button.component';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';

describe('LcSubmitButtonComponent', () => {
  let component: LcSubmitButtonComponent;
  let fixture: ComponentFixture<LcSubmitButtonComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NgxBootstrapModule.forRoot()],
      declarations: [LcSubmitButtonComponent]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSubmitButtonComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
