import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcDatetimeInputComponent} from './lc-datetime-input.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../ngx-bootstrap/ngx-bootstrap.module';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';

describe('LcDatetimeInputComponent', () => {
  let component: LcDatetimeInputComponent;
  let fixture: ComponentFixture<LcDatetimeInputComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NgxBootstrapModule.forRoot()],
      declarations: [ LcDatetimeInputComponent ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDatetimeInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
